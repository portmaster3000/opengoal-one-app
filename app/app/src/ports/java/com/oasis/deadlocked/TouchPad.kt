package com.oasis.deadlocked

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.view.*
import kotlin.math.*

/**
 * ON-SCREEN CONTROLS (ours, 2026-12-23). WHY: on his second phone, with no controller, no game could be got past its first question (Sly 3:
 * "create a save file? SQUARE yes / TRIANGLE no", seen on the S21 stand-in). A whole PS2 pad drawn faintly over the game. It shows only while
 * no controller is connected, goes away at the first press of one, and comes back at a touch. Sizes, places and colours are OUR choice.
 * Sticks: put a thumb down anywhere in the lower left (move) or lower right (camera) outside a button and drag; two quick taps = L3 / R3.
 * Button numbers are the port's own (host/window.cpp enum Button, as in GameActivity.bit).
 */
@SuppressLint("ViewConstructor")
class TouchPad(c: Context, private val out: (buttons: Int, axes: Int) -> Unit) : View(c) {
    private class B(val bit: Int, val name: String, val round: Boolean) { var x = 0f; var y = 0f; var w = 0f; var h = 0f
        fun hit(px: Float, py: Float, slack: Float) = abs(px - x) <= w / 2 + slack && abs(py - y) <= h / 2 + slack }
    private class Stick(val left: Boolean) { var id = -1; var ox = 0f; var oy = 0f; var dx = 0f; var dy = 0f; var hx = 0f; var hy = 0f; var lastTap = 0L; var click = false }
    private val bs = listOf(B(4, "u", false), B(5, "r", false), B(6, "d", false), B(7, "l", false), B(12, "\u25B3", true), B(13, "\u25CB", true), B(14, "\u2715", true), B(15, "\u25A1", true),
        B(10, "L1", false), B(8, "L2", false), B(11, "R1", false), B(9, "R2", false), B(0, "SELECT", false), B(3, "START", false))
    private val ls = Stick(true); private val rs = Stick(false)
    private val held = HashMap<Int, Int>()          // finger -> button bits it holds
    private var r = 1f; private var state = 0
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }

    /** A real controller is connected (not a virtual or keyboard device). */
    companion object { fun controller(): Boolean = InputDevice.getDeviceIds().any { val d = InputDevice.getDevice(it)
        d != null && !d.isVirtual && ((d.sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD) && ((d.sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) } }

    private var shown = !controller()
    fun padUsed() { if (shown) { shown = false; release(); invalidate() } }
    private fun release() { held.clear(); for (s in listOf(ls, rs)) { s.id = -1; s.dx = 0f; s.dy = 0f; s.click = false }; push() }
    override fun onWindowFocusChanged(on: Boolean) { super.onWindowFocusChanged(on); if (!on && shown) release() }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) = place()
    override fun onApplyWindowInsets(i: WindowInsets): WindowInsets { post { place(); invalidate() }; return super.onApplyWindowInsets(i) }
    private fun place() {
        val w = width.toFloat(); val h = height.toFloat(); if (w <= 0f) return
        r = h * 0.062f                                                    // a button's half size
        val cut = rootWindowInsets?.displayCutout
        val l = max((cut?.safeInsetLeft ?: 0).toFloat(), h * 0.05f); val e = w - max((cut?.safeInsetRight ?: 0).toFloat(), h * 0.05f)
        fun put(bit: Int, x: Float, y: Float, bw: Float, bh: Float) { bs.first { it.bit == bit }.let { it.x = x; it.y = y; it.w = bw; it.h = bh } }
        val dx = l + r * 3.1f; val y = h * 0.50f; val g = r * 1.95f
        put(4, dx, y - g, r * 2, r * 2); put(6, dx, y + g, r * 2, r * 2); put(7, dx - g, y, r * 2, r * 2); put(5, dx + g, y, r * 2, r * 2)
        val fx = e - r * 3.1f
        put(12, fx, y - g, r * 2, r * 2); put(14, fx, y + g, r * 2, r * 2); put(15, fx - g, y, r * 2, r * 2); put(13, fx + g, y, r * 2, r * 2)
        val ty = h * 0.05f + r * 0.8f
        put(8, l + r * 1.6f, ty, r * 3.1f, r * 1.6f); put(10, l + r * 5.1f, ty, r * 3.1f, r * 1.6f)
        put(9, e - r * 1.6f, ty, r * 3.1f, r * 1.6f); put(11, e - r * 5.1f, ty, r * 3.1f, r * 1.6f)
        put(0, w / 2 - r * 2.2f, h - r * 1.1f, r * 3.6f, r * 1.3f); put(3, w / 2 + r * 2.2f, h - r * 1.1f, r * 3.6f, r * 1.3f)
        ls.hx = l + r * 7.2f; ls.hy = h * 0.80f; rs.hx = e - r * 7.2f; rs.hy = h * 0.80f
    }

    private fun bitsAt(x: Float, y: Float): Int { var m = 0; for (b in bs) if (b.hit(x, y, r * 0.28f)) m = m or (1 shl b.bit); return m }   // the slack lets one thumb hold two neighbours (up + right)
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.source and InputDevice.SOURCE_TOUCHSCREEN != InputDevice.SOURCE_TOUCHSCREEN) return false
        if (!shown) { if (e.actionMasked == MotionEvent.ACTION_DOWN) { shown = true; invalidate() }; return true }
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = e.actionIndex; val id = e.getPointerId(i); val x = e.getX(i); val y = e.getY(i); val m = bitsAt(x, y)
                if (m != 0) { held[id] = m; performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
                else if (y > height * 0.25f) { val s = if (x < width / 2) ls else rs
                    if (s.id < 0) { s.id = id; s.ox = x; s.oy = y; s.dx = 0f; s.dy = 0f; s.click = e.eventTime - s.lastTap < 300; s.lastTap = e.eventTime } }
            }
            MotionEvent.ACTION_MOVE -> for (i in 0 until e.pointerCount) { val id = e.getPointerId(i); val x = e.getX(i); val y = e.getY(i)
                val s = if (id == ls.id) ls else if (id == rs.id) rs else null
                if (s != null) { val reach = r * 1.9f; var dx = (x - s.ox) / reach; var dy = (y - s.oy) / reach; val n = hypot(dx, dy); if (n > 1f) { dx /= n; dy /= n }; s.dx = dx; s.dy = dy }
                else if (id in held) { val m = bitsAt(x, y); if (m != 0) held[id] = m } }   // a thumb may roll from one button to the next
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> { val id = e.getPointerId(e.actionIndex); held.remove(id)
                for (s in listOf(ls, rs)) if (s.id == id) { s.id = -1; s.dx = 0f; s.dy = 0f; s.click = false } }
            MotionEvent.ACTION_CANCEL -> release()
        }
        push(); invalidate(); return true
    }
    private fun push() {
        var m = 0; for (v in held.values) m = m or v
        if (ls.click) m = m or (1 shl 1); if (rs.click) m = m or (1 shl 2)
        state = m; fun b(v: Float) = ((v * 127f).toInt() + 128).coerceIn(0, 255)
        out(m, b(rs.dx) or (b(rs.dy) shl 8) or (b(ls.dx) shl 16) or (b(ls.dy) shl 24))
    }

    override fun onDraw(c: Canvas) {
        if (!shown) return
        line.strokeWidth = r * 0.09f
        for (b in bs) { val on = state and (1 shl b.bit) != 0
            fill.color = if (on) 0x66FFFFFF else 0x30000000; line.color = if (on) 0xD0FFFFFF.toInt() else 0x70FFFFFF
            if (b.round) { c.drawCircle(b.x, b.y, r, fill); c.drawCircle(b.x, b.y, r, line) }
            else { val q = RectF(b.x - b.w / 2, b.y - b.h / 2, b.x + b.w / 2, b.y + b.h / 2); c.drawRoundRect(q, r * 0.4f, r * 0.4f, fill); c.drawRoundRect(q, r * 0.4f, r * 0.4f, line) }
            if (b.name.length == 1 && b.name[0] in "udlr") { val p = Path(); val s = r * 0.5f; p.moveTo(0f, -s); p.lineTo(s, s * 0.7f); p.lineTo(-s, s * 0.7f); p.close()
                c.save(); c.translate(b.x, b.y); c.rotate(when (b.name) { "r" -> 90f; "d" -> 180f; "l" -> 270f; else -> 0f }); fill.color = 0x90FFFFFF.toInt(); c.drawPath(p, fill); c.restore() }
            else { txt.textSize = if (b.round) r * 1.15f else r * 0.72f; txt.color = 0xB0FFFFFF.toInt(); c.drawText(b.name, b.x, b.y - (txt.ascent() + txt.descent()) / 2, txt) } }
        for (s in listOf(ls, rs)) { val x = if (s.id >= 0) s.ox else s.hx; val y = if (s.id >= 0) s.oy else s.hy; val on = s.id >= 0
            line.color = if (on) 0xA0FFFFFF.toInt() else 0x50FFFFFF; c.drawCircle(x, y, r * 1.9f, line)
            fill.color = if (s.click) 0xA0FFFFFF.toInt() else if (on) 0x70FFFFFF else 0x30FFFFFF; c.drawCircle(x + s.dx * r * 1.9f, y + s.dy * r * 1.9f, r * 0.9f, fill) }
    }
}
