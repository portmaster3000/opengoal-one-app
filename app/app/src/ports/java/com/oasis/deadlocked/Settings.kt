package com.oasis.deadlocked

import android.content.Context
import java.io.File

/**
 * The pre-launcher's settings: one place that says what each row is, its choices, and where the choice goes when the game starts.
 * Every row is something the shared runtime really has, read at start. `later` rows are shown so he sees the plan, and do nothing yet.
 */
class Row(val key: String, val title: String, val help: String, val choices: List<String>, val default: Int = 0,
          val restart: Boolean = false, val later: String? = null)

object Settings {
    // Rows the runtime really has (the same switches as the FFX app, read by the shared runtime at start). NOT offered yet, because
    // not checked for Deadlocked: the wide picture (Deadlocked has its own widescreen option in its own menu) and full screen.
    val video = listOf(
        // LOCKED at the game's own size (2026-12-23). His saved 4x made Deadlocked and Azkaban "lag really bad" (his words): the painter
        // (compute-shader drawing) measured 5 to 7 pictures a second above 1x in Deadlocked and 17 of 30 in FFX on this phone. His rule: a feature
        // never tanks the picture rate. The bigger sizes come back when the faster drawing path holds full speed. apply() ignores a saved value.
        Row("scale", "Drawing size", "Bigger sizes ran at 5 to 17 pictures a second on this phone, so they are locked until our faster drawing is built. Look, Edges and Sharpening still sharpen the picture.",
            listOf("1x"), 0, restart = true, later = "LOCKED"),
        Row("look", "Look", "How the picture is enlarged to the screen.", listOf("CRISP", "SOFT", "SHARP"), 0, restart = true),
        Row("edges", "Edges", "Smooths jagged edges.", listOf("OFF", "ON"), 0, restart = true),
        // FRAME SMOOTHING, step 1 (2026-12-23): the native present gate (android_window.cpp "EVEN PICTURES") + the rate told to Android
        // (GameActivity). On by default because it only acts while the game keeps a steady beat and steps aside when that costs speed
        // (measured: Kingdom Hearts 294 of 303 pictures on the even beat, Azkaban 155 of 181; Deadlocked's level the same with it as without).
        Row("smooth", "Frame smoothing", "Shows every picture on an even beat. It works while the game keeps its full rate and steps aside by itself when it would cost speed.", listOf("ON", "OFF"), 0, restart = true),
        Row("text", "Menu text", "How the game's text and menus are enlarged.", listOf("SOFT", "SHARP", "SHARPEST"), 0, restart = true),
        Row("nis", "Sharpening", "An extra sharpening pass for the big screen.", listOf("OFF", "ON"), 0, restart = true),
        Row("full", "Full screen", "Always on: edge to edge from the first logo, the game's camera sees wider and its HUD keeps its shape.", listOf("ON"), 0, restart = true, later = "ALWAYS ON"),
        Row("skin", "Launcher skin", "DEADLOCKED is the start screen in the game's own style. Omega is this one.", listOf("DEADLOCKED", "OMEGA"), 0),
        Row("rt", "Ray tracing", "Left out of the phone build on your word.", listOf("—"), later = "NOT ON PHONE"),
    )
    val sound = listOf(Row("sound", "Game sound", "Muted starts the game silent.", listOf("ON", "MUTED"), 0, restart = true),
        Row("navsound", "Menu sounds", "This start screen's own sounds. Plain tones for now; Deadlocked's own come from your disc later.", listOf("ON", "OFF"), 0),
        Row("navmusic", "Launcher music", "Deadlocked's own music, read from your disc on the phone.  (later)", listOf("—"), later = "LATER"))
    val mods = emptyList<Row>()
    // MAX BOLTS (2026-12-23). The game's bolt count is the 32-bit word at 0x171B40: found by comparing two of his saves (8,865 and 1,807)
    // and proven by writing it on the PC port (HUD followed; the game's own SAVE wrote it; a fresh boot loaded it with the cheat off;
    // same address on Catacrom Four). Off by default. A save made with it on KEEPS the bolts: that is what the cheat is.
    val cheats = listOf(Row("bolts", "Max bolts", "Keeps your bolts at 999,999 once you have at least one. A save made with it on keeps them.", listOf("OFF", "ON"), 0, restart = true),
        Row("health", "Infinite health", "Your health goes back to the most it has been on that planet whenever you are hit. It never brings you back from zero.", listOf("OFF", "ON"), 0, restart = true),
        Row("cheats", "Cheats in the game's own menu", "Off is the plain game.  (later)", listOf("OFF"), later = "LATER"))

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

