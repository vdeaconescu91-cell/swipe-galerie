package ro.vlad.swipegalerie

import android.provider.Settings as AndroidSettings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// ───────────── lumea: camera obscură ─────────────

object Ink {
    val Ground = Color(0xFF0D0B0A)   // negrul camerei
    val Tray = Color(0xFF171412)     // tava de developare
    val Tray2 = Color(0xFF221E1B)
    val Line = Color(0xFF332D28)
    val Amber = Color(0xFFE8A33D)    // lumina de siguranță
    val OnAmber = Color(0xFF1A1206)
    val Cream = Color(0xFFF1E6D2)    // creion gras alb
    val Grease = Color(0xFFD2553A)   // creion gras roșu, doar pe X
    val Muted = Color(0xFFA39A8F)
    val Faint = Color(0xFF8A8178)
}

val Display = FontFamily(
    Font(R.font.genie_semibold, FontWeight.SemiBold),
    Font(R.font.genie_extrabold, FontWeight.ExtraBold),
)

private val Tnum = "tnum"

private val GenieType = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontFamily = Display, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp),
        headlineMedium = headlineMedium.copy(fontFamily = Display, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
        titleLarge = titleLarge.copy(fontFamily = Display, fontWeight = FontWeight.SemiBold),
    )
}

private val GenieColors = darkColorScheme(
    primary = Ink.Amber, onPrimary = Ink.OnAmber,
    secondary = Ink.Cream, onSecondary = Ink.Ground,
    background = Ink.Ground, onBackground = Ink.Cream,
    surface = Ink.Tray, onSurface = Ink.Cream,
    surfaceVariant = Ink.Tray2, onSurfaceVariant = Ink.Muted,
    surfaceContainerLowest = Ink.Ground, surfaceContainerLow = Ink.Tray,
    surfaceContainer = Ink.Tray, surfaceContainerHigh = Ink.Tray2, surfaceContainerHighest = Ink.Tray2,
    outline = Ink.Line, outlineVariant = Ink.Line,
    error = Ink.Grease, onError = Ink.Cream,
    inverseSurface = Ink.Cream, inverseOnSurface = Ink.Ground, inversePrimary = Ink.OnAmber,
)

fun formatSize(b: Long): String = when {
    b >= 1L shl 30 -> String.format(Locale("ro"), "%.1f GB", b / (1024.0 * 1024 * 1024))
    b >= 1L shl 20 -> String.format(Locale("ro"), "%.1f MB", b / (1024.0 * 1024))
    else -> "${b / 1024} KB"
}

// ───────────── semnele de creion gras ─────────────

enum class Mark { Cross, Ring, Arrow }

