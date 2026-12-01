package ro.vlad.swipegalerie

import android.provider.Settings as AndroidSettings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

// ───────────── lumea: aparat de laborator ─────────────
// Corp gri ca un instrument, un singur portocaliu de semnal, etichete mici monospace numerotate.
// Ziua corp deschis, noaptea grafit (urmează tema sistemului).

data class Palette(
    val body: Color,
    val panel: Color,
    val key: Color,
    val ink: Color,
    val sub: Color,
    val hair: Color,
    val solid: Color,
    val onSolid: Color,
    val dark: Boolean,
)

val Signal = Color(0xFFFF4F00)
val OnSignal = Color(0xFF111111)
private val Paper = Color(0xFFF1F0EC)
private val Graphite = Color(0xFF141414)

private val LightP = Palette(
    body = Color(0xFFE6E5E1), panel = Paper, key = Color(0xFFD6D5D0),
    ink = Graphite, sub = Color(0xFF5C5B57), hair = Color(0xFFC6C5C0),
    solid = Graphite, onSolid = Paper, dark = false,
)
private val DarkP = Palette(
    body = Color(0xFF121212), panel = Color(0xFF1C1C1C), key = Color(0xFF2A2A2A),
    ink = Color(0xFFECEBE7), sub = Color(0xFF9B9A95), hair = Color(0xFF303030),
    solid = Color(0xFFECEBE7), onSolid = Color(0xFF121212), dark = true,
)

val LocalP = staticCompositionLocalOf { DarkP }

val Mono = FontFamily(
    Font(R.font.mono_regular, FontWeight.Normal),
    Font(R.font.mono_medium, FontWeight.Medium),
    Font(R.font.mono_bold, FontWeight.Bold),
)

private val RO = Locale("ro")

private fun mono(size: TextUnit, weight: FontWeight = FontWeight.Normal, track: Float = 0.04f) =
    TextStyle(fontFamily = Mono, fontSize = size, fontWeight = weight, letterSpacing = (size.value * track).sp, fontFeatureSettings = "tnum")

private val Tag = mono(10.sp, FontWeight.Medium, 0.12f)
private val Body = mono(13.sp)
private val BodyStrong = mono(14.sp, FontWeight.Medium)
private val Readout = mono(34.sp, FontWeight.Medium, -0.02f)

fun formatSize(b: Long): String = when {
    b >= 1L shl 30 -> String.format(Locale.US, "%.1fGB", b / (1024.0 * 1024 * 1024))
    b >= 1L shl 20 -> String.format(Locale.US, "%.1fMB", b / (1024.0 * 1024))
    else -> "${b / 1024}KB"
}

private fun pad(n: Int, w: Int = 3) = n.toString().padStart(w, '0')

// ───────────── simboluri geometrice ─────────────

enum class Mark { Cross, Ring, Arrow }

fun DrawScope.drawMark(kind: Mark, color: Color, strokePx: Float, progress: Float = 1f) {
    if (progress <= 0f) return
    val w = size.width
    val h = size.height
    val p = progress.coerceIn(0f, 1f)
    when (kind) {
        Mark.Cross -> {
            val a = (p * 2f).coerceAtMost(1f)
            val b = ((p - 0.5f) * 2f).coerceIn(0f, 1f)
            drawLine(color, Offset(.2f * w, .2f * h), Offset((.2f + .6f * a) * w, (.2f + .6f * a) * h), strokePx, StrokeCap.Butt)
            if (b > 0f) drawLine(color, Offset(.8f * w, .2f * h), Offset((.8f - .6f * b) * w, (.2f + .6f * b) * h), strokePx, StrokeCap.Butt)
        }
        Mark.Ring -> drawArc(
            color, -90f, 360f * p, false,
            topLeft = Offset(.18f * w, .18f * h),
            size = Size(.64f * w, .64f * h),
            style = Stroke(strokePx),
        )
        Mark.Arrow -> {
            val a = (p * 1.6f).coerceAtMost(1f)
            val b = ((p - 0.6f) / 0.4f).coerceIn(0f, 1f)
            drawLine(color, Offset(.5f * w, .82f * h), Offset(.5f * w, (.82f - .62f * a) * h), strokePx, StrokeCap.Butt)
            if (b > 0f) {
                drawLine(color, Offset(.5f * w, .2f * h), Offset((.5f - .2f * b) * w, (.2f + .2f * b) * h), strokePx, StrokeCap.Butt)
                drawLine(color, Offset(.5f * w, .2f * h), Offset((.5f + .2f * b) * w, (.2f + .2f * b) * h), strokePx, StrokeCap.Butt)
            }
        }
    }
}