    private fun prefs(c: Context) = c.getSharedPreferences("deadlocked", Context.MODE_PRIVATE)
    fun get(c: Context, key: String): Int = prefs(c).getInt(key, (video + sound + saves + cheats).firstOrNull { it.key == key }?.default ?: 0)
    fun set(c: Context, key: String, value: Int) = prefs(c).edit().putInt(key, value).apply()

    // INSIDE THE ONE APP (jak\\ONE-APP-PLAN.md stage 2): this game's own folder in the hub app
    fun dir(c: Context): File = File(c.getExternalFilesDir(null)!!, "ports/deadlocked").apply { mkdirs() }
    /** His own disc image: the first .iso in the app's folder (nothing of the game is inside the app). */
    /** The data pack (files/pack: the disc's own files and a list of where each sat on the disc, made on the PC by pack-slim.py and
     *  proven byte for byte against his disc) when it is there; else the disc file. */
    fun disc(c: Context): File = File(dir(c), "pack").takeIf { File(it, "disc_manifest.tsv").isFile } ?: dir(c).listFiles { f -> f.name.endsWith(".iso", true) }?.minByOrNull { it.name } ?: File(dir(c), "deadlocked.iso")
    fun card(c: Context): File = File(dir(c), "deadlocked-card.ps2")

    /** A copy of the memory card before every start; the newest 5 are kept. Saves are never lost. */
    fun backupCard(c: Context) {
        val card = card(c); if (!card.exists() || card.length() == 0L) return
        val folder = File(dir(c), "card-backups").apply { mkdirs() }
        card.copyTo(File(folder, "card-" + java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(java.util.Date()) + ".ps2"), true)
        folder.listFiles()?.sortedByDescending { it.name }?.drop(5)?.forEach { it.delete() }
    }

