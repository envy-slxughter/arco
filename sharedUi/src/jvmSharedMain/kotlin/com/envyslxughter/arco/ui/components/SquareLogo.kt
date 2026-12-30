package com.envyslxughter.arco.ui.components

import com.envyslxughter.arco.ui.screens.ARTIST_DIAL_PAGE_KEY
import com.envyslxughter.arco.ui.screens.SPEED_DIAL_PAGE_KEYS
import com.envyslxughter.arco.ui.theme.LocalNowPlayingTint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import kotlin.math.roundToInt
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.envyslxughter.arco.ui.haptics.Haptic
import com.envyslxughter.arco.ui.haptics.rememberHaptics
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.exp
import kotlin.math.min

/** The mark is wider than tall: the arch spans 60 units and rises 48, in a 5:4 box. */
const val SQUARE_LOGO_ASPECT = 5f / 4f

/** The mark's own geometry, in units: outer arch radius, inner radius, leg below the centre. */
private const val LOGO_OUTER_R = 30f
private const val LOGO_INNER_R = 18f
private const val LOGO_LEG = 18f
private const val LOGO_DOT_R = 6f
private const val LOGO_DOT_DROP = 6f
private const val LOGO_ARC_OUTER_R = 15f
private const val LOGO_ARC_INNER_R = 10f

/** The whole mark's height in units: the top of the outer band to the bottom of the legs. */
private const val LOGO_HEIGHT_UNITS = 48f

private const val DIM_ALPHA = 0.2f

/** Segments the outer arch is cut into for the pull, spinner and build animations. */
private const val LOGO_SEGMENTS = 10

/** Segments plus the dot. */
private const val LOGO_SQUARES = LOGO_SEGMENTS + 1

private const val SEGMENT_DEGREES = 180f / LOGO_SEGMENTS

/** The loop the spinner runs round: the arch from its left leg, over the top, to its right leg. */
private const val LOOP_LENGTH = 10f

/** Where the spinner comes to rest when a refresh ends. */
private const val STOP_AT = 8f

/**
 * The order the arch lights in as the logo builds itself back up: from the
 * left leg over the top to the right leg, then the dot.
 */
private val BUILD_ORDER = IntArray(LOGO_SEGMENTS) { it }

/** How far, in segments, the light trails behind the spinner's head. */
private const val TRAIL_LENGTH = 1.6f

/** One lap of the spinner. */
private const val SPIN_SECONDS = 1.1f

/** How long the logo takes to build itself back up after a refresh. */
private const val BUILD_MS = 7 * 110

private enum class LogoMode { Rest, Spin, Build }

/**
 * The app's mark: an arch with a dot in its doorway and a faint inner arc,
 * drawn in pieces so it can come apart and go back together.
 *
 * At rest the arch and dot are solid and the inner arc faint. Pulled down, the
 * arch lights from the left leg over the top as [pullFraction] goes to 1.
 * While [refreshing], a single light runs clockwise along the arch; when the
 * refresh ends it carries on to [STOP_AT], stops there, and the logo builds
 * itself back up from the left leg.
 */
