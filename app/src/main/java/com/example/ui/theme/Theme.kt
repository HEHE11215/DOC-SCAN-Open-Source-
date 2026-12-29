package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.domain.model.AppThemeMode
import com.example.utils.LocalHaptics
import com.example.utils.rememberHapticController
import kotlinx.coroutines.delay
import kotlin.math.abs

val LocalIsDarkGlass = compositionLocalOf { false }
val LocalHasRootGlassBackground = compositionLocalOf { false }
val LocalLiteGlassMode = compositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = LiquidBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172847),
    onPrimaryContainer = LiquidIce,
    secondary = LiquidCyanSoft,
    onSecondary = Color(0xFF041A24),
    secondaryContainer = Color(0xFF132238),
    onSecondaryContainer = Zinc50,
    tertiary = LiquidViolet,
    onTertiary = Color(0xFF1A1038),
    tertiaryContainer = Color(0xFF1E1B3A),
    onTertiaryContainer = Zinc50,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = Color(0xFF101727),
    onSurface = DarkOnSurface,
    surfaceVariant = Color(0xFF182236),
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF060910),
    surfaceContainerLow = Color(0xFF0C1220),
    surfaceContainer = Color(0xFF131C2E),
    surfaceContainerHigh = Color(0xFF1A253B),
    surfaceContainerHighest = Color(0xFF22304A),
    outline = Color(0xFF31405C),
    outlineVariant = Color(0xFF1E2940),
    error = CrimsonError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LiquidBlueLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF072B66),
    secondary = ElectricTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7FA),
    onSecondaryContainer = Color(0xFF073640),
    tertiary = LiquidIndigo,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEAE8FF),
    onTertiaryContainer = Color(0xFF1D1B59),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = Color(0xFFF9FBFF),
    onSurface = LightOnSurface,
    surfaceVariant = Color(0xFFEAF0FA),
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6F9FE),
    surfaceContainer = Color(0xFFEEF3FC),
    surfaceContainerHigh = Color(0xFFE4ECF8),
    surfaceContainerHighest = Color(0xFFD8E3F4),
    outline = Color(0xFFBDCCE2),
    outlineVariant = Color(0xFFD9E3F2),
    error = CrimsonError,
    onError = Color.White
)

// Organic Liquid Glass geometric radii
val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DocuScanTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    smoothPerformanceMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val haptics = rememberHapticController()
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalIsDarkGlass provides darkTheme,
        LocalLiteGlassMode provides smoothPerformanceMode,
        LocalHaptics provides haptics,
        LocalContentColor provides colorScheme.onSurface
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes
        ) {
            CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
                content()
            }
        }
    }
}

/**
 * Optical Liquid Glass Brand Mark (Scanner Reticle + Folded Document Frame inside a tinted glass squircle).
 * Preserves the [ShadcnBrandLogo] symbol so all existing screens adopt the Liquid Glass icon automatically.
 */
