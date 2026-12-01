package ro.vlad.swipegalerie

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Ce s-a întâmplat la ultimul „Aplică”. */
data class Summary(
    val trashed: Int,
    val bytes: Long,
    val perFolder: List<Pair<String, Int>>,
    val failed: Int,
    val canceled: Boolean,
    val left: Int,
)

private data class Act(val item: MediaItem, val kept: Boolean)

private sealed class Step(val items: List<Pending>) {
    class Write(items: List<Pending>) : Step(items)
    class Trash(items: List<Pending>) : Step(items)
}

class MainActivity : ComponentActivity() {
    lateinit var store: Store

    val deck = mutableStateListOf<MediaItem>()
    val pending = mutableStateListOf<Pending>()
    val folders = mutableStateListOf<String>()
    var hasPerm by mutableStateOf(false)
    var loading by mutableStateOf(false)
    var busy by mutableStateOf(false)
    var status by mutableStateOf<String?>(null)
    var summary by mutableStateOf<Summary?>(null)
    var oldestFirst by mutableStateOf(false)
    var undoCount by mutableStateOf(0)

    private var loadedOnce = false
    private var kept = HashSet<String>()
    private val history = ArrayList<Act>()
    private val steps = ArrayDeque<Step>()
    private var current: Step? = null
    private var movedOk = 0
    private val movedPerFolder = LinkedHashMap<String, Int>()
    private var movedFail = 0
    private var trashedOk = 0
    private var trashedBytes = 0L
    private var canceled = false

    val imageLoader: ImageLoader by lazy {
        ImageLoader.Builder(this).components { add(VideoFrameDecoder.Factory()) }.build()
    }

    private val permLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { checkPerm() }

