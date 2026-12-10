package com.Caksata5.Xumfip.presentation.tutorial

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.di.ServiceLocator
import com.Caksata5.Xumfip.core.theme.FiestaBackground
import com.Caksata5.Xumfip.core.theme.FiestaPrimary
import com.Caksata5.Xumfip.core.theme.FiestaSecondary
import com.Caksata5.Xumfip.core.theme.FiestaSurface
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceAlt
import com.Caksata5.Xumfip.core.theme.StarGold
import com.Caksata5.Xumfip.core.theme.TextOnAccent
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.core.theme.TextSecondary
import com.Caksata5.Xumfip.core.ui.ClayCard
import com.Caksata5.Xumfip.core.ui.PrimaryButton
import com.Caksata5.Xumfip.core.ui.ScreenBackground
import com.Caksata5.Xumfip.core.ui.ScreenHeader
import com.Caksata5.Xumfip.core.ui.SecondaryButton
import com.Caksata5.Xumfip.core.ui.candyDrawable
import com.Caksata5.Xumfip.core.ui.candyNameRes
import com.Caksata5.Xumfip.domain.model.CandyType
import androidx.compose.foundation.background

@Composable
fun TutorialPanel(
    onPlay: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val tutorialViewModel: TutorialViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val stage by tutorialViewModel.currentStage.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        ScreenBackground(
            overlay = listOf(
                FiestaSurfaceAlt.copy(alpha = 0.94f),
                FiestaBackground.copy(alpha = 0.9f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.tutorial_title),
                onBack = onMenu
            )
            Spacer(modifier = Modifier.height(8.dp))
            TutorialStep(
                number = 1,
                title = stringResource(R.string.tutorial_step_one_title),
                text = stringResource(R.string.tutorial_step_one_text),
                accent = FiestaPrimary,
                candies = listOf(CandyType.STRAWBERRY, CandyType.LEMON)
            )
            Spacer(modifier = Modifier.height(10.dp))
            TutorialStep(
                number = 2,
                title = stringResource(R.string.tutorial_step_two_title),
                text = stringResource(R.string.tutorial_step_two_text),
                accent = FiestaSecondary,
                candies = listOf(CandyType.MINT, CandyType.MINT, CandyType.MINT)
            )
            Spacer(modifier = Modifier.height(10.dp))
            TutorialStep(
                number = 3,
                title = stringResource(R.string.tutorial_step_three_title),
                text = stringResource(R.string.tutorial_step_three_text),
                accent = StarGold,
                candies = listOf(CandyType.BLUEBERRY, CandyType.ORCHID)
            )
            Spacer(modifier = Modifier.height(10.dp))
            TutorialStep(
                number = 4,
                title = stringResource(R.string.tutorial_step_four_title),
                text = stringResource(R.string.tutorial_step_four_text),
                accent = FiestaPrimary,
                candies = listOf(CandyType.ORCHID)
            )

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.cta_play_now),
                icon = R.drawable.ic_play,
                height = 68.dp,
                onClick = { onPlay(stage) },
                modifier = Modifier.fillMaxWidth()
            )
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
private fun TutorialStep(
    number: Int,
    title: String,
    text: String,
    accent: Color,
    candies: List<CandyType>
) {
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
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
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextOnAccent
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (candy in candies) {
                    Image(
                        painter = painterResource(candyDrawable(candy)),
                        contentDescription = stringResource(
                            R.string.cd_candy,
                            stringResource(candyNameRes(candy))
                        ),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