@Composable
fun MarkGlyph(kind: Mark, color: Color, size: Dp, stroke: Dp, progress: Float = 1f) {
    Canvas(Modifier.size(size)) { drawMark(kind, color, stroke.toPx(), progress) }
}

// ───────────── componente de bază ─────────────

@Composable
private fun Label(text: String, color: Color = LocalP.current.sub, modifier: Modifier = Modifier) {
    Text(text.uppercase(RO), style = Tag, color = color, modifier = modifier, maxLines = 1)
}

/** Tastă rotundă cu cursă: coboară peste „umbra” ei când e apăsată. */
@Composable
private fun RoundKey(
    size: Dp,
    color: Color,
    enabled: Boolean,
    description: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val p = LocalP.current
    val haptic = LocalHapticFeedback.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val travel by animateFloatAsState(if (pressed) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = 1400f), label = "key")
    Box(Modifier.size(width = size, height = size + 4.dp), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.offset(y = 4.dp).size(size).clip(CircleShape).background(if (p.dark) Color.Black else Color(0x33000000)))
        Box(
            Modifier.offset(y = (3.5f * travel).dp).size(size).clip(CircleShape)
                .background(if (enabled) color else p.key.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = src, indication = null, enabled = enabled,
                    onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() },
                )
                .semantics { role = Role.Button; contentDescription = description },
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

@Composable
private fun PillKey(text: String, enabled: Boolean, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier.height(34.dp).graphicsLayer { val s = if (pressed) 0.95f else 1f; scaleX = s; scaleY = s }
            .clip(RoundedCornerShape(50)).background(if (enabled) Signal else Signal.copy(alpha = 0.4f))
            .clickable(interactionSource = src, indication = null, enabled = enabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
            }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text.uppercase(RO), style = mono(11.sp, FontWeight.Bold, 0.08f), color = OnSignal) }
}

// ───────────── ecrane ─────────────

@Composable
fun AppScreen(a: MainActivity) {
    val p = if (isSystemInDarkTheme()) DarkP else LightP
    val scheme = if (p.dark) darkColorScheme(
        primary = Signal, onPrimary = OnSignal, background = p.body, surface = p.panel,
        onSurface = p.ink, onBackground = p.ink, surfaceContainerLow = p.panel, surfaceContainer = p.panel,
        surfaceContainerHigh = p.panel, outline = p.hair, onSurfaceVariant = p.sub,
    ) else lightColorScheme(
        primary = Signal, onPrimary = OnSignal, background = p.body, surface = p.panel,
        onSurface = p.ink, onBackground = p.ink, surfaceContainerLow = p.panel, surfaceContainer = p.panel,
        surfaceContainerHigh = p.panel, outline = p.hair, onSurfaceVariant = p.sub,
    )
    CompositionLocalProvider(LocalP provides p) {
        MaterialTheme(colorScheme = scheme) {
            Surface(Modifier.fillMaxSize(), color = p.body) {
                if (!a.hasPerm) PermissionScreen(a) else MainScreen(a)
            }
        }
    }
}

/** Wordmark: „genie” cu punctul lui i înlocuit de LED-ul portocaliu. */
@Composable
private fun Wordmark(size: TextUnit = 22.sp) {
    val p = LocalP.current
    val style = mono(size, FontWeight.Bold, -0.04f)
    val dot = (size.value * 0.22f).dp
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.semantics { contentDescription = "genie" }) {
        Text("gen", style = style, color = p.ink)
        Box(contentAlignment = Alignment.TopCenter) {
            Text("ı", style = style, color = p.ink)
            Box(Modifier.offset(x = (size.value * 0.027f).dp, y = (size.value * 0.106f).dp).size(dot).clip(CircleShape).background(Signal))
        }
        Text("e", style = style, color = p.ink)
    }
}

