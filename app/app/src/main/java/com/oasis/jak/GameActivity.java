package com.oasis.jak;

import android.os.Bundle;
import android.system.Os;
import java.io.File;
import java.util.ArrayList;
import org.libsdl.app.SDLActivity;

/** The game: SDL's Android screen running OpenGOAL's engine (libmain.so, built from D:\jak-android\src). */
public class GameActivity extends SDLActivity {
    // The app's own inner folder (/data/data/com.oasis.jak/files): data\ (from the PC, copied in as the app's own user so the engine may write
    // its log beside it: the first start failed with "Permission denied ... data/log" on files the cable's shell user owned), cfg\ (settings, saves), log.txt
    private File root() { return getFilesDir(); }
    // A MOD (his order 2026-12-24): --es mod <id> starts files/mods/<game>/<id> instead: its own data (what it does not bring links to the plain game's) and its own cfg, so
    // the plain game's settings and saves are never opened. A mod that is not there or not built starts nothing (onCreate closes), never the plain game under its name.
    private File modDir() {
        String m = getIntent().getStringExtra("mod"), g = getIntent().getStringExtra("game");
        return m == null ? null : new File(root(), "mods/" + (g == null ? "jak1" : g) + "/" + (m.matches("[A-Za-z0-9_-]{1,80}") ? m : "-"));
    }
    /** Jak 1 as it is started normally plays with Sora in it (SoraPack), on the main saves. --ez plain true and the win tests: the plain game. */
    private Boolean sora;
    private boolean sora() {
        if (sora == null) { String g = getIntent().getStringExtra("game"), t = getIntent().getStringExtra("scene");
            sora = modDir() == null && (g == null || g.equals("jak1")) && !getIntent().getBooleanExtra("plain", false) && (t == null || !t.startsWith("oasiswin")) && SoraPack.inMain(this); }
        return sora;
    }
    private File data() { File m = sora() ? SoraPack.dir(this) : modDir(); return new File(m == null ? root() : m, "data"); }
    private File cfg() { File m = modDir(); return new File(m == null ? root() : m, "cfg"); }

