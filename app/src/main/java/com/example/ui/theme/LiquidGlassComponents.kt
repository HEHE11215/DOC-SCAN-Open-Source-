package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ChipColors
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.utils.LocalHaptics
import kotlin.math.roundToInt

/**
 * Zero-allocation optical Liquid Glass surface modifier inspired by liquidglass.onemorethink.dev.
 *
 * Pre-computes all gradients, specular bevels, and chromatic rim strokes inside [drawWithCache],
 * producing zero GC allocations per frame and zero redraws when idle.
 */
fun Modifier.liquidGlassSurface(
    cornerRadius: Dp,
    isDark: Boolean,
    tinted: Boolean = false,
    tintColor: Color = if (isDark) LiquidBlueDark else LiquidBlueLight,
    elevationAlpha: Float = 1f,
    strokeWidth: Dp = 1.dp,
    strongRim: Boolean = false,
    liteMode: Boolean = false
): Modifier = this.drawWithCache {
    val radiusPx = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
    val corner = CornerRadius(radiusPx, radiusPx)
    val strokePx = strokeWidth.toPx()
    val insetStroke = strokePx * 0.5f

    if (liteMode) {
        val solidFill = when {
            tinted -> tintColor
            isDark -> Color(0xF0151E30)
            else -> Color(0xF7FFFFFF)
        }
        val flatBorder = when {
            tinted -> Color.White.copy(alpha = 0.28f)
            isDark -> Color(0xFF2B3B58)
            else -> Color(0xFFD5E0F0)
        }
        return@drawWithCache onDrawBehind {
            drawRoundRect(color = solidFill, cornerRadius = corner)
            drawRoundRect(
                color = flatBorder,
                topLeft = Offset(insetStroke, insetStroke),
                size = Size(
                    width = (size.width - strokePx).coerceAtLeast(0f),
                    height = (size.height - strokePx).coerceAtLeast(0f)
                ),
                cornerRadius = corner,
                style = Stroke(width = strokePx)
            )
        }
    }

    // Crisp translucent glass body fill (higher clarity so text contrast stays sharp)
    val bodyBrush = if (tinted) {
        Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    tintColor.copy(alpha = 0.98f),
                    LiquidIndigo.copy(alpha = 0.92f)
                )
            } else {
                listOf(
                    tintColor.copy(alpha = 0.98f),
                    Color(0xFF1D4ED8).copy(alpha = 0.96f)
                )
            },
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    } else {
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(
                    Color(0xFF1C2740).copy(alpha = 0.86f),
                    Color(0xFF121A2C).copy(alpha = 0.82f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFFF3F7FD).copy(alpha = 0.84f)
                )
            }
        )
    }

    // Soft top-edge convex optical dome highlight (gives real liquid thickness)
    val domeSheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(
                alpha = when {
                    tinted -> if (isDark) 0.34f else 0.36f
                    isDark -> 0.14f
                    else -> 0.65f
                }
            ),
            Color.Transparent
        ),
        startY = 0f,
        endY = size.height * 0.52f
    )

    // Fresnel specular outer border with subtle chromatic edge dispersion
    val rimColors = when {
        tinted -> listOf(
            Color.White.copy(alpha = 0.68f),
            LiquidCyanSoft.copy(alpha = 0.42f),
            Color.White.copy(alpha = 0.18f),
            LiquidViolet.copy(alpha = 0.36f)
        )
        strongRim && isDark -> listOf(
            Color.White.copy(alpha = 0.44f),
            RgbCyan.copy(alpha = 0.34f),
            Color.White.copy(alpha = 0.12f),
            RgbViolet.copy(alpha = 0.32f)
        )
        strongRim && !isDark -> listOf(
            Color.White.copy(alpha = 0.98f),
            LiquidBlueLight.copy(alpha = 0.24f),
            RgbCyan.copy(alpha = 0.26f),
            RgbViolet.copy(alpha = 0.22f)
        )
        isDark -> listOf(
            Color.White.copy(alpha = 0.28f),
            RgbCyan.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.08f),
            RgbViolet.copy(alpha = 0.16f)
        )
        else -> listOf(
            Color.White.copy(alpha = 0.96f),
            Color(0xFFDCE8F8).copy(alpha = 0.72f),
            Color.White.copy(alpha = 0.82f),
            LightRimCool.copy(alpha = 0.55f)
        )
    }

    val rimBrush = Brush.linearGradient(
        colors = rimColors,
        start = Offset(0f, 0f),
        end = Offset(size.width, size.height)
    )

    // Thin ambient drop edge inside bottom border for grounded optical depth
    val bottomDepthColor = if (isDark) {
        Color.Black.copy(alpha = 0.32f * elevationAlpha)
    } else {
        Color(0xFF4F6D9E).copy(alpha = 0.09f * elevationAlpha)
    }

    onDrawBehind {
        // 1. Subtle grounded shadow band (skip on low-elevation chips for smoother scrolling)
        if (elevationAlpha > 0.65f && size.height > 20f) {
            drawRoundRect(
                color = bottomDepthColor,
                topLeft = Offset(0f, 2f),
                size = Size(size.width, size.height),
                cornerRadius = corner
            )
        }
        // 2. Translucent body fill
        drawRoundRect(
            brush = bodyBrush,
            cornerRadius = corner
        )
        // 3. Convex optical top sheen (only on taller or hero tinted surfaces)
        if (tinted || strongRim || size.height >= 40f) {
            drawRoundRect(
                brush = domeSheenBrush,
                cornerRadius = corner
            )
        }
        // 4. Fresnel refractive specular border
        drawRoundRect(
            brush = rimBrush,
            topLeft = Offset(insetStroke, insetStroke),
            size = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
            ),
            cornerRadius = corner,
            style = Stroke(width = strokePx)
        )
    }
}