@Composable
fun SquareLogo(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground,
    refreshing: Boolean = false,
    pullFraction: () -> Float = { 0f },
) {
    var mode by remember { mutableStateOf(LogoMode.Rest) }
    var head by remember { mutableFloatStateOf(STOP_AT) }
    // How far the spin has taken over from the pulled squares, and how far the
    // logo has built itself back up.
    val spinIn = remember { Animatable(0f) }
    val built = remember { Animatable(1f) }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            if (mode != LogoMode.Spin) {
                mode = LogoMode.Spin
                launch {
                    spinIn.snapTo(0f)
                    spinIn.animateTo(1f, tween(180))
                }
            }
            var last = androidx.compose.runtime.withFrameNanos { it }
            while (true) {
                val now = androidx.compose.runtime.withFrameNanos { it }
                head = (head + (now - last) / 1_000_000_000f / SPIN_SECONDS * LOOP_LENGTH) % LOOP_LENGTH
                last = now
            }
        } else if (mode == LogoMode.Spin) {
            // On round to A3, then stop there.
            var last = androidx.compose.runtime.withFrameNanos { it }
            while (true) {
                val now = androidx.compose.runtime.withFrameNanos { it }
                val step = (now - last) / 1_000_000_000f / SPIN_SECONDS * LOOP_LENGTH
                last = now
                val left = ((STOP_AT - head) % LOOP_LENGTH + LOOP_LENGTH) % LOOP_LENGTH
                if (step >= left) {
                    head = STOP_AT
                    break
                }
                head = (head + step) % LOOP_LENGTH
            }
            built.snapTo(0f)
            mode = LogoMode.Build
            built.animateTo(1f, tween(BUILD_MS, easing = LinearEasing))
            mode = LogoMode.Rest
        }
    }

    Canvas(modifier = modifier.aspectRatio(SQUARE_LOGO_ASPECT)) {
        val s = size.height / LOGO_HEIGHT_UNITS
        val cx = size.width / 2f
        val cy = size.height / 2f + LOGO_DOT_DROP * s
        val pull = pullFraction().coerceIn(0f, 1f)
        val currentMode = mode
        val spin = spinIn.value
        val buildLit = 1f + built.value * (BUILD_ORDER.size - 1)

        fun pieceAlpha(index: Int): Float {
            // Pulled: the arch lights from the left leg over the top, the dot last.
            val rest = DIM_ALPHA + (1f - DIM_ALPHA) * (pull * LOGO_SQUARES - index).coerceIn(0f, 1f)
            return when (currentMode) {
                LogoMode.Rest -> rest
                LogoMode.Spin -> {
                    var behind = (head - index) % LOOP_LENGTH
                    if (behind < 0f) behind += LOOP_LENGTH
                    val spinning = DIM_ALPHA + (1f - DIM_ALPHA) * exp(-behind / TRAIL_LENGTH)
                    rest + (spinning - rest) * spin
                }
                LogoMode.Build -> {
                    val idx = if (index >= LOGO_SEGMENTS) LOGO_SEGMENTS - 1 else index
                    val order = BUILD_ORDER.indexOf(idx)
                    if (order < 0) DIM_ALPHA
                    else DIM_ALPHA + (1f - DIM_ALPHA) * (buildLit - order).coerceIn(0f, 1f)
                }
            }
        }

        val band = (LOGO_OUTER_R - LOGO_INNER_R) * s
        val midR = (LOGO_OUTER_R + LOGO_INNER_R) / 2f * s

        // The outer arch, in segments so the light can run round it.
        for (i in 0 until LOGO_SEGMENTS) {
            val a = pieceAlpha(i)
            if (a <= 0.001f) continue
            drawArc(
                color = color.copy(alpha = color.alpha * a),
                startAngle = 180f + i * SEGMENT_DEGREES,
                sweepAngle = SEGMENT_DEGREES + 0.8f,
                useCenter = false,
                topLeft = Offset(cx - midR, cy - midR),
                size = Size(midR * 2f, midR * 2f),
                style = Stroke(width = band, cap = StrokeCap.Butt),
            )
        }
        // The legs the arch stands on, lit with the segment at each end.
        for ((x, a) in listOf(cx - midR to pieceAlpha(0), cx + midR to pieceAlpha(LOGO_SEGMENTS - 1))) {
            if (a <= 0.001f) continue
            drawLine(
                color = color.copy(alpha = color.alpha * a),
                start = Offset(x, cy),
                end = Offset(x, cy + LOGO_LEG * s),
                strokeWidth = band,
                cap = StrokeCap.Butt,
            )
        }

        // The faint inner arc.
        val arcR = (LOGO_ARC_OUTER_R + LOGO_ARC_INNER_R) / 2f * s
        drawArc(
            color = color.copy(alpha = color.alpha * DIM_ALPHA),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - arcR, cy - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = (LOGO_ARC_OUTER_R - LOGO_ARC_INNER_R) * s, cap = StrokeCap.Butt),
        )

        // The dot in the doorway: it runs down while the light is out and comes back with the build.
        val dotAlpha = when (currentMode) {
            LogoMode.Spin -> DIM_ALPHA + (1f - DIM_ALPHA) * (1f - spin)
            else -> pieceAlpha(LOGO_SQUARES - 1)
        }
        drawCircle(
            color = color.copy(alpha = color.alpha * dotAlpha),
            radius = LOGO_DOT_R * s,
            center = Offset(cx, cy + LOGO_DOT_DROP * s),
        )
    }
}