@Composable
private fun PermissionScreen(a: MainActivity) {
    val p = LocalP.current
    Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 420.dp)) {
            Label("G-01 / sortator de galerie")
            Spacer(Modifier.height(14.dp))
            Wordmark(40.sp)
            Spacer(Modifier.height(28.dp))
            listOf(
                "01" to "← la coș",
                "02" to "↑ în album",
                "03" to "→ păstrezi",
                "04" to "ții apăsat = poza întreagă",
            ).forEach { (n, t) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                    Text(n, style = Body, color = Signal, modifier = Modifier.width(36.dp))
                    Text(t, style = Body, color = p.ink)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Nimic nu se execută până nu apeși APLICĂ. La acces alege „Permite tot”.",
                style = mono(11.sp), color = p.sub,
            )
            Spacer(Modifier.height(32.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundKey(64.dp, Signal, true, "Dă acces la galerie", { a.requestPerm() }) {
                    MarkGlyph(Mark.Arrow, OnSignal, 26.dp, 2.5.dp)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Label("acces galerie", p.ink)
                    Text(
                        "Setări aplicație", style = mono(11.sp), color = p.sub,
                        modifier = Modifier.clickable { a.openAppSettings() }.padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}

private enum class Dir { Left, Right }

@Composable
private fun MainScreen(a: MainActivity) {
    val p = LocalP.current
    var folderTarget by remember { mutableStateOf<MediaItem?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var fling by remember { mutableStateOf<Dir?>(null) }
    val snack = remember { SnackbarHostState() }

    LaunchedEffect(a.status) {
        val msg = a.status ?: return@LaunchedEffect
        a.status = null
        snack.showSnackbar(msg)
    }

    Scaffold(
        containerColor = p.body,
        snackbarHost = {
            SnackbarHost(snack) { d ->
                Snackbar(containerColor = p.solid, contentColor = p.onSolid, shape = RoundedCornerShape(8.dp)) {
                    Text(d.visuals.message, style = mono(12.sp))
                }
            }
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            TopBar(a, onSettings = { showSettings = true })

            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                when {
                    a.loading -> Label("se încarcă…")
                    a.deck.isEmpty() -> EmptyState(a)
                    else -> {
                        val top = a.deck[0]
                        val next = a.deck.getOrNull(1)
                        if (next != null) key(next.id) {
                            Photo(next, a, Modifier.fillMaxSize().graphicsLayer { scaleX = 0.97f; scaleY = 0.97f; alpha = 0.35f }, interactive = false)
                        }
                        key(top.id) {
                            SwipeCard(
                                item = top, a = a,
                                fling = fling, onFlingDone = { fling = null },
                                onLeft = { a.delete(top) },
                                onRight = { a.keep(top) },
                                onUp = { folderTarget = top },
                            )
                        }
                    }
                }
            }

            val top = a.deck.firstOrNull()
            val idle = top != null && fling == null
            Row(
                Modifier.fillMaxWidth().widthIn(max = 520.dp).align(Alignment.CenterHorizontally)
                    .padding(start = 28.dp, end = 28.dp, top = 18.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                KeyWithLabel("01", "coș") {
                    RoundKey(68.dp, p.key, idle, "Aruncă la coș", { fling = Dir.Left }) { MarkGlyph(Mark.Cross, p.ink, 26.dp, 2.5.dp) }
                }
                KeyWithLabel("02", "album") {
                    RoundKey(68.dp, Signal, top != null, "Mută într-un album", { folderTarget = top }) { MarkGlyph(Mark.Arrow, OnSignal, 26.dp, 2.5.dp) }
                }
                KeyWithLabel("03", "păstrez") {
                    RoundKey(68.dp, p.solid, idle, "Păstrează", { fling = Dir.Right }) { MarkGlyph(Mark.Ring, p.onSolid, 26.dp, 2.5.dp) }
                }
            }
        }
    }

    folderTarget?.let { item ->
        FolderSheet(a, onPick = { a.moveTo(item, it); folderTarget = null }, onDismiss = { folderTarget = null })
    }
    if (showSettings) SettingsSheet(a) { showSettings = false }
    a.summary?.let { SummarySheet(it) { a.summary = null } }
}

@Composable
private fun KeyWithLabel(n: String, label: String, key: @Composable () -> Unit) {
    val p = LocalP.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        key()
        Spacer(Modifier.height(10.dp))
        Row {
            Text(n, style = Tag, color = Signal)
            Spacer(Modifier.width(6.dp))
            Label(label, p.sub)
        }
    }
}

@Composable
private fun TopBar(a: MainActivity, onSettings: () -> Unit) {
    val p = LocalP.current
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Wordmark()
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(a.pending.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                PillKey(if (a.busy) "lucrez…" else "aplică ${pad(a.pending.size)}", !a.busy) { a.applyPending() }
            }
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier.size(40.dp).clip(CircleShape).clickable { onSettings() }
                    .semantics { role = Role.Button; contentDescription = "Setări" },
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) { Box(Modifier.size(4.dp).clip(CircleShape).background(p.ink)) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(if (a.loading) "----" else pad(a.deck.size, 4), style = Readout, color = p.ink)
            Spacer(Modifier.width(8.dp))
            Label("rămase", modifier = Modifier.padding(bottom = 7.dp))
            Spacer(Modifier.weight(1f))
            val canUndo = a.undoCount > 0
            Row(
                Modifier.clip(RoundedCornerShape(50)).border(1.dp, if (canUndo) p.ink else p.hair, RoundedCornerShape(50))
                    .clickable(enabled = canUndo) { a.undo() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .semantics { role = Role.Button; contentDescription = "Anulează ultima decizie" },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("↶", style = mono(12.sp, FontWeight.Bold), color = if (canUndo) p.ink else p.hair)
                Spacer(Modifier.width(6.dp))
                Label("undo", if (canUndo) p.ink else p.hair)
            }
        }
    }
}

@Composable
private fun EmptyState(a: MainActivity) {
    val p = LocalP.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
        MarkGlyph(Mark.Ring, p.ink, 56.dp, 3.dp)
        Spacer(Modifier.height(18.dp))
        Label("gata", p.ink)
        Spacer(Modifier.height(6.dp))
        Text(
            if (a.pending.isEmpty()) "Nimic de sortat. Pozele noi apar aici."
            else "Apasă APLICĂ pentru cele ${a.pending.size} decizii.",
            style = mono(12.sp), color = p.sub,
        )
    }
}

private data class Indicator(val code: String, val label: String, val bg: Color, val fg: Color)

@Composable
private fun SwipeCard(
    item: MediaItem,
    a: MainActivity,
    fling: Dir?,
    onFlingDone: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    onUp: () -> Unit,
) {
    val p = LocalP.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val ctx = LocalContext.current
    val noMotion = remember {
        AndroidSettings.Global.getFloat(ctx.contentResolver, AndroidSettings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    var dx by remember { mutableFloatStateOf(0f) }
    var dy by remember { mutableFloatStateOf(0f) }
    var armed by remember { mutableStateOf(false) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val xThr = w * 0.30f
        val yThr = h * 0.16f

        suspend fun flyOut(target: Float, then: () -> Unit) {
            if (!noMotion) {
                animate(dx, target, animationSpec = tween(220, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))) { v, _ -> dx = v }
            }
            then()
        }

        LaunchedEffect(fling) {
            val f = fling ?: return@LaunchedEffect
            if (!noMotion) {
                val to = if (f == Dir.Left) -xThr * 1.05f else xThr * 1.05f
                animate(0f, to, animationSpec = tween(160)) { v, _ -> dx = v }
            }
            flyOut(if (f == Dir.Left) -w * 1.4f else w * 1.4f) {
                onFlingDone()
                if (f == Dir.Left) onLeft() else onRight()
            }
        }

        val horizontal = abs(dx) >= abs(dy)
        val pLeft = if (horizontal) (-dx / xThr).coerceIn(0f, 1f) else 0f
        val pRight = if (horizontal) (dx / xThr).coerceIn(0f, 1f) else 0f
        val pUp = if (!horizontal) (-dy / yThr).coerceIn(0f, 1f) else 0f

        Box(
            Modifier.fillMaxSize()
                .graphicsLayer {
                    translationX = dx
                    translationY = dy.coerceAtMost(0f) * 0.6f
                    rotationZ = (dx / w) * 6f
                }
                .pointerInput(item.id, w, h) {
                    detectDragGestures(
                        onDragEnd = {
                            val x = dx
                            val y = dy
                            armed = false
                            scope.launch {
                                when {
                                    x > xThr && abs(x) > abs(y) -> flyOut(w * 1.4f, onRight)
                                    x < -xThr && abs(x) > abs(y) -> flyOut(-w * 1.4f, onLeft)
                                    y < -yThr && abs(y) > abs(x) -> {
                                        onUp()
                                        launch { animate(x, 0f, animationSpec = spring()) { v, _ -> dx = v } }
                                        animate(y, 0f, animationSpec = spring()) { v, _ -> dy = v }
                                    }
                                    else -> {
                                        launch { animate(x, 0f, animationSpec = spring(dampingRatio = 0.7f)) { v, _ -> dx = v } }
                                        animate(y, 0f, animationSpec = spring(dampingRatio = 0.7f)) { v, _ -> dy = v }
                                    }
                                }
                            }
                        },
                        onDragCancel = { dx = 0f; dy = 0f; armed = false },
                    ) { change, drag ->
                        change.consume()
                        dx += drag.x
                        dy += drag.y
                        val over = (abs(dx) > xThr && abs(dx) > abs(dy)) || (dy < -yThr && abs(dy) > abs(dx))
                        if (over && !armed) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        armed = over
                    }
                },
        ) {
            Photo(item, a, Modifier.fillMaxSize())

            val kind = when {
                pLeft > 0f -> Mark.Cross
                pRight > 0f -> Mark.Ring
                pUp > 0f -> Mark.Arrow
                else -> null
            }
            if (kind != null) {
                val prog = maxOf(pLeft, pRight, pUp)
                val ind = when (kind) {
                    Mark.Cross -> Indicator("01", "coș", Graphite, Paper)
                    Mark.Ring -> Indicator("03", "păstrez", Paper, Graphite)
                    Mark.Arrow -> Indicator("02", "album", Signal, OnSignal)
                }
                Column(
                    Modifier.align(Alignment.Center).graphicsLayer { alpha = 0.35f + 0.65f * prog },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(132.dp).clip(CircleShape).background(ind.bg), contentAlignment = Alignment.Center) {
                        MarkGlyph(kind, ind.fg, 72.dp, 5.dp, prog)
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.clip(RoundedCornerShape(4.dp)).background(ind.bg).padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Text("${ind.code} ${ind.label.uppercase(RO)}", style = mono(11.sp, FontWeight.Bold, 0.1f), color = ind.fg)
                    }
                }
            }
        }
    }
}

@Composable
private fun Photo(item: MediaItem, a: MainActivity, modifier: Modifier, interactive: Boolean = true) {
    val p = LocalP.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var peek by remember { mutableStateOf(false) }
    val date = remember(item.dateSec) {
        SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date(item.dateSec * 1000))
    }
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).background(p.panel)
            .then(
                if (!interactive) Modifier else Modifier.pointerInput(item.id) {
                    detectTapGestures(onPress = {
                        val job = scope.launch { delay(220); peek = true }
                        tryAwaitRelease()
                        job.cancel()
                        peek = false
                    })
                }
            ),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(ctx).data(item.uri).build(),
            contentDescription = item.name,
            imageLoader = a.imageLoader,
            contentScale = if (peek) ContentScale.Fit else ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (!peek) {
            Chip(date, Modifier.align(Alignment.TopStart).padding(10.dp))
            Chip(formatSize(item.size) + if (item.isVideo) " · VIDEO" else "", Modifier.align(Alignment.TopEnd).padding(10.dp))
            Chip(item.relPath.trimEnd('/').substringAfterLast('/').ifEmpty { "—" }, Modifier.align(Alignment.BottomStart).padding(10.dp))
        }
        if (item.isVideo && !peek) {
            Box(
                Modifier.align(Alignment.Center).size(60.dp).clip(CircleShape)
                    .background(Color(0xCC141414))
                    .clickable(enabled = interactive) { a.openExternal(item) }
                    .semantics { role = Role.Button; contentDescription = "Redă video" },
                contentAlignment = Alignment.Center,
            ) { Text("▶", style = mono(18.sp, FontWeight.Bold), color = Paper) }
        }
    }
}

