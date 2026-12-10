package com.Caksata5.Xumfip.core.di

import android.content.Context
import com.Caksata5.Xumfip.data.local.FiestaPreferences
import com.Caksata5.Xumfip.data.repository.ProgressRepositoryImpl
import com.Caksata5.Xumfip.data.repository.SettingsRepositoryImpl
import com.Caksata5.Xumfip.data.sample.SampleData
import com.Caksata5.Xumfip.domain.usecase.BuildCollectionUseCase
import com.Caksata5.Xumfip.domain.usecase.BuildMissionsUseCase
import com.Caksata5.Xumfip.domain.usecase.EvaluateStageUseCase
import com.Caksata5.Xumfip.domain.usecase.GenerateBoardUseCase
import com.Caksata5.Xumfip.domain.usecase.ResolveSwapUseCase

object ServiceLocator {

    private var factory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factory != null) {
            return
        }
        val preferences = FiestaPreferences(context.applicationContext)
        factory = AppViewModelFactory(
            progressRepository = ProgressRepositoryImpl(preferences),
            settingsRepository = SettingsRepositoryImpl(preferences),
            generateBoard = GenerateBoardUseCase(),
            resolveSwap = ResolveSwapUseCase(),
            evaluateStage = EvaluateStageUseCase(),
            buildMissions = BuildMissionsUseCase(SampleData.missionDefinitions),
            buildCollection = BuildCollectionUseCase(SampleData.cardDefinitions)
        )
    }

    val viewModelFactory: AppViewModelFactory
        get() = requireNotNull(factory)
}