/** The mark's height at rest, in the list's first row. */
val HOME_LOGO_LARGE = 60.dp

/** The mark's width at rest: [HOME_LOGO_LARGE] high, in the mark's 5:4 box. */
val HOME_LOGO_WIDTH = HOME_LOGO_LARGE * SQUARE_LOGO_ASPECT

/** Space the list reserves at its top for the mark, so the first section clears it. */
val HOME_LOGO_RESERVE = 72.dp

/**
 * The mark on Home: in the list's first row at rest, and there for both
 * dials; scrolled on past them, it rides up to the top left, level with the
 * account button, at the same size.
 *
 * Meant to be drawn above the top bar, which is why it is not part of the list:
 * the fade the bar lays over scrolled content would otherwise wash it out.
 * [topPadding] is the list's own top content padding, from which the mark's
 * two resting places are measured.
 */
/**
 * One bump for each square that fills as the page is pulled down, the same
 * count [SquareLogo] lights them by. Only on the way down: letting go, or the
 * pull springing back, stays quiet. Shared by Home's mark and Library's, so a
 * pull feels the same on both tabs.
 */
@Composable
fun LogoPullHaptics(refreshing: Boolean, pullFraction: () -> Float) {
    val haptics = rememberHaptics()
    val latestRefreshing by rememberUpdatedState(refreshing)
    val latestPullFraction by rememberUpdatedState(pullFraction)
    LaunchedEffect(Unit) {
        var filled = 0
        snapshotFlow { (latestPullFraction().coerceIn(0f, 1f) * LOGO_SQUARES).toInt() }
            .collect { now ->
                if (now > filled && !latestRefreshing) haptics.play(Haptic.Bump)
                filled = now
            }
    }
}

/**
 * The Arco mark's colour where the app's own colour is picked by hand (the
 * app does not match the playing song): null to wear the song's colour.
 */
val LocalLogoTint = androidx.compose.runtime.compositionLocalOf<Color?> { null }

/**
 * How far Home's mark has risen from its place at rest to its pinned place in
 * the top bar, 0 to 1, for what is laid out beside it (the category chips).
 */
fun homeMarkRise(listState: LazyListState, travelPx: Float, restPx: Float, lift: Float = 0f): Float {
    if (travelPx <= 0f) return lift.coerceIn(0f, 1f)
    val scrolled = homeMarkScrolled(listState, travelPx, restPx)
    return maxOf(scrolled / travelPx, lift).coerceIn(0f, 1f)
}

/**
 * How far the list has gone past where Home's mark rests, in px, for the mark
 * to rise by: measured from the page the list opens on (the speed dial, or the
 * artists' dial where it is the first). Measured from whichever dial page was
 * showing, the mark came down as the Artists page came up into view from the
 * feed, and went back up as that page took the mark up with it: a bump.
 */
