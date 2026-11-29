package com.instagrrm.app

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import org.json.JSONArray
import org.json.JSONObject

data class Media(val uri: String, val name: String, val audio: Boolean, val parent: String = "", val size: Long = 0L)
data class Folder(
    val name: String,
    val uri: String,
    val shuffle: Boolean = false,
    val loopEach: Boolean = false, // false = Auto-scroll (default), true = Loop each
    val sleep: Boolean = false
)
data class LinkRec(
    val id: Long, val url: String, val mode: String, val status: Int, // 0 downloading, 1 done, 2 failed
    val error: String, val files: List<String>, val time: Long
)
data class Failure(val name: String, val reason: String, val time: Long)
data class Sess(
    val title: String,
    val items: List<Media>,
    val loopEach: Boolean,
    val single: Boolean = false,
    val start: Int = 0,
    val startLoop: Boolean = false
)

object Store {
    private lateinit var sp: SharedPreferences
    fun init(c: Context) {
        if (!::sp.isInitialized) sp = c.getSharedPreferences("instagrrm", Context.MODE_PRIVATE)
    }

    var folders: List<Folder>
        get() {
            val a = JSONArray(sp.getString("folders", "[]"))
            return (0 until a.length()).map {
                val o = a.getJSONObject(it)
                Folder(
                    o.getString("name"), o.getString("uri"),
                    o.optBoolean("shuffle"), o.optBoolean("loopEach"), o.optBoolean("sleep")
                )
            }
        }
        set(v) {
            val a = JSONArray()
            v.forEach {
                a.put(
                    JSONObject().put("name", it.name).put("uri", it.uri).put("shuffle", it.shuffle)
                        .put("loopEach", it.loopEach).put("sleep", it.sleep)
                )
            }
            sp.edit().putString("folders", a.toString()).apply()
        }

    var singleSleep: Boolean
        get() = sp.getBoolean("singleSleep", false)
        set(v) { sp.edit().putBoolean("singleSleep", v).apply() }

    var cVideoOpt: Int
        get() = sp.getInt("cVideoOpt", 0)
        set(v) { sp.edit().putInt("cVideoOpt", v).apply() }
    var cPhotoOpt: Int
        get() = sp.getInt("cPhotoOpt", 0)
        set(v) { sp.edit().putInt("cPhotoOpt", v).apply() }
    var cFps: Int
        get() = sp.getInt("cFps", 0)
        set(v) { sp.edit().putInt("cFps", v).apply() }
    var cQuality: Int
        get() = sp.getInt("cQuality", 85)
        set(v) { sp.edit().putInt("cQuality", v).apply() }
    var cDelete: Boolean
        get() = sp.getBoolean("cDelete", false)
        set(v) { sp.edit().putBoolean("cDelete", v).apply() }
    var pendingTrash: List<String>
        get() {
            val a = JSONArray(sp.getString("pendingTrash", "[]"))
            return (0 until a.length()).map { a.getString(it) }
        }
        set(v) { sp.edit().putString("pendingTrash", JSONArray(v).toString()).apply() }

    /** Failed conversions, shown in Recent links in phase 4 (newest last, max 100). */
    fun addFailure(name: String, reason: String) {
        val old = JSONArray(sp.getString("failures", "[]"))
        val all = (0 until old.length()).map { old.getJSONObject(it) } +
            JSONObject().put("name", name).put("reason", reason).put("time", System.currentTimeMillis())
        val a = JSONArray()
        all.takeLast(100).forEach { a.put(it) }
        sp.edit().putString("failures", a.toString()).apply()
    }

