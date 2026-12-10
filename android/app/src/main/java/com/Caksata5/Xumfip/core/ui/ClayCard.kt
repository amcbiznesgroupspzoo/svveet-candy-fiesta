package com.Caksata5.Xumfip.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Caksata5.Xumfip.core.theme.FiestaSecondary
import com.Caksata5.Xumfip.core.theme.FiestaSurface
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceSunken

@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    fill: Color = FiestaSurface,
    gradient: Brush? = null,
    borderColor: Color = FiestaSurfaceSunken,
    borderWidth: Dp = 2.dp,
    corner: Dp = 26.dp,
    shadow: Dp = 10.dp,
    shadowColor: Color = FiestaSecondary,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Surface(
        shape = shape,
        color = if (gradient == null) fill else Color.Transparent,
        border = if (borderWidth > 0.dp) BorderStroke(borderWidth, borderColor) else null,
        modifier = modifier.shadow(
            elevation = shadow,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
    ) {
        Box(contentAlignment = contentAlignment) {
            if (gradient != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(shape)
                        .background(gradient)
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                            startY = 0f,
                            endY = 54f
                        )
                    )
            )
            content()
        }
    }
}

@Composable
fun ClayDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(FiestaSurfaceSunken)
    )
}

@Composable
fun AccentDot(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun ProgressTrack(
    ratio: Float,
    tint: Color,
    modifier: Modifier = Modifier,
    thickness: Dp = 6.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .clip(RoundedCornerShape(thickness / 2))
            .background(FiestaSurfaceSunken)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(ratio.coerceIn(0f, 1f))
                .height(thickness)
                .clip(RoundedCornerShape(thickness / 2))
                .background(tint)
        )
    }
}
