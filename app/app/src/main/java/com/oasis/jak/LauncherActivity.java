package com.oasis.jak;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.io.File;
import java.nio.file.Files;

/** The pre-launcher: OpenGOAL's launcher laid out for the phone (assets/launcher.html, from the mock-up he approved 2026-12-23). The WebView
 *  only ever shows that one local page and loads nothing from the network (the INTERNET permission is for the downloads of Mods.java, the
 *  Mods page, only). Pictures and menu music are files in files/launcher (pushed from
 *  the PC), never inside the app package. */
public class LauncherActivity extends Activity {
    private WebView web;
    private MediaPlayer music;
    private File dir() { return new File(getFilesDir(), "launcher"); }

    class Bridge {
        /** A picture from files/launcher as a data: address (a WebView page from the package may not load files itself). "" if it is not there. */
        @JavascriptInterface public String frame(String name) {
            try {
                File f = new File(dir(), new File(name).getName());
                if (!f.isFile()) return "";
                String type = name.endsWith(".webp") ? "image/webp" : name.endsWith(".png") ? "image/png" : "image/jpeg";
                return "data:" + type + ";base64," + Base64.encodeToString(Files.readAllBytes(f.toPath()), Base64.NO_WRAP);
            } catch (Exception e) { return ""; }
        }
        /** A small text file from files/launcher (the chapter test results), "" if it is not there. */
        @JavascriptInterface public String text(String name) {
            try { File f = new File(dir(), new File(name).getName()); return f.isFile() ? new String(Files.readAllBytes(f.toPath()), "UTF-8") : ""; } catch (Exception e) { return ""; }
        }
        @JavascriptInterface public boolean installed(String game) { File d = new File(getFilesDir(), "data/out/" + game + "/iso"); return new File(d, "GAME.CGO").isFile() && new File(d, "KERNEL.CGO").isFile(); }
        /** Scene select and cheats (ours): the chosen continue point and cheat bits go to GameActivity, which writes oasis-start.txt for the game. */
        @JavascriptInterface public void start(final String game, final String scene, final String on, final String off) {
            runOnUiThread(() -> {
                stopMusic();
                Mods.get(LauncherActivity.this).stopNetwork();  // no network while a game runs
                Intent i = new Intent(LauncherActivity.this, GameActivity.class).putExtra("game", game);
                if (scene != null && scene.length() > 0) i.putExtra("scene", scene);
                i.putExtra("cheats_on", on).putExtra("cheats_off", off);
                if (getIntent().getBooleanExtra("mute", false)) i.putExtra("mute", true);
                go(game, i);
            });
        }
        @JavascriptInterface public int sdk() { return android.os.Build.VERSION.SDK_INT; }
        /* The settings the PC launcher has, the Android way (2026-12-30). Every answer is read from the phone, none is a fixed text. */
        @JavascriptInterface public String tooling() { return getString(R.string.tooling); }
        @JavascriptInterface public String installDir() { return getFilesDir().getPath(); }
        @JavascriptInterface public String abi() { return android.os.Build.SUPPORTED_ABIS.length > 0 ? android.os.Build.SUPPORTED_ABIS[0] : ""; }
        /** OpenGL ES version the phone reports, as 0x00030002 = 3.2. */
        @JavascriptInterface public int gles() { return ((android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE)).getDeviceConfigurationInfo().reqGlEsVersion; }
        @JavascriptInterface public double freeGb() { return getFilesDir().getUsableSpace() / 1073741824.0; }
        @JavascriptInterface public long playSeconds(String game) {
            try { File f = new File(getFilesDir(), "playtime/" + new File(game).getName() + ".txt"); return f.isFile() ? Long.parseLong(new String(Files.readAllBytes(f.toPath())).trim()) : 0; } catch (Exception e) { return 0; }
        }
        @JavascriptInterface public void resetPrefs() { getSharedPreferences("launcher", 0).edit().clear().commit(); runOnUiThread(() -> web.reload()); }
        /** Opens the system Files app at a folder of ours (FilesProvider). which: "" the app folder, or a path under it; made if missing. False if the phone has no app that can show it. */
        @JavascriptInterface public boolean openFolder(String which) {
            File d = new File(getFilesDir(), which); d.mkdirs();
            String auth = getPackageName() + ".files", id = which.length() == 0 ? "root" : which;
            android.net.Uri doc = android.provider.DocumentsContract.buildDocumentUri(auth, id), root = android.provider.DocumentsContract.buildRootUri(auth, "jak");
            Intent[] tries = {
                new Intent(Intent.ACTION_VIEW).setDataAndType(doc, android.provider.DocumentsContract.Document.MIME_TYPE_DIR).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION),
                new Intent(Intent.ACTION_VIEW).setDataAndType(root, "vnd.android.document/root"),
                new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*").putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI, doc) };
            for (Intent i : tries) try { startActivity(i); return true; } catch (Exception e) { android.util.Log.w("OASiSJak", "open folder: " + e); }
            return false;
        }
        /** The Versions tab: asks for OpenGOAL's release list on a thread of its own and hands it to the page's onReleases(json). */
        @JavascriptInterface public void releases() {
            new Thread(() -> { final String j = Mods.releases(getApplicationContext()); runOnUiThread(() -> { if (web != null) web.evaluateJavascript("window.onReleases&&onReleases(" + org.json.JSONObject.quote(j) + ")", null); }); }).start();
        }
        /** "release notes": opened in the phone's browser; only OpenGOAL's own GitHub pages. */
        @JavascriptInterface public void openNotes(String url) {
            if (url == null || !url.startsWith("https://github.com/open-goal/")) return;
            try { startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))); } catch (Exception e) { android.util.Log.w("OASiSJak", "notes: " + e); }
        }
        /** A launcher background video he put in the Backgrounds folder (backgrounds/<game>.mp4, the PC launcher's own names): its file address, "" if there is none. */
        @JavascriptInterface public String background(String game) {
            File f = new File(getFilesDir(), "backgrounds/" + new File(game).getName() + ".mp4");
            return f.isFile() && f.length() > 0 ? android.net.Uri.fromFile(f).toString() : "";
        }
        @JavascriptInterface public void startDebug(final String game) {
            runOnUiThread(() -> { stopMusic(); Mods.get(LauncherActivity.this).stopNetwork(); go(game, new Intent(LauncherActivity.this, GameActivity.class).putExtra("game", game).putExtra("debug", true)); });
        }
        // THE HUB, stage 1 (his order 2026-12-30: "build all are apk ports into open ... instead of having 15 icons"; plan jak\ONE-APP-PLAN.md). His other phone ports, in the order
        // of his own mockup, ONLY those really installed on this phone; name and picture are each app's own (its label and icon), nothing made up here.
        private final String[] PORTS = {"ffx", "deadlocked", "azkaban", "kh", "gow", "sly3", "sotc", "okami", "hp5", "gta3", "simpsons", "tak"};
        // the short names under the tiles are HIS, from his own mockup (jak\pictures\HIS-MOCKUP-one-app-hub-2026-12-30.webp); the page shows the app's full name
        // names of the ports that moved inside = the label their old app carried (read from that app's manifest); "" = not inside yet
        private final String[] INSIDE_NAME = {"FINAL FANTASY X", "Ratchet: Deadlocked", "Azkaban", "Kingdom Hearts", "God of War", "Sly 3", "Shadow of the Colossus", "Okami", "Order of the Phoenix", "Grand Theft Auto III", "Hit and Run", "Tak and the Power of Juju"};
        private final String[] SHORT = {"FFX", "Ratchet", "Azkaban", "Kingdom H.", "God of War", "Sly 3", "SOTC", "Okami", "HP 5", "GTA III", "Hit & Run", "Tak"};
        @JavascriptInterface public String ports() {
            org.json.JSONArray out = new org.json.JSONArray();
            android.content.pm.PackageManager pm = getPackageManager();
            for (int n = 0; n < PORTS.length; n++) {
                String id = PORTS[n], pkg = "com.oasis." + id;
                // STAGE 2: a port that lives INSIDE this app needs no old app: its picture is in assets/ports/<id>.png (that app's own icon file), its name is the old app's label.
                try {
                    Class.forName(pkg + ".GameActivity");
                    java.io.InputStream in = getAssets().open("ports/" + id + ".png"); java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[65536]; for (int k; (k = in.read(buf)) > 0; ) o.write(buf, 0, k); in.close();
                    out.put(new org.json.JSONObject().put("id", id).put("pkg", pkg).put("name", INSIDE_NAME[n]).put("tile", SHORT[n]).put("inside", true)
                            .put("icon", "data:image/png;base64," + Base64.encodeToString(o.toByteArray(), Base64.NO_WRAP)));
                    continue;
                } catch (Throwable e) { /* not inside yet: the old app, if it is there */ }
                try {
                    android.content.pm.ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
                    android.graphics.drawable.Drawable d = pm.getApplicationIcon(ai);
                    android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(192, 192, android.graphics.Bitmap.Config.ARGB_8888);
                    d.setBounds(0, 0, 192, 192); d.draw(new android.graphics.Canvas(b));
                    java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
                    b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o);
                    out.put(new org.json.JSONObject().put("id", id).put("pkg", pkg).put("name", String.valueOf(pm.getApplicationLabel(ai))).put("tile", SHORT[n])
                            .put("icon", "data:image/png;base64," + Base64.encodeToString(o.toByteArray(), Base64.NO_WRAP)));
                } catch (Exception e) { /* not on this phone: no tile */ }
            }
            return out.toString();
        }
        /** Starts one of his other ports: own = its own launcher (as its icon does), else straight into its game screen (the screen its tests start). Only the packages listed above. */
        @JavascriptInterface public boolean openPort(final String pkg, final boolean own) {
            boolean ok = false; for (String id : PORTS) if (("com.oasis." + id).equals(pkg)) ok = true;
            if (!ok) return false;
            try {
                // STAGE 2: a port that has moved INSIDE this app (its game screen is one of ours, its data is in files/ports/<id>) starts from here; the others still from their old app.
                String inId = pkg.substring("com.oasis.".length());
                boolean inside = false;
                try { Class.forName(pkg + ".GameActivity"); inside = true; File pd = new File(getExternalFilesDir(null), "ports/" + inId); android.util.Log.i("OASiSJak", "port folder " + pd + " dir=" + pd.isDirectory() + " exists=" + pd.exists() + " read=" + pd.canRead()); } catch (Throwable e) { android.util.Log.i("OASiSJak", "openPort " + pkg + ": not inside (" + e + ")"); }
                android.util.Log.i("OASiSJak", "openPort " + pkg + " inside=" + inside);
                Intent i = inside ? new Intent().setClassName(getPackageName(), pkg + ".GameActivity") : own ? getPackageManager().getLaunchIntentForPackage(pkg) : new Intent().setClassName(pkg, pkg + ".GameActivity");
                if (i == null) return false;
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                // a muted test start of the hub (--ez mute true) starts the port muted too (the ports' own test switches); his own starts carry neither
                if (!own && getIntent().getBooleanExtra("mute", false)) i.putExtra("mute", true).putExtra("env", "PS2_VOLUME=0");
                final Intent go = i;
                runOnUiThread(() -> { try { stopMusic(); startActivity(go); } catch (Exception e) { android.util.Log.e("OASiSJak", "openPort " + pkg, e); } });
                return true;
            } catch (Exception e) { return false; }
        }
        /** Menu sound (his order 2026-12-30): move, pick, select, back, deny = Jak 3's own menu sounds, files/launcher/sfx-<name>.ogg made on the PC from his own
         *  sound bank (MENU1.SBK ROLL_OVER, GENERIC_BEEP, RING_SELECT, WINDOW_CONTRACT; COMMON.SBK MENU_BACK) by our tool sbk2wav. Silent if the file is not there or a test asked for mute. */
        @JavascriptInterface public void sfx(String name) {
            if (getIntent().getBooleanExtra("mute", false)) return;
            Integer id = sfxIds.get(name); if (id != null && sfx != null) sfx.play(id, 1f, 1f, 1, 0, 1f);
        }
        @JavascriptInterface public String pref(String k, String d) { return getSharedPreferences("launcher", 0).getString(k, d); }
        @JavascriptInterface public void setPref(String k, String v) { getSharedPreferences("launcher", 0).edit().putString(k, v).apply(); }
        @JavascriptInterface public void play(final String game) {
            runOnUiThread(() -> {
                stopMusic();
                Mods.get(LauncherActivity.this).stopNetwork();  // no network while a game runs
                Intent i = new Intent(LauncherActivity.this, GameActivity.class).putExtra("game", game);
                if (getIntent().getBooleanExtra("mute", false)) i.putExtra("mute", true);
                go(game, i);
            });
        }
        /* The Mods page (Mods.java). These run on the WebView's bridge thread, never the main one; network work goes to Mods' own threads. */
        private Mods mods() { return Mods.get(LauncherActivity.this); }
        @JavascriptInterface public void modsOpen() { mods().refresh(); }
        @JavascriptInterface public String modsList(String game) { return mods().listFor(game); }
        @JavascriptInterface public String modsState() { return mods().state(); }
        @JavascriptInterface public String modPicture(String id, boolean big) { return mods().picture(id, big); }
        @JavascriptInterface public void modsOnline(boolean on) { mods().setOnline(on); }
        @JavascriptInterface public String modSourceAdd(String url) { return mods().addSource(url); }
        @JavascriptInterface public void modSourceSwitch(String url, boolean on) { mods().switchSource(url, on); }
        @JavascriptInterface public void modSourceRemove(String url) { mods().removeSource(url); }
        @JavascriptInterface public void modInstall(String game, String id) { mods().install(game, id); }
        @JavascriptInterface public void modRemove(String game, String id) { mods().remove(game, id); }
        @JavascriptInterface public void modBuild(String game, String id) { mods().build(game, id); }
        @JavascriptInterface public void modTested(String game, String id, boolean on) { mods().markTested(game, id, on); }
        @JavascriptInterface public void modCancel() { mods().cancel(); }
        /** Android's own file picker: the app gets that one file and no storage permission. */
        @JavascriptInterface public void modFromFile(final String game) {
            runOnUiThread(() -> {
                pickGame = game;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                try { startActivityForResult(i, PICK_MOD); } catch (android.content.ActivityNotFoundException e) { pickGame = null; }
            });
        }
        @JavascriptInterface public void modPlay(final String game, final String id) {
            final File d = mods().dir(game, Mods.clean(id));
            if (!ModBuild.ready(d) || !installed(game)) return;  // never start the plain game under a mod's name
            runOnUiThread(() -> {
                stopMusic();
                mods().stopNetwork();
                Intent i = new Intent(LauncherActivity.this, GameActivity.class).putExtra("game", game).putExtra("mod", d.getName());
                if (getIntent().getBooleanExtra("mute", false)) i.putExtra("mute", true);
                startActivity(i);
            });
        }
    }

    /** Jak 1 waits until Sora is unpacked (first start after an update, some seconds); everything else starts at once. */
    private void go(String game, Intent i) {
        if (!"jak1".equals(game)) { startActivity(i); return; }
        final android.widget.Toast t = android.widget.Toast.makeText(this, "Sora is moving in. A moment.", android.widget.Toast.LENGTH_LONG);
        final boolean[] done = {false};
        web.postDelayed(() -> { if (!done[0]) t.show(); }, 700);
        new Thread(() -> { SoraPack.ready(getApplicationContext()); runOnUiThread(() -> { done[0] = true; t.cancel(); if (!isFinishing()) startActivity(i); }); }).start();
    }

    private static final int PICK_MOD = 41;
    private String pickGame;
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_MOD && result == RESULT_OK && data != null && pickGame != null) Mods.get(this).installFile(pickGame, data.getData());
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        getWindow().getAttributes().layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        new Thread(() -> SoraPack.ready(getApplicationContext())).start();
        web = new WebView(this);
        web.setBackgroundColor(0xff0b0b0b);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.getSettings().setBlockNetworkLoads(true);   // the page is local; with INTERNET in the manifest the WebView would otherwise load anything
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setAllowFileAccess(true);     // only for the background videos in the app's own backgrounds folder; the page is ours and never navigates
        web.setWebViewClient(new android.webkit.WebViewClient() {  // and it never navigates away, so the bridge stays with our page
            @Override public boolean shouldOverrideUrlLoading(WebView v, android.webkit.WebResourceRequest r) { return true; }
        });
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/launcher.html");
    }

    // a controller in Scene Selection and on the Mods page: button names to the page's padKey(); on every other page the key goes its normal way
    private static String padName(int k) {
        switch (k) {
            case android.view.KeyEvent.KEYCODE_DPAD_LEFT: return "left"; case android.view.KeyEvent.KEYCODE_DPAD_RIGHT: return "right";
            case android.view.KeyEvent.KEYCODE_DPAD_UP: return "up"; case android.view.KeyEvent.KEYCODE_DPAD_DOWN: return "down";
            case android.view.KeyEvent.KEYCODE_BUTTON_A: case android.view.KeyEvent.KEYCODE_ENTER: return "a"; case android.view.KeyEvent.KEYCODE_BUTTON_B: return "b";
            case android.view.KeyEvent.KEYCODE_BUTTON_X: return "x"; case android.view.KeyEvent.KEYCODE_BUTTON_Y: return "y";
            case android.view.KeyEvent.KEYCODE_BUTTON_L1: return "l1"; case android.view.KeyEvent.KEYCODE_BUTTON_R1: return "r1"; default: return null;
        }
    }
    @Override public boolean dispatchKeyEvent(android.view.KeyEvent e) {
        String n = padName(e.getKeyCode());
        if (n == null || web == null) return super.dispatchKeyEvent(e);
        final android.view.KeyEvent copy = new android.view.KeyEvent(e);
        if (e.getAction() == android.view.KeyEvent.ACTION_DOWN) web.evaluateJavascript("window.padKey?padKey('" + n + "'):false", r -> { if (!"true".equals(r)) web.dispatchKeyEvent(copy); });
        else web.evaluateJavascript("document.getElementById('p-chap').classList.contains('on')||document.getElementById('p-mods').classList.contains('on')", r -> { if (!"true".equals(r)) web.dispatchKeyEvent(copy); });
        return true;
    }

    // menu music: files/launcher/music.ogg (or .mp3), ripped on the PC from his own game data; silent if the file is not there or a test asked for mute
    private void startMusic() {
        if (music != null || getIntent().getBooleanExtra("mute", false)) return;
        for (String n : new String[] { "music.ogg", "music.mp3", "music.wav" }) {
            File f = new File(dir(), n);
            if (!f.isFile()) continue;
            try { music = new MediaPlayer(); music.setDataSource(f.getPath()); music.setLooping(true); music.prepare(); music.start(); } catch (Exception e) { music = null; }
            return;
        }
    }
    private android.media.SoundPool sfx; private final java.util.HashMap<String, Integer> sfxIds = new java.util.HashMap<>();
    private void loadSfx() {
        if (sfx != null) return;
        sfx = new android.media.SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_GAME).build()).build();
        for (String n : new String[] { "move", "pick", "select", "back", "deny" }) { File f = new File(dir(), "sfx-" + n + ".ogg"); if (f.isFile()) sfxIds.put(n, sfx.load(f.getPath(), 1)); }
    }
    private void stopMusic() { try { if (music != null) music.release(); } catch (Exception e) {} music = null; }
    @Override protected void onResume() { super.onResume(); loadSfx(); startMusic(); }
    @Override protected void onPause() { super.onPause(); stopMusic(); }
}
