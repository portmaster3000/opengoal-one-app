package com.oasis.jak;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Base64;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * The launcher's MODS page: mod lists (jakmods.dev built in, plus any the player adds), and downloading OpenGOAL mods into
 * files/mods/&lt;game&gt;/&lt;id&gt;. Everything in a list and in an archive comes from strangers: it is only ever data. One object for the whole
 * app, so a download goes on when the page is left. Nothing here uses the network unless the page or one of its buttons asks, and the
 * "Online mods" switch stops all of it (installing a file the player picked still works: it is local).
 */
public final class Mods {
    private static final String BUILT_IN = "https://jakmods.dev/mods.json";
    private static final String AGENT = "OpenGOAL-mod-list";  // the same for everyone: nothing about him or the phone is sent
    private static final long LIST_CAP = 8L << 20, PICTURE_CAP = 2L << 20, ARCHIVE_CAP = 2L << 30, UNPACKED_CAP = 2L << 30, SPARE = 300L << 20;
    private static final int MAX_SOURCES = 8;
    // release files live on github.com, which hands the download on to its own file hosts; nothing else may serve a mod
    private static final String[] MOD_HOSTS = { "github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com" };

    private static Mods one;
    static synchronized Mods get(Context c) { if (one == null) one = new Mods(c.getApplicationContext()); return one; }

    private final Context app;
    private final File root, removed, pics;
    private final ExecutorService jobs = Executors.newSingleThreadExecutor();     // one download / build / remove at a time
    private final ExecutorService lister = Executors.newSingleThreadExecutor();   // the list must not wait behind a large download
    private final ThreadPoolExecutor painter = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
    private final Set<String> asked = new HashSet<>(), badPictures = new HashSet<>();
    private final Map<String, String> errors = new HashMap<>();
    private Map<String, Found> merged;  // every mod of every switched-on list, by clean id
    private boolean listing, again;
    private String listError = "";
    private String jobKey = "", jobPhase = "";
    private int jobPct, rev, picRev;
    private volatile boolean cancel;
    private volatile long seen;    // last time the open page asked: pictures are only fetched while someone looks

    private static final class Found {
        final JSONObject mod;
        final String source;
        Found(JSONObject m, String s) { mod = m; source = s; }
    }

    private Mods(Context c) {
        app = c;
        root = new File(c.getFilesDir(), "mods");
        removed = new File(c.getFilesDir(), "mods-removed");
        pics = new File(root, "pics");
    }

    private android.content.SharedPreferences prefs() { return app.getSharedPreferences("launcher", 0); }
    boolean online() { return !"off".equals(prefs().getString("mods_online", "on")); }

    synchronized void setOnline(boolean on) {
        prefs().edit().putString("mods_online", on ? "on" : "off").apply();
        if (!on) stopNetwork();
        rev++;
    }

    /** "Never in game": a starting game ends any download and the waiting pictures. A build or a file install is local and is left alone. */
    synchronized void stopNetwork() {
        seen = 0;
        painter.getQueue().clear();
        asked.clear();
        if (jobPhase.equals("downloading") || jobPhase.equals("starting")) cancel = true;
    }

    synchronized void cancel() { if (!jobKey.isEmpty()) cancel = true; }

    // ---------- the lists ----------

    /** The built-in list first, then the added ones: [{url, on, builtIn}]. */
    private JSONArray sources() {
        JSONArray out = new JSONArray();
        try {
            out.put(new JSONObject().put("url", BUILT_IN).put("on", !"off".equals(prefs().getString("mods_builtin", "on"))).put("builtIn", true));
            JSONArray added = new JSONArray(prefs().getString("mods_sources", "[]"));
            for (int i = 0; i < added.length(); i++) out.put(added.getJSONObject(i).put("builtIn", false));
        } catch (JSONException e) { /* a damaged setting leaves what was read */ }
        return out;
    }

    private File cacheOf(String url) { return url.equals(BUILT_IN) ? new File(root, "list.json") : new File(root, "source-" + sha(url).substring(0, 16) + ".json"); }

    private void saveSources(JSONArray all) {
        JSONArray added = new JSONArray();
        for (int i = 0; i < all.length(); i++) {
            JSONObject s = all.optJSONObject(i);
            if (s.optBoolean("builtIn")) prefs().edit().putString("mods_builtin", s.optBoolean("on") ? "on" : "off").apply();
            else added.put(s);
        }
        prefs().edit().putString("mods_sources", added.toString()).apply();
        merged = null;
        rev++;
    }

    /** "" when added, else why not. */
    synchronized String addSource(String address) {
        String url = address == null ? "" : address.trim();
        try {
            URL u = new URL(url);
            if (!"https".equalsIgnoreCase(u.getProtocol()) || u.getHost().isEmpty() || u.getUserInfo() != null || url.length() > 300)
                return "Only an https:// address of a mod list";
            JSONArray all = sources();
            if (all.length() > MAX_SOURCES) return "Too many sources";
            for (int i = 0; i < all.length(); i++) if (url.equals(all.optJSONObject(i).optString("url"))) return "Already there";
            all.put(new JSONObject().put("url", url).put("on", true).put("builtIn", false));
            saveSources(all);
        } catch (Exception e) { return "Only an https:// address of a mod list"; }
        refresh();
        return "";
    }