@Composable
private fun Chip(text: String, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xB3141414)).padding(horizontal = 7.dp, vertical = 4.dp)) {
        Text(text.uppercase(RO), style = mono(10.sp, FontWeight.Medium, 0.06f), color = Paper, maxLines = 1)
    }
}

// ───────────── foi de jos ─────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Sheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val p = LocalP.current
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = state, containerColor = p.panel,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        dragHandle = {
            Box(Modifier.padding(top = 10.dp, bottom = 6.dp).size(width = 32.dp, height = 3.dp).clip(RoundedCornerShape(2.dp)).background(p.hair))
        },
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp)) { content() }
    }
}

@Composable
private fun SheetHeader(code: String, title: String) {
    val p = LocalP.current
    Row(Modifier.padding(horizontal = 22.dp, vertical = 8.dp), verticalAlignment = Alignment.Bottom) {
        Text(code, style = Tag, color = Signal, modifier = Modifier.padding(bottom = 3.dp))
        Spacer(Modifier.width(10.dp))
        Text(title, style = mono(20.sp, FontWeight.Bold, -0.02f), color = p.ink)
    }
}

@Composable
private fun Hairline() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 22.dp).height(1.dp).background(LocalP.current.hair))
}

@Composable
private fun IndexRow(index: Int, text: String, trailing: (@Composable () -> Unit)? = null, onClick: (() -> Unit)?) {
    val p = LocalP.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(pad(index, 2), style = Tag, color = p.sub, modifier = Modifier.width(34.dp))
        Text(text, style = BodyStrong, color = p.ink, modifier = Modifier.weight(1f), maxLines = 1)
        trailing?.invoke()
    }
}