@Composable
fun ShadcnBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    val isDark = LocalIsDarkGlass.current
    val glyphColor = Color.White
    val cornerRadius = (size.value * 0.28f).dp

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .liquidGlassSurface(
                cornerRadius = cornerRadius,
                isDark = isDark,
                tinted = true,
                strongRim = true,
                elevationAlpha = 0.7f
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding((size.value * 0.19f).dp)
        ) {
            val w = this.size.width
            val h = this.size.height
            val strokeW = (w * 0.105f).coerceAtLeast(1.6f)
            val stroke = Stroke(
                width = strokeW,
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter
            )
            val cornerLen = w * 0.26f

            // 4 corner scanner reticles
            drawLine(glyphColor, Offset(0f, cornerLen), Offset(0f, 0f), strokeWidth = strokeW)
            drawLine(glyphColor, Offset(0f, 0f), Offset(cornerLen, 0f), strokeWidth = strokeW)
            drawLine(glyphColor, Offset(w - cornerLen, 0f), Offset(w, 0f), strokeWidth = strokeW)
            drawLine(glyphColor, Offset(w, 0f), Offset(w, cornerLen), strokeWidth = strokeW)
            drawLine(glyphColor, Offset(0f, h - cornerLen), Offset(0f, h), strokeWidth = strokeW)
            drawLine(glyphColor, Offset(0f, h), Offset(cornerLen, h), strokeWidth = strokeW)
            drawLine(glyphColor, Offset(w - cornerLen, h), Offset(w, h), strokeWidth = strokeW)
            drawLine(glyphColor, Offset(w, h - cornerLen), Offset(w, h), strokeWidth = strokeW)

            // Inner minimalist folded document silhouette
            val docLeft = w * 0.24f
            val docTop = h * 0.22f
            val docRight = w * 0.76f
            val docBottom = h * 0.78f
            val fold = w * 0.16f

            val docPath = Path().apply {
                moveTo(docLeft, docTop)
                lineTo(docRight - fold, docTop)
                lineTo(docRight, docTop + fold)
                lineTo(docRight, docBottom)
                lineTo(docLeft, docBottom)
                close()
            }
            drawPath(path = docPath, color = glyphColor.copy(alpha = 0.94f), style = stroke)

            // Optical cyan-white scan beam across center
            drawLine(
                color = LiquidIce,
                start = Offset(w * 0.08f, h * 0.52f),
                end = Offset(w * 0.92f, h * 0.52f),
                strokeWidth = strokeW * 1.15f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Luminous Liquid Glass Atmospheric Backdrop.
 * Cached in [drawWithCache] so translucent glass panels have subtle colorful light pools
 * to refract with zero idle CPU cost and zero per-frame blur overhead (locked 60/120fps on API 26–36).
 */
@Composable
fun GlassScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    val alreadyHasRootBg = LocalHasRootGlassBackground.current
    if (alreadyHasRootBg) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Box(
                modifier = modifier.fillMaxSize(),
                content = content
            )
        }
        return
    }

    val isDark = LocalIsDarkGlass.current
    val liteMode = LocalLiteGlassMode.current
    val baseTop = if (isDark) DarkBackground else LightBackground
    val baseBottom = if (isDark) DarkBackgroundBottom else LightBackgroundBottom

    CompositionLocalProvider(
        LocalHasRootGlassBackground provides true,
        LocalContentColor provides contentColor
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .drawWithCache {
                    val baseBrush = Brush.verticalGradient(
                        colors = listOf(baseTop, baseBottom)
                    )
                    if (liteMode) {
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                        }
                    } else {
                        val w = size.width
                        val h = size.height
                        val orb1 = Brush.radialGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF1D4ED8).copy(alpha = 0.22f), Color.Transparent)
                            } else {
                                listOf(Color(0xFFBFDBFE).copy(alpha = 0.36f), Color.Transparent)
                            },
                            center = Offset(w * 0.14f, h * 0.10f),
                            radius = w * 0.85f
                        )
                        val orb2 = Brush.radialGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF4338CA).copy(alpha = 0.16f), Color.Transparent)
                            } else {
                                listOf(Color(0xFFDDD6FE).copy(alpha = 0.28f), Color.Transparent)
                            },
                            center = Offset(w * 0.90f, h * 0.28f),
                            radius = w * 0.78f
                        )
                        val orb3 = Brush.radialGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF0E7490).copy(alpha = 0.14f), Color.Transparent)
                            } else {
                                listOf(Color(0xFFCFFAFE).copy(alpha = 0.34f), Color.Transparent)
                            },
                            center = Offset(w * 0.36f, h * 0.88f),
                            radius = w * 0.90f
                        )
                        onDrawBehind {
                            drawRect(brush = baseBrush)
                            drawRect(brush = orb1)
                            drawRect(brush = orb2)
                            drawRect(brush = orb3)
                        }
                    }
                },
            content = content
        )
    }
}