    /** Hands the choices to the port: environment switches the runtime reads at start, one look value, and arguments. */
    fun apply(c: Context, args: ArrayList<String>): ArrayList<String> {
        // What he chose in the GAME'S OWN options rows last time (android_window.cpp menu_requests writes it): adopted here, so the rows
        // and this page are one setting. look = look * 2 + edges (ps2::set_video_options).
        val fromGame = File(dir(c), "game/menu-video.txt")
        if (fromGame.exists()) {
            runCatching { fromGame.readLines().forEach { l -> val k = l.substringBefore('='); val v = l.substringAfter('=').trim().toIntOrNull() ?: return@forEach
                when (k) { "scale" -> prefs(c).edit().putInt("scale", (v - 1).coerceIn(0, 3)).commit(); "look" -> prefs(c).edit().putInt("look", (v / 2).coerceIn(0, 2)).putInt("edges", v % 2).commit(); "text" -> prefs(c).edit().putInt("text", v.coerceIn(0, 2)).commit() } } }
            fromGame.delete()
        }
        Port.env("OASIS_MENU_VIDEO", fromGame.path)
        Port.env("PS2_EE_LIVE_INTERPRET_MISSING", "1")   // ee_live.cpp interpret_meanwhile: the phone has no compiler; missing code is interpreted, never a stop
        // THE S21 CRASH (Adreno 660, driver of 09/13/23): with the graphics library's own run-time checks in the drawing program the driver lost the
        // device about 34 frames in, 4 of 4 starts; without them it ran (measured on his S21, 2026-12-23, logs\\s21-real). gs.wgsl keeps its own
        // bounds (gpu.cpp, PS2_GPU_TRUSTED), and the PC already runs this way with byte-identical pictures.
        Port.env("PS2_GPU_TRUSTED", "1")
        Port.env("PS2_SCALE", "1")   /* locked: see the row */           // gs/gpu/gpu.cpp 5323: 1..4
        Port.env("PS2_SHARP_2D", get(c, "text").toString())               // gpu.cpp 5327: 0..2
        Port.env("PS2_NIS", if (get(c, "nis") == 1) "1" else "0")          // system.cpp 743
        Port.look(get(c, "look") * 2 + get(c, "edges"))                   // ps2::set_video_options: look * 2 + edges
        if (get(c, "smooth") == 1) Port.env("OASIS_PACE_GATE", "0")        // OFF: pictures go to the screen the moment they are finished, as before
        // quick saves (the whole machine, any moment, battles too) live in files\quick; the auto-save interval is his choice
        val quick = File(dir(c), "quick").apply { mkdirs() }
        // NOT set here yet: the PC launcher's PS2_VU0_PARK_COMPILED=1 (compiled VU0 programs that park and resume). The phone has no
        // compiler, so the first runs use the plain path; to be measured before it is switched on.
        // GAME CODE THE BUILD DOES NOT HAVE (each level of Deadlocked loads its own code): the PC translates it with a compiler while
        // you play; a phone has none, so the libraries are made on the PC ahead of time (D:\oasis-tools\android\cross-pc) and copied into
        // this folder, which the port loads at every start. It must be the app's INTERNAL folder: Android refuses to load code from the
        // shared storage where the disc image sits.
        // FULL SCREEN (his word 2026-12-22: "make sure the pre luncher set up the fit full screen"). The game's own wide mode is 16:9; his
        // phone is 2340x1080 = 19.5:9. The level code in files/ee-live-fill is the same code with ONE number changed: the camera set-up's
        // 16:9 divisor 1.3333 (read at 0x546BDC in the station, once in each of the 16 level images) is 1.625 = (19.5/9)/(4/3), so the
        // camera really sees wider and nothing is stretched; PS2_PICTURE_ASPECT then shows the wide picture in that shape. Only on a
        // screen of that shape and only when that folder holds the libraries: otherwise the plain 16:9 path, unchanged.
        val b = (c.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager).maximumWindowMetrics.bounds
        val shape = maxOf(b.width(), b.height()).toFloat() / minOf(b.width(), b.height()).toFloat()
        val fill = File(File(c.filesDir, "ports/deadlocked"), "ee-live-fill")
        val full = /* always since 2026-12-23: his saved "16:9" drew the boot 4:3 with black sides, and his rule is that every game fills the screen */ kotlin.math.abs(shape - 19.5f / 9f) < 0.01f && (fill.list()?.size ?: 0) >= 20
        if (full) Port.env("PS2_PICTURE_ASPECT", "2.1666667")
        // the camera words in memory follow the setting both ways (native wide_view): on = wide, off = put back as on the disc
        Port.env("PS2_DL_WIDE_TABLE", File(File(c.filesDir, "ports/deadlocked"), "wide-table.txt").path)
        // the game's 2D (HUD, text, radar) is made for 4:3: drawn (4/3)/(19.5/9) = 0.615385 as wide (runtime gpu.cpp squeeze_draw).
        // PROVEN on his phone 2026-12-23: the radar is round again at this factor (shots\dl-native\sqb-level.png; 0.82 left it 1.5:1).
        if (full) { Port.env("PS2_DL_WIDE", "1"); Port.env("PS2_UI_SQUEEZE", "0.615385") }
        Port.env("PS2_EE_LIVE", (if (full) fill else File(File(c.filesDir, "ports/deadlocked"), "ee-live").apply { mkdirs() }).path)
        Port.env("PS2_EE_LIVE_SAY_STAMP", "1")
        args.add("--quick-dir"); args.add(quick.path)
        if (get(c, "bolts") == 1) Port.env("OASIS_DL_BOLTS", "1")
        Port.autosave(autosaveSeconds[get(c, "autosave")])
        return args
    }
}
