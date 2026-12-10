package com.Caksata5.Xumfip.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.data.sample.SampleData
import com.Caksata5.Xumfip.domain.model.CandyIdSource
import com.Caksata5.Xumfip.domain.model.CandyType
import com.Caksata5.Xumfip.domain.model.FiestaOrder
import com.Caksata5.Xumfip.domain.model.PlayerProgress
import com.Caksata5.Xumfip.domain.model.StageOutcome
import com.Caksata5.Xumfip.domain.model.SwapInput
import com.Caksata5.Xumfip.domain.model.StageResult
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.repository.SettingsRepository
import com.Caksata5.Xumfip.domain.usecase.BoardEngine
import com.Caksata5.Xumfip.domain.usecase.BuildCollectionUseCase
import com.Caksata5.Xumfip.domain.usecase.BuildMissionsUseCase
import com.Caksata5.Xumfip.domain.usecase.EvaluateStageUseCase
import com.Caksata5.Xumfip.domain.usecase.GenerateBoardUseCase
import com.Caksata5.Xumfip.domain.usecase.ResolveSwapUseCase
import com.Caksata5.Xumfip.domain.usecase.SwapResolution
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateBoard: GenerateBoardUseCase,
    private val resolveSwap: ResolveSwapUseCase,
    private val evaluateStage: EvaluateStageUseCase,
    private val buildMissions: BuildMissionsUseCase,
    private val buildCollection: BuildCollectionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<StageResult>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadedKey = ""
    private var random = Random(1L)
    private var ids = CandyIdSource(1L)
    private var clockJob: Job? = null
    private var idleJob: Job? = null
    private var finished = false
    private var roundCoins = 0
    private var roundCleared = LinkedHashMap<CandyType, Int>()
    private var roundCascadeTwoPlus = 0
    private var roundStriped = 0
    private var roundPinata = 0
    private var roundBestCascade = 0
    private var roundBestStreak = 0
    private var orderCounter = 0L

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { value ->
                _state.update { it.copy(settings = value) }
            }
        }
    }

    fun enterStage(stageIndex: Int, attempt: Int) {
        val key = stageIndex.toString() + "-" + attempt
        if (key == loadedKey) {
            resume()
            return
        }
        loadedKey = key
        startStage(stageIndex, attempt)
    }

    fun pause() {
        clockJob?.cancel()
        clockJob = null
        idleJob?.cancel()
        idleJob = null
    }

    fun openPause() {
        _state.update { it.copy(paused = true, selected = -1, hinted = emptySet()) }
        pause()
    }

    fun closePause() {
        _state.update { it.copy(paused = false) }
        resume()
    }

    fun restartStage() {
        val current = _state.value.stageIndex
        loadedKey = current.toString() + "-restart-" + System.nanoTime()
        startStage(current, 1)
    }

    fun onCellTap(index: Int) {
        val current = _state.value
        if (current.busy || current.paused || finished || current.board.isEmpty()) {
            return
        }
        armIdleHint()
        if (current.settings.swapInput == SwapInput.DRAG) {
            _state.update { it.copy(selected = if (it.selected == index) -1 else index, hinted = emptySet()) }
            return
        }
        val selected = current.selected
        when {
            selected < 0 -> _state.update { it.copy(selected = index, hinted = emptySet()) }
            selected == index -> _state.update { it.copy(selected = -1) }
            BoardEngine.areAdjacent(selected, index, current.cols) -> trySwap(selected, index)
            else -> _state.update { it.copy(selected = index, hinted = emptySet()) }
        }
    }

    fun onDragSwap(from: Int, to: Int) {
        val current = _state.value
        if (current.busy || current.paused || finished || current.board.isEmpty()) {
            return
        }
        if (!BoardEngine.areAdjacent(from, to, current.cols)) {
            return
        }
        armIdleHint()
        trySwap(from, to)
    }

    fun onShuffle() {
        val current = _state.value
        if (!current.shuffleEnabled || finished) {
            return
        }
        armIdleHint()
        val free = current.freeShuffles > 0
        val board = generateBoard.reshuffle(random, ids, current.board, current.cols, current.rows)
        _state.update {
            it.copy(
                board = board,
                selected = -1,
                hinted = emptySet(),
                freeShuffles = if (free) it.freeShuffles - 1 else it.freeShuffles,
                moves = if (free) it.moves else it.moves - 1
            )
        }
        checkStageEnd()
    }

    fun onHint() {
        val current = _state.value
        if (current.busy || current.paused || finished || current.board.isEmpty()) {
            return
        }
        val pair = BoardEngine.findFirstValidSwap(current.board, current.cols, current.rows)
        if (pair != null) {
            _state.update { it.copy(hinted = setOf(pair.first, pair.second), selected = -1) }
        }
        armIdleHint()
    }

    private fun startStage(stageIndex: Int, attempt: Int) {
        pause()
        finished = false
        roundCoins = 0
        roundCleared = LinkedHashMap()
        roundCascadeTwoPlus = 0
        roundStriped = 0
        roundPinata = 0
        roundBestCascade = 0
        roundBestStreak = 0
        orderCounter = 0L
        val stage = SampleData.stageAt(stageIndex)
        val seed = stageIndex.toLong() * GameConfig.SEED_STAGE_FACTOR xor
            (attempt.toLong() + 1L) * GameConfig.SEED_ATTEMPT_FACTOR
        random = Random(seed)
        ids = CandyIdSource(1L)
        val board = generateBoard(random, ids, GameConfig.COLS, GameConfig.ROWS)
        val cards = buildCollection(progressRepository.progress.value)
        val orders = ArrayList<FiestaOrder>()
        repeat(GameConfig.ORDER_SLOTS) {
            orders.add(createOrder(orders, stage.orderSize))
        }
        _state.update {
            it.copy(
                stageIndex = stageIndex,
                cols = GameConfig.COLS,
                rows = GameConfig.ROWS,
                board = board,
                selected = -1,
                hinted = emptySet(),
                clearing = emptySet(),
                moves = stage.moves,
                strikes = 0,
                streak = 0,
                score = 0,
                secondsLeft = stage.clockSeconds,
                orders = orders,
                ordersServed = 0,
                ordersGoal = stage.ordersGoal,
                freeShuffles = buildCollection.completedSets(cards),
                paused = false,
                busy = false,
                reshuffling = false,
                lastGain = 0
            )
        }
        resume()
    }

    private fun resume() {
        if (finished || _state.value.paused) {
            return
        }
        if (clockJob == null) {
            clockJob = viewModelScope.launch {
                while (isActive && !finished) {
                    delay(1000L)
                    if (_state.value.paused || finished) {
                        continue
                    }
                    val left = _state.value.secondsLeft - 1
                    _state.update { it.copy(secondsLeft = if (left < 0) 0 else left) }
                    if (left <= 0) {
                        finishStage(StageOutcome.MUSIC_STOPPED)
                    }
                }
            }
        }
        armIdleHint()
    }

    private fun armIdleHint() {
        idleJob?.cancel()
        if (!_state.value.settings.idleHint) {
            _state.update { it.copy(hinted = emptySet()) }
            return
        }
        idleJob = viewModelScope.launch {
            delay(GameConfig.IDLE_HINT_DELAY_MS)
            val current = _state.value
            if (!current.busy && !current.paused && !finished && current.board.isNotEmpty()) {
                val pair = BoardEngine.findFirstValidSwap(current.board, current.cols, current.rows)
                if (pair != null) {
                    _state.update { it.copy(hinted = setOf(pair.first, pair.second)) }
                }
            }
        }
    }

    private fun trySwap(first: Int, second: Int) {
        val before = _state.value
        idleJob?.cancel()
        _state.update { it.copy(busy = true, selected = -1, hinted = emptySet()) }
        viewModelScope.launch {
            val resolution = resolveSwap(
                before.board,
                before.cols,
                before.rows,
                first,
                second,
                random,
                ids
            )
            val motionFast = before.settings.reducedMotion
            val swapDelay = scaled(GameConfig.SWAP_MS, motionFast)
            if (!resolution.valid) {
                _state.update { it.copy(board = resolution.swappedBoard) }
                delay(swapDelay)
                _state.update {
                    it.copy(
                        board = before.board,
                        moves = it.moves - 1,
                        strikes = it.strikes + 1,
                        streak = 0,
                        busy = false
                    )
                }
                checkStageEnd()
                armIdleHint()
                return@launch
            }
            _state.update { it.copy(board = resolution.swappedBoard, moves = it.moves - 1) }
            delay(swapDelay)
            playResolution(resolution, motionFast)
            _state.update { it.copy(busy = false) }
            handleDeadlock()
            checkStageEnd()
            armIdleHint()
        }
    }

    private suspend fun playResolution(resolution: SwapResolution, motionFast: Boolean) {
        val liveTypes = _state.value.orders.filter { !it.complete }.map { it.type }.toSet()
        val serves = resolution.clearedByType.keys.any { liveTypes.contains(it) }
        val nextStreak = if (serves) _state.value.streak + 1 else 0
        _state.update { it.copy(streak = nextStreak) }
        if (nextStreak > roundBestStreak) {
            roundBestStreak = nextStreak
        }
        val multiplier = (1.0 + GameConfig.STREAK_STEP * nextStreak)
            .coerceAtMost(GameConfig.MAX_STREAK_MULTIPLIER)

        roundStriped += resolution.stripedCreated
        roundPinata += resolution.pinataCreated
        if (resolution.maxLayer > roundBestCascade) {
            roundBestCascade = resolution.maxLayer
        }
        if (resolution.maxLayer >= 2) {
            roundCascadeTwoPlus += 1
        }

        val clearDelay = scaled(GameConfig.CLEAR_MS, motionFast)
        val fallDelay = scaled(GameConfig.FALL_MS, motionFast)
        val gapDelay = scaled(GameConfig.CASCADE_GAP_MS, motionFast)

        for (layer in resolution.layers) {
            _state.update { it.copy(clearing = layer.cleared) }
            delay(clearDelay)
            val gain = (layer.points * multiplier).toInt()
            _state.update {
                it.copy(
                    board = layer.boardAfter,
                    clearing = emptySet(),
                    score = it.score + gain,
                    lastGain = gain
                )
            }
            for (entry in layer.clearedByType) {
                roundCleared[entry.key] = (roundCleared[entry.key] ?: 0) + entry.value
            }
            applyOrders(layer.clearedByType)
            delay(fallDelay)
            delay(gapDelay)
        }
        _state.update { it.copy(lastGain = 0) }
    }

    private fun applyOrders(byType: Map<CandyType, Int>) {
        val stage = SampleData.stageAt(_state.value.stageIndex)
        val working = ArrayList(_state.value.orders)
        for (position in working.indices) {
            val order = working[position]
            val gained = byType[order.type] ?: 0
            if (gained > 0 && !order.complete) {
                working[position] = order.copy(collected = order.collected + gained)
            }
        }
        var served = _state.value.ordersServed
        var bonus = 0
        for (order in working) {
            if (order.complete) {
                served += 1
                bonus += GameConfig.ORDER_SCORE_PER_UNIT * order.target
                roundCoins += GameConfig.ORDER_COIN_REWARD
            }
        }
        val remaining = working.filter { !it.complete }.toMutableList()
        while (remaining.size < GameConfig.ORDER_SLOTS) {
            remaining.add(createOrder(remaining, stage.orderSize))
        }
        _state.update {
            it.copy(
                orders = remaining,
                ordersServed = served,
                score = it.score + bonus
            )
        }
    }

    private fun createOrder(existing: List<FiestaOrder>, target: Int): FiestaOrder {
        val used = existing.map { it.type }.toSet()
        val available = CandyType.entries.filter { !used.contains(it) }
        val pool = if (available.isEmpty()) CandyType.entries else available
        orderCounter += 1L
        return FiestaOrder(
            id = orderCounter,
            type = pool[random.nextInt(pool.size)],
            target = target,
            collected = 0
        )
    }

    private fun handleDeadlock() {
        val current = _state.value
        if (current.board.isEmpty() || finished) {
            return
        }
        if (BoardEngine.hasValidSwap(current.board, current.cols, current.rows)) {
            return
        }
        val board = generateBoard.reshuffle(random, ids, current.board, current.cols, current.rows)
        val relieved = if (current.strikes > 0) current.strikes - 1 else 0
        _state.update {
            it.copy(
                board = board,
                strikes = relieved,
                selected = -1,
                hinted = emptySet(),
                reshuffling = true
            )
        }
        viewModelScope.launch {
            delay(GameConfig.RESHUFFLE_BANNER_MS)
            _state.update { it.copy(reshuffling = false) }
        }
    }

    private fun checkStageEnd() {
        if (finished) {
            return
        }
        val current = _state.value
        when {
            current.ordersServed >= current.ordersGoal -> finishStage(StageOutcome.ORDERS_SERVED)
            current.strikes >= GameConfig.STRIKES_MAX -> finishStage(StageOutcome.CANDY_SPILLED)
            current.moves <= 0 -> finishStage(StageOutcome.OUT_OF_SWAPS)
            current.secondsLeft <= 0 -> finishStage(StageOutcome.MUSIC_STOPPED)
        }
    }

    private fun finishStage(outcome: StageOutcome) {
        if (finished) {
            return
        }
        finished = true
        pause()
        val current = _state.value
        val stars = evaluateStage.stars(outcome, current.moves)
        val won = outcome == StageOutcome.ORDERS_SERVED
        val coins = roundCoins + stars * GameConfig.STAGE_COIN_PER_STAR
        val before = progressRepository.progress.value
        val missionsBefore = buildMissions(before).filter { it.complete }.map { it.id }.toSet()
        val cardsBefore = buildCollection(before).filter { it.unlocked }.map { it.id }.toSet()
        val newBest = current.score > before.bestScore

        progressRepository.update { stored -> merge(stored, current, outcome, stars, coins) }

        val after = progressRepository.progress.value
        val missionsAfter = buildMissions(after).filter { it.complete }.map { it.id }
        val cardsAfter = buildCollection(after).filter { it.unlocked }.map { it.id }
        val result = StageResult(
            stageIndex = current.stageIndex,
            outcome = outcome,
            score = current.score,
            ordersServed = current.ordersServed,
            bestCascade = roundBestCascade,
            bestStreak = roundBestStreak,
            movesLeft = if (won) current.moves else 0,
            stars = stars,
            coins = coins,
            newBest = newBest,
            completedMissions = missionsAfter.filter { !missionsBefore.contains(it) },
            unlockedCards = cardsAfter.filter { !cardsBefore.contains(it) }
        )
        _events.trySend(result)
    }

    private fun merge(
        stored: PlayerProgress,
        current: GameUiState,
        outcome: StageOutcome,
        stars: Int,
        coins: Int
    ): PlayerProgress {
        val candies = LinkedHashMap(stored.candyCleared)
        for (entry in roundCleared) {
            candies[entry.key] = (candies[entry.key] ?: 0) + entry.value
        }
        val stageStars = LinkedHashMap(stored.stageStars)
        if (outcome == StageOutcome.ORDERS_SERVED) {
            val previous = stageStars[current.stageIndex] ?: 0
            if (stars > previous) {
                stageStars[current.stageIndex] = stars
            } else if (!stageStars.containsKey(current.stageIndex)) {
                stageStars[current.stageIndex] = stars
            }
        }
        val cleanSweep = outcome == StageOutcome.ORDERS_SERVED && current.moves >= 5
        return stored.copy(
            bestScore = if (current.score > stored.bestScore) current.score else stored.bestScore,
            coins = stored.coins + coins,
            stageStars = stageStars,
            candyCleared = candies,
            ordersServed = stored.ordersServed + current.ordersServed,
            cascadeTwoPlus = stored.cascadeTwoPlus + roundCascadeTwoPlus,
            stripedMade = stored.stripedMade + roundStriped,
            pinataMade = stored.pinataMade + roundPinata,
            bestCascade = if (roundBestCascade > stored.bestCascade) roundBestCascade else stored.bestCascade,
            bestStreak = if (roundBestStreak > stored.bestStreak) roundBestStreak else stored.bestStreak,
            cleanSweeps = stored.cleanSweeps + (if (cleanSweep) 1 else 0)
        )
    }

    private fun scaled(base: Long, fast: Boolean): Long {
        if (!fast) {
            return base
        }
        val reduced = (base * GameConfig.REDUCED_MOTION_FACTOR).toLong()
        return if (reduced < 40L) 40L else reduced
    }
}
