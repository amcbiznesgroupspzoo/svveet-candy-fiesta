package com.Caksata5.Xumfip.presentation.settings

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.di.ServiceLocator
import com.Caksata5.Xumfip.core.theme.FiestaBackground
import com.Caksata5.Xumfip.core.theme.FiestaDanger
import com.Caksata5.Xumfip.core.theme.FiestaPrimary
import com.Caksata5.Xumfip.core.theme.FiestaSecondary
import com.Caksata5.Xumfip.core.theme.FiestaSurface
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceAlt
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.core.theme.TextSecondary
import com.Caksata5.Xumfip.core.ui.ClayCard
import com.Caksata5.Xumfip.core.ui.ScreenBackground
import com.Caksata5.Xumfip.core.ui.ScreenHeader
import com.Caksata5.Xumfip.core.ui.SecondaryButton
import com.Caksata5.Xumfip.domain.model.MotionLevel
import com.Caksata5.Xumfip.domain.model.SwapInput
import com.Caksata5.Xumfip.presentation.dialog.ConfirmResetDialog

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val settings by settingsViewModel.state.collectAsStateWithLifecycle()
    var confirmVisible by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        ScreenBackground(
            overlay = listOf(
                FiestaBackground.copy(alpha = 0.94f),
                FiestaSurfaceAlt.copy(alpha = 0.92f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                onBack = onMenu
            )
            Spacer(modifier = Modifier.height(6.dp))

            OptionRow(
                title = stringResource(R.string.setting_swap_input),
                note = stringResource(R.string.setting_swap_input_note),
                stateLabel = if (settings.swapInput == SwapInput.TAP) {
                    stringResource(R.string.option_tap_tap)
                } else {
                    stringResource(R.string.option_drag)
                },
                firstLabel = stringResource(R.string.option_tap_tap),
                secondLabel = stringResource(R.string.option_drag),
                firstSelected = settings.swapInput == SwapInput.TAP,
                onFirst = { settingsViewModel.setSwapInput(SwapInput.TAP) },
                onSecond = { settingsViewModel.setSwapInput(SwapInput.DRAG) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            OptionRow(
                title = stringResource(R.string.setting_motion),
                note = stringResource(R.string.setting_motion_note),
                stateLabel = if (settings.motion == MotionLevel.FULL) {
                    stringResource(R.string.option_full)
                } else {
                    stringResource(R.string.option_reduced)
                },
                firstLabel = stringResource(R.string.option_full),
                secondLabel = stringResource(R.string.option_reduced),
                firstSelected = settings.motion == MotionLevel.FULL,
                onFirst = { settingsViewModel.setMotion(MotionLevel.FULL) },
                onSecond = { settingsViewModel.setMotion(MotionLevel.REDUCED) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            OptionRow(
                title = stringResource(R.string.setting_idle_hint),
                note = stringResource(R.string.setting_idle_hint_note),
                stateLabel = if (settings.idleHint) {
                    stringResource(R.string.state_on)
                } else {
                    stringResource(R.string.state_off)
                },
                firstLabel = stringResource(R.string.option_on),
                secondLabel = stringResource(R.string.option_off),
                firstSelected = settings.idleHint,
                onFirst = { settingsViewModel.setIdleHint(true) },
                onSecond = { settingsViewModel.setIdleHint(false) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            OptionRow(
                title = stringResource(R.string.setting_colour_markers),
                note = stringResource(R.string.setting_colour_markers_note),
                stateLabel = if (settings.colourMarkers) {
                    stringResource(R.string.state_on)
                } else {
                    stringResource(R.string.state_off)
                },
                firstLabel = stringResource(R.string.option_on),
                secondLabel = stringResource(R.string.option_off),
                firstSelected = settings.colourMarkers,
                onFirst = { settingsViewModel.setColourMarkers(true) },
                onSecond = { settingsViewModel.setColourMarkers(false) }
            )

            Spacer(modifier = Modifier.weight(1f))

            SecondaryButton(
                text = stringResource(R.string.cta_reset),
                height = 52.dp,
                tint = FiestaDanger,
                onClick = { confirmVisible = true },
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
        if (confirmVisible) {
            ConfirmResetDialog(
                onConfirm = {
                    settingsViewModel.resetProgress()
                    confirmVisible = false
                    onMenu()
                },
                onDismiss = { confirmVisible = false }
            )
        }
    }
}

@Composable
private fun OptionRow(
    title: String,
    note: String,
    stateLabel: String,
    firstLabel: String,
    secondLabel: String,
    firstSelected: Boolean,
    onFirst: () -> Unit,
    onSecond: () -> Unit
) {
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .semantics { stateDescription = stateLabel },
        fill = FiestaSurface,
        shadowColor = FiestaSecondary,
        shadow = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = note,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryButton(
                    text = firstLabel,
                    height = 48.dp,
                    tint = if (firstSelected) FiestaPrimary else TextSecondary,
                    onClick = onFirst,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = secondLabel,
                    height = 48.dp,
                    tint = if (firstSelected) TextSecondary else FiestaPrimary,
                    onClick = onSecond,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