private fun markPaths(kind: Mark, s: Size): List<Path> {
    val w = s.width
    val h = s.height
    return when (kind) {
        Mark.Cross -> listOf(
            Path().apply { moveTo(.20f * w, .18f * h); quadraticTo(.54f * w, .44f * h, .80f * w, .82f * h) },
            Path().apply { moveTo(.79f * w, .20f * h); quadraticTo(.44f * w, .52f * h, .22f * w, .80f * h) },
        )
        Mark.Ring -> listOf(Path().apply {
            // o buclă trasă de mână, puțin peste o tură, ca pe o foaie de contact
            val n = 56
            for (i in 0..n) {
                val t = i / n.toFloat()
                val ang = -2.3 + t * 2 * PI * 1.08
                val r = 0.36f + 0.022f * sin(t * PI * 3).toFloat() + 0.03f * t
                val x = .5f * w + cos(ang).toFloat() * r * w
                val y = .5f * h + sin(ang).toFloat() * r * h * 0.9f
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
        })
        Mark.Arrow -> listOf(
            Path().apply { moveTo(.50f * w, .86f * h); quadraticTo(.46f * w, .52f * h, .50f * w, .16f * h) },
            Path().apply { moveTo(.28f * w, .38f * h); lineTo(.50f * w, .15f * h); lineTo(.72f * w, .37f * h) },
        )
    }
}

fun DrawScope.drawMark(kind: Mark, progress: Float, color: Color, strokePx: Float) {
    if (progress <= 0f) return
    val measures = markPaths(kind, size).map { p -> PathMeasure().apply { setPath(p, false) } }
    val lengths = measures.map { it.length }
    var remaining = progress.coerceIn(0f, 1f) * lengths.sum()
    val style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (i in measures.indices) {
        if (remaining <= 0f) break
        val seg = Path()
        val l = min(remaining, lengths[i])
        measures[i].getSegment(0f, l, seg, true)
        drawPath(seg, color, style = style)
        remaining -= l
    }
}

@Composable
fun MarkGlyph(kind: Mark, color: Color, size: Dp, stroke: Dp, progress: Float = 1f) {
    Canvas(Modifier.size(size)) { drawMark(kind, progress, color, stroke.toPx()) }
}

private fun colorOf(kind: Mark) = when (kind) {
    Mark.Cross -> Ink.Grease
    Mark.Ring -> Ink.Cream
    Mark.Arrow -> Ink.Amber
}

@Composable
private fun UndoGlyph(color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val st = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(Path().apply {
            moveTo(.26f * w, .44f * h)
            cubicTo(.50f * w, .18f * h, .92f * w, .34f * h, .80f * w, .70f * h)
            quadraticTo(.74f * w, .84f * h, .56f * w, .84f * h)
        }, color, style = st)
        drawPath(Path().apply {
            moveTo(.34f * w, .22f * h); lineTo(.24f * w, .45f * h); lineTo(.48f * w, .52f * h)
        }, color, style = st)
    }
}

/** Logo: bucla de păstrare în ambră, cu scânteia de la capătul firului. */
@Composable
fun GenieLogo(size: Dp) {
    Canvas(Modifier.size(size)) {
        drawMark(Mark.Ring, 1f, Ink.Amber, size.toPx() * 0.085f)
        drawCircle(Ink.Cream, radius = size.toPx() * 0.055f, center = Offset(this.size.width * 0.80f, this.size.height * 0.20f))
    }
}

// ───────────── ecrane ─────────────

@Composable
fun AppScreen(a: MainActivity) {
    MaterialTheme(colorScheme = GenieColors, typography = GenieType) {
        Surface(Modifier.fillMaxSize(), color = Ink.Ground) {
            if (!a.hasPerm) PermissionScreen(a) else MainScreen(a)
        }
    }
}

@Composable
private fun PermissionScreen(a: MainActivity) {
    Box(Modifier.fillMaxSize().padding(horizontal = 28.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 420.dp)) {
            GenieLogo(56.dp)
            Spacer(Modifier.height(28.dp))
            Text("genie", style = MaterialTheme.typography.displaySmall, color = Ink.Cream)
            Spacer(Modifier.height(12.dp))
            Text(
                "Îți arăt galeria poză cu poză. Tragi la stânga ca s-o arunci, la dreapta ca s-o păstrezi, în sus ca s-o pui într-un album. Ții apăsat pe ea ca s-o vezi întreagă.",
                style = MaterialTheme.typography.bodyLarge, color = Ink.Muted,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "La acces alege „Permite tot”. Cu „Selectează poze” văd doar ce bifezi.",
                style = MaterialTheme.typography.bodyMedium, color = Ink.Faint,
            )
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = { a.requestPerm() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
            ) { Text("Dă acces la galerie", style = MaterialTheme.typography.titleMedium) }
            TextButton(onClick = { a.openAppSettings() }, modifier = Modifier.fillMaxWidth()) {
                Text("Deschide setările aplicației", color = Ink.Muted)
            }
        }
    }
}

