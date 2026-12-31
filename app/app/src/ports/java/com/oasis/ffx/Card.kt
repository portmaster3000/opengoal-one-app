package com.oasis.ffx

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * READS a PS2 memory-card image (never writes one): lists the save folders on it and copies a save out as plain files, so saves are
 * ordinary files a person or an editor can see. The game itself still saves to the card as it always did.
 *
 * The layout, as the public descriptions of the PS2 card file system give it, CHECKED 2026-12-22 on the PC port's own card file
 * (games\ffx\ffx.ps2, 8,650,752 bytes): it listed BASLUS-20312FF090600 with 01090600.ico (33,688), icon.sys (964) and the save
 * itself (25,848 bytes).
 *  superblock (page 0): "Sony PS2 Memory Card Format " at 0; u16 page length at 0x28 (512), u16 pages per cluster at 0x2A (2);
 *  u32 first allocatable cluster at 0x34 (41), u32 root folder's cluster at 0x3C (0, relative to that); 32 x u32 at 0x50 = the clusters
 *  that hold the list of clusters that hold the allocation table.
 *  In the file every page is followed by 16 spare bytes (error-correcting codes): 16,384 pages x 528 = 8,650,752.
 *  allocation table entry (u32): top bit set = in use, low 31 bits = next cluster, 0xFFFFFFFF = last one.
 *  folder entry (512 bytes): u16 mode at 0 (0x8000 exists, 0x0020 folder), u32 length at 4 (bytes; for a folder: entries),
 *  u32 first cluster at 0x10, modified time at 0x18 (0, sec, min, hour, day, month, u16 year), name at 0x40 (32 bytes).
 */
class Card(file: File) {
    class Entry(val name: String, val folder: Boolean, val length: Int, val cluster: Int, val modified: String)