@Composable
private fun MonoField(value: String, onChange: (String) -> Unit, placeholder: String, onDone: () -> Unit, modifier: Modifier) {
    val p = LocalP.current
    Box(
        modifier.height(48.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, p.ink, RoundedCornerShape(8.dp)).padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) Text(placeholder, style = BodyStrong, color = p.sub)
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            textStyle = BodyStrong.copy(color = p.ink),
            cursorBrush = SolidColor(Signal),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FolderSheet(a: MainActivity, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val p = LocalP.current
    var creating by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }

    fun create() {
        val made = a.addFolder(name) ?: return
        name = ""; creating = false
        onPick(made)
    }

    Sheet(onDismiss) {
        SheetHeader("02", "Album")
        Spacer(Modifier.height(6.dp))
        if (!creating) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { creating = true }.padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(Signal), contentAlignment = Alignment.Center) {
                    Text("+", style = mono(14.sp, FontWeight.Bold), color = OnSignal)
                }
                Spacer(Modifier.width(12.dp))
                Label("album nou", p.ink)
            }
        } else {
            LaunchedEffect(Unit) { focus.requestFocus() }
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                MonoField(name, { name = it }, "Nume album", { create() }, Modifier.weight(1f).focusRequester(focus))
                Spacer(Modifier.width(10.dp))
                PillKey("creează", name.isNotBlank()) { create() }
            }
        }
        Hairline()
        LazyColumn(Modifier.heightIn(max = 460.dp)) {
            itemsIndexed(a.folders.toList(), key = { _, f -> f }) { i, f ->
                IndexRow(i + 1, f, trailing = { MarkGlyph(Mark.Arrow, p.sub, 16.dp, 1.6.dp) }) { onPick(f) }
            }
        }
    }
}

