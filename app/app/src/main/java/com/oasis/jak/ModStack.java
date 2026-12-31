package com.oasis.jak;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.Inflater;

/**
 * Several OpenGOAL mods in one game (his order, 2026-12-24: "allow more then one mod to run at time"). A mod brings a whole copy of the game's code, so two of them cannot simply be laid over
 * each other: the second would undo the first. For each mod this finds the OpenGOAL release its code is closest to (counted, never guessed), takes only what the mod itself changed since, and puts
 * those changes one mod after another on this app's own code, line by line with three texts (release, what we have so far, the mod). The same lines changed twice in different ways is a clash: it
 * is named, and nothing is built from it. Same mods + same versions + same order = the same result.
 *
 * The old releases come from assets/og/<game>.ogh (tools/oghistory.py). The same thing on the PC: tools/modstack.py.
 */
final class ModStack {
    static final class Clash { String file, mod; int places; List<String> with = new ArrayList<>(); }
    static final class Result {
        final Map<String, byte[]> changed = new TreeMap<>();   // path under goal_src -> text, only what differs from the app's own code
        final Map<String, String> from = new LinkedHashMap<>();  // mod -> the release it was made from
        final List<Clash> clashes = new ArrayList<>();
    }

    private static final class Path { int[] version; byte[][] id; int raw; byte[] packed; byte[][] text; }
    private final List<String> releases = new ArrayList<>();
    private final Map<String, Path> paths = new HashMap<>();
    private final String game;

