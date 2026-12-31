package com.oasis.ffx

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.graphics.RectF
import android.widget.TextView
import java.io.File

/**
 * FF7's own menu lettering and pointing hand, from HIS copy of FF7 (files\ff7-ui on the phone; never inside this app).
 * font.png = the game's hi-res US font: its two 256x256 halves (usfont_a_h, usfont_b_h in menu_us.lgp) side by side, 24x24 cells,
 * 21 per row, first cell the space (measured from the pictures' ink columns and rows); face white, shadow black, so a colour filter
 * tints the face. font-widths.txt = each cell's ink width, measured. hand.png = the cursor hand (btl_win_b_h, x 192..231, y 16..39).
 * When the files are not there every text falls back to Android's own font.
 */
object Ff7 {
    var font: Bitmap? = null; var hand: Bitmap? = null
    var widths = IntArray(0)
    const val CELL = 24; const val PER_ROW = 21
    // The gap after a letter and the width of a space are OURS (1 px and 7 px at the font's own size): the game's real spacing table
    // is in its program, not read yet.
    const val GAP = 1; const val SPACE = 7

    fun load(c: Context) {
        if (font != null) return
        val dir = File(Settings.dir(c), "ff7-ui")
        val opts = BitmapFactory.Options().apply { inScaled = false }
        try {
            val f = BitmapFactory.decodeFile(File(dir, "font.png").path, opts) ?: return
            widths = File(dir, "font-widths.txt").readText().trim().split(" ").map { it.toInt() }.toIntArray()
            hand = BitmapFactory.decodeFile(File(dir, "hand.png").path, opts)
            font = f
        } catch (e: Exception) { font = null }
    }

    /** Letters the font sheet does not have, in the sheet's own letters. */
    fun plain(s: String) = s.replace("›", ">").replace("·", "-").replace("—", "-").replace("✕", "X").replace("○", "O").replace("□", "[]").replace("△", "^").replace("☛", "")

    fun advance(ch: Char): Int { val g = ch.code - 0x20; return if (g <= 0 || g >= widths.size) SPACE else widths[g] + GAP }
}

/** A TextView that draws its text with FF7's font sheet when it is on the phone (word-wrapped), and as plain Android text when not. */
class Ff7Text(c: Context) : TextView(c) {
    private val paint = Paint()  // no smoothing: with it, enlarging pulled in specks of the neighbouring letters (seen in build 11's picture)
    private val src = Rect(); private val dst = RectF()
    private var lines: List<String> = emptyList()
    private val k get() = textSize / 17f   // the sheet's capital letters are 17 px tall in a 24 px cell (rows 3..19 of the cell)

    private fun wrap(s: String, max: Float): List<String> {
        val out = ArrayList<String>(); var line = StringBuilder(); var w = 0f
        for (word in s.split(" ")) {
            val ww = word.sumOf { Ff7.advance(it) } * k
            if (line.isNotEmpty() && w + Ff7.SPACE * k + ww > max) { out.add(line.toString()); line = StringBuilder(); w = 0f }
            if (line.isNotEmpty()) { line.append(' '); w += Ff7.SPACE * k }
            line.append(word); w += ww
        }
        out.add(line.toString()); return out
    }
    // TextView only asks for a new layout when ITS OWN text layout changes size; ours is separate (build 11: the help window stayed empty)
    override fun onTextChanged(t: CharSequence?, start: Int, before: Int, after: Int) { super.onTextChanged(t, start, before, after); requestLayout(); invalidate() }
    private fun width(s: String) = s.sumOf { Ff7.advance(it) } * k

    override fun onMeasure(wSpec: Int, hSpec: Int) {
        if (Ff7.font == null) { super.onMeasure(wSpec, hSpec); return }
        val s = Ff7.plain(text.toString())
        val room = if (MeasureSpec.getMode(wSpec) == MeasureSpec.UNSPECIFIED) Float.MAX_VALUE else (MeasureSpec.getSize(wSpec) - paddingLeft - paddingRight).toFloat()
        lines = wrap(s, room)
        val w = (lines.maxOf { width(it) } + paddingLeft + paddingRight).toInt() + 1
        val h = (lines.size * Ff7.CELL * k + paddingTop + paddingBottom).toInt()
        // (a height given from outside is kept: the help bar is a fixed two lines so the windows under it never move, his report 2026-12-22)
        setMeasuredDimension(if (MeasureSpec.getMode(wSpec) == MeasureSpec.EXACTLY) MeasureSpec.getSize(wSpec) else w,
            if (MeasureSpec.getMode(hSpec) == MeasureSpec.EXACTLY) MeasureSpec.getSize(hSpec) else h)
    }

    override fun onDraw(canvas: Canvas) {
        val f = Ff7.font; if (f == null) { super.onDraw(canvas); return }
        paint.colorFilter = PorterDuffColorFilter(currentTextColor, PorterDuff.Mode.MULTIPLY)  // white face takes the colour, black shadow stays
        paint.alpha = (alpha * 255).toInt().coerceIn(0, 255)
        var y = paddingTop.toFloat()
        for (line in lines) {
            var x = paddingLeft.toFloat()
            for (ch in line) {
                val g = ch.code - 0x20
                if (g > 0 && g < Ff7.widths.size) {
                    val cx = (g % Ff7.PER_ROW) * Ff7.CELL; val cy = (g / Ff7.PER_ROW) * Ff7.CELL
                    src.set(cx, cy, cx + Ff7.widths[g], cy + 22); dst.set(x, y, x + Ff7.widths[g] * k, y + 22 * k)  // 22 of the cell's 24 rows: a letter's ink band (measured); the last 2 showed specks
                    canvas.drawBitmap(f, src, dst, paint)
                }
                x += Ff7.advance(ch) * k
            }
            y += Ff7.CELL * k
        }
    }
}
