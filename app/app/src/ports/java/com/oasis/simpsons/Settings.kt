package com.oasis.simpsons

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
    // not checked for Azkaban: the wide picture and full screen.
    val video = listOf(
        // LOCKED at the game's own size (2026-12-23). His saved 4x made Deadlocked and Azkaban "lag really bad" (his words): the painter
        // (compute-shader drawing) measured 5 to 7 pictures a second above 1x in Deadlocked and 17 of 30 in FFX on this phone. His rule: a feature
        // never tanks the picture rate. The bigger sizes come back when the faster drawing path holds full speed. apply() ignores a saved value.
        Row("scale", "Drawing size", "Bigger sizes ran at 5 to 17 pictures a second on this phone, so they are locked until our faster drawing is built. Look, Edges and Sharpening still sharpen the picture.",
            listOf("1x"), 0, restart = true, later = "LOCKED"),
        // LOCKED at 30 (2026-12-23). MEASURED in play on his phone with his saved 60 (walk hp3a, the train corridor): 35.3 pictures a second in
        // uneven 24..33 ms steps, and at 60 the game counts on 60, so it played in slow motion: his "lag really bad". The title alone held 62.
        // His rule: a feature never tanks the picture rate. 60 comes back when play holds it. apply() ignores a saved value.
        Row("rate", "Picture rate", "30 is the disc's own and runs even. 60 only reached 35 in play on this phone (slow motion), so it is locked for now.", listOf("30"), 0, restart = true, later = "LOCKED"),
        Row("shape", "Picture shape", "Full screen: the game itself draws a wider view, nothing stretched or cut, and scenes play without their black bars. 4:3 is the disc's own picture.", listOf("FULL SCREEN", "4:3"), 0, restart = true),
        Row("look", "Look", "How the picture is enlarged to the screen.", listOf("CRISP", "SOFT", "SHARP"), 0, restart = true),
        Row("edges", "Edges", "Smooths jagged edges.", listOf("OFF", "ON"), 0, restart = true),
        // FRAME SMOOTHING, step 1 (2026-12-23): the native present gate (android_window.cpp "EVEN PICTURES") + the rate told to Android
        // (GameActivity). On by default because it only acts while the game keeps a steady beat and steps aside when that costs speed
        // (measured: Kingdom Hearts 294 of 303 pictures on the even beat, Azkaban 155 of 181; Deadlocked's level the same with it as without).
        Row("smooth", "Frame smoothing", "Shows every picture on an even beat. It works while the game keeps its full rate and steps aside by itself when it would cost speed.", listOf("ON", "OFF"), 0, restart = true),
        Row("text", "Menu text", "How the game's text and menus are enlarged.", listOf("SOFT", "SHARP", "SHARPEST"), 0, restart = true),
        Row("nis", "Sharpening", "An extra sharpening pass for the big screen.", listOf("OFF", "ON"), 0, restart = true),
    )
    val sound = listOf(Row("sound", "Game sound", "Muted starts the game silent.", listOf("ON", "MUTED"), 0, restart = true),
        Row("navsound", "Menu sounds", "This start screen's own sounds. Plain tones for now; the game's own come from your disc later.", listOf("ON", "OFF"), 0),
        Row("navmusic", "Launcher music", "The game's own music, read from your disc on the phone.  (later)", listOf("—"), later = "LATER"))
    val mods = emptyList<Row>()
    val cheats = listOf(Row("cheats", "Cheats in the game's own menu", "Off is the plain game.  (later)", listOf("OFF"), later = "LATER"))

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

    private fun prefs(c: Context) = c.getSharedPreferences("simpsons", Context.MODE_PRIVATE)
    fun get(c: Context, key: String): Int = prefs(c).getInt(key, (video + sound + saves).firstOrNull { it.key == key }?.default ?: 0)
    fun set(c: Context, key: String, value: Int) = prefs(c).edit().putInt(key, value).apply()

    // INSIDE THE ONE APP (jak\\ONE-APP-PLAN.md stage 2): this game's own folder in the hub app
    fun dir(c: Context): File = File(c.getExternalFilesDir(null)!!, "ports/simpsons").apply { mkdirs() }
    /** His own disc image: the first .iso in the app's folder (nothing of the game is inside the app). */
    /** The data pack (files/pack: the disc's own files and a list of where each sat on the disc, made on the PC by pack-slim.py and
     *  proven byte for byte against his disc) when it is there; else the disc file. */
    fun disc(c: Context): File = File(dir(c), "pack").takeIf { File(it, "disc_manifest.tsv").isFile } ?: dir(c).listFiles { f -> f.name.endsWith(".iso", true) }?.minByOrNull { it.name } ?: File(dir(c), "simpsons.iso")
    fun card(c: Context): File = File(dir(c), "simpsons-card.ps2")

    /** A formatted empty card for a first start (assets/blank-card.ps2, made by the PC port's mcformat.py): this game never offers
     *  to format one, so with no card file it could never save. Only when the card file is missing or empty. */
    fun blankCard(c: Context) {
        val f = card(c); if (f.exists() && f.length() > 0L) return
        try { val n = File(f.path + ".new"); c.assets.open("blank-card.ps2").use { i -> n.outputStream().use { o -> i.copyTo(o) } }; n.renameTo(f) } catch (e: Exception) { }
    }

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
        // FULL SCREEN (his "anything must fill the screen fully", 2026-12-23): proven by picture in run wide9 (shots\walk\wide9-big.png):
        // android_window.cpp hp3_wide (the game's own wider camera), the runtime's picture shape, and its 2D kept unstretched (4:3 / 19.5:9).
        if (get(c, "shape") == 0) {   /* this game's own wide picture: generated unit, see wide-app-patch.py */ Port.env("OASIS_SIMPSONS_WIDE", "1"); Port.env("PS2_PICTURE_ASPECT", "2.1666667"); Port.env("PS2_UI_SQUEEZE", "0.615385") }
        // THE SAME UPLOAD AGAIN (runtime gpu.cpp, PS2_UPLOAD_SAME): this game sends a draw's texture again before nearly every draw, and each
        // one was a GPU job costing the phone about 19 microseconds (title 24 pictures a second, menu room 7.6; measured 2026-12-25).
        // Checked on the PC build: the title picture is byte for byte the same with it. Each game gets this switch after its own check.
        Port.env("PS2_UPLOAD_SAME", "1")
        // THE LOADING PICTURE DRAWN 18 TIMES A REFRESH (runtime kernel.cpp pace_copy; both his phones, 2026-12-23): at most this many are begun in one
        // screen refresh. PC check: same pictures, 3892 -> 2278 finished drawings over the first 560 refreshes with 2. The number is settled on the phones.
        Port.env("PS2_PICTURES_A_REFRESH", "2")
        if (get(c, "smooth") == 1) Port.env("OASIS_PACE_GATE", "0")        // OFF: pictures go to the screen the moment they are finished, as before
        // quick saves (the whole machine, any moment, battles too) live in files\quick; the auto-save interval is his choice
        val quick = File(dir(c), "quick").apply { mkdirs() }
        // NOT set here yet: the PC launcher's PS2_VU0_PARK_COMPILED=1 (compiled VU0 programs that park and resume). The phone has no
        // compiler, so the first runs use the plain path; to be measured before it is switched on.
        // GAME CODE: the whole of Azkaban's code is in the build (hp3-port\\PORT.md: "No EE code loaded from the disc", 0 code misses on
        // the PC's test route). PS2_EE_LIVE is still set, as the PC shortcut does (play-hp3.ps1), to an empty internal folder: with
        // PS2_EE_LIVE_INTERPRET_MISSING any code the build should lack is interpreted and named in the log instead of stopping the game.
        Port.env("PS2_EE_LIVE", File(File(c.filesDir, "ports/simpsons"), "ee-live").apply { mkdirs() }.path)
        Port.env("PS2_EE_LIVE_SAY_STAMP", "1")
        // (rate locked at 30: see the row; the test switch --es env OASIS_HP3_60=1 still reaches the native code)
        args.add("--quick-dir"); args.add(quick.path)
        Port.autosave(autosaveSeconds[get(c, "autosave")])
        return args
    }
}
