package com.oasis.tak

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.WindowManager
import java.io.File

/**
 * Harry Potter and the Prisoner of Azkaban as a native app (our PC port, hp3-port\\PORT.md, built for arm64). The game image is HIS OWN disc image in this app's folder (files/tak.iso; nothing of
 * the game is inside the APK). Test extras (over the cable): --ez mute true.
 */
const val HZ_DEFAULT = 60f   // the emulated screen's rate; the present gate needs Android to know it (android_window.cpp "EVEN PICTURES")

class GameActivity : Activity(), SurfaceHolder.Callback {
    private var started = false
    private var buttons = 0
    private var axes = 0x80808080.toInt()

    // In front: the auto-save clock runs. Leaving: a quick save first (Android may end an app in the background).
    override fun onResume() { super.onResume(); Port.playing(true) }
    override fun onPause() { Port.playing(false); super.onPause() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.apply { layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS }
        val view = SurfaceView(this)
        view.holder.addCallback(this)
        setContentView(view)
        // no controller: the on-screen pad (TouchPad.kt)
        pad = TouchPad(this) { b, a -> touch = b; axes = a; send() }
        addContentView(pad, android.view.ViewGroup.LayoutParams(-1, -1))
        // HIDDEN BOOT's black cover (see the TITLE STATE block below): on until the native side says the game has reached its title.
        if (!intent.getBooleanExtra("continue", false) && !intent.getBooleanExtra("plainboot", false)) {
            val cover = android.view.View(this); cover.setBackgroundColor(android.graphics.Color.BLACK)
            addContentView(cover, android.view.ViewGroup.LayoutParams(-1, -1))
            // the first start of a build takes this long way round (half a minute and more): say so instead of a plain black screen
            val note = android.widget.TextView(this).apply { text = "Getting the title ready\u2026 (only the first start takes this long)"; setTextColor(0xB0FFFFFF.toInt()); textSize = 15f; gravity = android.view.Gravity.CENTER; visibility = View.GONE }
            addContentView(note, android.view.ViewGroup.LayoutParams(-1, -1)); note.postDelayed({ note.visibility = View.VISIBLE }, 2500)
            val h = android.os.Handler(android.os.Looper.getMainLooper())
            h.postDelayed(object : Runnable { override fun run() { if (Port.bootOver()) { (cover.parent as? android.view.ViewGroup)?.let { it.removeView(cover); it.removeView(note) }; bootOver?.invoke() } else h.postDelayed(this, 50) } }, 50)
        }
        // TEST ONLY (--ez syncmark true, boot-rec.sh): a white flash 1.5 s after the start with its clock time in the log: the mark that
        // lines a screen recording up with the sound recorded in the same run (OASIS_AUDIO_REC). Says nothing to the game.
        if (intent.getBooleanExtra("syncmark", false)) {
            val m = View(this); m.setBackgroundColor(-1); m.visibility = View.GONE
            addContentView(m, android.view.ViewGroup.LayoutParams(-1, -1))
            m.postDelayed({ m.visibility = View.VISIBLE; android.util.Log.i("OASiSMARK", "on " + System.currentTimeMillis()); m.postDelayed({ m.visibility = View.GONE }, 250) }, 1500)
        }
        @Suppress("DEPRECATION")
        view.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        Port.mute(intent.getBooleanExtra("mute", false) || Settings.get(this, "sound") == 1)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) {}
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        Port.surface(holder.surface, width, height)
        // THE GAME'S RATE, TOLD TO ANDROID. His screen is an adaptive one (dumpsys display, 2026-12-23: fps=120, vsync=240: it can show a
        // picture on any 4.17 ms tick), and with no rate given Android guessed one from our pictures' arrival and showed Azkaban's even 30
        // as 29/29/42 ms. This is the app's own surface hint (Surface.setFrameRate), not a phone setting. Test switch: --ef hz <rate>, 0 = none.
        val hz = intent.getFloatExtra("hz", if (Settings.get(this, "smooth") == 0) HZ_DEFAULT else 0f)   // only with Frame smoothing on
        if (hz > 0f) runCatching { holder.surface.setFrameRate(hz, android.view.Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE) }
        if (started) return
        started = true
        val dir = Settings.dir(this)   // inside the one app: its own folder
        // SAVES ARE NEVER LOST: a copy of the memory card before EVERY start, whoever starts the game (the launcher or a test over the
        // cable), and old quick saves trimmed. Until 2026-12-22 the launcher's PLAY did this; no backup folder existed on his phone by
        // then, so it is done here, where no start can go round it. A failed copy never stops the game from starting.
        try { Settings.backupCard(this); Settings.tidy(this) } catch (e: Exception) { Log.w("OASiS", "card backup failed: " + e) }
        val game = File(dir, "game").apply { mkdirs() }
        // The pre-launcher's choices (Settings.kt says where each one goes); a test started over the cable gets the defaults.
        // TEST / scene selector: --es scene 02 starts at the scene whose file in game\scenes begins with those digits (ffxmenu.cpp PS2_FFX_SCENE)
        // TEST ONLY (adb: --ez texdump true): the port writes every texture it draws as a .png into files\texdump (its own PS2_TEX_DUMP).
        // How the characters' face pictures for the pre-launcher's save list were found in his own disc's data, 2026-12-22.
        if (intent.getBooleanExtra("texdump", false)) Port.env("PS2_TEX_DUMP", java.io.File(Settings.dir(this), "texdump").path)
        // Azkaban on the PC (D:\\ratchet-port\\play-hp3.ps1) sets no extra switches beyond PS2_EE_LIVE; none are set here either.
        // TEST ONLY (adb: --es env "NAME=VALUE;NAME=VALUE"): switches of the runtime for one start, e.g. PS2_EE_LIVE_VERBOSE=1.
        Settings.blankCard(this)
        // HIDDEN BOOT + TITLE STATE (his word 2026-12-25: the launcher plays the boot logos, "dont need to see the boot loader twice").
        // First start: the game really boots (every step, the card check too), fast-forwarded behind the black cover with no sound, the
        // pad presses below skipping its films, and is shown at its title frame; there the port writes a state file (main.cpp's own
        // --save-state frame:file). Next starts load that state (--load-state): the title is up at once. The state is used ONLY while the
        // memory card file is byte for byte what it was when the state was made and the app has not been updated: the state holds whatever
        // the game read from the card while booting, so with a changed card it would work from old card data (saves at risk). Any
        // difference = a real hidden boot again, which makes a new state. Not on Continue. TEST: --ez plainboot true = the plain boot.
        // MEASURED: PC run ref-tak-c (2026-12-23): Loading until frame 2230, the title with Press START at 2300
        val titleFrame = 2300
        val fresh = !intent.getBooleanExtra("continue", false) && !intent.getBooleanExtra("plainboot", false)
        val titleState = java.io.File(Settings.dir(this), "launcher/title.state"); val titleStamp = java.io.File(Settings.dir(this), "launcher/title.stamp")
        // No card file yet (new install; Tak 2026-12-23): hash of nothing, so a title state is still made; it is remade once a card exists.
        // (Tak 2026-12-23: the "freeze at the title" first blamed on this state save was the pacing clock, fixed in android_window.cpp.)
        val stamp = if (!fresh) "" else try {
            val md = java.security.MessageDigest.getInstance("MD5"); if (Settings.card(this).isFile) Settings.card(this).inputStream().use { s -> val b = ByteArray(1 shl 16); while (true) { val n = s.read(b); if (n < 0) break; md.update(b, 0, n) } }
            md.digest().joinToString("") { "%02x".format(it) } + ":" + packageManager.getPackageInfo(packageName, 0).lastUpdateTime + ":" + titleFrame
        } catch (e: Exception) { "" }
        val useState = fresh && stamp.isNotEmpty() && titleState.exists() && (try { titleStamp.readText() } catch (e: Exception) { "" }) == stamp
        if (fresh && !useState) {
            titleStamp.delete(); titleState.delete(); titleState.parentFile?.mkdirs()
            Port.env("OASIS_BOOT_HIDE", "$titleFrame")
            if (stamp.isNotEmpty()) bootOver = {   // the state is written by the game thread a moment after the title frame: wait for the file, then stamp it
                val h = android.os.Handler(android.os.Looper.getMainLooper()); var tries = 0
                h.postDelayed(object : Runnable { override fun run() { if (titleState.exists()) titleStamp.writeText(stamp) else if (++tries < 100) h.postDelayed(this, 200) } }, 500)
            }
        }
        Log.i("OASiSMARK", "start: " + (if (useState) "from the title state" else if (fresh) "hidden boot, making a title state" else "plain"))
        val args = Settings.apply(this, arrayListOf("--disc", Settings.disc(this).path, "--window", "--game-dir", game.path,
            "--memcard", Settings.card(this).path)).also { if (intent.getBooleanExtra("continue", false)) { it.add("--load-state"); it.add(intent.getStringExtra("state") ?: "newest") } else if (useState) { it.add("--load-state"); it.add(titleState.path) } else if (fresh && stamp.isNotEmpty()) { it.add("--save-state"); it.add("$titleFrame:" + titleState.path) } }.toTypedArray()
        // TAK, VU1 HAND-OVERS TRUSTED AT ONCE (2026-12-23). Measured on his phone, same spot in play (first area, standing), rested, back to back:
        // default 16.5 pictures/s with thread "ps2 vu1" at 100% (gaps 58-66 ms); with this 30.3/s, every gap 33 ms (the game's own 30), same
        // picture (shots\tak\ctA-1 / ctB-1). Why: the runtime checks each place where compiled VU1 code hands over against its interpreter
        // and keeps a place that differs interpreted; a PC count run showed 3.4 billion interpreted instructions in 6000 frames from those
        // places (tak-vu3-result.txt). 0 = no checks. Our choice for this game; a test's own env below still wins. If a picture fault is
        // ever traced to VU1, take this line out first.
        Port.env("PS2_VU_CONT_TRUST", "0")
        // one-run test switches (--es env "A=1;B=2"): applied AFTER the saved settings so a test wins over them and never changes them
        intent.getStringExtra("env")?.split(';')?.forEach { kv -> val i = kv.indexOf('='); if (i > 0) Port.env(kv.substring(0, i), kv.substring(i + 1)) }
        Thread({ Log.i("OASiSTAK", "port ended with " + Port.run(args)) }, "tak-port").start()
    }

    // PS2 pad bits as the port's window code names them (host/window.cpp enum Button): Select 0, L3 1, R3 2, Start 3, Up 4, Right 5,
    // Down 6, Left 7, L2 8, R2 9, L1 10, R1 11, Triangle 12, Circle 13, Cross 14, Square 15. Xbox layout by position.
    private fun bit(key: Int): Int = when (key) {
        KeyEvent.KEYCODE_BUTTON_SELECT -> 0; KeyEvent.KEYCODE_BUTTON_THUMBL -> 1; KeyEvent.KEYCODE_BUTTON_THUMBR -> 2; KeyEvent.KEYCODE_BUTTON_START -> 3
        KeyEvent.KEYCODE_DPAD_UP -> 4; KeyEvent.KEYCODE_DPAD_RIGHT -> 5; KeyEvent.KEYCODE_DPAD_DOWN -> 6; KeyEvent.KEYCODE_DPAD_LEFT -> 7
        KeyEvent.KEYCODE_BUTTON_L2 -> 8; KeyEvent.KEYCODE_BUTTON_R2 -> 9; KeyEvent.KEYCODE_BUTTON_L1 -> 10; KeyEvent.KEYCODE_BUTTON_R1 -> 11
        KeyEvent.KEYCODE_BUTTON_Y -> 12; KeyEvent.KEYCODE_BUTTON_B -> 13; KeyEvent.KEYCODE_BUTTON_A -> 14; KeyEvent.KEYCODE_BUTTON_X -> 15
        else -> -1
    }

    // Buttons that arrive as keys and those that arrive as axes (D-pad hat, triggers) are kept apart, so one never wipes the other.
    private var keys = 0; private var moved = 0; private var comboDown = false
    private var bootOver: (() -> Unit)? = null   // set in onCreate when this start makes a title state
    private var skipping = false; private var startDown = false; private var lastButtons = 0
    private val skipAt = android.os.Handler(android.os.Looper.getMainLooper())
    private val skipOn = Runnable { if (startDown) { skipping = true; Port.skip(true); skipAt.postDelayed({ if (skipping) { skipping = false; Port.skip(false) } }, 600_000) } }
    private var pad: TouchPad? = null; private var touch = 0
    private fun send() {
        buttons = keys or moved or touch
        // OUR OWN SHORTCUT: View (Select) + pressing the right stick = SAVE THIS MOMENT (the port's quick save). Our choice of pair (the same as the FFX app, so his hands know it); whether Deadlocked uses that pair is to be checked in play.
        val combo = buttons and 0b101 == 0b101
        if (combo && !comboDown) Port.quickSave()
        comboDown = combo
        // SCENE SKIP, FIRST VERSION (his word 2026-12-22: "a kh2 style cutscene skip built in by pausing ... for each port"): HOLD START for
        // 0.8 s (OUR choice of time: longer than a tap that pauses) and the port fast-forwards; ANY new press, or 10 minutes, ends it. START
        // still reaches the game as always. No game memory is read or written: the scene runs to its own end, only faster. The game's own
        // "Skip scene?" box on the pause (as KH2 and the Steam KH1 show it) needs each game's scene state found first: not built yet.
        val start = buttons and 0b1000 != 0
        if (skipping && (buttons and lastButtons.inv()) != 0) { skipping = false; Port.skip(false) }
        // SWITCHED OFF for play on his word the same day ("i want that not speed up"): only a test started with --ez testskip true has it.
        if (start && !startDown && intent.getBooleanExtra("testskip", false)) skipAt.postDelayed(skipOn, 800)
        if (!start && startDown) skipAt.removeCallbacks(skipOn)
        startDown = start; lastButtons = buttons
        Port.pad(buttons, axes)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        // TEST ONLY (started with --ez teststick true): adb cannot send stick positions, so six spare gamepad keys stand for a held stick:
        // BUTTON_1/2 = right stick left/right (camera), BUTTON_3/4 = right stick up/down, BUTTON_5/6 = left stick forward/back.
        // TEST ONLY too: BUTTON_7 (key 194) = a quick save of the exact moment, so a test can pull the game's memory off the phone and read it.
        if (intent.getBooleanExtra("teststick", false) && event.keyCode == KeyEvent.KEYCODE_BUTTON_7) {
            if (event.action == KeyEvent.ACTION_DOWN) Port.quickSave(); return true
        }
        if (intent.getBooleanExtra("teststick", false) && event.keyCode in KeyEvent.KEYCODE_BUTTON_1..KeyEvent.KEYCODE_BUTTON_6) {
            val v = if (event.action == KeyEvent.ACTION_DOWN) (if (event.keyCode % 2 == KeyEvent.KEYCODE_BUTTON_1 % 2) 0 else 255) else 128
            val shift = when (event.keyCode) { KeyEvent.KEYCODE_BUTTON_1, KeyEvent.KEYCODE_BUTTON_2 -> 0; KeyEvent.KEYCODE_BUTTON_3, KeyEvent.KEYCODE_BUTTON_4 -> 8; else -> 24 }
            axes = (axes and (0xFF shl shift).inv()) or (v shl shift)
            send(); return true
        }
        val b = bit(event.keyCode)
        if (b < 0 || event.source and (InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_DPAD or InputDevice.SOURCE_JOYSTICK) == 0)
            return super.dispatchKeyEvent(event)
        pad?.padUsed()
        keys = if (event.action == KeyEvent.ACTION_DOWN) keys or (1 shl b) else keys and (1 shl b).inv()
        send()
        return true
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.source and InputDevice.SOURCE_JOYSTICK == 0 || event.action != MotionEvent.ACTION_MOVE) return super.dispatchGenericMotionEvent(event)
        if (listOf(MotionEvent.AXIS_X, MotionEvent.AXIS_Y, MotionEvent.AXIS_Z, MotionEvent.AXIS_RZ, MotionEvent.AXIS_HAT_X, MotionEvent.AXIS_HAT_Y).any { kotlin.math.abs(event.getAxisValue(it)) > 0.5f }) pad?.padUsed()
        fun byte(v: Float) = ((v.coerceIn(-1f, 1f) * 127f).toInt() + 128).coerceIn(0, 255)
        val rx = byte(event.getAxisValue(MotionEvent.AXIS_Z)); val ry = byte(event.getAxisValue(MotionEvent.AXIS_RZ))
        val lx = byte(event.getAxisValue(MotionEvent.AXIS_X)); val ly = byte(event.getAxisValue(MotionEvent.AXIS_Y))
        axes = rx or (ry shl 8) or (lx shl 16) or (ly shl 24)
        // the D-pad of most pads arrives as a hat axis, not as keys
        val hx = event.getAxisValue(MotionEvent.AXIS_HAT_X); val hy = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
        var m = 0
        if (hy < -0.5f) m = m or (1 shl 4); if (hx > 0.5f) m = m or (1 shl 5)
        if (hy > 0.5f) m = m or (1 shl 6); if (hx < -0.5f) m = m or (1 shl 7)
        // the triggers of an Xbox pad arrive as axes too (LTRIGGER or BRAKE, RTRIGGER or GAS), not as L2/R2 keys
        if (maxOf(event.getAxisValue(MotionEvent.AXIS_LTRIGGER), event.getAxisValue(MotionEvent.AXIS_BRAKE)) > 0.3f) m = m or (1 shl 8)
        if (maxOf(event.getAxisValue(MotionEvent.AXIS_RTRIGGER), event.getAxisValue(MotionEvent.AXIS_GAS)) > 0.3f) m = m or (1 shl 9)
        moved = m
        send()
        return true
    }
}
