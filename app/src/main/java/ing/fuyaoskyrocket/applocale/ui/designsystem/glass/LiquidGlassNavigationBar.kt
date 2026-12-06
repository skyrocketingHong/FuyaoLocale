// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0
//
// Ported from the miuix example (component/liquid/LiquidGlassNavigationBar.kt):
// https://github.com/compose-miuix-ui/miuix — Apache-2.0.
// Adapted from Kyant0/AndroidLiquidGlass — https://github.com/Kyant0/AndroidLiquidGlass (Apache 2.0).
//
// Fuyao Locale adjustments:
// - Colours arrive as parameters (AppUiTheme palette defaults) instead of reading
//   MiuixTheme,
//   so the bar also works under the Material You style. The MIUIX style maps the miuix
//   palette onto the Material colour roles, keeping both themes consistent.
// - The cross-platform `platform()` padding branch is collapsed to the Android path.
// - `isBlurActive` is derived from the backdrop: a null backdrop means the effect is
//   unavailable (or RenderEffect is unsupported) and the bar falls back to a solid pill.

package ing.fuyaoskyrocket.applocale.ui.designsystem.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.highlight.BloomStroke
import top.yukonga.miuix.kmp.blur.highlight.Highlight
import top.yukonga.miuix.kmp.blur.highlight.LightPosition
import top.yukonga.miuix.kmp.blur.highlight.LightSource
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.sensor.rememberDeviceTilt
import top.yukonga.miuix.kmp.theme.LocalContentColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

private val GlassDockInset = 4.dp

internal fun glassTabOffset(page: Float, availableWidth: Float, tabCount: Int): Float {
    if (tabCount <= 1 || availableWidth <= 0f) return 0f
    val measuredTabWidth = (availableWidth / tabCount).roundToInt()
    return (availableWidth - measuredTabWidth) * (page / (tabCount - 1))
}
private val LocalIosTabScale = staticCompositionLocalOf { { 1f } }

private val iosIndicatorSpecular: Highlight = Highlight(
    width = 1.dp,
    alpha = 1f,
    style = BloomStroke(
        color = Color.White.copy(alpha = 0.12f),
        innerBlurRadius = 2.0.dp,
        primaryLight = LightSource(
            position = LightPosition(0.5f, -0.3f, -0.05f),
            color = Color.White,
            intensity = 1f,
        ),
        secondaryLight = LightSource(
            position = LightPosition(0.5f, 0.8f, -0.5f),
            color = Color.White,
            intensity = 0.4f,
        ),
        dualPeak = true,
    ),
)

// Mirrors HighlightStyle.kt's LIGHT_REF — keep in sync.
private const val LIGHT_REF_X = 0.5f
private const val LIGHT_REF_Y = 0.7f
private const val GRAVITY_DIR_THRESHOLD_SQ = 0.01f // |g_xy| > 0.1, ≈ 6° tilt

// 3° quantization step for the gravity direction: finer changes are imperceptible.
private const val GRAVITY_ANGLE_STEP_RAD = (3.0 * PI / 180.0).toFloat()

/**
 * In-screen-plane gravity direction angle (radians, quantized to 3° steps).
 *
 * Returned as [State] so the read can be deferred to the draw phase: the sensor writes tilt
 * state unthrottled (~50Hz), and a composition-time read would recompose the whole caller
 * scope on every tick. The derivedStateOf equality check then drops draw invalidations to
 * quantization-step crossings.
 */
@Composable
private fun rememberQuantizedGravityAngle(): State<Float> {
    val tiltState = rememberDeviceTilt()
    return remember(tiltState) {
        derivedStateOf {
            val tilt = tiltState.value
            val gx = tilt.gravityX
            val gy = tilt.gravityY
            val gMagSq = gx * gx + gy * gy
            if (gMagSq > GRAVITY_DIR_THRESHOLD_SQ) {
                (atan2(gy, gx) / GRAVITY_ANGLE_STEP_RAD).roundToInt() * GRAVITY_ANGLE_STEP_RAD
            } else {
                // Near-flat: the in-plane gravity direction is unstable, pin to (0, -1).
                (-PI / 2).toFloat()
            }
        }
    }
}