/**
 * "Hold" verb (GlassCard from liquidglass.onemorethink.dev):
 * Frosted translucent liquid glass card with Fresnel specular rim, convex top sheen,
 * and optional spring press swell when clickable.
 */
@Composable
fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val isDark = LocalIsDarkGlass.current
    val liteMode = LocalLiteGlassMode.current
    val haptics = LocalHaptics.current
    val contentColor = if (isDark) DarkOnSurface else LightOnSurface
    val effectiveRadius = cornerRadius.coerceIn(10.dp, 28.dp)
    val shape = remember(effectiveRadius) { RoundedCornerShape(effectiveRadius) }

    val interactionModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val scale = rememberGlassPressScale(interactionSource, pressedScale = 1.022f)
        Modifier
            .then(
                if (liteMode) Modifier else Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            )
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (isDark) LiquidCyanSoft else LiquidBlueLight),
                role = Role.Button,
                onClick = {
                    haptics.click()
                    onClick()
                }
            )
    } else {
        Modifier
    }

    val cardModifier = modifier
        .then(interactionModifier)
        .liquidGlassSurface(
            cornerRadius = effectiveRadius,
            isDark = isDark,
            tinted = false,
            liteMode = liteMode
        )

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(modifier = cardModifier) {
            content()
        }
    }
}

/**
 * "Press" verb (GlassButton from liquidglass.onemorethink.dev):
 * Clear or tinted frosted liquid glass button that gently swells under press with spring physics.
 */