    private fun readLinks(): List<LinkRec> {
        val a = JSONArray(sp.getString("links", "[]"))
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            val f = o.optJSONArray("files") ?: JSONArray()
            LinkRec(
                o.getLong("id"), o.getString("url"), o.optString("mode", "ig"), o.getInt("status"),
                o.optString("error", ""), (0 until f.length()).map { k -> f.getString(k) }, o.getLong("time")
            )
        }
    }

    val links: List<LinkRec> @Synchronized get() = readLinks()

    @Synchronized
    fun upsertLink(r: LinkRec) {
        val l = readLinks().filter { it.id != r.id } + r
        val x = l.sortedBy { it.time }.toMutableList()
        // only successful links drop off when over 100
        while (x.size > 100) {
            val i = x.indexOfFirst { it.status == 1 }
            if (i < 0) break
            x.removeAt(i)
        }
        val a = JSONArray()
        x.forEach {
            a.put(
                JSONObject().put("id", it.id).put("url", it.url).put("mode", it.mode).put("status", it.status)
                    .put("error", it.error).put("files", JSONArray(it.files)).put("time", it.time)
            )
        }
        sp.edit().putString("links", a.toString()).apply()
    }

    @Synchronized
    fun deleteLink(id: Long) {
        val keep = readLinks().filter { it.id != id }
        val a = JSONArray()
        keep.forEach {
            a.put(
                JSONObject().put("id", it.id).put("url", it.url).put("mode", it.mode).put("status", it.status)
                    .put("error", it.error).put("files", JSONArray(it.files)).put("time", it.time)
            )
        }
        sp.edit().putString("links", a.toString()).apply()
    }

    fun clearLinks() { sp.edit().putString("links", "[]").apply() }

    val failures: List<Failure>
        get() {
            val a = JSONArray(sp.getString("failures", "[]"))
            return (0 until a.length()).map {
                val o = a.getJSONObject(it)
                Failure(o.getString("name"), o.getString("reason"), o.getLong("time"))
            }
        }

    fun removeFailure(time: Long) {
        val a = JSONArray()
        failures.filter { it.time != time }.forEach {
            a.put(JSONObject().put("name", it.name).put("reason", it.reason).put("time", it.time))
        }
        sp.edit().putString("failures", a.toString()).apply()
    }

    fun clearFailures() { sp.edit().putString("failures", "[]").apply() }

    /** Three Instagram account slots: label to session cookie value. */
    var accounts: List<Pair<String, String>>
        get() {
            val a = JSONArray(sp.getString("accounts", "[]"))
            val l = (0 until a.length()).map { a.getJSONObject(it).let { o -> o.optString("name") to o.optString("cookie") } }
            return (l + List(3) { "" to "" }).take(3)
        }
        set(v) {
            val a = JSONArray()
            v.forEach { a.put(JSONObject().put("name", it.first).put("cookie", it.second)) }
            sp.edit().putString("accounts", a.toString()).apply()
        }

    /** YouTube login: either "RAW\n<cookies.txt text>" or lines of "domain<TAB>cookie header". */
    var ytCookie: String
        get() = sp.getString("ytCookie", "") ?: ""
        set(v) { sp.edit().putString("ytCookie", v).apply() }

    /** Index of the Instagram account that worked last; it is tried first. */
    var igLast: Int
        get() = sp.getInt("igLast", -1)
        set(v) { sp.edit().putInt("igLast", v).apply() }

    var ytdlUpdated: Long
        get() = sp.getLong("ytdlUpdated", 0L)
        set(v) { sp.edit().putLong("ytdlUpdated", v).apply() }

    var sleepMinutes: Int
        get() = sp.getInt("sleepMinutes", 30)
        set(v) { sp.edit().putInt("sleepMinutes", v).apply() }
}

/** Videos and MP3 files directly inside a folder the user added (call off the main thread). */
fun listMedia(ctx: Context, treeUri: String): List<Media> {
    val dir = DocumentFile.fromTreeUri(ctx, Uri.parse(treeUri)) ?: return emptyList()
    return dir.listFiles().filter { f ->
        f.isFile && (f.type?.startsWith("video/") == true || f.type?.startsWith("audio/") == true ||
            f.name?.endsWith(".mp3", true) == true)
    }.sortedBy { it.name?.lowercase() ?: "" }.map { f ->
        val n = f.name ?: "Media"
        Media(f.uri.toString(), n, f.type?.startsWith("audio/") == true || n.endsWith(".mp3", true), dir.uri.toString(), f.length())
    }
}
