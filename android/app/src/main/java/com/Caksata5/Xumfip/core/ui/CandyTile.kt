package com.Caksata5.Xumfip.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.theme.FiestaPrimary
import com.Caksata5.Xumfip.core.theme.StarGold
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.domain.model.Candy
import com.Caksata5.Xumfip.domain.model.CandyKind

@Composable
fun CandyTile(
    candy: Candy,
    tint: Color,
    tileSize: Dp,
    selected: Boolean,
    hinted: Boolean,
    clearing: Boolean,
    markers: Boolean,
    fastMotion: Boolean,
    onClick: () -> Unit
) {
    val duration = if (fastMotion) 90 else 200
    val scale by animateFloatAsState(
        targetValue = when {
            clearing -> 0.25f
            selected -> 1.08f
            else -> 1f
        },
        animationSpec = tween(durationMillis = duration),
        label = "candyScale"
    )
    val visibility by animateFloatAsState(
        targetValue = if (clearing) 0f else 1f,
        animationSpec = tween(durationMillis = duration),
        label = "candyAlpha"
    )
    val selectedState = stringResource(R.string.state_selected)
    val padLabel = stringResource(candyNameRes(candy.type))
    Box(
        modifier = Modifier
            .size(tileSize)
            .padding(2.dp)
            .clip(RoundedCornerShape(tileSize / 4))
            .background(tint.copy(alpha = if (hinted) 0.34f else 0.16f))
            .border(
                width = if (selected) 3.dp else if (hinted) 2.dp else 0.dp,
                color = if (selected) FiestaPrimary else if (hinted) StarGold else Color.Transparent,
                shape = RoundedCornerShape(tileSize / 4)
            )
            .clickable(onClick = onClick)
            .semantics { stateDescription = if (selected) selectedState else padLabel },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(candyDrawable(candy.type)),
            contentDescription = stringResource(R.string.cd_candy, padLabel),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(tileSize - 12.dp)
                .scale(scale)
                .alpha(visibility)
        )
        if (candy.kind != CandyKind.NORMAL) {
            Box(
                modifier = Modifier
                    .size(tileSize / 3)
                    .clip(RoundedCornerShape(tileSize / 6))
                    .background(
                        if (candy.kind == CandyKind.PINATA) {
                            StarGold.copy(alpha = 0.9f)
                        } else {
                            FiestaPrimary.copy(alpha = 0.85f)
                        }
                    )
                    .align(Alignment.TopEnd)
            )
        }
        if (markers) {
            Text(
                text = candyMarker(candy.type),
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 3.dp, bottom = 1.dp)
            )
        }
    }
}
