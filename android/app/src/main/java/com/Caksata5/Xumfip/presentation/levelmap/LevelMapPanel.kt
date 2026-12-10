package com.Caksata5.Xumfip.presentation.levelmap

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.di.ServiceLocator
import com.Caksata5.Xumfip.core.theme.FiestaBackground
import com.Caksata5.Xumfip.core.theme.FiestaLocked
import com.Caksata5.Xumfip.core.theme.FiestaPrimary
import com.Caksata5.Xumfip.core.theme.FiestaSecondary
import com.Caksata5.Xumfip.core.theme.FiestaSurface
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceAlt
import com.Caksata5.Xumfip.core.theme.TextOnAccent
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.core.theme.TextSecondary
import com.Caksata5.Xumfip.core.ui.ClayCard
import com.Caksata5.Xumfip.core.ui.ScreenBackground
import com.Caksata5.Xumfip.core.ui.ScreenHeader
import com.Caksata5.Xumfip.core.ui.SecondaryButton
import com.Caksata5.Xumfip.core.ui.StarRow
import androidx.compose.ui.res.painterResource

@Composable
fun LevelMapPanel(
    onPlay: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val levelMapViewModel: LevelMapViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by levelMapViewModel.state.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        ScreenBackground(
            overlay = listOf(
                FiestaSurfaceAlt.copy(alpha = 0.92f),
                FiestaBackground.copy(alpha = 0.92f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.levels_title),
                trailing = stringResource(
                    R.string.counter_pair,
                    state.clearedStages,
                    state.totalStages
                ),
                onBack = onMenu
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
            ) {
                items(state.nodes) { node ->
                    StageTile(node = node, onPlay = onPlay)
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
private fun StageTile(node: StageNode, onPlay: (Int) -> Unit) {
    val lockedLabel = stringResource(R.string.state_locked)
    val clearedLabel = stringResource(R.string.state_cleared)
    val openLabel = stringResource(R.string.state_unlocked)
    val description = when {
        !node.unlocked -> lockedLabel
        node.cleared -> clearedLabel
        else -> openLabel
    }
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { stateDescription = description }
            .then(
                if (node.unlocked) {
                    Modifier.clickable(role = Role.Button) { onPlay(node.index) }
                } else {
                    Modifier
                }
            ),
        fill = if (node.unlocked) FiestaSurface else FiestaLocked,
        gradient = if (node.cleared) {
            Brush.linearGradient(listOf(FiestaPrimary, FiestaSecondary))
        } else {
            null
        },
        borderColor = if (node.unlocked && !node.cleared) FiestaPrimary else FiestaSurfaceAlt,
        borderWidth = if (node.unlocked && !node.cleared) 3.dp else 2.dp,
        corner = 24.dp,
        shadow = if (node.unlocked) 8.dp else 2.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (node.unlocked) {
                Text(
                    text = node.index.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (node.cleared) TextOnAccent else FiestaPrimary
                )
                if (node.cleared) {
                    Spacer(modifier = Modifier.height(5.dp))
                    StarRow(earned = node.stars, size = 13.dp)
                }
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = stringResource(R.string.cd_stage, node.index),
                    tint = TextSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = node.index.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