@Composable
fun GlassActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isPrimary: Boolean = false,
    height: Dp = 44.dp
) {
    val isDark = LocalIsDarkGlass.current
    val liteMode = LocalLiteGlassMode.current
    val haptics = LocalHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberGlassPressScale(interactionSource, pressedScale = 1.036f)
    val effectiveRadius = (height / 2f).coerceAtMost(16.dp)
    val shape = remember(effectiveRadius) { RoundedCornerShape(effectiveRadius) }

    val contentColor = if (isPrimary) Color.White else MaterialTheme.colorScheme.onSurface
    val iconColor = when {
        isPrimary -> Color.White
        isDark -> LiquidCyanSoft
        else -> LiquidBlueLight
    }

    Box(
        modifier = modifier
            .height(height)
            .then(
                if (liteMode) Modifier else Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            )
            .clip(shape)
            .liquidGlassSurface(
                cornerRadius = effectiveRadius,
                isDark = isDark,
                tinted = isPrimary,
                strongRim = isPrimary,
                elevationAlpha = if (isPrimary) 0.9f else 0.55f,
                liteMode = liteMode
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    color = if (isPrimary) Color.White else if (isDark) LiquidCyanSoft else LiquidBlueLight
                ),
                role = Role.Button,
                onClick = {
                    haptics.click()
                    onClick()
                }
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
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
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Optical Liquid Glass Center Camera Orb for the Floating Dock & Camera Screen.
 * Features a convex refractive dome, specular highlight crescent, and spring swell physics
 * with ZERO idle CPU animation cost.
 */
@Composable
fun Glowing3dRgbCameraOrb(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    iconSize: Dp = 23.dp,
    icon: ImageVector = Icons.Default.CameraAlt,
    contentDescription: String = "Camera Scan"
) {
    val isDark = LocalIsDarkGlass.current
    val haptics = LocalHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberGlassPressScale(interactionSource, pressedScale = 1.09f)

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .liquidGlassSurface(
                cornerRadius = size / 2f,
                isDark = isDark,
                tinted = true,
                strongRim = true,
                elevationAlpha = 1.15f,
                strokeWidth = 1.35.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = {
                    haptics.heavy()
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Tinted Flagship Liquid Glass Action Button with spring swell and optional inline GlassBadge.
 */
@Composable
fun DynamicRgbActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Default.EditNote,
    badgeText: String? = null,
    height: Dp = 44.dp,
    testTag: String = "dynamic_rgb_action_button"
) {
    val haptics = LocalHaptics.current
    val isDark = LocalIsDarkGlass.current
    val liteMode = LocalLiteGlassMode.current
    val isCompact = height <= 36.dp
    val cornerRadius = if (isCompact) 11.dp else 14.dp
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberGlassPressScale(interactionSource, pressedScale = 1.036f)

    Box(
        modifier = modifier
            .height(height)
            .then(
                if (liteMode) Modifier else Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            )
            .clip(RoundedCornerShape(cornerRadius))
            .liquidGlassSurface(
                cornerRadius = cornerRadius,
                isDark = isDark,
                tinted = true,
                strongRim = true,
                elevationAlpha = 0.9f,
                liteMode = liteMode
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = {
                    haptics.click()
                    onClick()
                }
            )
            .padding(
                horizontal = if (isCompact) 10.dp else 12.dp,
                vertical = if (isCompact) 4.dp else 6.dp
            )
            .testTag(testTag),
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
                    tint = Color.White,
                    modifier = Modifier.size(if (isCompact) 14.dp else 16.dp)
                )
                Spacer(modifier = Modifier.width(if (isCompact) 5.dp else 6.dp))
            }
            Text(
                text = text,
                style = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (!badgeText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Compact Tinted Liquid Glass Action Chip for toolbars & document cards.
 */
@Composable
fun DynamicRgbChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Default.EditNote,
    badgeText: String? = null,
    height: Dp = 32.dp,
    testTag: String = "dynamic_rgb_chip"
) {
    DynamicRgbActionButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        badgeText = badgeText,
        height = height,
        testTag = testTag
    )
}

/**
 * Hero Refracting Liquid Glass Card with enhanced chromatic Fresnel rim dispersion.
 */
@Composable
fun DynamicRgbGlowCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    val isDark = LocalIsDarkGlass.current
    val liteMode = LocalLiteGlassMode.current
    val effectiveRadius = cornerRadius.coerceIn(14.dp, 26.dp)
    val contentColor = if (isDark) DarkOnSurface else LightOnSurface

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .liquidGlassSurface(
                    cornerRadius = effectiveRadius,
                    isDark = isDark,
                    tinted = false,
                    strongRim = true,
                    strokeWidth = 1.25.dp,
                    elevationAlpha = 1.05f,
                    liteMode = liteMode
                )
        ) {
            content()
        }
    }
}

/**
 * Translucent Liquid Glass 1-Tap Light / Dark Mode Switch Pill.
 */
@Composable
fun GlassThemeTogglePill(
    isDark: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberGlassPressScale(interactionSource, pressedScale = 1.06f)
    val fg = if (isDark) LiquidCyanSoft else LiquidBlueLight

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(38.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .liquidGlassSurface(
                cornerRadius = 19.dp,
                isDark = isDark,
                tinted = false,
                elevationAlpha = 0.55f
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = fg),
                role = Role.Switch,
                onClick = {
                    haptics.click()
                    onToggle()
                }
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                contentDescription = "Toggle Dark or Light Mode",
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (isDark) "Dark" else "Light",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

data class LiquidGlassNavTab(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector? = null,
    val selected: Boolean,
    val testTag: String,
    val onClick: () -> Unit
)

/**
 * Optimized Floating Material 3 Liquid Glass Pill Navigation Bar.
 * Uses evenly spaced tabs (no duplicate camera button), M3 filled/outlined icons,
 * Role.Tab + selectableGroup semantics, M3 ripple feedback, and a silky-smooth traveling
 * optical glass lens pill driven directly inside [drawWithCache] (zero recomposition on swipe).
 */
@Composable
fun LiquidGlassBottomBar(
    tabs: List<LiquidGlassNavTab>,
    modifier: Modifier = Modifier,
    selectedProgress: Float? = null,
    selectedProgressProvider: (() -> Float)? = null
) {
    val isDark = LocalIsDarkGlass.current
    val liteMode = LocalLiteGlassMode.current
    val haptics = LocalHaptics.current
    val dockShape = remember { RoundedCornerShape(32.dp) }

    val activeIndex = tabs.indexOfFirst { it.selected }.coerceAtLeast(0)
    val maxTabIndex = (tabs.size - 1).coerceAtLeast(0).toFloat()
    val fallbackAnimatedProgress by animateFloatAsState(
        targetValue = (selectedProgress ?: activeIndex.toFloat()).coerceIn(0f, maxTabIndex),
        animationSpec = if (liteMode) {
            tween(durationMillis = 120)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "liquidDockProgress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .height(64.dp)
                .clip(dockShape)
                .liquidGlassSurface(
                    cornerRadius = 32.dp,
                    isDark = isDark,
                    tinted = false,
                    strongRim = true,
                    strokeWidth = 1.15.dp,
                    elevationAlpha = 1.1f,
                    liteMode = liteMode
                )
                .drawWithCache {
                    val tabCount = tabs.size.coerceAtLeast(1)
                    val horizontalPad = 6.dp.toPx()
                    val verticalPad = 6.dp.toPx()
                    val availableWidth = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
                    val slotWidth = availableWidth / tabCount
                    val pillHeight = (size.height - verticalPad * 2f).coerceAtLeast(1f)
                    val pillCorner = CornerRadius(pillHeight / 2f, pillHeight / 2f)
                    val strokePx = 1.dp.toPx()

                    val lensFill = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                LiquidBlueDark.copy(alpha = 0.36f),
                                Color.White.copy(alpha = 0.14f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.96f),
                                Color(0xFFDCEBFF).copy(alpha = 0.84f)
                            )
                        }
                    )
                    val lensRim = Brush.linearGradient(
                        colors = if (isDark) {
                            listOf(
                                Color.White.copy(alpha = 0.58f),
                                RgbCyan.copy(alpha = 0.34f),
                                RgbViolet.copy(alpha = 0.28f)
                            )
                        } else {
                            listOf(
                                Color.White,
                                LiquidBlueLight.copy(alpha = 0.24f),
                                LightRimCool.copy(alpha = 0.55f)
                            )
                        }
                    )
                    val lensShadow = if (isDark) {
                        Color.Black.copy(alpha = 0.32f)
                    } else {
                        Color(0xFF3E63A2).copy(alpha = 0.12f)
                    }

                    onDrawWithContent {
                        val currentProgress = (selectedProgressProvider?.invoke() ?: fallbackAnimatedProgress)
                            .coerceIn(0f, maxTabIndex)
                        val pillLeft = horizontalPad + currentProgress * slotWidth

                        // Smooth continuous traveling Liquid Glass Lens Pill
                        drawRoundRect(
                            color = lensShadow,
                            topLeft = Offset(pillLeft, verticalPad + 1.5f),
                            size = Size(slotWidth, pillHeight),
                            cornerRadius = pillCorner
                        )
                        drawRoundRect(
                            brush = lensFill,
                            topLeft = Offset(pillLeft, verticalPad),
                            size = Size(slotWidth, pillHeight),
                            cornerRadius = pillCorner
                        )
                        drawRoundRect(
                            brush = lensRim,
                            topLeft = Offset(pillLeft + strokePx * 0.5f, verticalPad + strokePx * 0.5f),
                            size = Size(
                                (slotWidth - strokePx).coerceAtLeast(0f),
                                (pillHeight - strokePx).coerceAtLeast(0f)
                            ),
                            cornerRadius = pillCorner,
                            style = Stroke(width = strokePx)
                        )

                        drawContent()
                    }
                }
                .selectableGroup()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val activeColor = if (isDark) Color.White else LiquidBlueLight
                val inactiveColor = if (isDark) DarkOnSurfaceVariant else LightOnSurfaceVariant
                val tintColor = if (tab.selected) activeColor else inactiveColor
                val iconToShow = if (tab.selected) (tab.selectedIcon ?: tab.icon) else tab.icon
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(CircleShape)
                        .selectable(
                            selected = tab.selected,
                            interactionSource = interactionSource,
                            indication = ripple(
                                color = if (isDark) LiquidCyanSoft else LiquidBlueLight
                            ),
                            role = Role.Tab,
                            onClick = {
                                haptics.click()
                                tab.onClick()
                            }
                        )
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.graphicsLayer {
                            val currentProgress = (selectedProgressProvider?.invoke() ?: fallbackAnimatedProgress)
                                .coerceIn(0f, maxTabIndex)
                            val distance = abs(currentProgress - index.toFloat()).coerceIn(0f, 1f)
                            val selectionFraction = 1f - distance
                            val scale = 1f + (0.06f * selectionFraction)
                            scaleX = scale
                            scaleY = scale
                        },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = iconToShow,
                            contentDescription = tab.label,
                            tint = tintColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (tab.selected) FontWeight.Bold else FontWeight.Medium,
                            color = tintColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Luminous Liquid Glass Startup Motion Graphic Overlay.
 * Animates only while mounted ([visible] == true) so there is zero idle GPU cost once dismissed.
 * Preserves the "Developed by Ashir ❤️" credits badge and tap-to-skip interaction.
 */
@Composable
fun StartupMotionGraphicOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    val isDark = LocalIsDarkGlass.current
    val liteMode = LocalLiteGlassMode.current
    var stage by remember(visible) { mutableStateOf(0) }

    LaunchedEffect(visible, liteMode) {
        if (visible) {
            stage = 1
            delay(if (liteMode) 90 else 180)
            stage = 2
            delay(if (liteMode) 650 else 1350)
            onFinished()
        } else {
            stage = 0
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(if (liteMode) 120 else 200)),
        exit = fadeOut(animationSpec = tween(if (liteMode) 180 else 280))
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "startupMotion")
        val scanBeamProgress by infiniteTransition.animateFloat(
            initialValue = 0.18f,
            targetValue = 0.82f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scanBeamY"
        )
        val reticlePulse by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "reticlePulse"
        )
        val heartScale by infiniteTransition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "heartPulse"
        )

        val logoScale by animateFloatAsState(
            targetValue = if (stage >= 1) 1f else 0.72f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "logoScale"
        )
        val textAlpha by animateFloatAsState(
            targetValue = if (stage >= 2) 1f else 0f,
            animationSpec = tween(durationMillis = 360),
            label = "textAlpha"
        )

        val primaryText = if (isDark) DarkOnSurface else LightOnSurface
        val secondaryText = if (isDark) DarkOnSurfaceVariant else LightOnSurfaceVariant

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val base = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF060A14), Color(0xFF0D1426))
                        } else {
                            listOf(Color(0xFFF3F7FE), Color(0xFFE6EEF9))
                        }
                    )
                    val glow1 = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(LiquidBlueDark.copy(alpha = 0.42f), Color.Transparent)
                        } else {
                            listOf(Color(0xFF93C5FD).copy(alpha = 0.56f), Color.Transparent)
                        },
                        center = Offset(w * 0.5f, h * 0.42f),
                        radius = size.minDimension * 0.72f
                    )
                    val glow2 = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(LiquidViolet.copy(alpha = 0.28f), Color.Transparent)
                        } else {
                            listOf(Color(0xFFC4B5FD).copy(alpha = 0.42f), Color.Transparent)
                        },
                        center = Offset(w * 0.85f, h * 0.24f),
                        radius = size.minDimension * 0.55f
                    )
                    val glow3 = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(LiquidCyan.copy(alpha = 0.22f), Color.Transparent)
                        } else {
                            listOf(Color(0xFFA5F3FC).copy(alpha = 0.44f), Color.Transparent)
                        },
                        center = Offset(w * 0.18f, h * 0.78f),
                        radius = size.minDimension * 0.58f
                    )
                    onDrawBehind {
                        drawRect(base)
                        drawRect(glow1)
                        drawRect(glow2)
                        drawRect(glow3)
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished
                )
                .padding(24.dp)
                .testTag("startup_motion_overlay")
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer {
                            scaleX = logoScale
                            scaleY = logoScale
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Outer pulsing optical glass lens ring
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val ringInset = 4.dp.toPx() * (1f - reticlePulse * 0.55f)
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.65f),
                                    RgbCyan.copy(alpha = 0.50f),
                                    RgbViolet.copy(alpha = 0.45f)
                                )
                            ),
                            topLeft = Offset(ringInset, ringInset),
                            size = Size(size.width - ringInset * 2f, size.height - ringInset * 2f),
                            cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }

                    // Core Liquid Glass Squircle Emblem with sweeping optical beam
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .liquidGlassSurface(
                                cornerRadius = 24.dp,
                                isDark = isDark,
                                tinted = true,
                                strongRim = true,
                                elevationAlpha = 1.25f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(17.dp)
                        ) {
                            val w = this.size.width
                            val h = this.size.height
                            val strokeW = (w * 0.085f).coerceAtLeast(2.5f)
                            val stroke = Stroke(
                                width = strokeW,
                                cap = StrokeCap.Square,
                                join = StrokeJoin.Miter
                            )
                            val cornerLen = w * (0.22f + 0.05f * reticlePulse)
                            val glyphColor = Color.White

                            drawLine(glyphColor, Offset(0f, cornerLen), Offset(0f, 0f), strokeWidth = strokeW)
                            drawLine(glyphColor, Offset(0f, 0f), Offset(cornerLen, 0f), strokeWidth = strokeW)
                            drawLine(glyphColor, Offset(w - cornerLen, 0f), Offset(w, 0f), strokeWidth = strokeW)
                            drawLine(glyphColor, Offset(w, 0f), Offset(w, cornerLen), strokeWidth = strokeW)
                            drawLine(glyphColor, Offset(0f, h - cornerLen), Offset(0f, h), strokeWidth = strokeW)
                            drawLine(glyphColor, Offset(0f, h), Offset(cornerLen, h), strokeWidth = strokeW)
                            drawLine(glyphColor, Offset(w - cornerLen, h), Offset(w, h), strokeWidth = strokeW)
                            drawLine(glyphColor, Offset(w, h - cornerLen), Offset(w, h), strokeWidth = strokeW)

                            val docLeft = w * 0.22f
                            val docTop = h * 0.18f
                            val docRight = w * 0.78f
                            val docBottom = h * 0.82f
                            val fold = w * 0.16f

                            val docPath = Path().apply {
                                moveTo(docLeft, docTop)
                                lineTo(docRight - fold, docTop)
                                lineTo(docRight, docTop + fold)
                                lineTo(docRight, docBottom)
                                lineTo(docLeft, docBottom)
                                close()
                            }
                            drawPath(path = docPath, color = glyphColor.copy(alpha = 0.92f), style = stroke)

                            val beamY = h * scanBeamProgress
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        LiquidCyanSoft.copy(alpha = 0.45f),
                                        Color.Transparent
                                    ),
                                    startY = (beamY - h * 0.14f).coerceAtLeast(0f),
                                    endY = (beamY + h * 0.14f).coerceAtMost(h)
                                ),
                                topLeft = Offset(w * 0.08f, (beamY - h * 0.14f).coerceAtLeast(0f)),
                                size = Size(w * 0.84f, h * 0.28f)
                            )
                            drawLine(
                                color = LiquidIce,
                                start = Offset(w * 0.08f, beamY),
                                end = Offset(w * 0.92f, beamY),
                                strokeWidth = strokeW * 1.15f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    modifier = Modifier.graphicsLayer { alpha = textAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Doc Scan",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryText,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassBadge(
                        text = "LIQUID GLASS PDF & SCANNER STUDIO"
                    )
                }
            }

            // Bottom Motion Graphic Credits Pill: "Developed by Ashir ❤️"
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 22.dp)
                    .graphicsLayer { alpha = textAlpha },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .liquidGlassSurface(
                            cornerRadius = 999.dp,
                            isDark = isDark,
                            tinted = false,
                            strongRim = true
                        )
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("startup_credits_ashir_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Developed by ",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = secondaryText
                        )
                        Text(
                            text = "Ashir",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = primaryText
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "❤️",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.graphicsLayer {
                                scaleX = heartScale
                                scaleY = heartScale
                            }
                        )
                    }
                }
                Text(
                    text = "Tap anywhere to continue",
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryText.copy(alpha = 0.78f)
                )
            }
        }
    }
}