private enum class Dir { Left, Right }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(a: MainActivity) {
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
        containerColor = Ink.Ground,
        snackbarHost = { SnackbarHost(snack) },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            TopBar(a, onSettings = { showSettings = true })

            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                when {
                    a.loading -> CircularProgressIndicator(color = Ink.Amber, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
                    a.deck.isEmpty() -> EmptyState(a)
                    else -> {
                        val top = a.deck[0]
                        val next = a.deck.getOrNull(1)
                        if (next != null) key(next.id) {
                            Photo(next, a, Modifier.fillMaxSize().graphicsLayer { scaleX = 0.96f; scaleY = 0.96f; alpha = 0.45f }, interactive = false)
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
                Modifier.fillMaxWidth().widthIn(max = 560.dp).align(Alignment.CenterHorizontally)
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ActionPill(Mark.Cross, "Coș", Ink.Grease.copy(alpha = 0.16f), Ink.Grease, idle, Modifier.weight(1f)) { fling = Dir.Left }
                ActionPill(Mark.Arrow, "Album", Ink.Amber, Ink.OnAmber, top != null, Modifier.weight(1f)) { folderTarget = top }
                ActionPill(Mark.Ring, "Păstrez", Ink.Cream, Ink.Ground, idle, Modifier.weight(1f)) { fling = Dir.Right }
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
private fun TopBar(a: MainActivity, onSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(64.dp).padding(start = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = { a.undo() }, enabled = a.undoCount > 0) {
            UndoGlyph(if (a.undoCount > 0) Ink.Cream else Ink.Line)
        }
        Spacer(Modifier.width(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                if (a.loading) "–" else "${a.deck.size}",
                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = Tnum),
                color = Ink.Cream,
            )
            Spacer(Modifier.width(6.dp))
            Text("rămase", style = MaterialTheme.typography.labelLarge, color = Ink.Faint, modifier = Modifier.padding(bottom = 5.dp))
        }
        Spacer(Modifier.weight(1f))
        AnimatedVisibility(a.pending.isNotEmpty(), enter = fadeIn() + scaleIn(initialScale = 0.9f), exit = fadeOut() + scaleOut(targetScale = 0.9f)) {
            Button(
                onClick = { a.applyPending() },
                enabled = !a.busy,
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 18.dp),
                modifier = Modifier.height(40.dp),
            ) {
                Text(
                    if (a.busy) "Lucrez…" else "Aplică · ${a.pending.size}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = Tnum, fontWeight = FontWeight.SemiBold),
                )
            }
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Outlined.Settings, contentDescription = "Setări", tint = Ink.Muted)
        }
    }
}

@Composable
private fun ActionPill(
    kind: Mark,
    label: String,
    container: Color,
    content: Color,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val press = remember { MutableInteractionSource() }
    val pressed by press.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, spring(dampingRatio = 0.6f, stiffness = 900f), label = "press")
    Button(
        onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() },
        enabled = enabled,
        interactionSource = press,
        modifier = modifier.height(58.dp).graphicsLayer { scaleX = scale; scaleY = scale },
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container, contentColor = content,
            disabledContainerColor = Ink.Tray, disabledContentColor = Ink.Line,
        ),
    ) {
        MarkGlyph(kind, if (enabled) content else Ink.Line, 18.dp, 2.6.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
            maxLines = 1,
        )
    }
}

