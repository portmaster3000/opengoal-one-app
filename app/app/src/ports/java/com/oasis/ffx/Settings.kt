package com.oasis.ffx

import android.content.Context
import java.io.File

/**
 * The pre-launcher's settings: one place that says what each row is, its choices, and where the choice goes when the game starts.
 * Every row is something our FFX port really has (the same rows as the PC port's own Mods menu, host/ffxmenu/ffxmenu.cpp), read at
 * start by the runtime. `later` rows are shown so he sees the plan, and do nothing yet.
 */
class Row(val key: String, val title: String, val help: String, val choices: List<String>, val default: Int = 0,
          val restart: Boolean = false, val later: String? = null)

object Settings {
    val video = listOf(
        Row("shape", "Screen shape", "As the PS2 is 4:3 with bars. Wide stretches to 16:9. Full screen: the game draws a wider view for this phone; the 3D and the menus keep their shape.", listOf("AS THE PS2 · 4:3", "WIDE", "FULL SCREEN"), 2, restart = true),
        // LOCKED at the game's own size (2026-12-23). His saved 4x made Deadlocked and Azkaban "lag really bad" (his words): the painter
        // (compute-shader drawing) measured 5 to 7 pictures a second above 1x in Deadlocked and 17 of 30 in FFX on this phone. His rule: a feature
        // never tanks the picture rate. The bigger sizes come back when the faster drawing path holds full speed. apply() ignores a saved value.
        Row("scale", "Drawing size", "Bigger sizes ran at 5 to 17 pictures a second on this phone, so they are locked until our faster drawing is built. Look, Edges and Sharpening still sharpen the picture.",
            listOf("NATIVE"), 0, restart = true, later = "LOCKED"),
        Row("look", "Picture", "How the picture is enlarged to the screen.", listOf("CRISP", "SOFT", "SHARP"), 0, restart = true),
        Row("edges", "Edges", "Smooths jagged edges.", listOf("OFF", "ON"), 0, restart = true),
        // FRAME SMOOTHING, step 1 (2026-12-23): the native present gate (android_window.cpp "EVEN PICTURES") + the rate told to Android
        // (GameActivity). On by default because it only acts while the game keeps a steady beat and steps aside when that costs speed
        // (measured: Kingdom Hearts 294 of 303 pictures on the even beat, Azkaban 155 of 181; Deadlocked's level the same with it as without).
        Row("smooth", "Frame smoothing", "Shows every picture on an even beat. It works while the game keeps its full rate and steps aside by itself when it would cost speed.", listOf("ON", "OFF"), 0, restart = true),
        Row("text", "Menu text", "How the game's text and menus are enlarged.", listOf("SOFT", "SHARP", "SHARPEST"), 0, restart = true),
        Row("nis", "Sharpening", "An extra sharpening pass for the big screen.", listOf("OFF", "ON"), 0, restart = true),
        Row("full", "Full screen 19.5:9", "Edge to edge with nothing stretched, as in our emulator app.", listOf("—"), later = "LATER"),
        Row("rt", "Ray tracing", "Left out of the phone build on your word.", listOf("—"), later = "NOT ON PHONE"),
        // (his word 2026-12-22: the launcher in the game's own style is the new one; the earlier one stays as a skin. Read by TitleActivity.)
        Row("skin", "Launcher skin", "FINAL FANTASY X is the start screen in the game's own style. Classic is this one.", listOf("FINAL FANTASY X", "CLASSIC"), 0),
    )
    val sound = listOf(Row("sound", "Sound", "Muted starts the game silent.", listOf("ON", "MUTED"), 0, restart = true),
        Row("navsound", "Menu sounds", "Cursor, confirm and cancel sounds of this start screen, from your own FF7.", listOf("ON", "OFF"), 0),
        Row("navmusic", "Menu music", "The title music of your own FF7, played on this start screen.", listOf("ON", "OFF"), 0))
    val mods = listOf(
        Row("skip", "Cutscene skip", "Start then X skips a scene (the PC port's).", listOf("—"), later = "LATER"),
        Row("gore", "Gore", "Storm Engine wounds and blood in battle.", listOf("—"), later = "LATER"),
        Row("ragdoll", "Ragdolls", "Fallen fighters fall as real bodies.", listOf("—"), later = "LATER"),
        Row("heroes", "Heroes · phone and PC", "The hero link (over the cable today).", listOf("—"), later = "LATER"),
    )
    val cheats = listOf(
        Row("cheats", "Cheats for this start", "Master switch. Off is the plain game.", listOf("OFF"), later = "LATER"),
        Row("cheatcard", "Keep cheats out of my save", "Cheats will run on a copy of the card.", listOf("ON"), later = "LATER"),
    )

    // Minutes offered for the auto-save. The default (3) is OURS: not measured against anything; change it on the SAVES page.
    val autosaveSeconds = intArrayOf(0, 60, 180, 300, 600)
    val saves = listOf(Row("autosave", "Auto-save", "A quick save of the exact moment, battles too, every so often and when you leave the game.",
        listOf("OFF", "EVERY 1 MIN", "EVERY 3 MIN", "EVERY 5 MIN", "EVERY 10 MIN"), 2))
    // The port writes them as files\quick\states\quick_<date>_f<frame>.state (44.1 MB each, measured 2026-12-22), beside per-run files
    // run_<date>.inputs(.ps2) (its pad recording and a card copy, 8.6 MB) and its logs in files\quick\logs.
    fun quickSaves(c: Context): List<File> = (File(dir(c), "quick/states").listFiles { f -> f.name.startsWith("quick_") && f.name.endsWith(".state") && f.length() > 0 }
        ?: emptyArray()).sortedByDescending { it.lastModified() }
    /** Before a start: keep the newest 5 quick saves, 3 runs' recordings and 10 logs, so auto-saves cannot fill the phone. */
    fun tidy(c: Context) {
        val states = File(dir(c), "quick/states")
        quickSaves(c).drop(5).forEach { q -> states.listFiles { f -> f.name.startsWith(q.name) }?.forEach { it.delete() } }
        (states.listFiles { f -> f.name.startsWith("run_") && f.name.endsWith(".inputs") } ?: emptyArray()).sortedByDescending { it.lastModified() }.drop(3)
            .forEach { r -> states.listFiles { f -> f.name.startsWith(r.name) }?.forEach { it.delete() } }
        (File(dir(c), "quick/logs").listFiles() ?: emptyArray()).sortedByDescending { it.lastModified() }.drop(10).forEach { it.delete() }
    }