/**
 * [base] with its `dualPeak` primary light rotated to the gravity angle plus [extraDegrees].
 * Read `.value` only at draw time (see [rememberQuantizedGravityAngle]); the rotated copy is
 * cached, re-allocating only when the angle crosses a quantization step.
 */
@Composable
private fun rememberGravityRotatedHighlight(
    base: Highlight,
    extraDegrees: Float,
): State<Highlight> {
    if (!LocalAppMotionEnabled.current) return rememberUpdatedState(base)
    val gravityAngle = rememberQuantizedGravityAngle()
    return remember(gravityAngle, base, extraDegrees) {
        derivedStateOf {
            val baseStyle = base.style as BloomStroke
            val basePrimary = baseStyle.primaryLight
            val rad = gravityAngle.value + (extraDegrees * PI / 180.0).toFloat()
            base.copy(
                style = baseStyle.copy(
                    primaryLight = basePrimary.copy(
                        position = LightPosition(
                            x = LIGHT_REF_X + cos(rad),
                            y = LIGHT_REF_Y + sin(rad),
                            z = basePrimary.position.z,
                        ),
                    ),
                ),
            )
        }
    }
}

/**
 * Resolved colour roles for the glass bar. [container] is the capsule surface (the
 * bar applies its own 0.4f alpha on top), [indicator] the sliding active-tab
 * highlight, [content] the resting tab foreground, and [activeContent] the
 * foreground of the active-tab sampling and indicator copies.
 */
@Immutable
data class GlassNavigationColors(
    val container: Color,
    val indicator: Color,
    val content: Color,
    val activeContent: Color,
)

/**
 * An accessibility-only action offered on the CURRENT tab (round-8 035): the
 * keyboard/screen-reader equivalent of the touch double tap. Null hides it.
 */
@Immutable
class GlassTabAction(
    val label: String,
    val onAction: () -> Unit,
)

/**
 * The Liquid Glass bottom tab bar from the miuix example, rendered against the page
 * content captured into [backdrop] by `LiquidGlassScaffold`. When [backdrop] is null
 * the bar degrades to a solid floating capsule with the same drag-to-switch interaction.
 *
 * [enabled] gates every navigation entry point (tap semantics, keyboard, drag release):
 * while false the bar keeps drawing — including in-flight exit animations — but drops
 * its focus, key, gesture, and activation layers, and a gesture that started before
 * the gate closed cannot commit a route change after it closes.
 *
 * [onItemTap] reports a classified single touch tap on a tab — selected or not —
 * without navigating; the double-tap pairing lives with the caller. [currentTabAction]
 * adds one custom accessibility action on the active tab only.
 *
 * Colours are read from the resolved [GlassNavigationColors]; passing [colors] is the
 * explicit form, while the legacy [accentColor]/[contentColor]/[containerColor]
 * parameters are kept for call compatibility and build the same object when
 * [colors] is null.
 */
