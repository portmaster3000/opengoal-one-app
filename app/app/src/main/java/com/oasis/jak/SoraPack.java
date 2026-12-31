package com.oasis.jak;

import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * SORA IN THE MAIN GAME (his order 2026-12-25: "build into the main game i dont wana have to go all the to mods to play it"). A full build of ours carries assets/sora.zip (what the
 * mod changes of Jak 1's files; private, for his own phones) and assets/sora.ver. It is unpacked once into files/mods/jak1/oasis-sora; Jak 1's normal PLAY, scenes and cheats then
 * use that data with the MAIN saves. Launcher, Settings, Phone: "Sora in Jak 1" off = the plain game, untouched. A plain build has no such asset and nothing changes.
 */
final class SoraPack {
    static final String ID = "oasis-sora";
    static File dir(Context c) { return new File(c.getFilesDir(), "mods/jak1/" + ID); }
    static boolean on(Context c) { return !c.getSharedPreferences("launcher", 0).getString("sora", "on").equals("off"); }
    /** Jak 1's plain start plays with Sora. */
    static boolean inMain(Context c) { return on(c) && ModBuild.ready(dir(c)); }

    private static String asset(Context c, String n) {
        try (InputStream i = c.getAssets().open(n)) { byte[] b = new byte[200]; int k = i.read(b); return k <= 0 ? null : new String(b, 0, k, StandardCharsets.UTF_8).trim(); } catch (IOException e) { return null; }   // readAllBytes is not on Android 9
    }
    private static String read(File f) { try { return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim(); } catch (IOException e) { return ""; } }
    private static void write(File f, String s) throws IOException { Files.write(f.toPath(), s.getBytes(StandardCharsets.UTF_8)); }

    /** Unpacks when this app brings a newer Sora than the phone has. Blocks: never on the main thread. A half-done one is never "built", so it is never played and is done again. */
    static synchronized void ready(Context c) {
        String v = asset(c, "sora.ver"); File m = dir(c), data = new File(m, "data"), main = new File(c.getFilesDir(), "data");
        if (v == null || !on(c) || v.equals(read(new File(m, "sora.ver"))) && ModBuild.ready(m)) return;
        if (!new File(main, "out/jak1/iso/GAME.CGO").isFile()) return;   // the game itself is not on the phone yet
        try {
            for (String d : new String[]{"out/jak1/iso", "out/jak1/fr3", "goal_src/user", "log", "khfx"}) new File(data, d).mkdirs();
            write(new File(m, "_metadata.json"), "{\"id\":\"" + ID + "\",\"name\":\"Sora\",\"built\":false}");
            java.util.HashSet<String> own = new java.util.HashSet<>();
            try (ZipInputStream z = new ZipInputStream(new BufferedInputStream(c.getAssets().open("sora.zip"), 1 << 18))) {
                byte[] b = new byte[1 << 18];
                for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
                    if (e.isDirectory()) continue;
                    if (!e.getName().matches("[A-Za-z0-9_./-]+") || e.getName().contains("..")) throw new IOException("name " + e.getName());
                    File f = new File(data, e.getName()), t = new File(data, e.getName() + ".new"); f.getParentFile().mkdirs();
                    try (OutputStream o = new FileOutputStream(t)) { for (int n; (n = z.read(b)) > 0; ) o.write(b, 0, n); }
                    Files.move(t.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);   // replaces a link, never what it points to
                    own.add(e.getName());
                }
            }
            // everything the pack does not bring is the plain game's own file, by a link
            for (String d : new String[]{"out/jak1/iso", "out/jak1/fr3"}) {
                File[] l = new File(main, d).listFiles(); if (l == null) throw new IOException(d);
                for (File f : l) { if (own.contains(d + "/" + f.getName())) continue; Path p = new File(data, d + "/" + f.getName()).toPath(); Files.deleteIfExists(p); Files.createSymbolicLink(p, f.toPath()); }
            }
            copy(new File(main, "game"), new File(data, "game"));
            copy(new File(main, "imgui.ini"), new File(data, "imgui.ini"));
            write(new File(m, "sora.ver"), v);
            write(new File(m, "_metadata.json"), "{\"id\":\"" + ID + "\",\"name\":\"Sora\",\"built\":true,\"tested\":false}");
            android.util.Log.i("OASiSJak", "Sora " + v + " is in, " + own.size() + " files");
        } catch (Exception e) { android.util.Log.e("OASiSJak", "Sora not unpacked", e); }
    }
    private static void copy(File a, File b) throws IOException {
        if (a.isDirectory()) { b.mkdirs(); File[] l = a.listFiles(); if (l != null) for (File f : l) copy(f, new File(b, f.getName())); }
        else if (a.isFile() && b.length() != a.length()) Files.copy(a.toPath(), b.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }
    /** Before Sora plays on his main saves: a copy of them, one a day, the last five days kept (files/save-copies). The saves themselves are only read. */
    static void keepSaves(Context c) {
        try {
            File s = new File(c.getFilesDir(), "cfg/OpenGOAL/jak1/saves"), all = new File(c.getFilesDir(), "save-copies"); if (!s.isDirectory()) return;
            File to = new File(all, "jak1-" + new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(new java.util.Date())); if (to.isDirectory()) return;
            File t = new File(all, "part"); wipe(t); copy(s, t); if (!t.renameTo(to)) return;
            File[] l = all.listFiles((d, n) -> n.matches("jak1-\\d{8}")); if (l == null) return; java.util.Arrays.sort(l);
            for (int i = 0; i < l.length - 5; i++) wipe(l[i]);
        } catch (Exception e) { android.util.Log.e("OASiSJak", "save copy", e); }
    }
    private static void wipe(File f) { File[] l = f.listFiles(); if (l != null) for (File x : l) wipe(x); f.delete(); }
}