    private val senderLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            onStepResult(it.resultCode == Activity.RESULT_OK)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // bara de sus urmează tema: deschisă ziua, grafit noaptea
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        store = Store(this)
        folders.addAll(store.folders())
        pending.addAll(store.pending())
        kept = store.kept()
        oldestFirst = store.oldestFirst
        setContent { AppScreen(this) }
    }

    override fun onResume() {
        super.onResume()
        checkPerm()
    }

    // ---------- permisiuni ----------

    private fun readPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= 33)
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)

    fun requestPerm() {
        val list = readPermissions().toMutableList()
        if (Build.VERSION.SDK_INT >= 34) list.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
        permLauncher.launch(list.toTypedArray())
    }

    fun openAppSettings() {
        runCatching {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
    }

    private fun checkPerm() {
        hasPerm = readPermissions().all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
        if (hasPerm && !loadedOnce) reload()
    }

    val canManageMedia: Boolean
        get() = Build.VERSION.SDK_INT >= 31 && MediaStore.canManageMedia(this)

    fun openManageMedia() {
        if (Build.VERSION.SDK_INT >= 31) runCatching {
            startActivity(Intent(Settings.ACTION_REQUEST_MANAGE_MEDIA, Uri.parse("package:$packageName")))
        }
    }

    // ---------- încărcare ----------

    fun reload() {
        loadedOnce = true
        loading = true
        val f = folders.toList()
        val skip = HashSet(kept).apply { pending.forEach { add(it.id.toString()) } }
        val old = oldestFirst
        lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) {
                runCatching { MediaRepo.load(this@MainActivity, f, old) }.getOrDefault(emptyList())
            }
            deck.clear()
            deck.addAll(items.filter { it.id.toString() !in skip })
            history.clear(); undoCount = 0
            loading = false
        }
    }

    // ---------- swipe ----------

    fun keep(item: MediaItem) {
        if (!deck.remove(item)) return
        kept.add(item.id.toString())
        store.saveKept(kept)
        push(Act(item, true))
    }

    fun delete(item: MediaItem) = queue(item, null)

    fun moveTo(item: MediaItem, folder: String) = queue(item, folder)

    private fun queue(item: MediaItem, folder: String?) {
        if (!deck.remove(item)) return
        pending.add(Pending(item.id, item.isVideo, item.size, folder))
        store.savePending(pending)
        push(Act(item, false))
    }

    private fun push(a: Act) {
        history.add(a)
        if (history.size > 200) history.removeAt(0)
        undoCount = history.size
    }

    fun undo() {
        val a = history.removeLastOrNull() ?: return
        undoCount = history.size
        if (a.kept) {
            kept.remove(a.item.id.toString()); store.saveKept(kept)
        } else {
            pending.removeAll { it.id == a.item.id }; store.savePending(pending)
        }
        deck.add(0, a.item)
    }

    /** Scoate din coadă o decizie (fără să aplice nimic) și pune poza înapoi în pachet. */
    fun clearPending() {
        pending.clear(); store.savePending(pending)
        reload()
    }

    // ---------- aplicare ----------

    fun applyPending() {
        if (busy || pending.isEmpty()) return
        busy = true
        movedOk = 0; movedPerFolder.clear(); movedFail = 0; trashedOk = 0; trashedBytes = 0L; canceled = false
        steps.clear()
        pending.filter { it.folder != null }.chunked(300).forEach { steps.add(Step.Write(it)) }
        pending.filter { it.folder == null }.chunked(300).forEach { steps.add(Step.Trash(it)) }
        runNext()
    }

    private fun runNext() {
        val s = steps.removeFirstOrNull()
        if (s == null) { finishApply(); return }
        current = s
        val uris = s.items.map { MediaRepo.uriFor(it.id, it.video) }
        try {
            val pi = when (s) {
                is Step.Write -> MediaStore.createWriteRequest(contentResolver, uris)
                is Step.Trash -> MediaStore.createTrashRequest(contentResolver, uris, true)
            }
            senderLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
        } catch (e: Exception) {
            current = null
            steps.clear()
            status = "Eroare: ${e.message}"
            busy = false
        }
    }

    private fun onStepResult(ok: Boolean) {
        val s = current ?: return
        current = null
        if (!ok) {
            canceled = true; steps.clear(); finishApply(); return
        }
        lifecycleScope.launch {
            if (s is Step.Write) {
                withContext(Dispatchers.IO) {
                    s.items.forEach { p ->
                        val folder = p.folder ?: return@forEach
                        if (MediaRepo.move(this@MainActivity, MediaRepo.uriFor(p.id, p.video), folder)) {
                            movedOk++
                            movedPerFolder[folder] = (movedPerFolder[folder] ?: 0) + 1
                        }
                        else movedFail++
                    }
                }
            } else {
                trashedOk += s.items.size
                trashedBytes += s.items.sumOf { it.size }
            }
            val done = s.items.toSet()
            pending.removeAll { it in done }
            store.savePending(pending)
            runNext()
        }
    }

    private fun finishApply() {
        busy = false
        history.clear(); undoCount = 0
        if (movedOk + trashedOk > 0) {
            summary = Summary(
                trashed = trashedOk,
                bytes = trashedBytes,
                perFolder = movedPerFolder.entries.map { it.key to it.value }.sortedByDescending { it.second },
                failed = movedFail,
                canceled = canceled,
                left = pending.size,
            )
        } else {
            status = when {
                canceled -> "Anulat. Deciziile au rămas în așteptare."
                movedFail > 0 -> "$movedFail poze nu s-au putut muta."
                else -> null
            }
        }
    }

    // ---------- setări ----------

    /** Adaugă un folder nou; întoarce numele normalizat sau null dacă e gol. */
    fun addFolder(raw: String): String? {
        val name = MediaRepo.safeName(raw)
        if (name.isEmpty()) return null
        val existing = folders.firstOrNull { it.equals(name, ignoreCase = true) }
        if (existing != null) return existing
        folders.add(name)
        store.saveFolders(folders.toList())
        return name
    }

    fun removeFolder(name: String) {
        folders.remove(name)
        store.saveFolders(folders.toList())
    }

    fun saveFolders(list: List<String>) {
        folders.clear(); folders.addAll(list)
        store.saveFolders(list)
    }

    fun setOldest(v: Boolean) {
        oldestFirst = v; store.oldestFirst = v
        reload()
    }

    fun resetKept() {
        kept.clear(); store.saveKept(kept)
        reload()
    }

    fun openExternal(item: MediaItem) {
        runCatching {
            startActivity(
                Intent(Intent.ACTION_VIEW)
                    .setDataAndType(item.uri, if (item.isVideo) "video/*" else "image/*")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            )
        }
    }
}