/**
 * Spring swell physics modifier for the "Press" verb.
 * Gently swells when pressed and settles cleanly to idle (zero CPU when static).
 */
@Composable
fun rememberGlassPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 1.032f
): Float {
    val liteMode = LocalLiteGlassMode.current
    if (liteMode) return 1f
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquidGlassPressScale"
    )
    return scale
}

/**
 * "Merge" verb (GlassActionButton from liquidglass.onemorethink.dev):
 * A tinted liquid glass pill with a separate circular droplet arrow that melts seamlessly
 * into the pill body under spring physics when pressed.
 */
@Composable
fun GlassMergeActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 44.dp,
    testTag: String = "glass_merge_action_button"
) {
    val isDark = LocalIsDarkGlass.current
    val haptics = LocalHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val dropletGap by animateDpAsState(
        targetValue = if (isPressed) 0.dp else 7.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mergeDropletGap"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 1.028f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mergeScale"
    )
    val arrowShift by animateFloatAsState(
        targetValue = if (isPressed) 4f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mergeArrowShift"
    )

    val pillRadius = height / 2f
    val fgColor = Color.White

    Row(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(pillRadius))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = {
                    haptics.click()
                    onClick()
                }
            )
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Main Tinted Glass Pill Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(pillRadius))
                .liquidGlassSurface(
                    cornerRadius = pillRadius,
                    isDark = isDark,
                    tinted = true,
                    strongRim = true
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = fgColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(dropletGap))

        // Separate Liquid Glass Droplet Arrow that merges inward on press
        Box(
            modifier = Modifier
                .size(height)
                .clip(CircleShape)
                .liquidGlassSurface(
                    cornerRadius = pillRadius,
                    isDark = isDark,
                    tinted = true,
                    strongRim = true
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier
                    .size(17.dp)
                    .graphicsLayer { translationX = arrowShift }
            )
        }
    }
}

/**
 * Data item for the "Share" verb ([GlassButtonGroup]).
 */
data class GlassGroupAction(
    val label: String,
    val icon: ImageVector,
    val isPrimary: Boolean = false,
    val testTag: String? = null,
    val onClick: () -> Unit
)

/**
 * "Share" verb (GlassButtonGroup from liquidglass.onemorethink.dev):
 * Related actions packed inside a single unified body of translucent liquid glass
 * separated by delicate optical hairlines.
 */
