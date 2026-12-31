package com.oasis.simpsons

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.JavascriptInterface
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipInputStream

/**
 * THE MOD MANAGER (his "Skyrim-style" mods): the launcher's side of the folder the engine reads. The page is assets/mods.js.
 * The seven sister apps share the launcher, so the PACKAGE LINE is the only app-specific thing here: copy the file and change it.
 *
 * The engine's rules, which this must agree with: <game dir>/mods/<folder>/mod.json makes a folder one mod; its files/<disc path>
 * replace the disc's; a file "off" beside mod.json switches it off; mods/all-off switches every mod off; mods/order.txt lists
 * folders, the LOWER one winning, and mods not in it come after, by name. Saves, the pack folder and the disc are never touched.
 */
object Mods {
    private const val PICK = 0x4D0D
    // Room left on the phone after an install, so a big mod cannot leave no space for the game's saves. 256 MB is OUR choice
    // (a quick save here is about 44 MB, and five are kept).
    private const val KEEP_FREE = 256L * 1024 * 1024
    private const val MAX_ENTRIES = 50000   // a zip of millions of empty files costs no bytes but fills the file system
    @Volatile private var busy = false
    // Kept here, not in the page: Android may rebuild the launcher while the file picker is in front.
    @Volatile private var note = ""

    /** The engine's game folder: the same one GameActivity passes as --game-dir. */
    fun gameDir(c: Context) = File(Settings.dir(c), "game")
    private fun modsDir(c: Context) = File(gameDir(c), "mods")

    private fun isMod(f: File) = f.isDirectory && File(f, "mod.json").isFile

    /** Folder names in the order the engine loads them. */
    private fun order(c: Context): List<String> {
        val have = (modsDir(c).listFiles() ?: emptyArray()).filter { isMod(it) }.map { it.name }.sorted()
        val listed = try { File(modsDir(c), "order.txt").readLines().map { it.trim().removePrefix("\uFEFF") } } catch (e: Exception) { emptyList() }
        val first = listed.filter { it in have }.distinct()
        return first + have.filter { it !in first }
    }
    // Written beside and renamed, so a phone that dies mid-write cannot leave half a load order.
    private fun writeOrder(c: Context, names: List<String>) {
        val n = File(modsDir(c), "order.txt.new"); n.writeText(names.joinToString("") { it + "\n" })
        if (!n.renameTo(File(modsDir(c), "order.txt"))) throw Exception("Could not save the load order.")
    }

    /** A name from the page must be one mod folder directly in mods/, never a path. */
    private fun mod(c: Context, id: String): File {
        val f = File(modsDir(c), id)
        if (id != f.name || id == "." || id == ".." || !isMod(f)) throw Exception("That mod is not there any more.")
        return f
    }

    /** The mod's replaced disc files: path in lower case (the disc does not tell capitals apart) to size. */
    private fun files(m: File): Map<String, Long> {
        val root = File(m, "files")
        return root.walkTopDown().filter { it.isFile }.associate { it.relativeTo(root).path.lowercase() to it.length() }
    }

    /** mod.json is written by strangers: any field may be missing, huge or broken. Then the folder name stands. */
    private fun about(m: File): JSONObject = try {
        val f = File(m, "mod.json"); if (f.length() > 65536) JSONObject() else JSONObject(f.readText().removePrefix("\uFEFF"))
    } catch (e: Exception) { JSONObject() }
    private fun field(j: JSONObject, k: String, max: Int): String = (j.opt(k)?.takeIf { it is String || it is Number }?.toString() ?: "").trim().take(max)

