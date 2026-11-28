package ro.vlad.swipegalerie

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import org.json.JSONArray
import org.json.JSONObject

data class MediaItem(
    val id: Long,
    val isVideo: Boolean,
    val size: Long,
    val dateSec: Long,
    val relPath: String,
    val name: String,
) {
    val uri: Uri get() = MediaRepo.uriFor(id, isVideo)
}

/** O decizie încă neaplicată: folder == null înseamnă „la coș”. */
data class Pending(val id: Long, val video: Boolean, val size: Long, val folder: String?)

val DEFAULT_FOLDERS = listOf("Familie", "Prieteni", "Călătorii", "Muncă")

/** Lista din prima versiune: rămâne la cine folosea deja aplicația. */
private val LEGACY_FOLDERS = listOf("Familie", "Muncă", "PamPam", "Optinor", "Pofticios", "Digital Crusade")

object MediaRepo {
    private val images: Uri get() = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
    private val videos: Uri get() = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)

    fun uriFor(id: Long, video: Boolean): Uri = ContentUris.withAppendedId(if (video) videos else images, id)

    fun safeName(name: String): String = name.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()

    fun folderPath(folder: String): String = "Pictures/${safeName(folder)}/"

    fun load(ctx: Context, folders: List<String>, oldestFirst: Boolean): List<MediaItem> {
        val skipPrefixes = folders.map { folderPath(it).lowercase() }
        val proj = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.MEDIA_TYPE,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_ADDED,
            MediaStore.Files.FileColumns.RELATIVE_PATH,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
        )
        val sel = "${MediaStore.Files.FileColumns.MEDIA_TYPE}=? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE}=?"
        val args = arrayOf(
            MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
            MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString(),
        )
        val order = "${MediaStore.Files.FileColumns.DATE_ADDED} " + if (oldestFirst) "ASC" else "DESC"
        val out = ArrayList<MediaItem>()
        ctx.contentResolver.query(
            MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL), proj, sel, args, order
        )?.use { c ->
            val iId = c.getColumnIndexOrThrow(proj[0])
            val iType = c.getColumnIndexOrThrow(proj[1])
            val iSize = c.getColumnIndexOrThrow(proj[2])
            val iDate = c.getColumnIndexOrThrow(proj[3])
            val iRel = c.getColumnIndexOrThrow(proj[4])
            val iName = c.getColumnIndexOrThrow(proj[5])
            while (c.moveToNext()) {
                val rel = c.getString(iRel) ?: ""
                val relLower = rel.lowercase()
                if (skipPrefixes.any { relLower.startsWith(it) }) continue // deja sortate
                out.add(
                    MediaItem(
                        id = c.getLong(iId),
                        isVideo = c.getInt(iType) == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO,
                        size = c.getLong(iSize),
                        dateSec = c.getLong(iDate),
                        relPath = rel,
                        name = c.getString(iName) ?: "",
                    )
                )
            }
        }
        return out
    }

    /** Mută fișierul în Pictures/<folder>/. Necesită acces de scriere deja acordat. */
    fun move(ctx: Context, uri: Uri, folder: String): Boolean = try {
        val v = ContentValues().apply { put(MediaStore.MediaColumns.RELATIVE_PATH, folderPath(folder)) }
        ctx.contentResolver.update(uri, v, null, null) > 0
    } catch (e: Exception) {
        false
    }
}

class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("swipe", Context.MODE_PRIVATE)

    fun folders(): List<String> {
        val s = p.getString("folders", null) ?: run {
            // cine a folosit deja versiunea veche își păstrează albumele de atunci
            val used = p.contains("kept") || p.contains("pending")
            val start = if (used) LEGACY_FOLDERS else DEFAULT_FOLDERS
            saveFolders(start)
            return start
        }
        val a = JSONArray(s)
        return List(a.length()) { a.getString(it) }
    }

    fun saveFolders(l: List<String>) = p.edit().putString("folders", JSONArray(l).toString()).apply()

    fun kept(): HashSet<String> = HashSet(p.getStringSet("kept", emptySet()) ?: emptySet())

    fun saveKept(s: Set<String>) = p.edit().putStringSet("kept", HashSet(s)).apply()

    fun pending(): List<Pending> {
        val s = p.getString("pending", null) ?: return emptyList()
        val a = JSONArray(s)
        return List(a.length()) {
            val o = a.getJSONObject(it)
            Pending(
                id = o.getLong("i"),
                video = o.getBoolean("v"),
                size = o.getLong("s"),
                folder = if (o.isNull("f")) null else o.getString("f"),
            )
        }
    }

    fun savePending(l: List<Pending>) {
        val a = JSONArray()
        l.forEach {
            a.put(JSONObject().apply {
                put("i", it.id); put("v", it.video); put("s", it.size)
                put("f", it.folder ?: JSONObject.NULL)
            })
        }
        p.edit().putString("pending", a.toString()).apply()
    }

    var oldestFirst: Boolean
        get() = p.getBoolean("oldest", false)
        set(v) = p.edit().putBoolean("oldest", v).apply()
}