    @Override protected void onCreate(Bundle b) {
        try {
            if (modDir() != null && !ModBuild.ready(modDir())) { android.util.Log.w("OASiSJak", "mod not built: " + modDir()); super.onCreate(b); finish(); return; }
            cfg().mkdirs();
            if (sora()) SoraPack.keepSaves(this);
            // the engine lists these at its start and closes when one is missing (a fresh phone, his S8, 2026-12-23: "filesystem_error ... goal_src/user")
            for (String f : new String[]{"goal_src/user", "custom_assets/jak1", "custom_assets/jak2", "custom_assets/jak3", "custom_assets/jakx", "log"}) new File(data(), f).mkdirs();
            Os.setenv("OASIS_JAK_LOG", new File(root(), "log.txt").getPath(), true);
            Os.setenv("HOME", cfg().getPath(), true);
            // one-run switches from a test: --es env "A=1;B=2" (never saved)
            // Opened from the recent-apps list: Android sends the LAST start order again (2026-12-23 20:51: he got a test cutscene instead of his game). Only which game is kept.
            if ((getIntent().getFlags() & android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0)
                for (String k : new String[]{"scene", "mute", "env", "cheats_on", "cheats_off", "nodisplay"}) getIntent().removeExtra(k);
            if (getIntent().getBooleanExtra("mute", false)) Os.setenv("OASIS_JAK_MUTE", "1", true);
            // COLOURS (his word 2026-12-23: he likes the S8's look, "the other ... just dont seem right"): a richer picture on newer phones; his S8 (Android 9) is the model and stays as drawn.
            // The numbers are our own choice, by eye; launcher: Settings, Phone.
            // Each game may have its own profile (his word 2026-12-24: per-game colour profiles with an off switch): look_<game>, con_<game>, warm_<game>; without one, the old common "look".
            android.content.SharedPreferences sp = getSharedPreferences("launcher", 0);
            String lg = getIntent().getStringExtra("game"); if (lg == null) lg = "jak1";
            String look = sp.getString("look_" + lg, sp.getString("look", android.os.Build.VERSION.SDK_INT > 28 ? "s8" : "off"));
            if (!look.equals("off")) {
                String con = sp.getString("con_" + lg, "n"), warm = sp.getString("warm_" + lg, "n");
                Os.setenv("OASIS_LOOK", (look.equals("strong") ? "1.3,1.2" : look.equals("s8") ? "1.15,1.1" : "1,1") + "," + (con.equals("soft") ? "0.92" : con.equals("more") ? "1.1" : "1")
                        + "," + (warm.equals("cool") ? "-0.05" : warm.equals("warm") ? "0.04" : warm.equals("hot") ? "0.08" : "0"), true);
            }
            // STEADY 60 (opengl.cpp, OasisFit): the inner picture gets smaller only while the graphics chip cannot make 60. auto = on for weak chips (Adreno 5xx, the engine's own check); launcher: Settings, Phone.
            String fit = getSharedPreferences("launcher", 0).getString("fit", "auto");
            // SCREEN COLOURS (opengl.cpp, oasis_wide_colour): Rich = the wide range also on phones that hold games to the standard one (his S26); Exact = off
            if (sp.getString("wide", "rich").equals("exact")) Os.setenv("OASIS_WIDE", "0", true);
            if (!fit.equals("auto")) Os.setenv("OASIS_FIT", fit.equals("on") ? "1" : "0", true);
            // the launcher's Sound switch and Picture size; "full" = the screen's own lines
            if (sp.getString("sound", "on").equals("off")) Os.setenv("OASIS_JAK_MUTE", "1", true);
            String lines = sp.getString("lines", "full");
            if (lines.matches("[0-9]{3,4}")) Os.setenv("OASIS_GAME_H", lines, true);
            Os.setenv("OASIS_HEAT", "0", true);
            // FRAME SMOOTHING (launcher: Settings, Phone; his order 2026-12-30 "frame smoothing for alll of four"): On = the screen is asked to run at the game's 60 (below, EVEN FRAMES).
            // Off = OASIS_JAK_HZ=0: the screen is left alone and the engine keeps its own limiter (opengl.cpp). Measured on the S26 in jak\HANDOFF.md.
            if (sp.getString("smooth", "on").equals("off")) Os.setenv("OASIS_JAK_HZ", "0", true);
            String env = getIntent().getStringExtra("env");
            if (env != null) for (String kv : env.split(";")) { int i = kv.indexOf('='); if (i > 0) Os.setenv(kv.substring(0, i), kv.substring(i + 1), true); }
            // THE START FILE for the game code (pc/pckernel.gc, oasis-start-continue): scene selector and cheats. Written on EVERY start,
            // so a plain start always says "- 0 0" (no scene, no cheat change) and nothing is left over from the start before.
            // --es scene <continue point name>   --es cheats_on <bits>   --es cheats_off <bits>   (the launcher sends the same extras)
            String game = getIntent().getStringExtra("game"); if (game == null) game = "jak1";
            File sdir = new File(cfg(), "OpenGOAL/" + game + "/settings"); sdir.mkdirs();
            String scene = getIntent().getStringExtra("scene");
            if (scene == null || !scene.matches("[a-z0-9-]{2,63}")) scene = "-";
            long on = 0, off = 0;
            try { String v = getIntent().getStringExtra("cheats_on"); if (v != null) on = Long.parseLong(v); } catch (Exception e) {}
            try { String v = getIntent().getStringExtra("cheats_off"); if (v != null) off = Long.parseLong(v); } catch (Exception e) {}
            try (java.io.FileWriter w = new java.io.FileWriter(new File(sdir, "oasis-start.txt"))) { w.write(scene + " " + on + " " + off + "\n"); }
        } catch (Exception e) { android.util.Log.e("OASiSJak", "env", e); }
        super.onCreate(b);
        if (getSharedPreferences("launcher", 0).getString("heat", "on").equals("on")) heatGuard();
        // A TEST never empties a phone: the cable dropped in the night of 2026-12-23 with a test game open, nobody could close it any more, and his S21 and S8 were found dead in the morning.
        // A start with test switches ("env") or a win-test scene closes itself when the phone has been off the cable for 60 s (our choice: longer than a loose plug). His own play is not touched.
        String tScene = getIntent().getStringExtra("scene");
        if (getIntent().getStringExtra("env") != null || (tScene != null && tScene.startsWith("oasiswin"))) {
            final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
            h.postDelayed(new Runnable() { int off = 0; @Override public void run() {
                android.content.Intent bat = registerReceiver(null, new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));
                off = bat != null && bat.getIntExtra("plugged", 1) == 0 ? off + 1 : 0;
                if (off >= 6) { android.util.Log.i("OASiSJak", "test game closed: off the cable for 60 s"); finishAndRemoveTask(); android.os.Process.killProcess(android.os.Process.myPid()); return; }
                h.postDelayed(this, 10000);
            } }, 10000);
        }
        // SCREEN BRIGHTNESS WHILE PLAYING. His word 2026-12-23: "the s8 has a brighter screen and more brihgter color see if we can match". Measured: the games draw the same colours on
        // all three phones; the S8's screen stood at 255 of 255, the S26's at 87, the S21's at 46 (both automatic). A wish of this window only: no setting of the phone changes, and it
        // ends with the game. Never darker than the phone is. Launcher: Settings, Phone. 80 % is our own choice; 0 = leave it to the phone.
        try {
            int pct = Integer.parseInt(getSharedPreferences("launcher", 0).getString("bright", "80"));
            float cur = android.provider.Settings.System.getInt(getContentResolver(), android.provider.Settings.System.SCREEN_BRIGHTNESS, 0) / 255f;
            if (pct > 0 && pct / 100f > cur) { android.view.WindowManager.LayoutParams w = getWindow().getAttributes(); w.screenBrightness = Math.min(1f, pct / 100f); getWindow().setAttributes(w); }
        } catch (Exception e) { android.util.Log.e("OASiSJak", "brightness", e); }
        // EVEN FRAMES: the game makes 60 pictures a second and his screen runs at 120 Hz (dumpsys display while the game ran, 2026-12-22:
        // mActiveRenderFrameRate=120). Sixty pictures on a 120 Hz screen can land 1, 2 or 3 refreshes apart, which is the "camera stutter
        // when moving around" he reported while the game's own counter said 60/s. Ask Android to run this window's screen at the game's
        // rate (the game's "fps" setting, 60 unless OASIS_JAK_HZ says otherwise; 0 = leave the screen alone). A request, not a setting:
        // it ends with the window and changes nothing saved on the phone.
        try {
            String hz = Os.getenv("OASIS_JAK_HZ");
            float want = hz == null ? 60f : Float.parseFloat(hz);
            if (want > 0) {
                android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
                lp.preferredRefreshRate = want;
                // Build 15 showed the plain request is not honoured on his phone (screen stayed at 120), and build 16 showed Android
                // refuses "wait 2 refreshes" from the game (eglSwapInterval(2) failed). So also: pick the screen's own 60 Hz mode at
                // the same size if it lists one, and tell Android the game surface's rate (Surface.setFrameRate, Android 11+), which
                // is the system's own way for a 60-picture game on a faster screen.
                android.view.Display d = getWindowManager().getDefaultDisplay();
                android.view.Display.Mode cur = d.getMode();
                StringBuilder modes = new StringBuilder();
                for (android.view.Display.Mode m : d.getSupportedModes()) {
                    modes.append(m.getPhysicalWidth()).append('x').append(m.getPhysicalHeight()).append('@').append(m.getRefreshRate()).append(' ');
                    if (m.getPhysicalWidth() == cur.getPhysicalWidth() && m.getPhysicalHeight() == cur.getPhysicalHeight()
                            && Math.abs(m.getRefreshRate() - want) < 0.5f) lp.preferredDisplayModeId = m.getModeId();
                }
                android.util.Log.i("OASiSJak", "screen modes: " + modes + "| asked mode id " + lp.preferredDisplayModeId);
                getWindow().setAttributes(lp);
                final float rate = want;
                final android.os.Handler h = new android.os.Handler(getMainLooper());
                for (int ms : new int[] {1500, 5000}) h.postDelayed(() -> {
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= 31 && mSurface != null && mSurface.getHolder().getSurface().isValid()) {
                            mSurface.getHolder().getSurface().setFrameRate(rate, android.view.Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE,
                                    android.view.Surface.CHANGE_FRAME_RATE_ALWAYS);
                            android.util.Log.i("OASiSJak", "surface frame rate asked: " + rate);
                        }
                    } catch (Exception e) { android.util.Log.w("OASiSJak", "setFrameRate: " + e); }
                }, ms);
            }
        } catch (Exception e) { android.util.Log.w("OASiSJak", "refresh rate request: " + e); }
    }

    // HEAT GUARD (his standing word: every game accounts for heat). Every 10 s it asks the phone itself: Android's thermal status, and from Android 11 the "headroom" 10 s ahead, where 1.0 is the point
    // at which Android starts slowing the phone hard (PowerManager.getThermalHeadroom). Phones without these (the S8, Android 9) go by the battery's temperature. It never touches the phone's own
    // heat protection: it only makes our picture cheaper sooner. The limits (0.85 / 0.95 on, 0.75 off; battery 42 / 45 C on, 40 off) are our own choice.
    private void heatGuard() {
        final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        final android.os.PowerManager pm = (android.os.PowerManager) getSystemService(POWER_SERVICE);
        h.postDelayed(new Runnable() { int now = 0; @Override public void run() {
            try {
                int want = now; float head = Float.NaN; int st = 0; float bat = 0;
                if (android.os.Build.VERSION.SDK_INT >= 29) st = pm.getCurrentThermalStatus();
                if (android.os.Build.VERSION.SDK_INT >= 30) head = pm.getThermalHeadroom(10);
                if (!Float.isNaN(head)) want = head >= 0.95f ? 4 : head >= 0.85f ? Math.max(now, 2) : head < 0.75f ? 0 : now;
                else if (android.os.Build.VERSION.SDK_INT < 29) {
                    android.content.Intent b = registerReceiver(null, new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));
                    bat = b == null ? 0 : b.getIntExtra("temperature", 0) / 10f;
                    want = bat >= 45 ? 4 : bat >= 42 ? Math.max(now, 2) : bat < 40 ? 0 : now;
                }
                if (st >= 3) want = 4; else if (st == 0 && Float.isNaN(head) && android.os.Build.VERSION.SDK_INT >= 29) want = 0; else if (st == 2) want = Math.max(want, 2);
                if (want != now) { android.util.Log.i("OASiSJak", "heat guard " + now + " -> " + want + " (headroom " + head + ", status " + st + ", battery " + bat + ")"); now = want; Os.setenv("OASIS_HEAT", String.valueOf(now), true); }
            } catch (Exception e) { android.util.Log.w("OASiSJak", "heat guard: " + e); }
            if (!isDestroyed()) h.postDelayed(this, 10000);
        } }, 10000);
    }

    // order matters: each library after the ones it needs; the last one holds SDL_main
    @Override protected String[] getLibraries() {
        return new String[] { "c++_shared", "SDL3", "fmt", "lzokay", "stb_image", "sqlite3", "tree-sitter", "replxx", "libtinyfiledialogs", "draco", "tiny_gltf", "common", "imgui", "main" };
    }

    // Play time, as the PC launcher counts it: seconds this game was in front, added up in files/playtime/<game>.txt (a file, because the game is its own process).
    private long shownAt;
    @Override protected void onResume() { super.onResume(); shownAt = android.os.SystemClock.elapsedRealtime(); }
    @Override protected void onPause() {
        super.onPause();
        if (shownAt == 0 || modDir() != null) return;
        long add = (android.os.SystemClock.elapsedRealtime() - shownAt) / 1000; shownAt = 0;
        try {
            String g = getIntent().getStringExtra("game"); if (g == null) g = "jak1";
            File d = new File(getFilesDir(), "playtime"); d.mkdirs(); File f = new File(d, g + ".txt");
            long was = f.isFile() ? Long.parseLong(new String(java.nio.file.Files.readAllBytes(f.toPath())).trim()) : 0;
            java.nio.file.Files.write(f.toPath(), String.valueOf(was + add).getBytes());
        } catch (Exception e) { android.util.Log.w("OASiSJak", "play time: " + e); }
    }

    @Override protected String[] getArguments() {
        ArrayList<String> a = new ArrayList<>();
        String game = getIntent().getStringExtra("game"); if (game == null) game = "jak1";
        a.add("-v"); a.add("--game"); a.add(game);
        a.add("--proj-path"); a.add(data().getPath());
        a.add("--config-path"); a.add(cfg().getPath());
        if (getIntent().getBooleanExtra("nodisplay", false)) a.add("--no-display");
        a.add("--"); a.add("-boot"); a.add("-fakeiso");
        if (getIntent().getBooleanExtra("debug", false)) a.add("-debug");  // the PC launcher's "Play in Debug Mode" starts gk with the same word
        return a.toArray(new String[0]);
    }
}
