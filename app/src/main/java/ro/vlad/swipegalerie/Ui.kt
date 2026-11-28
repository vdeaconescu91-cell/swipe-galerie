package ro.vlad.swipegalerie

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val Bg = Color(0xFF101010)
private val CardBg = Color(0xFF1E1E1E)
private val Red = Color(0xFFE74C3C)
private val Green = Color(0xFF2ECC71)
private val Blue = Color(0xFF3D8BFF)

fun formatSize(b: Long): String = when {
    b >= 1L shl 30 -> String.format(Locale.US, "%.1f GB", b / (1024.0 * 1024 * 1024))
    b >= 1L shl 20 -> String.format(Locale.US, "%.1f MB", b / (1024.0 * 1024))
    else -> "${b / 1024} KB"
}

@Composable
fun AppScreen(a: MainActivity) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Blue)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            if (!a.hasPerm) PermissionScreen(a) else MainScreen(a)
        }
    }
}

@Composable
private fun PermissionScreen(a: MainActivity) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Swipe Galerie", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Text(
            "Ca să-ți arăt pozele și video-urile, am nevoie de acces la galerie. " +
                "Alege „Permite tot”, nu „Selectează poze”, altfel văd doar ce bifezi.",
            color = Color(0xFFBBBBBB),
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = { a.requestPerm() }) { Text("Dă acces la galerie") }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { a.openAppSettings() }) { Text("Deschide setările aplicației") }
    }
}

@Composable
private fun MainScreen(a: MainActivity) {
    var folderTarget by remember { mutableStateOf<MediaItem?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
        // bara de sus
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (a.loading) "Se încarcă…" else "Rămase: ${a.deck.size}",
                color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { showSettings = true }) { Text("⚙  Setări") }
        }

        // ce e în așteptare
        if (a.pending.isNotEmpty()) {
            val dels = a.pending.count { it.folder == null }
            val moves = a.pending.size - dels
            val freed = a.pending.filter { it.folder == null }.sumOf { it.size }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CardBg).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("De șters: $dels  ·  De mutat: $moves", color = Color.White)
                    if (dels > 0) Text("Eliberezi ~${formatSize(freed)}", color = Color(0xFF999999), fontSize = 13.sp)
                }
                Button(onClick = { a.applyPending() }, enabled = !a.busy) {
                    Text(if (a.busy) "Lucrez…" else "Aplică")
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        a.status?.let {
            Text(it, color = Color(0xFFBBBBBB), fontSize = 13.sp, modifier = Modifier.clickable { a.status = null })
            Spacer(Modifier.height(6.dp))
        }

        // pachetul de poze
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when {
                a.loading -> CircularProgressIndicator()
                a.deck.isEmpty() -> Text(
                    if (a.pending.isEmpty()) "Gata, nimic de sortat. 🎉" else "Gata! Apasă „Aplică” ca să se execute.",
                    color = Color(0xFFBBBBBB),
                )
                else -> {
                    val top = a.deck[0]
                    val next = a.deck.getOrNull(1)
                    if (next != null) key(next.id) {
                        CardContent(
                            next, a,
                            Modifier.fillMaxSize().padding(8.dp).graphicsLayer { scaleX = 0.94f; scaleY = 0.94f; alpha = 0.6f },
                        )
                    }
                    key(top.id) {
                        SwipeCard(
                            top, a,
                            onLeft = { a.delete(top) },
                            onRight = { a.keep(top) },
                            onUp = { folderTarget = top },
                        )
                    }
                }
            }
        }

        // butoane
        val top = a.deck.firstOrNull()
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundButton("✕", Red, 64, enabled = top != null) { top?.let { a.delete(it) } }
            RoundButton("↶", Color(0xFF888888), 48, enabled = a.undoCount > 0) { a.undo() }
            RoundButton("📁", Blue, 56, enabled = top != null) { folderTarget = top }
            RoundButton("✓", Green, 64, enabled = top != null) { top?.let { a.keep(it) } }
        }
        Text(
            "← șterge   ·   ↑ folder   ·   păstrează →",
            color = Color(0xFF777777), fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }

    folderTarget?.let { item ->
        FolderDialog(a.folders, onPick = { a.moveTo(item, it); folderTarget = null }, onDismiss = { folderTarget = null })
    }
    if (showSettings) SettingsDialog(a) { showSettings = false }
}