    private fun list(c: Context): JSONObject {
        val dir = modsDir(c).apply { mkdirs() }
        val names = order(c)
        val allOn = !File(dir, "all-off").exists()
        val on = names.associateWith { !File(dir, "$it/off").exists() }
        val files = names.associateWith { files(File(dir, it)) }
        val info = names.associateWith { about(File(dir, it)) }
        fun title(n: String) = field(info[n]!!, "name", 60).ifEmpty { n }
        val arr = JSONArray()
        names.forEachIndexed { i, n ->
            val clash = JSONArray()
            if (allOn && on[n] == true) names.forEachIndexed { k, other ->
                if (other != n && on[other] == true) {
                    val same = files[n]!!.keys.count { it in files[other]!! }
                    if (same > 0) clash.put(JSONObject().put("name", title(other)).put("files", same).put("winner", title(if (k > i) other else n)).put("wins", i > k))
                }
            }
            arr.put(JSONObject().put("id", n).put("name", title(n)).put("author", field(info[n]!!, "author", 40)).put("version", field(info[n]!!, "version", 20))
                .put("about", field(info[n]!!, "about", 400)).put("on", on[n]).put("files", files[n]!!.size).put("kb", (files[n]!!.values.sum() + 1023) / 1024).put("conflicts", clash))
        }
        val loose = (dir.listFiles() ?: emptyArray()).filter { !isMod(it) && it.name != "order.txt" && it.name != "all-off" }.sumOf { e -> e.walkTopDown().count { it.isFile } }
        return JSONObject().put("ok", true).put("dir", dir.path).put("allOn", allOn).put("busy", busy).put("msg", note).put("loose", loose).put("mods", arr)
    }

    /** Moves a folder into mods-removed/ (beside mods/, so the engine never reads it). Nothing of a player's is deleted. */
    private fun shelve(c: Context, m: File): File {
        val shelf = File(gameDir(c), "mods-removed").apply { mkdirs() }
        var to = File(shelf, m.name); var n = 2
        while (to.exists()) to = File(shelf, m.name + "-" + System.currentTimeMillis() / 1000 + "-" + n++)
        if (!m.renameTo(to)) throw Exception("Could not move the mod aside.")
        return to
    }

    private fun safeName(s: String) = s.map { if (it.isLetterOrDigit() || it in " -_.()") it else '_' }.joinToString("").trim(' ', '.').take(60).trim(' ', '.')