    synchronized void switchSource(String url, boolean on) {
        JSONArray all = sources();
        try { for (int i = 0; i < all.length(); i++) if (url.equals(all.optJSONObject(i).optString("url"))) all.optJSONObject(i).put("on", on); }
        catch (JSONException e) { return; }
        saveSources(all);
        if (on) refresh();
    }

    /** Added sources only; its saved copy is left on the phone, unused. */
    synchronized void removeSource(String url) {
        JSONArray all = sources(), keep = new JSONArray();
        for (int i = 0; i < all.length(); i++) if (all.optJSONObject(i).optBoolean("builtIn") || !url.equals(all.optJSONObject(i).optString("url"))) keep.put(all.optJSONObject(i));
        saveSources(keep);
    }

    synchronized void refresh() {
        if (!online()) return;
        if (listing) { again = true; return; }  // a source added while a fetch runs is fetched right after
        listing = true;
        listError = "";
        rev++;
        JSONArray all = sources();
        lister.execute(() -> {
            StringBuilder errorText = new StringBuilder();
            for (int i = 0; i < all.length(); i++) {
                JSONObject s = all.optJSONObject(i);
                if (!s.optBoolean("on") || !online()) continue;
                String url = s.optString("url");
                try {
                    root.mkdirs();
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    HttpsURLConnection c = open(url, new String[] { new URL(url).getHost() });
                    try (InputStream in = c.getInputStream()) { copy(in, out, LIST_CAP); } finally { c.disconnect(); }
                    if (new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8)).optJSONObject("mods") == null)
                        throw new IOException("the list is not in a form this launcher knows");
                    File cache = cacheOf(url), part = new File(cache.getPath() + ".part");
                    Files.write(part.toPath(), out.toByteArray());
                    if (!part.renameTo(cache)) throw new IOException("the list could not be saved");
                } catch (Exception e) {
                    if (errorText.length() > 0) errorText.append(". ");
                    errorText.append("Could not refresh ").append(host(url)).append(": ").append(plain(e));
                }
            }
            synchronized (this) {
                listing = false; listError = errorText.toString(); merged = null; badPictures.clear(); rev++;
                if (again) { again = false; refresh(); }
            }
        });
    }

    private static String host(String url) { try { return new URL(url).getHost(); } catch (Exception e) { return "a source"; } }

    // the first list to name an id keeps it, the built-in one first: an added list cannot take over a mod of another
    private synchronized Map<String, Found> mods() {
        if (merged != null) return merged;
        Map<String, Found> m = new LinkedHashMap<>();
        JSONArray all = sources();
        for (int i = 0; i < all.length(); i++) {
            JSONObject s = all.optJSONObject(i);
            if (!s.optBoolean("on")) continue;
            String url = s.optString("url");
            try {
                File f = cacheOf(url);
                if (!f.isFile() || f.length() > LIST_CAP) continue;
                JSONObject list = new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)).optJSONObject("mods");
                if (list == null) continue;
                for (Iterator<String> it = list.keys(); it.hasNext();) {
                    String k = it.next(), id = clean(k);
                    JSONObject mod = list.optJSONObject(k);
                    if (!id.isEmpty() && mod != null && !m.containsKey(id)) m.put(id, new Found(mod, url));
                }
            } catch (Exception e) { listError = "A saved list could not be read"; }
        }
        merged = m;
        return m;
    }

    // Android's optString turns a JSON null into the word "null", so only real strings count
    private static String str(JSONObject o, String k) { Object v = o == null ? null : o.opt(k); return v instanceof String ? (String) v : ""; }
    private static String cut(String s, int n) { return s.length() > n ? s.substring(0, n) + "..." : s; }

    private static String join(JSONObject o, String k) {
        JSONArray a = o == null ? null : o.optJSONArray(k);
        StringBuilder b = new StringBuilder();
        for (int i = 0; a != null && i < a.length() && i < 20; i++) {
            if (!(a.opt(i) instanceof String)) continue;
            if (b.length() > 0) b.append(", ");
            b.append(cut((String) a.opt(i), 60));
        }
        return b.toString();
    }

    private static boolean has(JSONArray a, String s) {
        for (int i = 0; a != null && i < a.length(); i++) if (s.equals(a.opt(i))) return true;
        return false;
    }

    /** The newest version (by date) that says it supports the game; a version that names no games takes the mod's own list. */
    private static JSONObject newest(JSONObject mod, String game) {
        JSONArray v = mod == null ? null : mod.optJSONArray("versions");
        JSONObject best = null;
        for (int i = 0; v != null && i < v.length(); i++) {
            JSONObject o = v.optJSONObject(i);
            if (o == null) continue;
            JSONArray games = o.optJSONArray("supportedGames");
            if (!has(games != null ? games : mod.optJSONArray("supportedGames"), game)) continue;
            if (best == null || str(o, "publishedDate").compareTo(str(best, "publishedDate")) > 0) best = o;
        }
        return best;
    }

    static String clean(String id) { String s = id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", ""); return s.length() > 80 ? s.substring(0, 80) : s; }
    private static boolean isGame(String g) { return "jak1".equals(g) || "jak2".equals(g) || "jak3".equals(g); }
    File dir(String game, String id) { return new File(new File(root, game), id); }

    private static JSONObject meta(File modDir) {
        try {
            File f = new File(modDir, "_metadata.json");
            return f.isFile() ? new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)) : null;
        } catch (Exception e) { return null; }
    }

    private static String firstLine(File f) {
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            char[] c = new char[200];
            int n = r.read(c);
            return n <= 0 ? "" : new String(c, 0, n).split("[\r\n]", 2)[0];
        } catch (IOException e) { return ""; }
    }

    /** Everything the page shows for one game. */
    String listFor(String game) {
        if (!isGame(game)) return "{}";
        try {
            JSONArray out = new JSONArray();
            Set<String> done = new HashSet<>();
            for (Map.Entry<String, Found> e : mods().entrySet()) {
                String id = e.getKey();
                JSONObject mod = e.getValue().mod, v = newest(mod, game), have = meta(dir(game, id));
                if (have == null && v == null && !has(mod.optJSONArray("supportedGames"), game)) continue;
                done.add(id);
                out.put(entry(game, id, e.getValue(), v, have));
            }
            // a mod from a file, or one that left its list, is still on the phone and must still be shown and removable
            File[] local = new File(root, game).listFiles();
            for (int i = 0; local != null && i < local.length; i++) {
                String id = local[i].getName();
                JSONObject have = meta(local[i]);
                if (have != null && id.equals(clean(id)) && !done.contains(id)) out.put(entry(game, id, null, null, have));
            }
            File cache = new File(root, "list.json");
            return new JSONObject().put("mods", out)
                    .put("date", cache.isFile() ? new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date(cache.lastModified())) : "").toString();
        } catch (JSONException e) { return "{}"; }
    }

    private JSONObject entry(String game, String id, Found f, JSONObject v, JSONObject have) throws JSONException {
        JSONObject mod = f == null ? null : f.mod;
        String name = str(mod, "displayName");
        if (name.isEmpty()) name = str(have, "name");
        String latest = str(v, "version"), mine = str(have, "version");
        JSONObject assets = v == null ? null : v.optJSONObject("assets");
        boolean ready = have != null && ModBuild.ready(dir(game, id));
        // the label comes only from what was unpacked and from what really happened here, never from the description
        String label = "Not checked";
        if (have != null) {
            String kind = str(have, "kind");
            if (ready) label = have.optBoolean("tested") ? "Tested on this phone" : "Built, not tested";
            else label = kind.equals("code") ? "Needs building on the phone" : kind.equals("assets") ? "Assets only" : "Cannot run here";
        }
        // an update is only offered by the list the mod was installed from
        boolean same = have != null && f != null && f.source.equals(str(have, "list"));
        return new JSONObject().put("id", id).put("name", cut(name.isEmpty() ? id : name, 120))
                .put("authors", join(mod, "authors")).put("desc", cut(str(mod, "description"), 4000)).put("tags", join(mod, "tags"))
                .put("ver", cut(latest, 60)).put("date", cut(str(v, "publishedDate"), 10))
                .put("link", cut(!str(mod, "websiteUrl").isEmpty() ? str(mod, "websiteUrl") : str(mod, "externalLink"), 300))
                .put("ext", cut(str(mod, "externalLink"), 300))
                .put("noVersions", mod != null && (mod.optJSONArray("versions") == null || mod.optJSONArray("versions").length() == 0))
                .put("from", f == null ? (str(have, "list").equals("file") ? "a file you picked" : "") : host(f.source))
                .put("pic", !picture(mod, false).isEmpty())
                .put("get", !str(assets, "linux").isEmpty() || !str(assets, "windows").isEmpty())
                .put("installed", have != null).put("mine", cut(mine, 60)).put("size", have == null ? 0 : have.optLong("size"))
                .put("lastRun", have == null ? "" : firstLine(new File(dir(game, id), "last-run.txt")))
                .put("update", same && !latest.isEmpty() && !latest.equals(mine))
                .put("kind", str(have, "kind")).put("label", label).put("ready", ready).put("tested", have != null && have.optBoolean("tested"));
    }

    /** The small changing part the page asks for while it is open. */
    String state() {
        seen = System.currentTimeMillis();
        synchronized (this) {
            try {
                JSONObject e = new JSONObject();
                for (Map.Entry<String, String> x : errors.entrySet()) e.put(x.getKey(), x.getValue());
                return new JSONObject().put("rev", rev).put("picRev", picRev).put("online", online()).put("listing", listing)
                        .put("listError", listError).put("job", jobKey).put("phase", jobPhase).put("pct", jobPct).put("errors", e)
                        .put("sources", sources()).toString();
            } catch (JSONException x) { return "{}"; }
        }
    }

    // ---------- pictures ----------

    private static String picture(JSONObject mod, boolean big) {
        String a = str(mod, big ? "coverArtUrl" : "thumbnailArtUrl"), b = str(mod, big ? "thumbnailArtUrl" : "coverArtUrl");
        String u = a.isEmpty() ? b : a;
        return u.startsWith("https://") ? u : "";
    }

    /** The picture as a data: address if it is already on the phone, else "" and it is fetched behind (picRev then moves). */
    String picture(String id, boolean big) {
        Found found = mods().get(clean(id));
        String url = found == null ? "" : picture(found.mod, big);
        if (url.isEmpty()) return "";
        try {
            String key = sha(url);
            File f = new File(pics, key);
            if (f.isFile()) {
                byte[] b = Files.readAllBytes(f.toPath());
                String type = b.length > 1 && (b[0] & 0xff) == 0x89 ? "image/png" : "image/jpeg";
                return "data:" + type + ";base64," + Base64.encodeToString(b, Base64.NO_WRAP);
            }
            synchronized (this) {
                if (online() && !badPictures.contains(key) && asked.add(key)) painter.execute(() -> fetchPicture(url, key, big ? 800 : 320));
            }
        } catch (Exception e) { return ""; }
        return "";
    }

    private void fetchPicture(String url, String key, int width) {
        boolean ok = false, skipped = false;
        try {
            if (!online() || System.currentTimeMillis() - seen > 3000) skipped = true;
            else {
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                HttpsURLConnection c = open(url, null);  // the address comes from a list; any https host, pictures only
                try (InputStream in = c.getInputStream()) { copy(in, raw, PICTURE_CAP); } finally { c.disconnect(); }
                byte[] bytes = raw.toByteArray();
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(bytes, 0, bytes.length, o);
                if (o.outWidth > 0 && o.outHeight > 0 && o.outWidth <= 8192 && o.outHeight <= 8192) {
                    int s = 1;
                    while (o.outWidth / (s * 2) >= width || o.outHeight / (s * 2) >= width) s *= 2;
                    o.inJustDecodeBounds = false;
                    o.inSampleSize = s;
                    Bitmap b = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, o);
                    if (b != null) {
                        // re-encoded, so the page only ever gets a picture we made
                        pics.mkdirs();
                        File part = new File(pics, key + ".part");
                        try (OutputStream out = new FileOutputStream(part)) { b.compress(b.hasAlpha() ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, 82, out); }
                        b.recycle();
                        ok = part.renameTo(new File(pics, key));
                    }
                }
            }
        } catch (Exception | OutOfMemoryError e) { ok = false; }
        synchronized (this) {
            asked.remove(key);
            if (ok || skipped) picRev++;
            else badPictures.add(key);
        }
    }

    // ---------- jobs ----------

    private interface Work { void run() throws Exception; }

    private synchronized void job(String key, String phase, Work w) {
        if (!jobKey.isEmpty()) return;
        jobKey = key; jobPhase = phase; jobPct = 0; cancel = false; errors.remove(key); rev++;
        jobs.execute(() -> {
            String error = null;
            try { w.run(); }
            catch (Exception e) { error = cancel ? "Stopped" : plain(e); }
            synchronized (this) {
                if (error != null) errors.put(key, error);
                jobKey = ""; jobPhase = ""; rev++;
            }
        });
    }

    private synchronized void progress(String phase, int pct) { jobPhase = phase; jobPct = Math.max(0, Math.min(100, pct)); }
    private void check() throws IOException { if (cancel) throw new IOException("Stopped"); }

    /** Install, or update an installed mod. */
    void install(String game, String rawId) {
        String id = clean(rawId);
        if (!isGame(game) || id.isEmpty() || !online()) return;
        job(game + "/" + id, "starting", () -> download(game, id));
    }

    private void download(String game, String id) throws Exception {
        Found f = mods().get(id);
        JSONObject v = f == null ? null : newest(f.mod, game);
        if (v == null) throw new IOException("The list has no version of this mod for this game");
        JSONObject assets = v.optJSONObject("assets");
        String url = str(assets, "linux");
        if (url.isEmpty()) url = str(assets, "windows");
        if (url.isEmpty()) throw new IOException("This mod has no download");
        if (!"github.com".equalsIgnoreCase(new URL(url).getHost())) throw new IOException("This mod is not hosted on GitHub, so it is not downloaded");
        JSONObject m = new JSONObject().put("name", cut(str(f.mod, "displayName"), 120)).put("version", str(v, "version"))
                .put("source", url).put("list", f.source);
        final String address = url;
        bring(game, id, m, false, () -> {
            HttpsURLConnection c = open(address, MOD_HOSTS);
            return new Incoming(c.getInputStream(), c.getContentLengthLong(), c);
        });
    }

    /** A .zip or .tar.gz the player picked, for a mod that is in no list. "file-" keeps it apart from listed mods. */
    void installFile(String game, Uri uri) {
        if (!isGame(game) || uri == null) return;
        job(game + "/file", "starting", () -> {
            String name = "mod";
            long length = -1;
            try (Cursor c = app.getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE }, null, null, null)) {
                if (c != null && c.moveToFirst()) {
                    if (c.getString(0) != null) name = c.getString(0);
                    if (!c.isNull(1)) length = c.getLong(1);
                }
            }
            String plainName = name.replaceAll("(?i)(\\.tar\\.gz|\\.tgz|\\.zip)$", "");
            String id = clean("file-" + plainName);
            JSONObject m = new JSONObject().put("name", cut(plainName, 120)).put("version", "from file").put("source", cut(name, 200)).put("list", "file");
            final long size = length;
            synchronized (this) { jobKey = game + "/" + id; rev++; }
            try {
                bring(game, id, m, true, () -> {
                    InputStream in = app.getContentResolver().openInputStream(uri);
                    if (in == null) throw new IOException("Could not open that file");
                    return new Incoming(in, size, null);
                });
            } catch (Exception e) {
                // shown at the top of the page: the mod has no row of its own yet
                synchronized (this) { errors.put(game + "/file", cancel ? "Stopped" : plain(e)); }
            }
        });
    }

    private static final class Incoming {
        final InputStream in;
        final long length;
        final HttpsURLConnection conn;
        Incoming(InputStream i, long l, HttpsURLConnection c) { in = i; length = l; conn = c; }
    }
    private interface Opener { Incoming open() throws Exception; }

    // archive -> <id>.part -> unpacked into <id>.new -> swapped in; the same for a download and for a picked file
    private void bring(String game, String id, JSONObject m, boolean file, Opener from) throws Exception {
        File base = new File(root, game);
        base.mkdirs();
        File part = new File(base, id + ".part"), fresh = new File(base, id + ".new");
        wipe(part); wipe(fresh);  // left over from a run the phone cut short
        String reading = file ? "unpacking" : "downloading";
        try {
            check();
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            Incoming i = from.open();
            try (InputStream in = i.in; OutputStream out = new FileOutputStream(part)) {
                long total = i.length, got = 0;
                if (total > ARCHIVE_CAP) throw new IOException("The file is larger than 2 GB");
                if (root.getUsableSpace() < Math.max(total, 0) + SPARE) throw new IOException("Not enough free space on the phone");
                byte[] b = new byte[65536];
                for (int n; (n = in.read(b)) > 0;) {
                    check();
                    got += n;
                    if (got > ARCHIVE_CAP) throw new IOException("The file is larger than 2 GB");
                    if ((got - n) >> 24 != got >> 24 && root.getUsableSpace() < SPARE / 2) throw new IOException("Not enough free space on the phone");
                    out.write(b, 0, n);
                    sha.update(b, 0, n);
                    progress(reading, total > 0 ? (int) (got * 100 / total) : 0);
                }
                if (!file && total > 0 && got != total) throw new IOException("The download stopped early");
            } finally { if (i.conn != null) i.conn.disconnect(); }

            progress("unpacking", 0);
            if (!fresh.mkdirs()) throw new IOException("Could not make the mod's folder");
            long size = unpack(part, fresh, file);
            if (!new File(fresh, "data").isDirectory()) throw new IOException("There is no data folder in it, so this app cannot use it");

            m.put("id", id).put("game", game).put("sha256", hex(sha.digest())).put("kind", code ? "code" : onlyAssets ? "assets" : "other")
                    .put("installed", new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date())).put("size", size)
                    .put("built", false).put("tested", false);
            Files.write(new File(fresh, "_metadata.json").toPath(), m.toString().getBytes(StandardCharsets.UTF_8));
            check();
            swapIn(game, id, fresh);
        } finally {
            wipe(part);
            wipe(fresh);
        }
    }

    // the old version goes aside whole; its own cfg/ (this mod's settings and saves, never the plain game's) moves on into the new one
    private void swapIn(String game, String id, File fresh) throws IOException {
        File target = dir(game, id), old = null;
        if (target.exists()) old = aside(game, id);
        if (!fresh.renameTo(target)) {
            if (old != null) old.renameTo(target);
            throw new IOException("Could not put the mod in place");
        }
        if (old != null) {
            File cfg = new File(old, "cfg");
            if (cfg.isDirectory() && !cfg.renameTo(new File(target, "cfg"))) throw new IOException("Updated, but the mod's old saves stayed in mods-removed/" + old.getName());
        }
    }

    private File aside(String game, String id) throws IOException {
        removed.mkdirs();
        File to = new File(removed, game + "--" + id + "--" + System.currentTimeMillis());
        if (!dir(game, id).renameTo(to)) throw new IOException("Could not move the mod's folder");
        return to;
    }

    /** Nothing is erased: the folder, with its saves, is moved to files/mods-removed. */
    void remove(String game, String rawId) {
        String id = clean(rawId);
        if (!isGame(game) || id.isEmpty()) return;
        job(game + "/" + id, "removing", () -> { if (dir(game, id).isDirectory()) aside(game, id); });
    }

    void build(String game, String rawId) {
        String id = clean(rawId);
        if (!isGame(game) || id.isEmpty()) return;
        job(game + "/" + id, "building", () -> {
            String why = ModBuild.build(dir(game, id), game, new ModBuild.Progress() {
                @Override public void update(int percent, String what) { progress("building", percent); }
                @Override public boolean cancelled() { return cancel; }
            });
            if (why != null) throw new IOException(why);
        });
    }

    /** The player's own mark, only on a mod that was built. */
    void markTested(String game, String rawId, boolean tested) {
        String id = clean(rawId);
        if (!isGame(game) || id.isEmpty()) return;
        job(game + "/" + id, "saving", () -> {
            JSONObject m = meta(dir(game, id));
            if (m == null || !ModBuild.ready(dir(game, id))) return;
            Files.write(new File(dir(game, id), "_metadata.json").toPath(), m.put("tested", tested).toString().getBytes(StandardCharsets.UTF_8));
        });
    }

    // ---------- network ----------

    /** OpenGOAL's own release list (the Versions tab; his order 2026-12-30: the phone must know about the PC releases by itself). Asked from GitHub's public API,
     *  nothing about the phone or him is sent. Answer: a JSON array of {tag, date, url}, newest first; kept in files/launcher/releases.json so the tab also shows
     *  the last known list with no network. "" when there is neither network nor a kept list. */
    static String releases(Context c) {
        File keep = new File(new File(c.getFilesDir(), "launcher"), "releases.json");
        try {
            HttpsURLConnection h = open("https://api.github.com/repos/open-goal/jak-project/releases?per_page=12", new String[] { "api.github.com" });
            java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
            try (InputStream in = h.getInputStream()) { byte[] b = new byte[65536]; int n; while ((n = in.read(b)) > 0 && o.size() < 4 << 20) o.write(b, 0, n); } finally { h.disconnect(); }
            org.json.JSONArray all = new org.json.JSONArray(o.toString("UTF-8")), out = new org.json.JSONArray();
            for (int i = 0; i < all.length(); i++) {
                org.json.JSONObject r = all.getJSONObject(i);
                if (r.optBoolean("draft") || r.optBoolean("prerelease")) continue;
                out.put(new org.json.JSONObject().put("tag", r.optString("tag_name")).put("date", r.optString("published_at")).put("url", r.optString("html_url")));
            }
            keep.getParentFile().mkdirs();
            java.nio.file.Files.write(keep.toPath(), out.toString().getBytes("UTF-8"));
            return out.toString();
        } catch (Exception e) {
            android.util.Log.w("OASiSJak", "release list: " + e);
            try { return keep.isFile() ? new String(java.nio.file.Files.readAllBytes(keep.toPath()), "UTF-8") : ""; } catch (Exception e2) { return ""; }
        }
    }

    /** https only, at every step of a redirect; hosts == null allows any host (pictures). */
    private static HttpsURLConnection open(String address, String[] hosts) throws IOException {
        URL u = new URL(address);
        for (int hop = 0; hop < 6; hop++) {
            if (!"https".equalsIgnoreCase(u.getProtocol())) throw new IOException("Refused an address that is not https");
            if (hosts != null) {
                boolean ok = false;
                for (String h : hosts) ok |= h.equalsIgnoreCase(u.getHost());
                if (!ok) throw new IOException("Refused a download from " + u.getHost());
            }
            HttpsURLConnection c = (HttpsURLConnection) u.openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(20000);
            c.setReadTimeout(20000);
            c.setUseCaches(false);
            c.setRequestProperty("User-Agent", AGENT);
            c.setRequestProperty("Accept-Encoding", "identity");  // so the length we are told is the length we get
            int status = c.getResponseCode();
            if (status == 200) return c;
            String next = c.getHeaderField("Location");
            c.disconnect();
            if (status < 300 || status > 399 || next == null) throw new IOException("The server answered " + status);
            u = new URL(u, next);
        }
        throw new IOException("Too many redirects");
    }

    private static void copy(InputStream in, OutputStream out, long cap) throws IOException {
        byte[] b = new byte[16384];
        long got = 0;
        for (int n; (n = in.read(b)) > 0;) {
            got += n;
            if (got > cap) throw new IOException("The file is larger than allowed");
            out.write(b, 0, n);
        }
    }

    // ---------- unpacking ----------

    private static final class Counted extends FilterInputStream {
        long n;
        Counted(InputStream in) { super(in); }
        @Override public int read() throws IOException { int r = super.read(); if (r >= 0) n++; return r; }
        @Override public int read(byte[] b, int o, int l) throws IOException { int r = super.read(b, o, l); if (r > 0) n += r; return r; }
    }

    // what the unpack in progress has seen (one job at a time)
    private long written;
    private int entries;
    private boolean code, onlyAssets, byHand;

    private long unpack(File archive, File into, boolean file) throws IOException {
        written = 0;
        entries = 0;
        code = false;
        onlyAssets = true;
        byHand = file;
        long total = Math.max(1, archive.length());
        byte[] magic = new byte[2];
        try (InputStream in = new FileInputStream(archive)) { fill(in, magic); }  // by content, not by the name's ending
        try (Counted raw = new Counted(new FileInputStream(archive))) {
            if (magic[0] == 'P' && magic[1] == 'K') {
                ZipInputStream z = new ZipInputStream(new BufferedInputStream(raw, 65536));
                for (ZipEntry e; (e = z.getNextEntry()) != null;) {
                    check();
                    File f = place(into, e.getName().replace('\\', '/'));
                    if (f != null) {
                        if (e.isDirectory()) f.mkdirs();
                        else write(z, f, -1);
                    }
                    progress("unpacking", (int) (raw.n * 100 / total));
                }
            } else if ((magic[0] & 0xff) == 0x1f && (magic[1] & 0xff) == 0x8b) {
                untar(new GZIPInputStream(new BufferedInputStream(raw, 65536), 65536), into, raw, total);
            } else throw new IOException("This is not a .zip or .tar.gz file");
        }
        return written;
    }

    /** Where an entry may go, or null to skip it. Only data/ is kept: the PC programs beside it are never written to the phone. */
    private File place(File into, String name) throws IOException {
        if (++entries > 200000) throw new IOException("It holds too many files");
        while (name.startsWith("./")) name = name.substring(2);
        if (name.startsWith("/") || name.indexOf('\0') >= 0) return null;
        for (String s : name.split("/")) if (s.equals("..")) return null;
        if (byHand && !name.startsWith("data/")) {
            // hand-made zips often wrap everything in one folder, or hold the asset folders alone
            int slash = name.indexOf('/');
            if (slash > 0 && name.startsWith("data/", slash + 1)) name = name.substring(slash + 1);
            else if (name.startsWith("custom_assets/") || name.startsWith("texture_replacements/")) name = "data/" + name;
        }
        if (!name.startsWith("data/")) return null;
        String last = name.substring(name.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        if (last.matches("(gk|goalc|extractor)(\\.exe)?|.*\\.(exe|dll|so|dylib)")) return null;
        File f = new File(into, name);
        if (!f.getCanonicalPath().startsWith(into.getCanonicalPath() + File.separator)) return null;
        if (!name.endsWith("/")) {
            if (name.startsWith("data/goal_src/") && (last.endsWith(".gc") || last.endsWith(".gs") || last.endsWith(".gd"))) code = true;
            if (!last.matches(".*\\.(png|jpg|jpeg|tga|dds|webp|glb|gltf|bin|fbx|obj|mtl|wav|mp3|ogg|str|vag|json|jsonc|txt|md)")) onlyAssets = false;
        }
        return f;
    }

    /** size &lt; 0: to the end of the stream (a zip entry). */
    private void write(InputStream in, File f, long size) throws IOException {
        File parent = f.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) throw new IOException("Could not make a folder while unpacking");
        byte[] b = new byte[65536];
        try (OutputStream out = new FileOutputStream(f)) {
            for (long left = size; size < 0 || left > 0;) {
                int n = in.read(b, 0, size < 0 ? b.length : (int) Math.min(b.length, left));
                if (n < 0) { if (size < 0) break; throw new EOFException(); }
                check();
                long before = written;
                written += n;
                left -= n;
                if (written > UNPACKED_CAP) throw new IOException("Unpacked, this mod would be larger than 2 GB");
                if (before >> 24 != written >> 24 && root.getUsableSpace() < SPARE / 2) throw new IOException("Not enough free space on the phone");
                out.write(b, 0, n);
            }
        }
    }

    // ----- tar: plain ustar, plus the pax and GNU records that carry long names -----

    private static void fill(InputStream in, byte[] b) throws IOException {
        for (int got = 0; got < b.length;) {
            int n = in.read(b, got, b.length - got);
            if (n < 0) throw new EOFException();
            got += n;
        }
    }

    private static void skip(InputStream in, long n) throws IOException {
        byte[] b = new byte[8192];
        while (n > 0) {
            int r = in.read(b, 0, (int) Math.min(b.length, n));
            if (r < 0) throw new EOFException();
            n -= r;
        }
    }

    private static long number(byte[] h, int at, int len) throws IOException {
        if ((h[at] & 0x80) != 0) {  // GNU base-256, for large values
            long v = h[at] & 0x7f;
            for (int i = 1; i < len; i++) v = v << 8 | (h[at + i] & 0xff);
            if (v < 0 || v > UNPACKED_CAP * 2) throw new IOException("The file is damaged");
            return v;
        }
        long v = 0;
        for (int i = at; i < at + len; i++) {
            if (h[i] >= '0' && h[i] <= '7') v = v * 8 + h[i] - '0';
            else if (h[i] == 0 || (h[i] == ' ' && v > 0)) break;
            else if (h[i] != ' ') throw new IOException("The file is damaged");
        }
        return v;
    }

    private static String field(byte[] h, int at, int len) {
        int n = 0;
        while (n < len && h[at + n] != 0) n++;
        return new String(h, at, n, StandardCharsets.UTF_8);
    }

    private void untar(InputStream in, File into, Counted raw, long total) throws IOException {
        byte[] h = new byte[512];
        String longName = null;
        long longSize = -1;
        while (true) {
            check();
            fill(in, h);
            long sum = 0;
            for (int i = 0; i < 512; i++) sum += i >= 148 && i < 156 ? 32 : h[i] & 0xff;
            if (sum == 256) break;  // an empty block ends the archive
            if (sum != number(h, 148, 8)) throw new IOException("The file is damaged");
            long size = number(h, 124, 12);
            char type = (char) h[156];
            if (type == 'x' || type == 'L') {
                if (size > 1 << 20) throw new IOException("The file is damaged");
                byte[] d = new byte[(int) size];
                fill(in, d);
                skip(in, -size & 511);
                if (type == 'L') longName = field(d, 0, d.length);
                else {
                    // pax records: "<length> <key>=<value>\n", the length counting the whole record in bytes
                    for (int at = 0; at < d.length;) {
                        int sp = at, len = 0;
                        while (sp < d.length && d[sp] >= '0' && d[sp] <= '9' && len <= d.length) len = len * 10 + d[sp++] - '0';
                        if (len <= 0 || at + len > d.length || sp + 1 >= at + len) break;
                        String r = new String(d, sp + 1, at + len - sp - 2, StandardCharsets.UTF_8);
                        if (r.startsWith("path=")) longName = r.substring(5);
                        else if (r.startsWith("size=")) {
                            try { longSize = Long.parseLong(r.substring(5)); } catch (NumberFormatException e) { throw new IOException("The file is damaged"); }
                        }
                        at += len;
                    }
                }
                continue;
            }
            if (type == 'K' || type == 'g') { skip(in, size + (-size & 511)); continue; }
            if (longSize >= 0) size = longSize;
            if (size > UNPACKED_CAP) throw new IOException("Unpacked, this mod would be larger than 2 GB");
            if (type == 'S') throw new IOException("It uses a file form this app cannot read");
            String name = longName;
            if (name == null) {
                name = field(h, 0, 100);
                // only POSIX ustar ("ustar" then NUL) keeps a path prefix there; GNU uses those bytes for other things
                if (field(h, 257, 6).equals("ustar") && h[262] == 0 && h[345] != 0) name = field(h, 345, 155) + "/" + name;
            }
            longName = null;
            longSize = -1;
            boolean file = type == '0' || type == 0 || type == '7';
            File f = file || type == '5' ? place(into, name) : null;  // links and devices are never made
            if (f != null && type == '5') f.mkdirs();
            if (f != null && file && !name.endsWith("/")) write(in, f, size);
            else skip(in, size);
            skip(in, -size & 511);
            progress("unpacking", (int) (raw.n * 100 / total));
        }
        byte[] rest = new byte[8192];
        while (in.read(rest) >= 0) check();  // to the true end, so gzip checks its checksum
    }

    // ---------- small things ----------

    // only ever used on our own .part and .new leftovers (we make no links, so this cannot walk out of them)
    private static void wipe(File f) {
        File[] c = f.listFiles();
        for (int i = 0; c != null && i < c.length; i++) wipe(c[i]);
        f.delete();
    }

    private static String hex(byte[] b) {
        StringBuilder s = new StringBuilder();
        for (byte x : b) s.append(String.format(Locale.ROOT, "%02x", x & 0xff));
        return s.toString();
    }

    private static String sha(String s) {
        try { return hex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private static String plain(Exception e) {
        if (e instanceof java.net.UnknownHostException || e instanceof java.net.ConnectException) return "No internet connection";
        if (e instanceof java.net.SocketTimeoutException) return "The connection timed out";
        if (e instanceof EOFException) return "The file is cut short or damaged";
        if (e instanceof javax.net.ssl.SSLException) return "The secure connection failed";
        String m = e.getMessage();
        return m == null || m.isEmpty() ? "Something went wrong (" + e.getClass().getSimpleName() + ")" : cut(m, 200);
    }
}
