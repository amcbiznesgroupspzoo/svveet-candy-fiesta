package com.Caksata5.Xumfip.domain.usecase

import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.domain.model.Candy
import com.Caksata5.Xumfip.domain.model.CandyIdSource
import com.Caksata5.Xumfip.domain.model.CandyKind
import com.Caksata5.Xumfip.domain.model.CandyType
import kotlin.random.Random

data class CascadeLayer(
    val layer: Int,
    val cleared: Set<Int>,
    val boardAfter: List<Candy>,
    val points: Int,
    val clearedByType: Map<CandyType, Int>
)

data class SwapResolution(
    val valid: Boolean,
    val swappedBoard: List<Candy>,
    val layers: List<CascadeLayer>,
    val finalBoard: List<Candy>,
    val totalCleared: Int,
    val clearedByType: Map<CandyType, Int>,
    val maxLayer: Int,
    val stripedCreated: Int,
    val pinataCreated: Int,
    val basePoints: Int
)

private const val MAX_CASCADE_LAYERS = 24

class ResolveSwapUseCase {

    operator fun invoke(
        cells: List<Candy>,
        cols: Int,
        rows: Int,
        first: Int,
        second: Int,
        random: Random,
        ids: CandyIdSource
    ): SwapResolution {
        val swapped = ArrayList(cells)
        BoardEngine.swap(swapped, first, second)
        if (BoardEngine.findMatches(swapped, cols, rows).isEmpty()) {
            return SwapResolution(
                valid = false,
                swappedBoard = swapped,
                layers = emptyList(),
                finalBoard = cells,
                totalCleared = 0,
                clearedByType = emptyMap(),
                maxLayer = 0,
                stripedCreated = 0,
                pinataCreated = 0,
                basePoints = 0
            )
        }
        return resolve(swapped, cols, rows, setOf(first, second), random, ids)
    }

    fun resolveBoard(
        cells: List<Candy>,
        cols: Int,
        rows: Int,
        random: Random,
        ids: CandyIdSource
    ): SwapResolution = resolve(cells, cols, rows, emptySet(), random, ids)

    private fun resolve(
        start: List<Candy>,
        cols: Int,
        rows: Int,
        promoteCandidates: Set<Int>,
        random: Random,
        ids: CandyIdSource
    ): SwapResolution {
        var board: List<Candy> = start
        val layers = ArrayList<CascadeLayer>()
        val totals = LinkedHashMap<CandyType, Int>()
        var totalCleared = 0
        var basePoints = 0
        var striped = 0
        var pinata = 0
        var layer = 0
        var promote = promoteCandidates

        while (layer < MAX_CASCADE_LAYERS) {
            val runs = BoardEngine.findRuns(board, cols, rows)
            if (runs.isEmpty()) {
                break
            }
            layer += 1
            val seed = LinkedHashSet<Int>()
            var longestRun = 0
            for (run in runs) {
                seed.addAll(run.indices)
                if (run.indices.size > longestRun) {
                    longestRun = run.indices.size
                }
            }
            val cleared = BoardEngine.expandSpecials(board, cols, rows, seed)

            var promotionIndex = -1
            var promotionKind = CandyKind.NORMAL
            if (longestRun >= 4) {
                val bestRun = runs.maxByOrNull { it.indices.size }
                if (bestRun != null) {
                    val preferred = promote.firstOrNull { bestRun.indices.contains(it) }
                    promotionIndex = preferred ?: bestRun.indices[bestRun.indices.size / 2]
                    promotionKind = if (longestRun >= 5) CandyKind.PINATA else CandyKind.STRIPED
                    if (promotionKind == CandyKind.PINATA) {
                        pinata += 1
                    } else {
                        striped += 1
                    }
                }
            }

            val layerByType = LinkedHashMap<CandyType, Int>()
            for (index in cleared) {
                if (index == promotionIndex) {
                    continue
                }
                val type = board[index].type
                layerByType[type] = (layerByType[type] ?: 0) + 1
                totals[type] = (totals[type] ?: 0) + 1
            }
            val clearedCount = layerByType.values.sum()
            totalCleared += clearedCount

            val chainBonus = when {
                longestRun >= 5 -> 2.2
                longestRun == 4 -> 1.5
                else -> 1.0
            }
            val cascadeMultiplier = 1.0 + 0.5 * (layer - 1)
            val layerPoints = (GameConfig.BASE_POINTS * clearedCount * chainBonus * cascadeMultiplier).toInt()
            basePoints += layerPoints

            val next = collapse(board, cols, rows, cleared, promotionIndex, promotionKind, random, ids)
            layers.add(
                CascadeLayer(
                    layer = layer,
                    cleared = cleared,
                    boardAfter = next,
                    points = layerPoints,
                    clearedByType = layerByType
                )
            )
            board = next
            promote = emptySet()
        }

        return SwapResolution(
            valid = layers.isNotEmpty(),
            swappedBoard = start,
            layers = layers,
            finalBoard = board,
            totalCleared = totalCleared,
            clearedByType = totals,
            maxLayer = layer,
            stripedCreated = striped,
            pinataCreated = pinata,
            basePoints = basePoints
        )
    }

    private fun collapse(
        board: List<Candy>,
        cols: Int,
        rows: Int,
        cleared: Set<Int>,
        promotionIndex: Int,
        promotionKind: CandyKind,
        random: Random,
        ids: CandyIdSource
    ): List<Candy> {
        val types = CandyType.entries
        val next = ArrayList<Candy?>(board.size)
        for (candy in board) {
            next.add(candy)
        }
        for (index in cleared) {
            if (index != promotionIndex) {
                next[index] = null
            }
        }
        if (promotionIndex >= 0) {
            val source = board[promotionIndex]
            next[promotionIndex] = Candy(source.type, promotionKind, ids.next())
        }
        for (col in 0 until cols) {
            var writeRow = rows - 1
            for (row in rows - 1 downTo 0) {
                val value = next[BoardEngine.indexOf(col, row, cols)]
                if (value != null) {
                    next[BoardEngine.indexOf(col, writeRow, cols)] = value
                    writeRow -= 1
                }
            }
            for (row in writeRow downTo 0) {
                next[BoardEngine.indexOf(col, row, cols)] =
                    Candy(types[random.nextInt(types.size)], CandyKind.NORMAL, ids.next())
            }
        }
        val resolved = ArrayList<Candy>(board.size)
        for (value in next) {
            resolved.add(requireNotNull(value))
        }
        return resolved
    }
}