    private val d: ByteArray = file.readBytes()
    private val b = ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN)
    val ok = d.size > 0x200 && String(d, 0, 28, Charsets.US_ASCII) == "Sony PS2 Memory Card Format "
    private val page = if (ok) b.getShort(0x28).toInt() and 0xFFFF else 512
    private val perCluster = if (ok) b.getShort(0x2A).toInt() and 0xFFFF else 2
    private val first = if (ok) b.getInt(0x34) else 0
    private val root = if (ok) b.getInt(0x3C) else 0
    // 16 spare bytes after each page when the file's size says so: the card's own count of clusters (u32 at 0x30, 8192) x pages per
    // cluster = 16,384 pages; 8,650,752 / 16,384 = 528. (My first rule here, "divides by 528 and not by 512", was WRONG: 8,650,752 divides
    // by both, the launcher crashed on the SAVES page with it, 2026-12-22 01:29.)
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

    /** The save folders on the card (FFX's are named BASLUS-20312...). */
    fun saves(): List<Entry> {
        if (!ok) return emptyList()
        val self = entries(root, 1).firstOrNull() ?: return emptyList()
        return entries(root, self.length).filter { it.folder && it.name != "." && it.name != ".." }
    }
    fun files(save: Entry): List<Entry> = entries(save.cluster, save.length).filter { !it.folder }

    /** What the pre-launcher shows of one save: who is in the party (in the menu's order; the first three fight), play time, gil. */
    class Info(val party: List<Int>, val seconds: Int, val gil: Int, val place: String? = null)

    companion object {
        /**
         * The same from a QUICK SAVE (a save state of the port), read only. The file opens "PS2STATE", u32 version (10), then the "ee"
         * part; the game's memory address A sits at file 0x5C4 + A. Checked 2026-12-22 on the four scene states of the PC version:
         * gil (0x31A028) reads 300, 300, 300 and 94011 (Macalania: what FFX's own menu showed there), party (0x31A038) reads
         * 0,1,4 / 0,1,4 / 0,2 / 0,2,1,3,6,5,4. Another version of the state file, or a party list that is not character numbers,
         * gives null (no faces) and never a wrong picture.
         *  - PLAY TIME: u32 seconds at memory 0x31639C. The PC card's Baaj save holds 1868 there (file 0xFC) and in its header, and the
         *    game's load list shows 0:31; the Macalania state holds 115767 = 32:09 and FFX's own menu there shows 32:09.
         *  - PLACE: u16 at memory 0x3162EE, a number into the game's own list of place names. The four scene states read 340, 332,
         *    332, 199 = "Zanarkand Stadium", "Zanarkand - Overpass" (twice), "Macalania Woods - Campsite" (what FFX's menu shows
         *    there); the Baaj save reads 12 = "Ruins - Hall" (what the load list shows). The list itself sits in the state's memory
         *    from 0xA6CD04 (same address in all four states): for each number a long and a short name, each ended by a 0 byte, in
         *    FFX's own letters (0x30.. digits, 0x50.. A-Z, 0x70.. a-z, 0x3A space, 0x47 dash, 0x48 full stop, 0x41 apostrophe: read off
         *    the list's own entries). It opens "None", "None": if it does not, or a letter is not one of those, there is no place name.
         *    So the name shown is the game's own text out of the save itself; none of it is in this app.
         */
        fun state(f: java.io.File): Info? = try {
            java.io.RandomAccessFile(f, "r").use { r ->
                val head = ByteArray(12); r.readFully(head)
                val b = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN)
                if (String(head, 0, 8, Charsets.US_ASCII) != "PS2STATE" || b.getInt(8) != 10 || r.length() < 0x5C4L + 0x31A038 + 20) null
                else {
                    val g = ByteArray(4); r.seek(0x5C4L + 0x31A028); r.readFully(g)
                    val p = ByteArray(20); r.seek(0x5C4L + 0x31A038); r.readFully(p)
                    val all = p.map { it.toInt() and 0xFF }
                    val party = all.filter { it != 0xFF }
                    // (FFX has 18 character numbers, 0..17: seven party members, Seymour, the aeons)
                    if (party.isEmpty() || party.any { it > 17 }) null else {
                        val t = ByteArray(4); r.seek(0x5C4L + 0x31639C); r.readFully(t)
                        val w = ByteArray(2); r.seek(0x5C4L + 0x3162EE); r.readFully(w)
                        val place = (w[0].toInt() and 0xFF) or ((w[1].toInt() and 0xFF) shl 8)
                        Info(party, ByteBuffer.wrap(t).order(ByteOrder.LITTLE_ENDIAN).getInt(), ByteBuffer.wrap(g).order(ByteOrder.LITTLE_ENDIAN).getInt(), placeName(r, place))
                    }
                }
            }
        } catch (e: Exception) { null }

        /** The long name of place `n` from the list in the state's own memory (see above); null when anything is not as expected. */
        private fun placeName(r: java.io.RandomAccessFile, n: Int): String? {
            val at = 0x5C4L + 0xA6CD04
            if (n <= 0 || r.length() < at + 0x8000) return null
            val b = ByteArray(0x8000); r.seek(at); r.readFully(b)
            val none = byteArrayOf(0x5D, 0x7E, 0x7D, 0x74, 0, 0x5D, 0x7E, 0x7D, 0x74, 0)      // "None", "None"
            if (!b.copyOf(none.size).contentEquals(none)) return null
            var i = 0; var k = 0
            while (k < 2 * n) { while (i < b.size && b[i].toInt() != 0) i++; i++; k++; if (i >= b.size) return null }
            val out = StringBuilder()
            while (i < b.size && b[i].toInt() != 0) {
                val x = b[i].toInt() and 0xFF
                out.append(when (x) { in 0x30..0x39 -> '0' + (x - 0x30); in 0x50..0x69 -> 'A' + (x - 0x50); in 0x70..0x89 -> 'a' + (x - 0x70)
                    0x3A -> ' '; 0x47 -> '-'; 0x48 -> '.'; 0x41 -> '\''; else -> return null })
                i++
            }
            return if (i < b.size && out.isNotEmpty() && out.length <= 40) out.toString() else null
        }
    }

    /**
     * Reads it from the save file itself (the file named like its folder). Where each thing is, and how that was established 2026-12-22:
     *  - the file is a 0x40-byte header, then the game's save block as it sits in memory from 0x3162E0: the gil (300) of the PC card's
     *    Baaj save is at file 0x3D88, and gil is at 0x31A028 in memory (0x31A028 - 0x3162E0 + 0x40 = 0x3D88);
     *  - header: u32 play time in seconds at 0x10 (0x74C = 1868 s; the game's load list shows 0:31), u32 gil at 0x14 (300);
     *  - party list: 20 bytes at memory 0x31A038 = file 0x3D98, one character number each, 0xFF = nobody. In the Macalania scene's memory
     *    it reads 0,2,1,3,6,5,4 and FFX's menu there lists Tidus, Auron, Yuna, Kimahri, Rikku, Lulu, Wakka: numbers are
     *    0 Tidus 1 Yuna 2 Auron 3 Kimahri 4 Wakka 5 Lulu 6 Rikku, the same order as the game's own face sheet. Baaj: 0 alone (Tidus).
     */
    fun info(save: Entry): Info? {
        val f = files(save).firstOrNull { it.name == save.name } ?: return null
        val s = read(f.cluster, f.length)
        if (s.size < 0x3D98 + 20) return null
        val h = ByteBuffer.wrap(s).order(ByteOrder.LITTLE_ENDIAN)
        val party = (0 until 20).map { s[0x3D98 + it].toInt() and 0xFF }.filter { it != 0xFF }
        return Info(party, h.getInt(0x10), h.getInt(0x14))
    }

    /** Copies one save folder out as plain files into [into]/<its name>/ with a note beside them. Returns how many files. */
    fun export(save: Entry, into: File): Int {
        val dir = File(into, save.name).apply { mkdirs() }
        val list = files(save)
        for (f in list) {
            val tmp = File(dir, f.name + ".tmp")
            tmp.writeBytes(read(f.cluster, f.length))
            tmp.renameTo(File(dir, f.name))   // (written whole under another name first: a stop mid-write never leaves half a file)
        }
        File(dir, "about.txt").writeText("Copied from the memory card image.\nSave folder: ${save.name}\nLast saved: ${save.modified}\n" +
            list.joinToString("") { "${it.name}  ${it.length} bytes\n" } + "The file named like the folder is the save itself; the others are its icon on the PS2's card screen.\n")
        return list.size
    }
}