@Composable
private fun SettingsSheet(a: MainActivity, onDismiss: () -> Unit) {
    val p = LocalP.current
    var newName by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }

    Sheet(onDismiss) {
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                SheetHeader("00", "Setări")
                Label("albume", modifier = Modifier.padding(start = 22.dp, top = 12.dp, bottom = 4.dp))
                Hairline()
            }
            itemsIndexed(a.folders.toList(), key = { _, f -> f }) { i, f ->
                IndexRow(i + 1, f, trailing = {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).clickable { a.removeFolder(f) }
                            .semantics { role = Role.Button; contentDescription = "Scoate $f" },
                        contentAlignment = Alignment.Center,
                    ) { MarkGlyph(Mark.Cross, p.sub, 14.dp, 1.6.dp) }
                }, onClick = null)
            }
            item {
                Row(Modifier.padding(horizontal = 22.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    MonoField(newName, { newName = it }, "Album nou", { a.addFolder(newName); newName = "" }, Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    PillKey("adaugă", newName.isNotBlank()) { a.addFolder(newName); newName = "" }
                }
                Text(
                    "Scos din listă nu înseamnă șters. Pozele mutate rămân în galerie.",
                    style = mono(10.sp), color = p.sub, modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp),
                )

                Label("sortare", modifier = Modifier.padding(start = 22.dp, top = 22.dp, bottom = 4.dp))
                Hairline()
                ToggleRow("Cele mai vechi primele", a.oldestFirst) { a.setOldest(!a.oldestFirst) }
                ToggleRow(
                    if (a.canManageMedia) "Fără confirmări: activ" else "Fără confirmări la APLICĂ",
                    a.canManageMedia,
                ) { if (!a.canManageMedia) a.openManageMedia() }

                Label("decizii", modifier = Modifier.padding(start = 22.dp, top = 22.dp, bottom = 4.dp))
                Hairline()
                if (a.pending.isNotEmpty()) {
                    IndexRow(1, "Renunță la ${a.pending.size} neaplicate") { a.clearPending() }
                }
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        .clickable { if (confirmReset) { a.resetKept(); confirmReset = false } else confirmReset = true }
                        .padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (confirmReset) "Apasă iar: reia toată galeria" else "Arată din nou pozele păstrate",
                        style = BodyStrong, color = if (confirmReset) Signal else p.ink,
                    )
                }
            }
        }
    }
}

