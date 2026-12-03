package com.example.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.DataSourceType
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.LocalReducedMotion

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val bgTop by animateColorAsState(palette.bgTop, tween(320), label = "bgTop")
    val bgMid by animateColorAsState(palette.bgMid, tween(320), label = "bgMid")
    val bgBottom by animateColorAsState(palette.bgBottom, tween(320), label = "bgBottom")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(bgTop, bgMid, bgBottom)
                )
            )
            .drawBehind {
                // Lightweight static ambient radial glow orbs (GPU-friendly, zero blur overhead)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accentCyan.copy(alpha = if (palette.isDarkSurface) 0.14f else 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.12f),
                        radius = size.minDimension * 0.65f
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.minDimension * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accentSapphire.copy(alpha = if (palette.isDarkSurface) 0.12f else 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.72f),
                        radius = size.minDimension * 0.7f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.72f),
                    radius = size.minDimension * 0.7f
                )
            },
        content = content
    )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val surfaceColor = if (elevated) palette.glassSurfaceElevated else palette.glassSurface
    val cardModifier = modifier
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    surfaceColor,
                    surfaceColor.copy(alpha = (surfaceColor.alpha * 0.85f).coerceIn(0.4f, 0.98f))
                )
            )
        )
        .border(
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.glassHighlight,
                        palette.glassBorder,
                        palette.glassHighlight.copy(alpha = 0.25f)
                    )
                )
            ),
            shape = shape
        )
        .let { base ->
            if (onClick != null) {
                base.clickable(role = Role.Button, onClick = onClick)
            } else {
                base
            }
        }
        .padding(contentPadding)

    Column(modifier = cardModifier, content = content)
}

@Composable
fun SourceBadge(
    sourceType: DataSourceType,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    val (label, tint) = when (sourceType) {
        DataSourceType.OFFLINE_DICTIONARY -> "Offline Dictionary" to palette.accentEmerald
        DataSourceType.ONLINE_API -> "Online Dictionary API" to palette.accentCyan
        DataSourceType.AI_EXPLANATION -> "AI Explanation" to palette.accentAmber
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = tint.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}

@Composable
fun LiquidShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp)
) {
    val palette = LocalLiquidGlassPalette.current
    val reducedMotion = LocalReducedMotion.current
    val alpha = if (reducedMotion) {
        0.22f
    } else {
        val transition = rememberInfiniteTransition(label = "shimmer")
        val animated by transition.animateFloat(
            initialValue = 0.14f,
            targetValue = 0.34f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shimmerAlpha"
        )
        animated
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.accentCyan.copy(alpha = alpha))
    )
}