    ModStack(InputStream history, String game) throws IOException {
        this.game = game;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(history, 1 << 16))) {
            if (in.readInt() != 0x4F474832) throw new IOException("The list of OpenGOAL versions in this app is damaged");
            int n = in.readUnsignedShort();
            for (int i = 0; i < n; i++) releases.add(text(in));
            for (int c = in.readInt(); c > 0; c--) {
                String name = text(in);
                Path p = new Path();
                int v = in.readUnsignedShort();
                p.version = new int[n];
                for (int i = 0; i < n; i++) p.version[i] = in.readUnsignedShort();
                p.id = new byte[v][20];
                for (byte[] b : p.id) in.readFully(b);
                p.raw = in.readInt();
                p.packed = new byte[in.readInt()];
                in.readFully(p.packed);
                paths.put(name, p);
            }
        }
    }

    private static String text(DataInputStream in) throws IOException {
        byte[] b = new byte[in.readUnsignedShort()];
        in.readFully(b);
        return new String(b, StandardCharsets.UTF_8);
    }

    private static byte[] old(Path p, int release) throws IOException {
        int v = p.version[release];
        if (v == 0xFFFF) return null;
        if (p.text == null) {
            Inflater z = new Inflater(true);
            try {
                z.setInput(p.packed);
                byte[] d = new byte[p.raw];
                for (int at = 0; at < d.length; ) {
                    int k = z.inflate(d, at, d.length - at);
                    if (k <= 0) throw new IOException("The list of OpenGOAL versions in this app is damaged");
                    at += k;
                }
                java.nio.ByteBuffer h = java.nio.ByteBuffer.wrap(d);  // big endian, as DataInputStream
                byte[][] all = new byte[p.id.length][];
                boolean[] cut = new boolean[all.length];
                int[][] runs = new int[all.length][];
                for (int i = 0; i < all.length; i++) {
                    cut[i] = h.get() != 0;
                    runs[i] = new int[2 * h.getInt()];
                    for (int k = 0; k < runs[i].length; k++) runs[i][k] = h.getInt();
                }
                int n = 0, from = h.position();
                for (int i = from; i < d.length; i++) if (d[i] == '\n') n++;
                int[] line = new int[n + 1];  // where each line starts
                line[0] = from;
                for (int i = from, k = 0; i < d.length; i++) if (d[i] == '\n') line[++k] = i + 1;
                for (int i = 0; i < all.length; i++) {
                    ByteArrayOutputStream o = new ByteArrayOutputStream();
                    for (int k = 0; k < runs[i].length; k += 2) { int s = line[runs[i][k]]; o.write(d, s, line[runs[i][k] + runs[i][k + 1]] - s); }
                    byte[] t = o.toByteArray();
                    all[i] = cut[i] ? Arrays.copyOf(t, t.length - 1) : t;
                }
                p.text = all;
            } catch (java.util.zip.DataFormatException e) { throw new IOException("The list of OpenGOAL versions in this app is damaged"); } finally { z.end(); }
        }
        if (!Arrays.equals(id(p.text[v]), p.id[v])) throw new IOException("The list of OpenGOAL versions in this app is damaged");
        return p.text[v];
    }

    // git's own name for a text, so the versions can be compared without unpacking them
    private static byte[] id(byte[] d) throws IOException {
        try {
            MessageDigest m = MessageDigest.getInstance("SHA-1");
            m.update(("blob " + d.length + "\0").getBytes(StandardCharsets.US_ASCII));
            return m.digest(d);
        } catch (java.security.NoSuchAlgorithmException e) { throw new IOException(e); }
    }

    private boolean counts(String p) {
        for (String g : new String[]{"jak1", "jak2", "jak3", "jakx"}) if (!g.equals(game) && p.startsWith(g + "/")) return false;
        return !p.startsWith("user/");
    }

    /** goal_src as path -> text, line ends as git keeps them. */
    Map<String, byte[]> read(File goalSrc) throws IOException {
        Map<String, byte[]> m = new TreeMap<>();
        walk(goalSrc, "", m);
        return m;
    }

    private void walk(File d, String at, Map<String, byte[]> m) throws IOException {
        File[] l = d.listFiles();
        for (int i = 0; l != null && i < l.length; i++) {
            String n = at + l[i].getName();
            if (l[i].isDirectory()) { if (counts(n + "/")) walk(l[i], n + "/", m); }
            else if (counts(n)) m.put(n, plain(Files.readAllBytes(l[i].toPath())));
        }
    }

    private static byte[] plain(byte[] d) {
        int n = 0;
        for (int i = 0; i < d.length; i++) if (!(d[i] == '\r' && i + 1 < d.length && d[i + 1] == '\n')) d[n++] = d[i];
        return n == d.length ? d : Arrays.copyOf(d, n);
    }

    private int nearest(Map<String, byte[]> mod) throws IOException {
        Map<String, byte[]> ids = new HashMap<>();
        for (Map.Entry<String, byte[]> e : mod.entrySet()) ids.put(e.getKey(), id(e.getValue()));
        int best = 0, least = Integer.MAX_VALUE;
        for (int r = 0; r < releases.size(); r++) {
            int differ = 0;
            for (Map.Entry<String, Path> e : paths.entrySet()) {
                int v = e.getValue().version[r];
                byte[] have = ids.get(e.getKey());
                if (v == 0xFFFF ? have != null : have == null || !Arrays.equals(have, e.getValue().id[v])) differ++;
            }
            for (String p : ids.keySet()) if (!paths.containsKey(p)) differ++;
            if (differ < least) { least = differ; best = r; }
        }
        return best;
    }

    /** mods: id -> its data/goal_src folder, first loaded first. */
    Result stack(File ours, LinkedHashMap<String, File> mods) throws IOException {
        Result out = new Result();
        Map<String, byte[]> base = read(ours), now = new HashMap<>(base);
        Map<String, List<String>> who = new HashMap<>();
        for (Map.Entry<String, File> e : mods.entrySet()) {
            Map<String, byte[]> m = read(e.getValue());
            if (m.isEmpty()) continue;  // pictures and models only
            int r = nearest(m);
            out.from.put(e.getKey(), releases.get(r));
            for (Map.Entry<String, byte[]> f : m.entrySet()) {
                String p = f.getKey();
                byte[] mine = f.getValue(), was = paths.containsKey(p) ? old(paths.get(p), r) : null, have = now.get(p);
                if (was != null && Arrays.equals(was, mine)) continue;  // the mod did not touch it
                if (have != null && !Arrays.equals(have, mine) && (was == null || !Arrays.equals(have, was))) {
                    Merged g = merge(was == null ? new byte[0] : was, have, mine);
                    if (g.clashes > 0) {
                        Clash c = new Clash();
                        c.file = p; c.mod = e.getKey(); c.places = g.clashes;
                        if (who.containsKey(p)) c.with.addAll(who.get(p));
                        out.clashes.add(c);
                        continue;
                    }
                    mine = g.text;
                }
                now.put(p, mine);
                if (!who.containsKey(p)) who.put(p, new ArrayList<>());
                who.get(p).add(e.getKey());
            }
        }
        for (Map.Entry<String, byte[]> e : now.entrySet()) if (!Arrays.equals(base.get(e.getKey()), e.getValue())) out.changed.put(e.getKey(), e.getValue());
        return out;
    }

    // ---------- three texts, line by line ----------

    static final class Merged { byte[] text; int clashes; }

    static Merged merge(byte[] o, byte[] a, byte[] b) {
        List<String> lo = lines(o), la = lines(a), lb = lines(b);
        int[] ma = match(lo, la), mb = match(lo, lb);  // line of o -> its line in a / b, or -1
        ByteArrayOutputStream out = new ByteArrayOutputStream(a.length + b.length / 4);
        Merged m = new Merged();
        int io = 0, ia = 0, ib = 0;
        while (true) {
            // the next line all three share
            int k = io;
            while (k < lo.size() && (ma[k] < 0 || mb[k] < 0)) k++;
            int ea = k < lo.size() ? ma[k] : la.size(), eb = k < lo.size() ? mb[k] : lb.size();
            if (k > io || ea > ia || eb > ib) {
                List<String> po = lo.subList(io, k), pa = la.subList(ia, ea), pb = lb.subList(ib, eb);
                if (pa.equals(pb) || pb.equals(po)) put(out, pa);
                else if (pa.equals(po)) put(out, pb);
                else m.clashes++;
            }
            if (k == lo.size()) break;
            put(out, lo.subList(k, k + 1));
            io = k + 1; ia = ea + 1; ib = eb + 1;
        }
        m.text = out.toByteArray();
        return m;
    }

    private static void put(ByteArrayOutputStream out, List<String> l) {
        for (String s : l) { byte[] b = s.getBytes(StandardCharsets.ISO_8859_1); out.write(b, 0, b.length); }
    }

    // ISO 8859-1 keeps every byte as it is, whatever the file's letters are
    private static List<String> lines(byte[] d) {
        List<String> l = new ArrayList<>();
        int s = 0;
        for (int i = 0; i < d.length; i++) if (d[i] == '\n') { l.add(new String(d, s, i + 1 - s, StandardCharsets.ISO_8859_1)); s = i + 1; }
        if (s < d.length) l.add(new String(d, s, d.length - s, StandardCharsets.ISO_8859_1));
        return l;
    }

    // Myers' shortest edit script with its trail; equal ends are taken off first
    private static int[] match(List<String> x, List<String> y) {
        int n = x.size(), m = y.size(), top = 0, end = 0;
        int[] to = new int[n];
        Arrays.fill(to, -1);
        while (top < n && top < m && x.get(top).equals(y.get(top))) { to[top] = top; top++; }
        while (end < n - top && end < m - top && x.get(n - 1 - end).equals(y.get(m - 1 - end))) { to[n - 1 - end] = m - 1 - end; end++; }
        int N = n - top - end, M = m - top - end, max = N + M;
        if (N == 0 || M == 0) return to;
        int[] v = new int[2 * max + 2];
        List<int[]> trail = new ArrayList<>();
        int found = -1;
        for (int d = 0; d <= max && found < 0; d++) {
            if (d > 4000) return to;  // our own limit: the trail would pass 64 MB. The middle then counts as changed whole, so it can only be called a clash, never merged wrongly
            trail.add(Arrays.copyOfRange(v, max - d, max + d + 2));  // v[-d .. d+1] before this step
            for (int k = -d; k <= d; k += 2) {
                int i = k == -d || (k != d && v[max + k - 1] < v[max + k + 1]) ? v[max + k + 1] : v[max + k - 1] + 1, j = i - k;
                while (i < N && j < M && x.get(top + i).equals(y.get(top + j))) { i++; j++; }
                v[max + k] = i;
                if (i >= N && j >= M) { found = d; break; }
            }
        }
        int i = N, j = M;
        for (int d = found; d > 0; d--) {
            int[] w = trail.get(d);  // index of diagonal k is k + d
            int k = i - j;
            boolean down = k == -d || (k != d && w[k - 1 + d] < w[k + 1 + d]);
            int pk = down ? k + 1 : k - 1, pi = w[pk + d], pj = pi - pk;
            while (i > (down ? pi : pi + 1) && j > (down ? pj + 1 : pj)) { i--; j--; to[top + i] = top + j; }
            i = pi; j = pj;
        }
        while (i > 0 && j > 0) { i--; j--; to[top + i] = top + j; }
        return to;
    }
}
