package com.Caksata5.Xumfip.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.theme.FiestaPrimary
import com.Caksata5.Xumfip.core.theme.FiestaSurface
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceSunken
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.domain.model.FiestaOrder

@Composable
fun OrderChip(
    order: FiestaOrder,
    tint: Color,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    ClayCard(
        modifier = modifier.height(if (active) 92.dp else 86.dp),
        fill = FiestaSurface,
        borderColor = if (active) FiestaPrimary else FiestaSurfaceSunken,
        borderWidth = if (active) 3.dp else 2.dp,
        corner = 22.dp,
        shadowColor = tint,
        shadow = if (active) 12.dp else 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(candyDrawable(order.type)),
                contentDescription = stringResource(
                    R.string.cd_candy,
                    stringResource(candyNameRes(order.type))
                ),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(if (active) 32.dp else 28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.counter_pair, order.collected, order.target),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(5.dp))
            ProgressTrack(ratio = order.progress, tint = tint)
        }
    }
}
