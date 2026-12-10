package com.Caksata5.Xumfip.presentation.missions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.di.ServiceLocator
import com.Caksata5.Xumfip.core.theme.FiestaBackground
import com.Caksata5.Xumfip.core.theme.FiestaPrimary
import com.Caksata5.Xumfip.core.theme.FiestaSecondary
import com.Caksata5.Xumfip.core.theme.FiestaSuccess
import com.Caksata5.Xumfip.core.theme.FiestaSurface
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceAlt
import com.Caksata5.Xumfip.core.theme.StarGold
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.core.theme.TextSecondary
import com.Caksata5.Xumfip.core.ui.ClayCard
import com.Caksata5.Xumfip.core.ui.ProgressTrack
import com.Caksata5.Xumfip.core.ui.ScreenBackground
import com.Caksata5.Xumfip.core.ui.ScreenHeader
import com.Caksata5.Xumfip.core.ui.SecondaryButton
import com.Caksata5.Xumfip.core.ui.missionGoalRes
import com.Caksata5.Xumfip.core.ui.missionNameRes
import com.Caksata5.Xumfip.domain.model.Mission
import com.Caksata5.Xumfip.domain.model.MissionId
import androidx.compose.ui.res.painterResource

@Composable
fun MissionsPanel(onMenu: () -> Unit) {
    val missionsViewModel: MissionsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by missionsViewModel.state.collectAsStateWithLifecycle()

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
                title = stringResource(R.string.missions_title),
                trailing = stringResource(R.string.counter_pair, state.done, state.total),
                onBack = onMenu
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(state.missions) { mission ->
                    MissionRow(
                        mission = mission,
                        onClaim = { id -> missionsViewModel.claim(id) }
                    )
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
private fun MissionRow(mission: Mission, onClaim: (MissionId) -> Unit) {
    val accent = if (mission.complete) FiestaSuccess else FiestaPrimary
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp),
        fill = FiestaSurface,
        shadowColor = accent,
        shadow = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (mission.complete) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = FiestaSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = stringResource(missionNameRes(mission.id)),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(missionGoalRes(mission.id)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                ProgressTrack(ratio = mission.ratio, tint = accent)
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = stringResource(R.string.counter_pair, mission.progress, mission.goal),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.mission_reward, mission.reward),
                    style = MaterialTheme.typography.labelSmall,
                    color = StarGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (mission.claimed) {
                    Text(
                        text = stringResource(R.string.mission_claimed),
                        style = MaterialTheme.typography.labelSmall,
                        color = FiestaSecondary
                    )
                } else if (mission.complete) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_claim),
                        height = 48.dp,
                        tint = FiestaSuccess,
                        onClick = { onClaim(mission.id) }
                    )
                }
            }
        }
    }
}
