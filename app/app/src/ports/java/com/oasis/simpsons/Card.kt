package com.oasis.simpsons

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * READS a PS2 memory-card image (never writes one) for the launcher's LOAD and MEMORY CARD pages: the save folders on it, their files and
 * each save's own title. Copied from the FFX app's Card.kt, where the layout was CHECKED 2026-12-22 on the PC port's own card file
 * (superblock "Sony PS2 Memory Card Format ", u16 page length at 0x28, u16 pages per cluster at 0x2A, u32 clusters at 0x30, u32 first
 * allocatable cluster at 0x34, u32 root folder's cluster at 0x3C, 32 x u32 at 0x50 = the clusters listing the allocation table's
 * clusters; 16 spare bytes after each page when the file's size says so; allocation entry: top bit = in use, low 31 bits = next,
 * 0xFFFFFFFF = last; folder entry 512 bytes: u16 mode at 0 (0x8000 exists, 0x0020 folder), u32 length at 4, u32 first cluster at 0x10,
 * modified time at 0x18 (0, sec, min, hour, day, month, u16 year), name at 0x40).
 * The title: a save's icon.sys starts with "PS2D"; u16 at 6 = where the title's second line starts (bytes); the title itself is 68 bytes
 * of Shift-JIS at 0xC0 (the public description of the PS2 save icon file; shown as read, nothing made up when it is missing).
 */
class Card(file: File) {
    class Entry(val name: String, val folder: Boolean, val length: Int, val cluster: Int, val modified: String)

    private val d: ByteArray = try { file.readBytes() } catch (e: Exception) { ByteArray(0) }
    private val b = ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN)
    val ok = d.size > 0x200 && String(d, 0, 28, Charsets.US_ASCII) == "Sony PS2 Memory Card Format "
    private val page = if (ok) b.getShort(0x28).toInt() and 0xFFFF else 512
    private val perCluster = if (ok) b.getShort(0x2A).toInt() and 0xFFFF else 2
    private val first = if (ok) b.getInt(0x34) else 0
    private val root = if (ok) b.getInt(0x3C) else 0
    private val pages = if (ok) b.getInt(0x30).toLong() * perCluster else 0L
    private val raw = if (pages > 0 && d.size.toLong() == pages * (page + 16)) page + 16 else page
    private val clusterBytes = page * perCluster
    private val perTable = clusterBytes / 4

    private fun cluster(c: Int): ByteArray {
        val out = ByteArray(clusterBytes)
        for (i in 0 until perCluster) {
            val at = (c.toLong() * perCluster + i) * raw
            if (at < 0 || at + page > d.size) return out
            System.arraycopy(d, at.toInt(), out, i * page, page)
        }
        return out
    }
    private fun word(a: ByteArray, i: Int) = ByteBuffer.wrap(a).order(ByteOrder.LITTLE_ENDIAN).getInt(i * 4)
    private fun next(c: Int): Int {
        val list = c / perTable
        val table = word(cluster(b.getInt(0x50 + (list / perTable) * 4)), list % perTable)
        return word(cluster(table), c % perTable)
    }
    private fun read(start: Int, length: Int): ByteArray {
        if (length <= 0 || length > d.size) return ByteArray(0)
        val out = java.io.ByteArrayOutputStream()
        var c = start
        var guard = 0
        while (out.size() < length && guard++ < 20000) {
            out.write(cluster(first + c))
            val n = next(c)
            if (n == -1 || n >= 0) break   // 0xFFFFFFFF = last; top bit clear = not in use
            c = n and 0x7FFFFFFF
        }
        return out.toByteArray().copyOf(length)
    }
    private fun entries(start: Int, count: Int): List<Entry> {
        if (count <= 0 || count > 4096) return emptyList()   // (a damaged folder length never becomes a crash)
        val data = read(start, count * 512)
        val e = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        return (0 until count).mapNotNull { i ->
            val o = i * 512
            val mode = e.getShort(o).toInt() and 0xFFFF
            if (mode and 0x8000 == 0) return@mapNotNull null
            var end = 0
            while (end < 32 && data[o + 0x40 + end].toInt() != 0) end++
            val name = String(data, o + 0x40, end, Charsets.US_ASCII)
            fun u(k: Int) = data[o + 0x18 + k].toInt() and 0xFF
            val year = e.getShort(o + 0x1E).toInt() and 0xFFFF
            Entry(name, mode and 0x20 != 0, e.getInt(o + 4), e.getInt(o + 0x10), "%04d-%02d-%02d %02d:%02d".format(year, u(5), u(4), u(3), u(2)))
        }
    }

    /** The save folders on the card. */
    fun saves(): List<Entry> {
        if (!ok) return emptyList()
        val self = entries(root, 1).firstOrNull() ?: return emptyList()
        return entries(root, self.length).filter { it.folder && it.name != "." && it.name != ".." }
    }
    fun files(save: Entry): List<Entry> = entries(save.cluster, save.length).filter { !it.folder }

    /** The save's own title as its icon.sys gives it (two lines joined by a space), "" when there is none. */
    fun title(save: Entry): String = try {
        val f = files(save).firstOrNull { it.name.equals("icon.sys", true) }
        val a = if (f == null) ByteArray(0) else read(f.cluster, f.length)
        if (a.size < 0xC0 + 68 || String(a, 0, 4, Charsets.US_ASCII) != "PS2D") "" else {
            val br = (a[6].toInt() and 0xFF) or ((a[7].toInt() and 0xFF) shl 8)
            var end = 0
            while (end < 68 && a[0xC0 + end].toInt() != 0) end++
            fun text(from: Int, to: Int) = if (to > from) java.text.Normalizer.normalize(String(a, 0xC0 + from, to - from, java.nio.charset.Charset.forName("Shift_JIS")), java.text.Normalizer.Form.NFKC).trim() else ""
            if (br in 1 until end && br % 2 == 0) (text(0, br) + " " + text(br, end)).trim() else text(0, end)
        }
    } catch (e: Exception) { "" }
}
