package com.Caksata5.Xumfip.presentation.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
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
import com.Caksata5.Xumfip.core.theme.FiestaSurfaceSunken
import com.Caksata5.Xumfip.core.theme.StarGold
import com.Caksata5.Xumfip.core.theme.TextPrimary
import com.Caksata5.Xumfip.core.theme.TextSecondary
import com.Caksata5.Xumfip.core.ui.CandyTile
import com.Caksata5.Xumfip.core.ui.ClayCard
import com.Caksata5.Xumfip.core.ui.OrderChip
import com.Caksata5.Xumfip.core.ui.ScreenBackground
import com.Caksata5.Xumfip.core.ui.SecondaryButton
import com.Caksata5.Xumfip.core.ui.formatClock
import com.Caksata5.Xumfip.core.ui.formatCount
import com.Caksata5.Xumfip.core.ui.formatMultiplier
import com.Caksata5.Xumfip.core.ui.candyTint
import com.Caksata5.Xumfip.domain.model.StageResult
import com.Caksata5.Xumfip.domain.model.SwapInput
import com.Caksata5.Xumfip.presentation.dialog.PauseDialog
import kotlin.math.floor

@Composable
fun GameScreen(
    stageIndex: Int,
    attempt: Int,
    onStageFinished: (StageResult) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(stageIndex, attempt) {
        gameViewModel.enterStage(stageIndex, attempt)
    }
    LaunchedEffect(Unit) {
        gameViewModel.events.collect { result ->
            onStageFinished(result)
        }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onTapCell = gameViewModel::onCellTap,
        onDragCell = gameViewModel::onDragSwap,
        onShuffle = gameViewModel::onShuffle,
        onHint = gameViewModel::onHint,
        onOpenPause = gameViewModel::openPause,
        onClosePause = gameViewModel::closePause,
        onReplay = gameViewModel::restartStage,
        onMenu = onMenu
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onTapCell: (Int) -> Unit,
    onDragCell: (Int, Int) -> Unit,
    onShuffle: () -> Unit,
    onHint: () -> Unit,
    onOpenPause: () -> Unit,
    onClosePause: () -> Unit,
    onReplay: () -> Unit,
    onMenu: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        ScreenBackground(
            overlay = listOf(
                FiestaSurfaceAlt.copy(alpha = 0.9f),
                FiestaBackground.copy(alpha = 0.78f),
                FiestaSurfaceSunken.copy(alpha = 0.92f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onOpenPause = onOpenPause)
            StatusStrip(state = state)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val budget = if (maxWidth - 20.dp < maxHeight - 8.dp) maxWidth - 20.dp else maxHeight - 8.dp
                val boardMax = if (budget < 380.dp) budget else 380.dp
                val frame = 8.dp
                val tile = floor((boardMax - frame * 2).value / state.cols).dp
                val boardWidth = tile * state.cols + frame * 2
                BoardSurface(
                    state = state,
                    tile = tile,
                    frame = frame,
                    boardWidth = boardWidth,
                    onTapCell = onTapCell,
                    onDragCell = onDragCell
                )
                if (state.reshuffling) {
                    ClayCard(
                        fill = FiestaDanger.copy(alpha = 0.92f),
                        borderColor = FiestaDanger,
                        corner = 18.dp,
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Text(
                            text = stringResource(R.string.game_reshuffle),
                            style = MaterialTheme.typography.labelSmall,
                            color = FiestaSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            OrderRail(state = state)
            ControlsPanel(
                state = state,
                onShuffle = onShuffle,
                onHint = onHint
            )
        }
        if (state.paused) {
            PauseDialog(
                onResume = onClosePause,
                onRestart = onReplay,
                onMenu = onMenu
            )
        }
    }
}

@Composable
private fun GameHeader(state: GameUiState, onOpenPause: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(FiestaSurface.copy(alpha = 0.72f))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(FiestaSurfaceSunken)
                .clickable(role = Role.Button, onClick = onOpenPause),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.game_stage, state.stageIndex),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.game_clock, formatClock(state.secondsLeft)),
                style = MaterialTheme.typography.labelSmall,
                color = if (state.secondsLeft <= 10) FiestaDanger else TextSecondary
            )
        }
        Text(
            text = formatCount(state.score),
            style = MaterialTheme.typography.headlineMedium,
            color = FiestaSecondary,
            textAlign = TextAlign.End,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Composable
private fun StatusStrip(state: GameUiState) {
    val showStreak = state.streak > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusPill(
            text = stringResource(R.string.game_moves, state.moves),
            tint = if (state.moves <= 3) FiestaDanger else FiestaSecondary,
            modifier = Modifier.weight(1f)
        )
        StatusPill(
            text = stringResource(R.string.game_strikes, state.strikes, 3),
            tint = if (state.strikes >= 2) FiestaDanger else FiestaPrimary,
            modifier = Modifier.weight(1f)
        )
        if (showStreak) {
            StatusPill(
                text = stringResource(
                    R.string.game_streak,
                    formatMultiplier(state.streakMultiplier)
                ),
                tint = StarGold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatusPill(text: String, tint: Color, modifier: Modifier = Modifier) {
    ClayCard(
        modifier = modifier.height(44.dp),
        fill = FiestaSurface,
        borderColor = tint.copy(alpha = 0.45f),
        corner = 16.dp,
        shadow = 4.dp,
        shadowColor = tint
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Composable
private fun BoardSurface(
    state: GameUiState,
    tile: androidx.compose.ui.unit.Dp,
    frame: androidx.compose.ui.unit.Dp,
    boardWidth: androidx.compose.ui.unit.Dp,
    onTapCell: (Int) -> Unit,
    onDragCell: (Int, Int) -> Unit
) {
    val tilePx = with(LocalDensity.current) { tile.toPx() }
    val dragMode = state.settings.swapInput == SwapInput.DRAG
    val cols = state.cols
    val rows = state.rows
    Box(
        modifier = Modifier
            .size(boardWidth)
            .clip(RoundedCornerShape(28.dp))
            .background(FiestaSurface.copy(alpha = 0.9f))
            .border(2.dp, FiestaSurfaceSunken, RoundedCornerShape(28.dp))
            .padding(frame),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.pointerInput(dragMode, tilePx, cols, rows) {
                if (!dragMode) {
                    return@pointerInput
                }
                var origin = -1
                var shiftX = 0f
                var shiftY = 0f
                detectDragGestures(
                    onDragStart = { offset ->
                        val column = (offset.x / tilePx).toInt()
                        val row = (offset.y / tilePx).toInt()
                        origin = if (column in 0 until cols && row in 0 until rows) {
                            row * cols + column
                        } else {
                            -1
                        }
                        shiftX = 0f
                        shiftY = 0f
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        shiftX += amount.x
                        shiftY += amount.y
                    },
                    onDragEnd = {
                        val threshold = tilePx / 2f
                        if (origin >= 0) {
                            val column = origin % cols
                            val row = origin / cols
                            val absX = if (shiftX < 0f) -shiftX else shiftX
                            val absY = if (shiftY < 0f) -shiftY else shiftY
                            var targetColumn = column
                            var targetRow = row
                            if (absX > absY && absX > threshold) {
                                targetColumn = if (shiftX > 0f) column + 1 else column - 1
                            } else if (absY > threshold) {
                                targetRow = if (shiftY > 0f) row + 1 else row - 1
                            }
                            if (targetColumn in 0 until cols && targetRow in 0 until rows) {
                                val target = targetRow * cols + targetColumn
                                if (target != origin) {
                                    onDragCell(origin, target)
                                }
                            }
                        }
                        origin = -1
                    }
                )
            }
        ) {
            for (row in 0 until rows) {
                Row {
                    for (column in 0 until cols) {
                        val index = row * cols + column
                        if (index < state.board.size) {
                            val candy = state.board[index]
                            CandyTile(
                                candy = candy,
                                tint = candyTint(candy.type),
                                tileSize = tile,
                                selected = state.selected == index,
                                hinted = state.hinted.contains(index),
                                clearing = state.clearing.contains(index),
                                markers = state.settings.colourMarkers,
                                fastMotion = state.settings.reducedMotion,
                                onClick = { onTapCell(index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderRail(state: GameUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.game_orders),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (position in state.orders.indices) {
                val order = state.orders[position]
                OrderChip(
                    order = order,
                    tint = candyTint(order.type),
                    active = position == 0,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ControlsPanel(
    state: GameUiState,
    onShuffle: () -> Unit,
    onHint: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
            .background(FiestaSurface.copy(alpha = 0.94f))
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (state.settings.swapInput == SwapInput.DRAG) {
                stringResource(R.string.game_hint_drag)
            } else {
                stringResource(R.string.game_hint_tap)
            },
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryButton(
                text = if (state.freeShuffles > 0) {
                    stringResource(R.string.cta_shuffle) + " " +
                        stringResource(R.string.game_free_shuffles, state.freeShuffles)
                } else {
                    stringResource(R.string.cta_shuffle)
                },
                icon = R.drawable.ic_refresh,
                enabled = state.shuffleEnabled,
                height = 56.dp,
                onClick = onShuffle,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = stringResource(R.string.cta_hint),
                icon = R.drawable.ic_info,
                enabled = !state.busy && !state.paused,
                height = 56.dp,
                tint = FiestaSecondary,
                onClick = onHint,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
