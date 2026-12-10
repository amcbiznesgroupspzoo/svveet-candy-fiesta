package com.Caksata5.Xumfip.presentation.app

import androidx.lifecycle.ViewModel
import com.Caksata5.Xumfip.core.navigation.Screen
import com.Caksata5.Xumfip.domain.model.StageResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayList<Screen>()
    private var attempts = 0

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun push(target: Screen) {
        backStack.add(_screen.value)
        _screen.value = target
    }

    fun playStage(stageIndex: Int) {
        attempts += 1
        val current = _screen.value
        if (current is Screen.Game || current is Screen.GameOver) {
            _screen.value = Screen.Game(stageIndex, attempts)
        } else {
            backStack.add(current)
            _screen.value = Screen.Game(stageIndex, attempts)
        }
    }

    fun showResult(result: StageResult) {
        _screen.value = Screen.GameOver(result)
    }

    fun back() {
        if (backStack.isEmpty()) {
            _screen.value = Screen.Menu
            return
        }
        _screen.value = backStack.removeAt(backStack.size - 1)
    }

    fun canGoBack(): Boolean = _screen.value != Screen.Menu && _screen.value != Screen.Splash
}