/** Comutator ca un LED pe aparat: punct portocaliu aprins / gol. */
@Composable
private fun ToggleRow(text: String, on: Boolean, onClick: () -> Unit) {
    val p = LocalP.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { onClick() }.padding(horizontal = 22.dp)
            .semantics { role = Role.Switch },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = BodyStrong, color = p.ink, modifier = Modifier.weight(1f))
        Box(
            Modifier.size(14.dp).clip(CircleShape)
                .background(if (on) Signal else Color.Transparent)
                .border(1.5.dp, if (on) Signal else p.sub, CircleShape),
        )
    }
}

@Composable
private fun SummarySheet(sum: Summary, onDismiss: () -> Unit) {
    val p = LocalP.current
    Sheet(onDismiss) {
        SheetHeader("--", "Raport")
        Column(Modifier.padding(horizontal = 22.dp)) {
            if (sum.trashed > 0) {
                Spacer(Modifier.height(10.dp))
                Text(formatSize(sum.bytes), style = mono(48.sp, FontWeight.Medium, -0.03f), color = p.ink)
                Label("eliberați")
                Spacer(Modifier.height(18.dp))
            }
        }
        Hairline()
        if (sum.trashed > 0) ReportRow("01", "coș", sum.trashed)
        sum.perFolder.forEach { (f, n) -> ReportRow("02", f, n) }
        Hairline()
        Column(Modifier.padding(horizontal = 22.dp, vertical = 10.dp)) {
            if (sum.trashed > 0) Text("Coșul Android păstrează pozele 30 de zile.", style = mono(10.sp), color = p.sub)
            if (sum.failed > 0) Text("${sum.failed} nu s-au putut muta (nume duplicat). Au rămas pe loc.", style = mono(10.sp), color = p.sub)
            if (sum.canceled && sum.left > 0) Text("Anulat la mijloc: ${sum.left} decizii în așteptare.", style = mono(10.sp), color = p.sub)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                PillKey("ok", true) { onDismiss() }
            }
        }
    }
}

@Composable
private fun ReportRow(code: String, label: String, n: Int) {
    val p = LocalP.current
    Row(Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(code, style = Tag, color = Signal, modifier = Modifier.width(34.dp))
        Text(label.uppercase(RO), style = mono(12.sp, FontWeight.Medium, 0.06f), color = p.ink, modifier = Modifier.weight(1f))
        Text(pad(n), style = mono(16.sp, FontWeight.Medium), color = p.ink)
    }
}
