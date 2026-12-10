package com.Caksata5.Xumfip.presentation.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.di.ServiceLocator
import com.Caksata5.Xumfip.core.theme.FiestaDanger
import com.Caksata5.Xumfip.core.theme.FiestaPrimary
import com.Caksata5.Xumfip.core.theme.FiestaSecondary
import com.Caksata5.Xumfip.core.theme.FiestaSuccess
import com.Caksata5.Xumfip.core.theme.SplashTop
import com.Caksata5.Xumfip.core.theme.StarGold
import com.Caksata5.Xumfip.core.theme.TextOnAccent
import com.Caksata5.Xumfip.core.theme.TextSecondary
import com.Caksata5.Xumfip.core.ui.DisclaimerStrip
import com.Caksata5.Xumfip.core.ui.PrimaryButton
import com.Caksata5.Xumfip.core.ui.ScreenBackground
import com.Caksata5.Xumfip.core.ui.SecondaryButton
import com.Caksata5.Xumfip.core.ui.StarRow
import com.Caksata5.Xumfip.core.ui.StatCard
import com.Caksata5.Xumfip.core.ui.cardNameRes
import com.Caksata5.Xumfip.core.ui.formatCount
import com.Caksata5.Xumfip.core.ui.missionNameRes
import com.Caksata5.Xumfip.domain.model.StageOutcome
import com.Caksata5.Xumfip.domain.model.StageResult
import androidx.compose.ui.res.painterResource

@Composable
fun ResultScreen(
    result: StageResult,
    onPlayAgain: () -> Unit,
    onNextStage: () -> Unit,
    onMenu: () -> Unit
) {
    val resultViewModel: ResultViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by resultViewModel.state.collectAsStateWithLifecycle()

    val hasNext = result.won &&
        result.stageIndex < state.totalStages &&
        result.stageIndex + 1 <= state.unlockedStages

    Box(modifier = Modifier.fillMaxSize()) {
        ScreenBackground(
            overlay = if (result.won) {
                listOf(
                    StarGold.copy(alpha = 0.34f),
                    FiestaPrimary.copy(alpha = 0.6f),
                    FiestaSecondary.copy(alpha = 0.78f)
                )
            } else {
                listOf(
                    TextSecondary.copy(alpha = 0.62f),
                    SplashTop.copy(alpha = 0.82f)
                )
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(36.dp))
            Text(
                text = stringResource(headlineRes(result.outcome)),
                style = MaterialTheme.typography.displaySmall,
                color = TextOnAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            StarRow(earned = result.stars, size = 40.dp)
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = stringResource(R.string.result_score),
                    value = formatCount(result.score),
                    tint = FiestaSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.result_orders),
                    value = formatCount(result.ordersServed),
                    tint = FiestaPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (result.bestCascade > 1) {
                    StatCard(
                        label = stringResource(R.string.result_cascade),
                        value = formatCount(result.bestCascade),
                        tint = StarGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = stringResource(R.string.cd_coins),
                    tint = StarGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.result_reward, formatCount(result.coins)),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextOnAccent
                )
            }
            if (result.newBest) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.result_new_best),
                    style = MaterialTheme.typography.titleMedium,
                    color = StarGold
                )
            }
            for (mission in result.completedMissions) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.result_mission_done,
                        stringResource(missionNameRes(mission))
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = FiestaSuccess,
                    textAlign = TextAlign.Center
                )
            }
            for (card in result.unlockedCards) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.result_card_unlocked,
                        stringResource(cardNameRes(card))
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = StarGold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            DisclaimerStrip()
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(
                text = stringResource(R.string.cta_play_again),
                icon = R.drawable.ic_play,
                height = 72.dp,
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            )
            if (hasNext) {
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = stringResource(R.string.cta_next_stage),
                    height = 52.dp,
                    onClick = onNextStage,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                height = 52.dp,
                tint = FiestaDanger,
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun headlineRes(outcome: StageOutcome): Int = when (outcome) {
    StageOutcome.ORDERS_SERVED -> R.string.result_served
    StageOutcome.OUT_OF_SWAPS -> R.string.result_out_of_swaps
    StageOutcome.CANDY_SPILLED -> R.string.result_spilled
    StageOutcome.MUSIC_STOPPED -> R.string.result_music_stopped
}
