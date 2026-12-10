package com.Caksata5.Xumfip.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Caksata5.Xumfip.core.di.ServiceLocator
import com.Caksata5.Xumfip.core.navigation.Screen
import com.Caksata5.Xumfip.core.theme.FiestaBackground
import com.Caksata5.Xumfip.presentation.collection.CollectionPanel
import com.Caksata5.Xumfip.presentation.game.GameScreen
import com.Caksata5.Xumfip.presentation.levelmap.LevelMapPanel
import com.Caksata5.Xumfip.presentation.menu.MenuScreen
import com.Caksata5.Xumfip.presentation.missions.MissionsPanel
import com.Caksata5.Xumfip.presentation.result.ResultScreen
import com.Caksata5.Xumfip.presentation.settings.SettingsPanel
import com.Caksata5.Xumfip.presentation.splash.SplashScreen
import com.Caksata5.Xumfip.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = appViewModel.canGoBack()) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FiestaBackground)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                fadeIn(animationSpec = tween(durationMillis = 260)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = 200))
            },
            label = "screenTransition"
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.openMenu() }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { stageIndex -> appViewModel.playStage(stageIndex) },
                    onLevels = { appViewModel.push(Screen.LevelMap) },
                    onMissions = { appViewModel.push(Screen.Missions) },
                    onCollection = { appViewModel.push(Screen.Collection) },
                    onTutorial = { appViewModel.push(Screen.Tutorial) },
                    onSettings = { appViewModel.push(Screen.Settings) }
                )

                is Screen.Tutorial -> TutorialPanel(
                    onPlay = { stageIndex -> appViewModel.playStage(stageIndex) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.LevelMap -> LevelMapPanel(
                    onPlay = { stageIndex -> appViewModel.playStage(stageIndex) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Collection -> CollectionPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Missions -> MissionsPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Settings -> SettingsPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Game -> GameScreen(
                    stageIndex = current.stageIndex,
                    attempt = current.attempt,
                    onStageFinished = { result -> appViewModel.showResult(result) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.GameOver -> ResultScreen(
                    result = current.result,
                    onPlayAgain = { appViewModel.playStage(current.result.stageIndex) },
                    onNextStage = { appViewModel.playStage(current.result.stageIndex + 1) },
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