    /** Unpacks beside mods/ and renames at the end: a broken or half unpacked zip is never seen by the engine. Returns the message. */
    private fun unpack(c: Context, uri: Uri): String {
        val game = gameDir(c).apply { mkdirs() }
        val tmpAll = File(game, "mods-tmp")
        tmpAll.deleteRecursively()   // only ever our own half finished unpacks (an app killed mid install)
        val tmp = File(tmpAll, "new").apply { mkdirs() }
        try {
            val room = game.usableSpace - KEEP_FREE
            var total = 0L; var entries = 0
            val inTmp = tmp.canonicalPath + File.separator
            val buf = ByteArray(65536)
            (c.contentResolver.openInputStream(uri) ?: throw Exception("Could not open that file.")).use { input ->
                ZipInputStream(input.buffered()).use { zip ->
                    while (true) {
                        val e = zip.nextEntry ?: break
                        if (++entries > MAX_ENTRIES) throw Exception("Too many files in that zip.")
                        val name = e.name.replace('\\', '/')
                        if (name.startsWith("/") || name.contains(':') || name.split('/').any { it == ".." }) throw Exception("Refused: that zip tries to write outside its own folder.")
                        if (name.startsWith("__MACOSX/") || name.endsWith(".DS_Store")) continue   // a Mac's own extras, not part of the mod
                        val out = File(tmp, name)
                        if (!out.canonicalPath.startsWith(inTmp)) { if (e.isDirectory) continue else throw Exception("Refused: that zip tries to write outside its own folder.") }
                        if (e.isDirectory) { out.mkdirs(); continue }
                        out.parentFile?.mkdirs()
                        out.outputStream().use { o ->
                            while (true) {
                                val n = zip.read(buf); if (n < 0) break
                                total += n   // counted as written: a zip's own size fields can lie
                                if (total > room) throw Exception("Not enough free space on the phone for this mod.")
                                o.write(buf, 0, n)
                            }
                        }
                    }
                }
            }
            val tops = (tmp.listFiles() ?: emptyArray()).toList()
            val root = when {
                File(tmp, "mod.json").isFile -> tmp
                tops.size == 1 && isMod(tops[0]) -> tops[0]
                else -> throw Exception("Not a mod: no mod.json at the top of that zip (or in its one folder).")
            }
            val zipName = try { c.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null } } catch (e: Exception) { null }
            val wanted = safeName(if (root != tmp) root.name else (zipName ?: "").replace(Regex("(?i)\\.zip$"), "")).ifEmpty { safeName(field(about(root), "name", 60)) }.ifEmpty { "mod" }
            return place(c, root, wanted)
        } finally { tmpAll.deleteRecursively() }
    }

    @Synchronized private fun place(c: Context, root: File, wanted: String): String {
        val dir = modsDir(c).apply { mkdirs() }
        val before = order(c)
        // the phone's storage does not tell capitals apart, so neither may this
        fun there(n: String) = (dir.list() ?: emptyArray()).firstOrNull { it.equals(n, true) }
        var name = wanted
        var old: File? = there(wanted)?.let { File(dir, it) }?.takeIf { isMod(it) }
        if (old != null) name = old.name   // the same mod again = an update: it keeps its place and its on/off
        else { var n = 2; while (there(name) != null || name.equals("order.txt", true) || name.equals("all-off", true)) name = "$wanted ($n)".also { n++ } }
        val wasOff = old != null && File(old, "off").exists()
        val shelved = old?.let { shelve(c, it) }
        val to = File(dir, name)
        if (!root.renameTo(to)) { shelved?.renameTo(to); throw Exception("Could not put the mod in place.") }
        if (wasOff) File(to, "off").createNewFile()
        writeOrder(c, if (name in before) before else before + name)
        val title = field(about(to), "name", 60).ifEmpty { name }
        return if (shelved != null) "Updated $title. The old copy is in mods-removed." else "Installed $title. It is last in the list, so it wins."
    }

    /** The launcher's onActivityResult hands everything here; true = it was the mod picker's. */
    fun onResult(a: Activity, request: Int, result: Int, data: Intent?, done: () -> Unit): Boolean {
        if (request != PICK) return false
        val uri = data?.data
        if (result != Activity.RESULT_OK || uri == null) return true
        if (busy) return true
        busy = true; note = ""
        val c = a.applicationContext
        Thread {
            note = try { unpack(c, uri) } catch (e: Throwable) {
                android.util.Log.w("OASiS", "mod install: $e")
                // our own refusals are plain sentences; anything else is a damaged or unusual zip
                if (e.javaClass.name == "java.lang.Exception") e.message ?: "Install failed." else "That zip could not be read (damaged, locked with a password, or not a zip)."
            }
            busy = false
            a.runOnUiThread { try { done() } catch (e: Exception) {} }
        }.start()
        done()   // the page shows "Installing" at once
        return true
    }

    /** What the page may ask (window.Mods). Every answer is JSON with ok and msg, and nothing here can start the game. */
    class Bridge(private val a: Activity) {
        private fun answer(f: () -> JSONObject): String = try { f().toString() }
            catch (e: Throwable) { android.util.Log.w("OASiS", "mods: $e"); JSONObject().put("ok", false).put("msg", e.message ?: "That did not work.").toString() }
        private fun change(f: () -> Unit) = answer { synchronized(Mods) { note = ""; f() }; JSONObject().put("ok", true).put("msg", "") }

        @JavascriptInterface fun list(): String = answer { synchronized(Mods) { Mods.list(a) } }
        @JavascriptInterface fun set(id: String, on: Boolean): String = change {
            val off = File(mod(a, id), "off"); if (on) off.delete() else off.createNewFile()   // "off" is our own empty marker
            if (off.exists() == on) throw Exception("Could not switch that mod.")
        }
        @JavascriptInterface fun move(id: String, delta: Int): String = change {
            mod(a, id)
            val names = order(a).toMutableList(); val i = names.indexOf(id); val k = (i + delta).coerceIn(0, names.size - 1)
            names.removeAt(i); names.add(k, id); writeOrder(a, names)
        }
        @JavascriptInterface fun remove(id: String): String = change { val m = mod(a, id); val left = order(a) - id; shelve(a, m); writeOrder(a, left) }
        @JavascriptInterface fun all(on: Boolean): String = change {
            val f = File(modsDir(a).apply { mkdirs() }, "all-off"); if (on) f.delete() else f.createNewFile()   // our own empty marker
            if (f.exists() == on) throw Exception("Could not switch the mods.")
        }
        @JavascriptInterface fun install(): String = answer {
            if (busy) throw Exception("Still installing the last one.")
            note = ""
            a.runOnUiThread {
                try {
                    // the system's own file picker: the app needs no storage permission. File apps name zips differently, so several types.
                    a.startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                        .putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")), PICK)
                } catch (e: Exception) { note = "This phone has no file picker: copy the mod folder into the mods folder instead." }
            }
            JSONObject().put("ok", true).put("msg", "")
        }
    }
}