@Composable
fun LiquidGlassNavigationBar(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onItemClick: (Int) -> Unit,
    backdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = AppUiTheme.palette.accent,
    contentColor: Color = AppUiTheme.palette.surfaceContent,
    containerColor: Color = AppUiTheme.palette.secondarySurface,
    badge: (Int) -> (@Composable () -> Unit)? = { null },
    colors: GlassNavigationColors? = null,
    onItemTap: (Int) -> Unit = {},
    currentTabAction: GlassTabAction? = null,
    pagerState: PagerState? = null,
) {
    val resolvedColors = colors ?: GlassNavigationColors(
        container = containerColor,
        indicator = accentColor,
        content = contentColor,
        activeContent = accentColor,
    )
    val isBlurActive = backdrop != null
    val isDark = AppUiTheme.palette.background.luminance() < .5f
    val motionEnabled = LocalAppMotionEnabled.current
    val pillShape = remember { CircleShape }
    val containerColorWithAlpha = if (isBlurActive) {
        resolvedColors.container.copy(alpha = 0.4f)
    } else {
        resolvedColors.container
    }

    val tabsBackdrop = rememberLayerBackdrop()
    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val animationScope = rememberCoroutineScope()
    val horizontalInsetPx = with(density) { GlassDockInset.roundToPx() }
    val tabsCount = items.size

    var tabWidthPx by remember { mutableFloatStateOf(0f) }
    var totalWidthPx by remember { mutableFloatStateOf(0f) }

    val offsetAnimation = remember { Animatable(0f) }
    val rubberBandPx = with(density) { 4.dp.toPx() }
    val panelOffset by remember(rubberBandPx, motionEnabled) {
        derivedStateOf {
            if (!motionEnabled || totalWidthPx == 0f) {
                0f
            } else {
                val fraction = (offsetAnimation.value / totalWidthPx).coerceIn(-1f, 1f)
                rubberBandPx * fraction.sign * EaseOut.transform(abs(fraction))
            }
        }
    }

    val actualIndex by rememberUpdatedState(selectedIndex)
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val onItemClickUpdated by rememberUpdatedState(onItemClick)
    // Deferred reads (drag release, keys) must see the latest gate, not the value
    // captured when the gesture started.
    val enabledUpdated by rememberUpdatedState(enabled)
    val onItemTapUpdated by rememberUpdatedState(onItemTap)

    fun indexAt(positionX: Float): Int {
        if (tabWidthPx == 0f) return actualIndex
        val logicalX = if (isLtr) positionX else totalWidthPx - positionX
        return ((logicalX - horizontalInsetPx) / tabWidthPx)
            .toInt()
            .coerceIn(0, tabsCount - 1)
    }

    fun activateTab(index: Int) {
        if (enabledUpdated && index in items.indices) onItemClickUpdated(index)
    }

    val dampedDrag = remember(animationScope, pagerState, tabsCount, density, isLtr, motionEnabled, touchSlop) {
        var startIndex = 0
        var displacement = 0f
        var dragging = false
        var pointerPage = 0f
        DampedDragAnimation(
            animationScope = animationScope,
            pagePosition = {
                if (motionEnabled && pagerState != null) {
                    (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, items.lastIndex.toFloat())
                } else actualIndex.toFloat()
            },
            pagerMovingTo = { target -> pagerState != null && pagerState.isScrollInProgress && pagerState.targetPage == target },
            valueRange = 0f..items.lastIndex.toFloat(),
            initialScale = 1f,
            pressedScale = 78f / 56f,
            motionEnabled = motionEnabled,
            canDrag = { position -> position.x in 0f..totalWidthPx },
            onDragStarted = { position ->
                startIndex = indexAt(position.x)
                pointerPage = startIndex.toFloat()
                displacement = 0f
                dragging = false
            },
            onDragStopped = {
                val target = if (dragging) pointerPage.roundToInt() else startIndex
                activateTab(target)
                if (dragging) finishPreview(target)
                dragging = false
                animationScope.launch {
                    offsetAnimation.animateTo(0f, if (motionEnabled) spring(1f, 300f, 0.5f) else snap())
                }
            },
            onDragCancelled = {
                if (dragging) finishPreview(null)
                dragging = false
                animationScope.launch {
                    offsetAnimation.animateTo(0f, if (motionEnabled) spring(1f, 300f, 0.5f) else snap())
                }
            },
            onTap = { position -> onItemTapUpdated(indexAt(position.x)) },
            onDrag = { _, dragAmount ->
                displacement += dragAmount.x
                if (tabWidthPx > 0f && (dragging || abs(displacement) > touchSlop)) {
                    val direction = if (isLtr) 1f else -1f
                    pointerPage = (startIndex + direction * displacement / tabWidthPx).coerceIn(valueRange)
                    if (dragging) movePreview(pointerPage) else startPreview(pointerPage)
                    dragging = true
                    val panelDrag = displacement
                    animationScope.launch { offsetAnimation.snapTo(panelDrag) }
                }
            },
        )
    }

    fun indicatorOffset() = glassTabOffset(dampedDrag.value, totalWidthPx - 2 * horizontalInsetPx, tabsCount)

    // Keyed on dampedDrag: the position lambda captures it; a stale capture would freeze the press spot.
    val interactiveHighlight = remember(animationScope, isLtr, dampedDrag) {
        InteractiveHighlight(
            animationScope = animationScope,
            position = { layerSize, _ ->
                val contentWidth = totalWidthPx - 2 * horizontalInsetPx
                val layerInset = (layerSize.width - contentWidth) / 2f
                val center = layerInset + indicatorOffset() + tabWidthPx.roundToInt() / 2f
                Offset(
                    x = if (isLtr) center else layerSize.width - center,
                    y = layerSize.height / 2f,
                )
            },
        )
    }

    // Read .value only inside highlight lambdas (draw phase), never in composition.
    val baseHighlight = rememberGravityRotatedHighlight(iosIndicatorSpecular, extraDegrees = -45f)
    val pillHighlight = rememberGravityRotatedHighlight(iosIndicatorSpecular, extraDegrees = 90f)

    val combinedBackdrop = backdrop?.let { rememberCombinedBackdrop(it, tabsBackdrop) }

    val navBarBottomPadding = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()
    val bottomPaddingValue = if (navBarBottomPadding != 0.dp) 8.dp + navBarBottomPadding else 36.dp

    val tabsContent: @Composable RowScope.() -> Unit = {
        items.forEachIndexed { index, item ->
            val interactionModifier = if (enabled) {
                Modifier
                    .semantics(mergeDescendants = true) {
                        selected = index == selectedIndex
                        role = Role.Tab
                        onClick {
                            activateTab(index)
                            true
                        }
                        // The keyboard/screen-reader equivalent of the touch
                        // double tap lives on the active tab only (round-8 035).
                        if (index == selectedIndex && currentTabAction != null) {
                            customActions = listOf(
                                CustomAccessibilityAction(currentTabAction.label) {
                                    currentTabAction.onAction()
                                    true
                                },
                            )
                        }
                    }
                    .onKeyEvent { event ->
                        val isActivationKey = event.key == Key.Enter ||
                            event.key == Key.NumPadEnter ||
                            event.key == Key.Spacebar
                        if (isActivationKey) {
                            if (event.type == KeyEventType.KeyUp) activateTab(index)
                            true
                        } else {
                            false
                        }
                    }
                    .focusable()
            } else {
                // Gated: no focus, keys, or activation semantics. The tab visuals,
                // including in-flight exit animations, keep rendering below.
                Modifier
            }
            TabVisual(item = item, index = index, badge = badge, modifier = interactionModifier)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                // The dock's outer frame IS the shared 16dp content frame (same
                // token as the lists and group cards); the capsule keeps only
                // its internal 4dp margin — never a second side inset.
                .padding(
                    bottom = bottomPaddingValue,
                    start = ing.fuyaoskyrocket.applocale.ui.designsystem.AppLayout.contentFrameMargin,
                    end = ing.fuyaoskyrocket.applocale.ui.designsystem.AppLayout.contentFrameMargin,
                )
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterStart,
        ) {
            fun pressedDockScale(width: Float): Float =
                if (backdrop == null) 1f else lerp(1f, 1f + with(density) { 16.dp.toPx() } / width.coerceAtLeast(1f), dampedDrag.pressProgress)

            Spacer(
                Modifier.matchParentSize().graphicsLayer {
                    translationX = panelOffset
                    val scale = pressedDockScale(size.width)
                    scaleX = scale
                    scaleY = scale
                }.dropShadow(
                    shape = pillShape,
                    shadow = Shadow(radius = 10.dp, color = Color.Black, alpha = if (isDark) 0.2f else 0.1f),
                ),
            )
            CompositionLocalProvider(LocalContentColor provides resolvedColors.content) {
                Row(
                    modifier = Modifier
                        .selectableGroup()
                        .onSizeChanged { coords ->
                            totalWidthPx = coords.width.toFloat()
                            val contentWidthPx = totalWidthPx - 2 * horizontalInsetPx
                            tabWidthPx = (contentWidthPx / tabsCount).coerceAtLeast(0f)
                        }
                        .drawWithContent {
                            translate(left = panelOffset) { this@drawWithContent.drawContent() }
                        }
                        .then(
                            if (backdrop != null) {
                                Modifier.drawBackdrop(
                                    backdrop = backdrop,
                                    shape = { pillShape },
                                    effects = {
                                        // 24dp lens refraction + 16dp press-scale reach, raised before blur() reads it.
                                        padding = maxOf(padding, 40.dp.toPx())
                                        vibrancy()
                                        blur(
                                            4.dp.toPx(),
                                            4.dp.toPx(),
                                        )
                                        lens(
                                            refractionHeight = 24.dp.toPx(),
                                            refractionAmount = 24.dp.toPx(),
                                        )
                                    },
                                    highlight = { baseHighlight.value.copy(alpha = 0.75f) },
                                    layerBlock = {
                                        val s = pressedDockScale(size.width)
                                        scaleX = s
                                        scaleY = s
                                    },
                                    onDrawSurface = { drawRect(containerColorWithAlpha) },
                                )
                            } else {
                                Modifier
                                    .background(containerColorWithAlpha, pillShape)
                            },
                        )
                        .then(
                            if (enabled) {
                                (
                                    if (isBlurActive && motionEnabled) {
                                        Modifier.clip(pillShape).then(interactiveHighlight.modifier)
                                            .then(interactiveHighlight.gestureModifier)
                                    } else {
                                        Modifier
                                    }
                                ).then(dampedDrag.modifier)
                            } else {
                                // Gated: drop every gesture layer. Dropping the pointerInput
                                // nodes restarts them, which cancels any in-flight drag and
                                // resets the press state while the exit visuals keep drawing.
                                Modifier
                            },
                        )
                        .height(64.dp)
                        .padding(GlassDockInset),
                    verticalAlignment = Alignment.CenterVertically,
                    content = tabsContent,
                )
            }

            if (backdrop != null) {
                CompositionLocalProvider(
                    LocalIosTabScale provides { lerp(1f, 1.2f, dampedDrag.pressProgress) },
                    LocalContentColor provides resolvedColors.activeContent,
                ) {
                    Row(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(GlassDockInset)
                            .clearAndSetSemantics {}
                            .alpha(0f)
                            .layerBackdrop(tabsBackdrop)
                            .graphicsLayer { translationX = panelOffset }
                            .drawBackdrop(
                                backdrop = backdrop,
                                shape = { pillShape },
                                effects = {
                                    vibrancy()
                                    blur(4.dp.toPx(), 4.dp.toPx())
                                    lens(
                                        refractionHeight = 24.dp.toPx(),
                                        refractionAmount = 24.dp.toPx(),
                                    )
                                },
                                onDrawSurface = { drawRect(containerColorWithAlpha) },
                            )
                            .then(if (motionEnabled) Modifier.clip(pillShape).then(interactiveHighlight.modifier) else Modifier),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Sampling copy for the refraction layer: pure visuals only, no
                        // focus, gestures, or activation semantics (clearAndSetSemantics
                        // above also hides the label text from the a11y tree).
                        items.forEachIndexed { index, item ->
                            TabVisual(item = item, index = index, badge = badge)
                        }
                    }
                }
            }

            if (tabWidthPx > 0f) {
                val tabWidthDp = with(density) { tabWidthPx.toDp() }
                Box(Modifier.matchParentSize().padding(GlassDockInset), contentAlignment = Alignment.CenterStart) {
                    if (combinedBackdrop != null) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    val progressOffset = indicatorOffset()
                                    translationX = if (isLtr) progressOffset + panelOffset else -progressOffset + panelOffset
                                }
                                .drawBackdrop(
                                    backdrop = combinedBackdrop,
                                    shape = { pillShape },
                                    effects = {
                                        val progress = dampedDrag.pressProgress
                                        lens(
                                            refractionHeight = 10.dp.toPx() * progress,
                                            refractionAmount = 14.dp.toPx() * progress,
                                            depthEffect = true,
                                            chromaticAberration = 0.5f,
                                        )
                                    },
                                    highlight = { pillHighlight.value.copy(alpha = dampedDrag.pressProgress) },
                                    layerBlock = {
                                        scaleX = dampedDrag.scaleX
                                        scaleY = dampedDrag.scaleY
                                        val stretch = if (motionEnabled) glassIndicatorStretch(dampedDrag.value) else 0f
                                        scaleX *= 1f + 0.18f * stretch
                                        scaleY *= 1f - 0.15f * stretch
                                    },
                                    onDrawSurface = {
                                        val progress = dampedDrag.pressProgress
                                        drawRect(
                                            color = if (!isDark) Color.Black.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.1f),
                                            alpha = 1f - progress,
                                        )
                                        drawRect(Color.Black.copy(alpha = 0.03f * progress))
                                    },
                                )
                                .innerShadow(shape = pillShape) {
                                    InnerShadow(
                                        radius = 8.dp * dampedDrag.pressProgress,
                                        color = Color.Black.copy(alpha = 0.15f),
                                        alpha = dampedDrag.pressProgress,
                                    )
                                }
                                .fillMaxHeight()
                                .width(tabWidthDp),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    val progressOffset = indicatorOffset()
                                    translationX = if (isLtr) progressOffset + panelOffset else -progressOffset + panelOffset
                                    val stretch = if (motionEnabled) glassIndicatorStretch(dampedDrag.value) else 0f
                                    scaleX = 1f + 0.18f * stretch
                                    scaleY = 1f - 0.15f * stretch
                                }
                                .clip(pillShape)
                                .background(resolvedColors.indicator.copy(alpha = 0.15f), pillShape)
                                .fillMaxHeight()
                                .width(tabWidthDp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            CompositionLocalProvider(LocalContentColor provides resolvedColors.activeContent) {
                                Row(
                                    modifier = Modifier
                                        .clearAndSetSemantics {}
                                        .wrapContentWidth(align = Alignment.Start, unbounded = true)
                                        .requiredWidth(with(density) { (totalWidthPx - 2 * horizontalInsetPx).toDp() })
                                        .fillMaxHeight()
                                        .graphicsLayer {
                                            val progressOffset = indicatorOffset()
                                            translationX = if (isLtr) -progressOffset else progressOffset
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // Sliding indicator copy: visuals only, like the sampling row.
                                    items.forEachIndexed { index, item ->
                                        TabVisual(item = item, index = index, badge = badge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * One tab rendered as pure visuals (icon, badge, label) with the same geometry as a
 * real tab but no semantics, focus, keys, or gestures. The real tab row wraps this
 * with the tab role and interaction modifiers; the visual-only copies (refraction
 * sampling row and sliding indicator) use it bare so the accessibility tree and the
 * keyboard only ever see the four real tabs. [modifier] is inserted between the
 * layout sizing and the press-scale transform.
 */
@Composable
private fun RowScope.TabVisual(
    item: NavigationItem,
    index: Int,
    badge: (Int) -> (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val tabScale = LocalIosTabScale.current
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .then(modifier)
            .graphicsLayer {
                val s = tabScale()
                scaleX = s
                scaleY = s
            },
        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
        horizontalAlignment = CenterHorizontally,
    ) {
        BadgedBox(badge = { badge(index)?.invoke() }) {
            Icon(
                modifier = Modifier.size(22.dp),
                imageVector = item.icon,
                // Decorative: the adjacent label names the item; avoids TalkBack double-read.
                contentDescription = null,
            )
        }
        Text(
            text = item.label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
