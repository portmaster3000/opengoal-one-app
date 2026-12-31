package com.oasis.jak;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.json.JSONObject;

/**
 * STUB. The part that turns a downloaded mod's data/goal_src into something this phone runs (our ARM compiler plus the owner's own game
 * data) is not in this build yet. It changes nothing and says so, so the launcher can never offer PLAY for a mod that was not built.
 *
 * What the real one must keep to: build() returns null on success (and only then sets "built": true in modDir/_metadata.json), else a plain
 * sentence for the screen. "tested": true in the same file is what shows "Tested on this phone". Before ready() can ever say true,
 * GameActivity must honour the "mod" extra (the mod's folder, with the mod's own cfg/ for settings and saves). Today it ignores it and
 * would start the plain game on the plain game's saves.
 */
public final class ModBuild {
    public interface Progress { void update(int percent, String what); boolean cancelled(); }

    public static String build(File modDir, String game, Progress p) { return "The mod compiler is not in this build yet"; }

    public static boolean ready(File modDir) {
        try {
            return new JSONObject(new String(Files.readAllBytes(new File(modDir, "_metadata.json").toPath()), StandardCharsets.UTF_8)).optBoolean("built", false);
        } catch (Exception e) { return false; }
    }
}