@Composable
private fun EmptyState(a: MainActivity) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
        MarkGlyph(Mark.Ring, Ink.Cream, 72.dp, 5.dp)
        Spacer(Modifier.height(20.dp))
        Text("Ai trecut prin tot.", style = MaterialTheme.typography.titleLarge, color = Ink.Cream)
        Spacer(Modifier.height(6.dp))
        Text(
            if (a.pending.isEmpty()) "Pozele noi apar aici când le faci."
            else "Apasă „Aplică” ca să se execute cele ${a.pending.size} decizii.",
            style = MaterialTheme.typography.bodyMedium, color = Ink.Muted,
        )
    }
}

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
                animate(dx, target, animationSpec = tween(240, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))) { v, _ -> dx = v }
            }
            then()
        }

        LaunchedEffect(fling) {
            val f = fling ?: return@LaunchedEffect
            // butoanele trag semnul la fel ca degetul, apoi aruncă poza
            if (!noMotion) {
                val to = if (f == Dir.Left) -xThr * 1.05f else xThr * 1.05f
                animate(0f, to, animationSpec = tween(180)) { v, _ -> dx = v }
            }
            flyOut(if (f == Dir.Left) -w * 1.4f else w * 1.4f) {
                // întâi resetăm cererea, apoi decizia, fără suspendare între ele,
                // ca următoarea poză să nu moștenească gestul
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
                    rotationZ = (dx / w) * 8f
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

            // semnul se desenează pe poză pe măsură ce tragi
            val kind = when {
                pLeft > 0f -> Mark.Cross
                pRight > 0f -> Mark.Ring
                pUp > 0f -> Mark.Arrow
                else -> null
            }
            if (kind != null) {
                val p = maxOf(pLeft, pRight, pUp)
                Canvas(Modifier.align(Alignment.Center).size(200.dp)) {
                    drawMark(kind, p, colorOf(kind).copy(alpha = 0.95f), 14.dp.toPx())
                }
                val label = when (kind) {
                    Mark.Cross -> "La coș"
                    Mark.Ring -> "Păstrez"
                    Mark.Arrow -> "În album"
                }
                Text(
                    label,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = Display, fontWeight = FontWeight.SemiBold),
                    color = colorOf(kind),
                    modifier = Modifier.align(Alignment.Center).padding(top = 250.dp).graphicsLayer { alpha = p },
                )
            }
        }
    }
}

// Developare: din ambră întunecată (ca hârtia în tavă) până la culorile reale.
private val DEV_START = floatArrayOf(
    .393f * .5f, .769f * .5f, .189f * .5f, 0f, 0f,
    .349f * .42f, .686f * .42f, .168f * .42f, 0f, 0f,
    .272f * .3f, .534f * .3f, .131f * .3f, 0f, 0f,
    0f, 0f, 0f, 1f, 0f,
)
private val IDENTITY = floatArrayOf(
    1f, 0f, 0f, 0f, 0f,
    0f, 1f, 0f, 0f, 0f,
    0f, 0f, 1f, 0f, 0f,
    0f, 0f, 0f, 1f, 0f,
)

private fun developFilter(t: Float): ColorFilter? {
    if (t >= 1f) return null
    val m = FloatArray(20) { i -> DEV_START[i] + (IDENTITY[i] - DEV_START[i]) * t }
    return ColorFilter.colorMatrix(ColorMatrix(m))
}

@Composable
private fun Photo(item: MediaItem, a: MainActivity, modifier: Modifier, interactive: Boolean = true) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var peek by remember { mutableStateOf(false) }
    val noMotion = remember {
        AndroidSettings.Global.getFloat(ctx.contentResolver, AndroidSettings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    // doar poza de sus se developează; cea din spate stă deja „developată”, doar estompată
    val dev = remember(item.id) { Animatable(if (interactive && !noMotion) 0f else 1f) }
    var loaded by remember(item.id) { mutableStateOf(false) }
    LaunchedEffect(loaded) {
        if (loaded && dev.value < 1f) dev.animateTo(1f, tween(300, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)))
    }
    val date = remember(item.dateSec) {
        SimpleDateFormat("d MMM yyyy", Locale("ro")).format(Date(item.dateSec * 1000))
    }
    Box(
        modifier.clip(RoundedCornerShape(28.dp)).background(Ink.Tray)
            .then(
                if (!interactive) Modifier else Modifier.pointerInput(item.id) {
                    // ține apăsat: vezi poza întreagă, fără margini tăiate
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
            colorFilter = developFilter(dev.value),
            onSuccess = { loaded = true },
            onError = { loaded = true },
            modifier = Modifier.fillMaxSize(),
        )
        if (item.isVideo && !peek) {
            Box(
                Modifier.align(Alignment.Center).size(64.dp).clip(CircleShape)
                    .background(Ink.Ground.copy(alpha = 0.72f))
                    .clickable(enabled = interactive) { a.openExternal(item) },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.PlayArrow, contentDescription = "Redă video", tint = Ink.Cream, modifier = Modifier.size(32.dp)) }
        }
        if (!peek) Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Ink.Ground.copy(alpha = 0.85f))))
                .padding(start = 20.dp, end = 20.dp, top = 44.dp, bottom = 16.dp),
        ) {
            Text(
                "$date  ·  ${formatSize(item.size)}${if (item.isVideo) "  ·  video" else ""}",
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = Tnum),
                color = Ink.Cream,
            )
            Text(item.relPath.trimEnd('/'), style = MaterialTheme.typography.labelMedium, color = Ink.Muted)
        }
    }
}