@Composable
private fun RoundButton(label: String, color: Color, sizeDp: Int, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(sizeDp.dp).clip(CircleShape)
            .border(2.dp, if (enabled) color else Color(0xFF333333), CircleShape)
            .background(CardBg)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (enabled) color else Color(0xFF444444), fontSize = (sizeDp / 2.6).sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SwipeCard(
    item: MediaItem,
    a: MainActivity,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    onUp: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var dx by remember { mutableFloatStateOf(0f) }
    var dy by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp)) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val xThr = w * 0.28f
        val yThr = h * 0.16f

        Box(
            Modifier.fillMaxSize()
                .graphicsLayer {
                    translationX = dx
                    translationY = dy
                    rotationZ = (dx / w) * 14f
                }
                .pointerInput(item.id, w, h) {
                    detectDragGestures(
                        onDragEnd = {
                            val x = dx
                            val y = dy
                            scope.launch {
                                when {
                                    x > xThr && abs(x) > abs(y) -> {
                                        animate(x, w * 1.6f, animationSpec = tween(170)) { v, _ -> dx = v }
                                        onRight()
                                    }
                                    x < -xThr && abs(x) > abs(y) -> {
                                        animate(x, -w * 1.6f, animationSpec = tween(170)) { v, _ -> dx = v }
                                        onLeft()
                                    }
                                    y < -yThr && abs(y) > abs(x) -> {
                                        launch { animate(x, 0f, animationSpec = spring()) { v, _ -> dx = v } }
                                        animate(y, 0f, animationSpec = spring()) { v, _ -> dy = v }
                                        onUp()
                                    }
                                    else -> {
                                        launch { animate(x, 0f, animationSpec = spring()) { v, _ -> dx = v } }
                                        animate(y, 0f, animationSpec = spring()) { v, _ -> dy = v }
                                    }
                                }
                            }
                        },
                        onDragCancel = { dx = 0f; dy = 0f },
                    ) { change, drag ->
                        change.consume()
                        dx += drag.x
                        dy += drag.y
                    }
                },
        ) {
            CardContent(item, a, Modifier.fillMaxSize())

            val px = (dx / xThr).coerceIn(-1f, 1f)
            val py = (-dy / yThr).coerceIn(0f, 1f)
            val horizontal = abs(dx) >= abs(dy)
            if (horizontal && px > 0.05f) Stamp("PĂSTREAZĂ", Green, px, Modifier.align(Alignment.TopStart))
            if (horizontal && px < -0.05f) Stamp("ȘTERGE", Red, -px, Modifier.align(Alignment.TopEnd))
            if (!horizontal && py > 0.05f) Stamp("FOLDER", Blue, py, Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun Stamp(text: String, color: Color, alpha: Float, modifier: Modifier) {
    Box(
        modifier.padding(22.dp).graphicsLayer { this.alpha = alpha }
            .border(3.dp, color, RoundedCornerShape(10.dp))
            .background(Color(0x66000000), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(text, color = color, fontSize = 26.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun CardContent(item: MediaItem, a: MainActivity, modifier: Modifier) {
    val ctx = LocalContext.current
    val date = remember(item.dateSec) {
        SimpleDateFormat("d MMM yyyy", Locale("ro")).format(Date(item.dateSec * 1000))
    }
    Box(modifier.clip(RoundedCornerShape(22.dp)).background(CardBg)) {
        AsyncImage(
            model = ImageRequest.Builder(ctx).data(item.uri).build(),
            contentDescription = item.name,
            imageLoader = a.imageLoader,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
        if (item.isVideo) {
            Box(
                Modifier.align(Alignment.Center).size(76.dp).clip(CircleShape)
                    .background(Color(0x99000000)).clickable { a.openExternal(item) },
                contentAlignment = Alignment.Center,
            ) { Text("▶", color = Color.White, fontSize = 34.sp) }
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text("$date  ·  ${formatSize(item.size)}${if (item.isVideo) "  ·  video" else ""}", color = Color.White, fontSize = 14.sp)
            Text(item.relPath.trimEnd('/'), color = Color(0xFFAAAAAA), fontSize = 12.sp)
        }
    }
}

@Composable
private fun FolderDialog(folders: List<String>, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = CardBg) {
            Column(Modifier.padding(18.dp).widthIn(max = 520.dp)) {
                Text("Mută în…", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                if (folders.isEmpty()) Text("Nu ai foldere. Adaugă din Setări.", color = Color(0xFFBBBBBB))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.heightIn(max = 420.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(folders) { f ->
                        Button(
                            onClick = { onPick(f) },
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A), contentColor = Color.White),
                        ) { Text(f, fontSize = 16.sp) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Anulează") }
            }
        }
    }
}

@Composable
private fun SettingsDialog(a: MainActivity, onDismiss: () -> Unit) {
    val list = remember { mutableStateListOf<String>().apply { addAll(a.folders) } }
    var newName by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { a.saveFolders(list.toList()); onDismiss() },
        confirmButton = { TextButton(onClick = { a.saveFolders(list.toList()); onDismiss() }) { Text("Gata") } },
        title = { Text("Setări") },
        text = {
            LazyColumn(Modifier.heightIn(max = 520.dp)) {
                item { Text("Foldere (albume în Galerie, în Pictures/)", fontWeight = FontWeight.SemiBold) }
                items(list.toList()) { f ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(f, Modifier.weight(1f))
                        TextButton(onClick = { list.remove(f) }) { Text("Scoate", color = Red) }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newName, onValueChange = { newName = it },
                            label = { Text("Folder nou") }, singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = {
                            val n = newName.trim()
                            if (n.isNotEmpty() && list.none { it.equals(n, true) }) list.add(n)
                            newName = ""
                        }) { Text("Adaugă") }
                    }
                    Text(
                        "Dacă scoți un folder, pozele deja mutate rămân acolo; doar nu mai apare ca opțiune.",
                        fontSize = 12.sp, color = Color(0xFF999999),
                    )
                    Spacer(Modifier.height(10.dp)); HorizontalDivider(); Spacer(Modifier.height(10.dp))
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cele mai vechi primele", Modifier.weight(1f))
                        Switch(checked = a.oldestFirst, onCheckedChange = { a.setOldest(it) })
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (a.canManageMedia) "Fără confirmări: activat ✓"
                        else "Android îți cere confirmare la fiecare „Aplică”. Poți scăpa de ea:",
                        fontSize = 13.sp,
                    )
                    if (!a.canManageMedia) OutlinedButton(onClick = { a.openManageMedia() }) { Text("Activează „Gestionare media”") }
                    Spacer(Modifier.height(10.dp))
                    if (a.pending.isNotEmpty()) OutlinedButton(onClick = { a.clearPending() }) {
                        Text("Renunță la cele ${a.pending.size} din așteptare")
                    }
                    if (!confirmReset) {
                        TextButton(onClick = { confirmReset = true }) { Text("Arată din nou pozele păstrate") }
                    } else {
                        TextButton(onClick = { a.resetKept(); confirmReset = false }) {
                            Text("Sigur? Reia toată galeria de la zero", color = Red)
                        }
                    }
                }
            }
        },
    )
}
