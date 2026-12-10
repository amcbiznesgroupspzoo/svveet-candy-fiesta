package com.Caksata5.Xumfip.presentation.collection

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.di.ServiceLocator
import com.Caksata5.Xumfip.core.theme.FiestaBackground
import com.Caksata5.Xumfip.core.theme.FiestaLocked
import com.Caksata5.Xumfip.core.theme.FiestaSecondary
import com.Caksata5.Xumfip.core.theme.FiestaSurface
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceAlt
import com.Caksata5.Xumfip.core.theme.StarGold
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.core.theme.TextSecondary
import com.Caksata5.Xumfip.core.ui.ClayCard
import com.Caksata5.Xumfip.core.ui.EmptyStateMessage
import com.Caksata5.Xumfip.core.ui.ProgressTrack
import com.Caksata5.Xumfip.core.ui.ScreenBackground
import com.Caksata5.Xumfip.core.ui.ScreenHeader
import com.Caksata5.Xumfip.core.ui.SecondaryButton
import com.Caksata5.Xumfip.core.ui.candyDrawable
import com.Caksata5.Xumfip.core.ui.cardFlavourRes
import com.Caksata5.Xumfip.core.ui.cardGoalRes
import com.Caksata5.Xumfip.core.ui.cardNameRes
import com.Caksata5.Xumfip.core.ui.candyTint
import com.Caksata5.Xumfip.domain.model.CandyType
import com.Caksata5.Xumfip.domain.model.CollectionCard

@Composable
fun CollectionPanel(onMenu: () -> Unit) {
    val collectionViewModel: CollectionViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by collectionViewModel.state.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        ScreenBackground(
            overlay = listOf(
                FiestaBackground.copy(alpha = 0.94f),
                FiestaSurfaceAlt.copy(alpha = 0.9f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.collection_title),
                trailing = stringResource(
                    R.string.counter_pair,
                    state.unlocked,
                    state.totalCards
                ),
                onBack = onMenu
            )
            Text(
                text = stringResource(
                    R.string.collection_sets,
                    state.completedSets,
                    state.totalSets
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.unlocked == 0) {
                EmptyStateMessage(text = stringResource(R.string.collection_empty))
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(state.cards) { card ->
                    CandyCard(card = card)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                height = 52.dp,
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CandyCard(card: CollectionCard) {
    val type = card.candyType ?: CandyType.ORCHID
    val tint = if (card.candyType != null) candyTint(type) else StarGold
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp),
        fill = if (card.unlocked) FiestaSurface else FiestaLocked,
        shadowColor = tint,
        shadow = if (card.unlocked) 10.dp else 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(candyDrawable(type)),
                    contentDescription = stringResource(cardNameRes(card.id)),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(52.dp)
                        .alpha(if (card.unlocked) 1f else 0.14f)
                )
                if (!card.unlocked) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = TextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(cardNameRes(card.id)),
                style = MaterialTheme.typography.titleMedium,
                color = if (card.unlocked) TextPrimary else TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (card.unlocked) {
                    stringResource(cardFlavourRes(card.id))
                } else {
                    stringResource(cardGoalRes(card.id))
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            ProgressTrack(
                ratio = card.ratio,
                tint = if (card.unlocked) FiestaSecondary else tint
            )
        }
    }
}