internal fun homeMarkScrolled(listState: LazyListState, travelPx: Float, restPx: Float): Float {
    val visible = listState.layoutInfo.visibleItemsInfo
    val first = visible.firstOrNull { it.index <= 2 && it.key in SPEED_DIAL_PAGE_KEYS }
        ?: visible.firstOrNull { it.index <= 1 && it.key == ARTIST_DIAL_PAGE_KEY }
    return when {
        first != null -> restPx - first.offset
        listState.firstVisibleItemIndex == 0 -> listState.firstVisibleItemScrollOffset.toFloat()
        else -> travelPx
    }
}

@Composable
fun HomeStickyLogo(
    listState: LazyListState,
    topPadding: Dp,
    refreshing: Boolean,
    pullFraction: () -> Float,
    modifier: Modifier = Modifier,
    /**
     * A tap on the mark, or null for none. Home's mark takes one only while a
     * category filters the page: the tap goes back to the whole of Home.
     */
    onLogoClick: (() -> Unit)? = null,
    /** Drawn beside the mark and moving with it, e.g. the app's name. */
    trailing: @Composable RowScope.() -> Unit = {},
    /**
     * 0 to 1: how far up into its pinned place the mark is held whatever the
     * scroll, for a page whose title needs the room beside the mark (Home's
     * Artists page, under the category chips).
     */
    lift: () -> Float = { 0f },
) {
    // The Google theme: the top bar shows the pull (see [MarkPull]); the mark holds still.
    val pullIndicator = MarkPull.indicator
    val handsOff = pullIndicator != null
    if (!handsOff) LogoPullHaptics(refreshing = refreshing, pullFraction = pullFraction)
    // Where the mark sits at rest, and where it ends up pinned: centred on the
    // top bar, whose content is 52dp high with TopBarContentGap (12dp) below it.
    // It rides up there with the page but never shrinks.
    val restTop = topPadding - 20.dp
    val pinnedTop = topPadding - 12.dp - 26.dp - HOME_LOGO_LARGE / 2
    // As tall as the mark's lowest place reaches, so the mark is inside its
    // parent wherever it rides: a tap on it lands only there. Moved in
    // placement rather than in a graphics layer, so where it takes taps is
    // where it is drawn.
    Box(modifier.fillMaxWidth().height(restTop + HOME_LOGO_LARGE)) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .offset {
                val travel = (restTop - pinnedTop).toPx()
                // Measured from the page Home opens on (see homeMarkScrolled):
                // the mark rides up as the list leaves that page, to the place
                // the Artists page holds it at, and stays there over the feed.
                val rest = HOME_LOGO_RESERVE.toPx()
                val scrolled = homeMarkScrolled(listState, travel, rest)
                val held = maxOf(scrolled.coerceIn(0f, travel), travel * lift().coerceIn(0f, 1f))
                IntOffset(0, (restTop.toPx() - held).roundToInt())
            }
            // Clear of the account button on the right.
            .padding(start = PAGE_GUTTER, end = 84.dp)
            .height(HOME_LOGO_LARGE),
    ) {
        SquareLogo(
            // Wears the playing song's colour (or the colour picked for the
            // app); its own while nothing plays.
            // The Google theme: the song's first colour, as the player shows it.
            color = com.envyslxughter.arco.ui.player.googleSongColors()?.primary
                ?: LocalLogoTint.current ?: LocalNowPlayingTint.current ?: MaterialTheme.colorScheme.onBackground,
            refreshing = refreshing && !handsOff,
            pullFraction = if (handsOff) ({ 0f }) else pullFraction,
            modifier = Modifier
                .fillMaxHeight()
                .then(
                    if (onLogoClick != null) {
                        Modifier.clickable(
                            interactionSource = null,
                            indication = null,
                            onClick = onLogoClick,
                        )
                    } else {
                        Modifier
                    },
                ),
        )
        trailing()
    }
    // The Google theme: Material 3's indicator for the pull, out from under
    // the mark's row (and the category chips beside it, drawn over this layer).
    pullIndicator?.invoke(refreshing, pullFraction, restTop + HOME_LOGO_LARGE, Modifier.align(Alignment.TopCenter))
    }
}