/**
 * Optimized Liquid Glass Credits Pill ("Developed by Ashir ❤️").
 * Zero idle infinite animations — responds with smooth spring swell only when pressed.
 */
@Composable
fun AshirCreditsBadge(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val isDark = LocalIsDarkGlass.current
    val haptics = LocalHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberGlassPressScale(interactionSource, pressedScale = 1.055f)
    val primaryText = if (isDark) DarkOnSurface else LightOnSurface
    val secondaryText = if (isDark) DarkOnSurfaceVariant else LightOnSurfaceVariant

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .liquidGlassSurface(
                cornerRadius = 999.dp,
                isDark = isDark,
                tinted = false,
                elevationAlpha = 0.45f
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = if (isDark) LiquidCyanSoft else LiquidBlueLight),
                        role = Role.Button,
                        onClick = {
                            haptics.click()
                            onClick()
                        }
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 13.dp, vertical = 7.dp)
            .testTag("ashir_credits_badge"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Developed by ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = secondaryText
            )
            Text(
                text = "Ashir",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = primaryText
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "❤️",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/**
 * Full Credits & Creator Modal Dialog with Liquid Glass styling and startup intro replay.
 */
@Composable
fun AshirCreditsDialog(
    onDismiss: () -> Unit,
    onReplayStartupMotion: () -> Unit
) {
    val isDark = LocalIsDarkGlass.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = LiquidGlassDialogShape,
        containerColor = liquidGlassDialogContainerColor(),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShadcnBrandLogo(size = 34.dp)
                Column {
                    Text(
                        text = "Doc Scan Credits",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Developed by Ashir ❤️",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FrostedGlassCard(
                    cornerRadius = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Lead Developer & Architect",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Ashir ❤️",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Crafted with optical Liquid Glass UI inspired by liquidglass.onemorethink.dev, spring physics, high-contrast Clear B&W print processing, and instant Direct PDF Editing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(
                    color = if (isDark) Color.White.copy(alpha = 0.12f) else LightRimCool.copy(alpha = 0.45f)
                )

                Text(
                    text = "Core Studio Stack",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "• Optical Liquid Glass UI (zero-allocation drawWithCache)\n" +
                        "• Print-Grade Clear B&W Document Scanner\n" +
                        "• Direct PDF Text, Signature & Stamp Editor\n" +
                        "• ID Card & Passport 2-Side A4 Combiner\n" +
                        "• QR & Barcode Scanner + Matrix Generator\n" +
                        "• Batch Watermark & Page Numbering Engine\n" +
                        "• Smart Receipt & Table to CSV Extractor",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                GlassActionButton(
                    text = "Replay Startup Motion Graphic",
                    isPrimary = true,
                    onClick = {
                        onDismiss()
                        onReplayStartupMotion()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("replay_startup_motion_dialog_button")
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
