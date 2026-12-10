package com.Caksata5.Xumfip.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.repository.SettingsRepository
import com.Caksata5.Xumfip.domain.usecase.BuildCollectionUseCase
import com.Caksata5.Xumfip.domain.usecase.BuildMissionsUseCase
import com.Caksata5.Xumfip.domain.usecase.EvaluateStageUseCase
import com.Caksata5.Xumfip.domain.usecase.GenerateBoardUseCase
import com.Caksata5.Xumfip.domain.usecase.ResolveSwapUseCase
import com.Caksata5.Xumfip.presentation.app.AppViewModel
import com.Caksata5.Xumfip.presentation.collection.CollectionViewModel
import com.Caksata5.Xumfip.presentation.game.GameViewModel
import com.Caksata5.Xumfip.presentation.levelmap.LevelMapViewModel
import com.Caksata5.Xumfip.presentation.menu.MenuViewModel
import com.Caksata5.Xumfip.presentation.missions.MissionsViewModel
import com.Caksata5.Xumfip.presentation.result.ResultViewModel
import com.Caksata5.Xumfip.presentation.settings.SettingsViewModel
import com.Caksata5.Xumfip.presentation.splash.SplashViewModel
import com.Caksata5.Xumfip.presentation.tutorial.TutorialViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateBoard: GenerateBoardUseCase,
    private val resolveSwap: ResolveSwapUseCase,
    private val evaluateStage: EvaluateStageUseCase,
    private val buildMissions: BuildMissionsUseCase,
    private val buildCollection: BuildCollectionUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel()

            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel()

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progressRepository, buildMissions, buildCollection, evaluateStage)

            modelClass.isAssignableFrom(TutorialViewModel::class.java) ->
                TutorialViewModel(progressRepository, evaluateStage)

            modelClass.isAssignableFrom(LevelMapViewModel::class.java) ->
                LevelMapViewModel(progressRepository, evaluateStage)

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    progressRepository,
                    settingsRepository,
                    generateBoard,
                    resolveSwap,
                    evaluateStage,
                    buildMissions,
                    buildCollection
                )

            modelClass.isAssignableFrom(ResultViewModel::class.java) ->
                ResultViewModel(progressRepository, evaluateStage)

            modelClass.isAssignableFrom(CollectionViewModel::class.java) ->
                CollectionViewModel(progressRepository, buildCollection)

            modelClass.isAssignableFrom(MissionsViewModel::class.java) ->
                MissionsViewModel(progressRepository, buildMissions)

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(settingsRepository, progressRepository)

            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