    private fun prefs(c: Context) = c.getSharedPreferences("ffx", Context.MODE_PRIVATE)
    fun get(c: Context, key: String): Int = prefs(c).getInt(key, (video + sound + saves).firstOrNull { it.key == key }?.default ?: 0)
    fun set(c: Context, key: String, value: Int) = prefs(c).edit().putInt(key, value).apply()

    // INSIDE THE ONE APP (jak\\ONE-APP-PLAN.md stage 2): this game's own folder in the hub app
    fun dir(c: Context): File = File(c.getExternalFilesDir(null)!!, "ports/ffx").apply { mkdirs() }
    /** His own disc image: the first .iso in the app's folder (nothing of the game is inside the app). */
    /** The data pack (files/pack: the disc's own files and a list of where each sat on the disc, made on the PC by pack-slim.py and
     *  proven byte for byte against his disc) when it is there; else the disc file. */
    fun disc(c: Context): File = File(dir(c), "pack").takeIf { File(it, "disc_manifest.tsv").isFile } ?: dir(c).listFiles { f -> f.name.endsWith(".iso", true) }?.minByOrNull { it.name } ?: File(dir(c), "ffx.iso")
    fun card(c: Context): File = File(dir(c), "ffx-TEST-card.ps2")

    /** A copy of the memory card before every start; the newest 5 are kept. Saves are never lost. */
    fun backupCard(c: Context) {
        val card = card(c); if (!card.exists() || card.length() == 0L) return
        val folder = File(dir(c), "card-backups").apply { mkdirs() }
        card.copyTo(File(folder, "card-" + java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(java.util.Date()) + ".ps2"), true)
        folder.listFiles()?.sortedByDescending { it.name }?.drop(5)?.forEach { it.delete() }
    }

    /** Hands the choices to the port: environment switches the runtime reads at start, one look value, and arguments. */
    fun apply(c: Context, args: ArrayList<String>): ArrayList<String> {
        // THE S21 CRASH (Adreno 660, driver of 09/13/23): with the graphics library's own run-time checks in the drawing program the driver lost the
        // device about 34 frames in, 4 of 4 starts; without them it ran (measured on his S21, 2026-12-23, logs\\s21-real). gs.wgsl keeps its own
        // bounds (gpu.cpp, PS2_GPU_TRUSTED), and the PC already runs this way with byte-identical pictures.
        Port.env("PS2_GPU_TRUSTED", "1")
        Port.env("PS2_SCALE", "1")   /* locked: see the row */           // gs/gpu/gpu.cpp 5323: 1..4
        Port.env("PS2_SHARP_2D", get(c, "text").toString())               // gpu.cpp 5327: 0..2
        Port.env("PS2_NIS", if (get(c, "nis") == 1) "1" else "0")          // system.cpp 743
        Port.look(get(c, "look") * 2 + get(c, "edges"))                   // ffxmenu.cpp: look * 2 + edges
        if (get(c, "smooth") == 1) Port.env("OASIS_PACE_GATE", "0")        // OFF: pictures go to the screen the moment they are finished, as before
        // quick saves (the whole machine, any moment, battles too) live in files\quick; the auto-save interval is his choice
        val quick = File(dir(c), "quick").apply { mkdirs() }
        // The PC's NVIDIA row on FFX's title screen is not shown here (his word 2026-12-22: those settings live in this pre-launcher;
        // Reflex and ray tracing need an NVIDIA card on Direct3D 12 and do not exist on the phone's Adreno).
        Port.env("PS2_FFX_TITLE_ROW", "0")
        // GAME CODE THE BUILD DOES NOT HAVE (each area of FFX loads its own code at 0x01B00000): the PC translates it with a compiler while
        // you play; a phone has none, so the libraries are made on the PC ahead of time (D:\oasis-tools\android\cross-pc) and copied into
        // this folder, which the port loads at every start. It must be the app's INTERNAL folder: Android refuses to load code from the
        // shared storage where the disc image sits.
        Port.env("PS2_EE_LIVE", File(File(c.filesDir, "ports/ffx"), "ee-live").apply { mkdirs() }.path)
        Port.env("PS2_EE_LIVE_SAY_STAMP", "1")
        args.add("--quick-dir"); args.add(quick.path)
        Port.autosave(autosaveSeconds[get(c, "autosave")])
        if (get(c, "shape") >= 1) args.add("--widescreen")                // main.cpp 825
        if (get(c, "shape") == 2) { Port.env("PS2_PICTURE_ASPECT", "2.1666667"); Port.env("OASIS_FFX_WIDE", "1"); Port.env("PS2_UI_SQUEEZE", "0.615385"); Port.env("PS2_UI_SQUEEZE_RULE", "flat") }   // native android_window.cpp FULL SCREEN
        return args
    }
}
