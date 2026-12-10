package com.Caksata5.Xumfip.presentation.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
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
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceSunken
import com.Caksata5.Xumfip.core.theme.StarGold
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.core.theme.TextSecondary
import com.Caksata5.Xumfip.core.ui.ClayCard
import com.Caksata5.Xumfip.core.ui.DisclaimerStrip
import com.Caksata5.Xumfip.core.ui.PrimaryButton
import com.Caksata5.Xumfip.core.ui.ScreenBackground
import com.Caksata5.Xumfip.core.ui.StatCard
import com.Caksata5.Xumfip.core.ui.formatCount

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onMissions: () -> Unit,
    onCollection: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    MenuContent(
        state = state,
        onPlay = onPlay,
        onLevels = onLevels,
        onMissions = onMissions,
        onCollection = onCollection,
        onTutorial = onTutorial,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onMissions: () -> Unit,
    onCollection: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        ScreenBackground(
            overlay = listOf(
                FiestaBackground.copy(alpha = 0.88f),
                FiestaSurfaceSunken.copy(alpha = 0.72f),
                FiestaSurfaceAlt.copy(alpha = 0.94f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            MenuHeader(coins = state.coins)
            Spacer(modifier = Modifier.height(10.dp))

            if (state.bestScore > 0 && state.totalStars > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_best_score),
                        value = formatCount(state.bestScore),
                        tint = FiestaSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_stars),
                        value = formatCount(state.totalStars),
                        tint = StarGold,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    icon = R.drawable.ic_levels,
                    caption = stringResource(R.string.menu_levels),
                    detail = stringResource(
                        R.string.menu_levels_sub,
                        state.clearedStages,
                        state.totalStages
                    ),
                    accent = FiestaSecondary,
                    onClick = onLevels,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    icon = R.drawable.ic_check,
                    caption = stringResource(R.string.menu_missions),
                    detail = stringResource(
                        R.string.menu_missions_sub,
                        state.missionsDone,
                        state.totalMissions
                    ),
                    accent = FiestaPrimary,
                    onClick = onMissions,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    icon = R.drawable.ic_heart,
                    caption = stringResource(R.string.menu_collection),
                    detail = stringResource(
                        R.string.menu_collection_sub,
                        state.cardsUnlocked,
                        state.totalCards
                    ),
                    accent = StarGold,
                    onClick = onCollection,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    icon = R.drawable.ic_info,
                    caption = stringResource(R.string.menu_tutorial),
                    detail = stringResource(R.string.menu_tutorial_sub),
                    accent = FiestaSecondary,
                    onClick = onTutorial,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            MenuWideTile(
                icon = R.drawable.ic_tune,
                caption = stringResource(R.string.menu_settings),
                detail = stringResource(R.string.menu_settings_sub),
                onClick = onSettings
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(
                    R.string.menu_stage_line,
                    state.currentStage,
                    state.orderSize
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = stringResource(R.string.cta_play),
                icon = R.drawable.ic_play,
                height = 120.dp,
                corner = 30.dp,
                onClick = { onPlay(state.currentStage) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            DisclaimerStrip()
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MenuHeader(coins: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.icon_home),
            contentDescription = stringResource(R.string.cd_home_mark),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.menu_title),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        ClayCard(
            fill = FiestaSurface,
            borderColor = FiestaPrimary.copy(alpha = 0.4f),
            corner = 20.dp,
            shadow = 6.dp,
            shadowColor = FiestaPrimary,
            modifier = Modifier.height(42.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = stringResource(R.string.cd_coins),
                    tint = FiestaPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatCount(coins),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun MenuTile(
    icon: Int,
    caption: String,
    detail: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClayCard(
        modifier = modifier
            .height(104.dp)
            .clickable(onClickLabel = caption, role = Role.Button, onClick = onClick),
        fill = FiestaSurface,
        shadowColor = accent,
        shadow = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MenuWideTile(
    icon: Int,
    caption: String,
    detail: String,
    onClick: () -> Unit
) {
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .clickable(onClickLabel = caption, role = Role.Button, onClick = onClick),
        fill = FiestaSurfaceAlt,
        shadowColor = FiestaSecondary,
        shadow = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = FiestaSecondary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