@Composable
fun GlassButtonGroup(
    actions: List<GlassGroupAction>,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val isDark = LocalIsDarkGlass.current
    val haptics = LocalHaptics.current
    val cornerRadius = 16.dp
    val separatorColor = if (isDark) Color.White.copy(alpha = 0.14f) else LightRimCool.copy(alpha = 0.42f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .liquidGlassSurface(
                cornerRadius = cornerRadius,
                isDark = isDark,
                tinted = false
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        actions.forEachIndexed { index, action ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight(0.56f)
                        .background(separatorColor)
                )
            }
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val itemScale by animateFloatAsState(
                targetValue = if (isPressed) 1.05f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "groupItemScale"
            )
            val pressOverlay by animateColorAsState(
                targetValue = if (isPressed) {
                    if (isDark) Color.White.copy(alpha = 0.12f) else LiquidBlueLight.copy(alpha = 0.10f)
                } else {
                    Color.Transparent
                },
                animationSpec = tween(120),
                label = "groupPressOverlay"
            )
            val tint = if (action.isPrimary) {
                if (isDark) LiquidCyanSoft else LiquidBlueLight
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(pressOverlay)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(
                            color = if (isDark) LiquidCyanSoft else LiquidBlueLight
                        ),
                        role = Role.Button,
                        onClick = {
                            haptics.click()
                            action.onClick()
                        }
                    )
                    .then(if (action.testTag != null) Modifier.testTag(action.testTag) else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = itemScale
                            scaleY = itemScale
                        }
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.label,
                        tint = tint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (action.isPrimary) FontWeight.Bold else FontWeight.SemiBold,
                        color = tint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Tab definition for the "Travel" verb ([GlassTabs]).
 */
data class GlassTabItem(
    val label: String,
    val icon: ImageVector? = null,
    val testTag: String? = null
)

/**
 * "Travel" verb (GlassTabs / GlassLens from liquidglass.onemorethink.dev):
 * A liquid glass segmented control whose active selection travels smoothly as a
 * refracting convex lens pill with spring physics.
 */
@Composable
fun GlassTabs(
    items: List<GlassTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val isDark = LocalIsDarkGlass.current
    val haptics = LocalHaptics.current
    val safeIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val outerRadius = height / 2f
    val innerPad = 4.dp
    val pillRadius = (height - innerPad * 2f) / 2f

    val animatedIndex by animateFloatAsState(
        targetValue = safeIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassLensPosition"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(outerRadius))
            .liquidGlassSurface(
                cornerRadius = outerRadius,
                isDark = isDark,
                tinted = false,
                elevationAlpha = 0.65f
            )
            .drawWithCache {
                val padPx = innerPad.toPx()
                val slotW = ((size.width - padPx * 2f) / items.size.coerceAtLeast(1)).coerceAtLeast(1f)
                val pillH = (size.height - padPx * 2f).coerceAtLeast(1f)
                val corner = CornerRadius(pillRadius.toPx(), pillRadius.toPx())
                val strokePx = 1.dp.toPx()

                val lensFill = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            LiquidBlueDark.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.12f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.96f),
                            Color(0xFFEAF2FF).copy(alpha = 0.88f)
                        )
                    }
                )
                val lensRim = Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(
                            Color.White.copy(alpha = 0.56f),
                            RgbCyan.copy(alpha = 0.28f),
                            RgbViolet.copy(alpha = 0.28f)
                        )
                    } else {
                        listOf(
                            Color.White,
                            LiquidBlueLight.copy(alpha = 0.18f),
                            LightRimCool.copy(alpha = 0.52f)
                        )
                    }
                )
                val lensShadow = if (isDark) Color.Black.copy(alpha = 0.28f) else Color(0xFF47689A).copy(alpha = 0.12f)

                onDrawWithContent {
                    val left = padPx + animatedIndex * slotW
                    // Traveling optical glass lens underneath the text
                    drawRoundRect(
                        color = lensShadow,
                        topLeft = Offset(left, padPx + 1.5f),
                        size = Size(slotW, pillH),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        brush = lensFill,
                        topLeft = Offset(left, padPx),
                        size = Size(slotW, pillH),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        brush = lensRim,
                        topLeft = Offset(left + strokePx * 0.5f, padPx + strokePx * 0.5f),
                        size = Size(
                            (slotW - strokePx).coerceAtLeast(0f),
                            (pillH - strokePx).coerceAtLeast(0f)
                        ),
                        cornerRadius = corner,
                        style = Stroke(width = strokePx)
                    )
                    drawContent()
                }
            }
            .padding(innerPad)
    ) {
        Row(modifier = Modifier.fillMaxSize().selectableGroup()) {
            items.forEachIndexed { index, item ->
                val isSelected = index == safeIndex
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (isDark) Color.White else LiquidBlueLight
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(160),
                    label = "glassTabContentColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(pillRadius))
                        .selectable(
                            selected = isSelected,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(
                                color = if (isDark) LiquidCyanSoft else LiquidBlueLight
                            ),
                            role = Role.Tab,
                            onClick = {
                                if (!isSelected) haptics.tick()
                                onSelect(index)
                            }
                        )
                        .then(if (item.testTag != null) Modifier.testTag(item.testTag) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        if (item.icon != null) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * "Flow" verb (GlassBadge from liquidglass.onemorethink.dev):
 * A crisp translucent glass pill badge with specular rim highlight.
 */
@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    tinted: Boolean = false,
    contentColor: Color? = null
) {
    val isDark = LocalIsDarkGlass.current
    val liteMode = LocalLiteGlassMode.current
    val resolvedColor = contentColor ?: when {
        tinted -> Color.White
        isDark -> LiquidCyanSoft
        else -> LiquidBlueLight
    }

    Box(
        modifier = modifier
            .liquidGlassSurface(
                cornerRadius = 999.dp,
                isDark = isDark,
                tinted = tinted,
                elevationAlpha = 0.35f,
                strokeWidth = 0.85.dp,
                liteMode = liteMode
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = resolvedColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * "Drag" verb (GlassSlideToConfirm from liquidglass.onemorethink.dev):
 * A frosted recessed glass track with a draggable liquid glass thumb that springs back
 * smoothly if released early, or confirms cleanly once dragged past 82%.
 */
@Composable
fun GlassSlideToConfirm(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    completedLabel: String = "Launched!",
    height: Dp = 52.dp,
    testTag: String = "glass_slide_to_confirm"
) {
    val isDark = LocalIsDarkGlass.current
    val haptics = LocalHaptics.current
    val density = LocalDensity.current
    val thumbSize = height - 8.dp

    var rawDragPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var confirmed by remember { mutableStateOf(false) }

    val animatedOffsetPx by animateFloatAsState(
        targetValue = if (isDragging) rawDragPx else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "slideThumbSpring"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .liquidGlassSurface(
                cornerRadius = height / 2f,
                isDark = isDark,
                tinted = false,
                elevationAlpha = 0.5f
            )
            .padding(4.dp)
            .testTag(testTag),
        contentAlignment = Alignment.CenterStart
    ) {
        val maxTravelPx = with(density) { (maxWidth - thumbSize).toPx().coerceAtLeast(1f) }
        val activePx = (if (isDragging) rawDragPx else animatedOffsetPx).coerceIn(0f, maxTravelPx)
        val progress = (activePx / maxTravelPx).coerceIn(0f, 1f)

        // Centered prompt label fades smoothly as the liquid glass thumb glides over it
        Text(
            text = if (confirmed) completedLabel else label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer { alpha = (1f - progress * 1.4f).coerceIn(0.15f, 1f) },
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )

        // Tinted optical progress wake trailing behind the dragged thumb
        if (progress > 0.02f) {
            Box(
                modifier = Modifier
                    .height(thumbSize)
                    .width(with(density) { (activePx + thumbSize.toPx()).toDp() })
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                (if (isDark) LiquidBlueDark else LiquidBlueLight).copy(alpha = 0.16f),
                                (if (isDark) LiquidCyan else LiquidBlueLight).copy(alpha = 0.34f)
                            )
                        )
                    )
            )
        }

        // Draggable Liquid Glass Thumb
        val thumbScale by animateFloatAsState(
            targetValue = if (isDragging) 1.07f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "slideThumbScale"
        )
        Box(
            modifier = Modifier
                .offset { IntOffset(activePx.roundToInt(), 0) }
                .size(thumbSize)
                .graphicsLayer {
                    scaleX = thumbScale
                    scaleY = thumbScale
                }
                .clip(CircleShape)
                .liquidGlassSurface(
                    cornerRadius = thumbSize / 2f,
                    isDark = isDark,
                    tinted = true,
                    strongRim = true
                )
                .pointerInput(maxTravelPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            confirmed = false
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            rawDragPx = (rawDragPx + dragAmount).coerceIn(0f, maxTravelPx)
                        },
                        onDragEnd = {
                            val reachedEnd = (rawDragPx / maxTravelPx) >= 0.78f
                            isDragging = false
                            rawDragPx = 0f
                            if (reachedEnd) {
                                confirmed = true
                                haptics.heavy()
                                onConfirmed()
                            } else {
                                haptics.tick()
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            rawDragPx = 0f
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (progress > 0.78f || confirmed) Icons.Default.Check else Icons.Default.ChevronRight,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Compact Liquid Glass Surface container useful for inline icon badges and quick headers.
 */
@Composable
fun LiquidGlassIconPill(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    tinted: Boolean = false,
    tint: Color? = null
) {
    val isDark = LocalIsDarkGlass.current
    val resolvedTint = tint ?: when {
        tinted -> Color.White
        isDark -> LiquidCyanSoft
        else -> LiquidBlueLight
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .liquidGlassSurface(
                cornerRadius = 12.dp,
                isDark = isDark,
                tinted = tinted,
                strongRim = tinted
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = resolvedTint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}


/**
 * Shared Material 3 FilterChip colors harmonized with Liquid Glass surfaces.
 */
@Composable
fun liquidGlassFilterChipColors(): SelectableChipColors {
    val isDark = LocalIsDarkGlass.current
    return FilterChipDefaults.filterChipColors(
        containerColor = if (isDark) Color(0x99162035) else Color(0xB8FFFFFF),
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = if (isDark) LiquidBlueDark.copy(alpha = 0.28f) else LiquidBlueLight.copy(alpha = 0.14f),
        selectedLabelColor = if (isDark) Color.White else LiquidBlueLight,
        selectedLeadingIconColor = if (isDark) LiquidCyanSoft else LiquidBlueLight
    )
}

/**
 * Shared Material 3 FilterChip specular glass border stroke.
 */
@Composable
fun liquidGlassFilterChipBorder(selected: Boolean): BorderStroke {
    val isDark = LocalIsDarkGlass.current
    return FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.90f),
        selectedBorderColor = if (isDark) LiquidCyanSoft.copy(alpha = 0.65f) else LiquidBlueLight.copy(alpha = 0.55f),
        borderWidth = 1.dp,
        selectedBorderWidth = 1.2.dp
    )
}

/**
 * Shared Material 3 AssistChip colors harmonized with Liquid Glass surfaces.
 */
@Composable
fun liquidGlassAssistChipColors(): ChipColors {
    val isDark = LocalIsDarkGlass.current
    return androidx.compose.material3.AssistChipDefaults.assistChipColors(
        containerColor = if (isDark) Color(0x99162035) else Color(0xB8FFFFFF),
        labelColor = if (isDark) LiquidCyanSoft else LiquidBlueLight,
        leadingIconContentColor = if (isDark) LiquidCyanSoft else LiquidBlueLight
    )
}

/**
 * Shared Material 3 OutlinedTextField colors harmonized with Liquid Glass surfaces.
 */
@Composable
fun liquidGlassTextFieldColors(): TextFieldColors {
    val isDark = LocalIsDarkGlass.current
    val searchBg = if (isDark) Color(0x99162035) else Color(0xCFFFFFFF)
    val searchBorder = if (isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.92f)
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = searchBg,
        unfocusedContainerColor = searchBg,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        cursorColor = MaterialTheme.colorScheme.primary,
        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
        unfocusedBorderColor = searchBorder
    )
}

/**
 * Shared frosted glass shape and surface color for Material 3 AlertDialogs.
 */
val LiquidGlassDialogShape = RoundedCornerShape(24.dp)

@Composable
fun liquidGlassDialogContainerColor(): Color {
    val isDark = LocalIsDarkGlass.current
    return if (isDark) Color(0xF0151E32) else Color(0xF5F6F9FF)
}

@Composable
fun liquidGlassDialogTonalElevation(): Dp = 0.dp