// ───────────── foi de jos ─────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FolderSheet(a: MainActivity, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    var creating by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun create() {
        val made = a.addFolder(name) ?: return
        name = ""
        creating = false
        onPick(made)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = Ink.Tray) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp)) {
            Text(
                "Mută în album",
                style = MaterialTheme.typography.titleLarge, color = Ink.Cream,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
            Spacer(Modifier.height(10.dp))

            if (!creating) {
                ListItem(
                    headlineContent = { Text("Album nou", color = Ink.Amber, style = MaterialTheme.typography.titleMedium) },
                    leadingContent = { Icon(Icons.Outlined.Add, contentDescription = null, tint = Ink.Amber) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { creating = true }.padding(horizontal = 8.dp),
                )
            } else {
                LaunchedEffect(Unit) { focus.requestFocus() }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        placeholder = { Text("Numele albumului") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { create() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Ink.Amber, unfocusedBorderColor = Ink.Line, cursorColor = Ink.Amber,
                        ),
                        modifier = Modifier.weight(1f).focusRequester(focus),
                    )
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { create() },
                        enabled = name.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(56.dp),
                    ) { Text("Creează") }
                }
            }
            HorizontalDivider(color = Ink.Line, modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp))

            LazyColumn(Modifier.heightIn(max = 460.dp)) {
                items(a.folders.toList(), key = { it }) { f ->
                    ListItem(
                        headlineContent = { Text(f, style = MaterialTheme.typography.titleMedium, color = Ink.Cream) },
                        leadingContent = { MarkGlyph(Mark.Arrow, Ink.Amber, 22.dp, 2.4.dp) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { onPick(f) }.padding(horizontal = 8.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(a: MainActivity, onDismiss: () -> Unit) {
    var newName by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val rowColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = Ink.Tray) {
        LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Row(Modifier.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    GenieLogo(28.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("genie", style = MaterialTheme.typography.headlineMedium, color = Ink.Cream)
                }
                SectionTitle("Albume")
            }
            items(a.folders.toList(), key = { it }) { f ->
                ListItem(
                    headlineContent = { Text(f, color = Ink.Cream) },
                    trailingContent = {
                        IconButton(onClick = { a.removeFolder(f) }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Scoate $f", tint = Ink.Faint)
                        }
                    },
                    colors = rowColors,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
            item {
                Row(Modifier.padding(horizontal = 24.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName, onValueChange = { newName = it },
                        placeholder = { Text("Album nou") }, singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { a.addFolder(newName); newName = "" }),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ink.Amber, unfocusedBorderColor = Ink.Line, cursorColor = Ink.Amber),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { a.addFolder(newName); newName = "" },
                        enabled = newName.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(56.dp),
                    ) { Text("Adaugă") }
                }
                Text(
                    "Albumele scoase dispar doar din listă. Pozele mutate deja rămân în galerie.",
                    style = MaterialTheme.typography.bodySmall, color = Ink.Faint,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                )

                SectionTitle("Sortare")
                ListItem(
                    headlineContent = { Text("Cele mai vechi primele", color = Ink.Cream) },
                    trailingContent = {
                        Switch(
                            checked = a.oldestFirst, onCheckedChange = { a.setOldest(it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = Ink.Amber, checkedThumbColor = Ink.OnAmber),
                        )
                    },
                    colors = rowColors, modifier = Modifier.padding(horizontal = 8.dp),
                )
                ListItem(
                    headlineContent = { Text("Fără confirmări la Aplică", color = Ink.Cream) },
                    supportingContent = {
                        Text(
                            if (a.canManageMedia) "Activat" else "Android cere acum confirmare la fiecare lot. Activează „Gestionare media”.",
                            color = Ink.Muted,
                        )
                    },
                    trailingContent = {
                        if (!a.canManageMedia) TextButton(onClick = { a.openManageMedia() }) { Text("Activează") }
                        else MarkGlyph(Mark.Ring, Ink.Cream, 22.dp, 2.4.dp)
                    },
                    colors = rowColors, modifier = Modifier.padding(horizontal = 8.dp),
                )

                SectionTitle("Decizii")
                if (a.pending.isNotEmpty()) {
                    ListItem(
                        headlineContent = { Text("Renunță la cele ${a.pending.size} neaplicate", color = Ink.Cream) },
                        supportingContent = { Text("Pozele revin în pachet, nimic nu se șterge", color = Ink.Muted) },
                        colors = rowColors,
                        modifier = Modifier.clickable { a.clearPending() }.padding(horizontal = 8.dp),
                    )
                }
                ListItem(
                    headlineContent = {
                        Text(
                            if (confirmReset) "Apasă din nou ca să reiei toată galeria" else "Arată din nou pozele păstrate",
                            color = if (confirmReset) Ink.Grease else Ink.Cream,
                        )
                    },
                    colors = rowColors,
                    modifier = Modifier.clickable {
                        if (confirmReset) { a.resetKept(); confirmReset = false } else confirmReset = true
                    }.padding(horizontal = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SummarySheet(sum: Summary, onDismiss: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = Ink.Tray) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 20.dp)) {
            if (sum.trashed > 0) {
                Text(
                    formatSize(sum.bytes),
                    style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = Tnum),
                    color = Ink.Cream,
                )
                Text("eliberați din galerie", style = MaterialTheme.typography.titleMedium, color = Ink.Muted)
                Spacer(Modifier.height(18.dp))
                SummaryRow(Mark.Cross, Ink.Grease, "La coș", sum.trashed)
                Text(
                    "Se pot recupera 30 de zile din coșul Android.",
                    style = MaterialTheme.typography.bodySmall, color = Ink.Faint,
                    modifier = Modifier.padding(start = 36.dp, bottom = 6.dp),
                )
            } else {
                Text("Albume la zi", style = MaterialTheme.typography.headlineMedium, color = Ink.Cream)
                Spacer(Modifier.height(14.dp))
            }
            sum.perFolder.forEach { (folder, n) -> SummaryRow(Mark.Arrow, Ink.Amber, folder, n) }
            if (sum.failed > 0) {
                Text(
                    "${sum.failed} nu s-au putut muta (de obicei există deja un fișier cu același nume). Au rămas pe loc.",
                    style = MaterialTheme.typography.bodySmall, color = Ink.Muted, modifier = Modifier.padding(top = 8.dp),
                )
            }
            if (sum.canceled && sum.left > 0) {
                Text(
                    "Ai anulat la mijloc. ${sum.left} decizii au rămas în așteptare.",
                    style = MaterialTheme.typography.bodySmall, color = Ink.Muted, modifier = Modifier.padding(top = 8.dp),
                )
            }
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.Cream, contentColor = Ink.Ground),
            ) { Text("Gata", style = MaterialTheme.typography.titleMedium.copy(fontFamily = Display, fontWeight = FontWeight.SemiBold)) }
        }
    }
}

@Composable
private fun SummaryRow(kind: Mark, color: Color, label: String, n: Int) {
    Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        MarkGlyph(kind, color, 22.dp, 2.4.dp)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = Ink.Cream, modifier = Modifier.weight(1f))
        Text("$n", style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = Tnum), color = Ink.Muted)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = Ink.Amber,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 4.dp),
    )
}

