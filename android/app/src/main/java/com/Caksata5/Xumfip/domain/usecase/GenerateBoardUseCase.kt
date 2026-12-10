package com.Caksata5.Xumfip.domain.usecase

import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.domain.model.Candy
import com.Caksata5.Xumfip.domain.model.CandyIdSource
import com.Caksata5.Xumfip.domain.model.CandyKind
import com.Caksata5.Xumfip.domain.model.CandyType
import kotlin.random.Random

class GenerateBoardUseCase {

    operator fun invoke(
        random: Random,
        ids: CandyIdSource,
        cols: Int,
        rows: Int
    ): List<Candy> {
        val types = CandyType.entries
        repeat(GameConfig.BOARD_GENERATION_ATTEMPTS) {
            val cells = ArrayList<Candy>(cols * rows)
            repeat(cols * rows) {
                cells.add(Candy(types[random.nextInt(types.size)], CandyKind.NORMAL, ids.next()))
            }
            val clean = BoardEngine.findMatches(cells, cols, rows).isEmpty()
            if (clean && BoardEngine.hasValidSwap(cells, cols, rows)) {
                return cells
            }
        }
        return fallback(ids, cols, rows)
    }

    fun reshuffle(
        random: Random,
        ids: CandyIdSource,
        cells: List<Candy>,
        cols: Int,
        rows: Int
    ): List<Candy> {
        val pool = cells.map { it.type }.toMutableList()
        repeat(GameConfig.BOARD_GENERATION_ATTEMPTS) {
            pool.shuffle(random)
            val shuffled = pool.mapIndexed { position, type ->
                Candy(type, cells[position].kind, ids.next())
            }
            val clean = BoardEngine.findMatches(shuffled, cols, rows).isEmpty()
            if (clean && BoardEngine.hasValidSwap(shuffled, cols, rows)) {
                return shuffled
            }
        }
        return invoke(random, ids, cols, rows)
    }

    private fun fallback(ids: CandyIdSource, cols: Int, rows: Int): List<Candy> {
        val types = CandyType.entries
        val cells = ArrayList<Candy>(cols * rows)
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val pick = types[(col + 2 * row) % types.size]
                cells.add(Candy(pick, CandyKind.NORMAL, ids.next()))
            }
        }
        val anchor = types[0]
        cells[BoardEngine.indexOf(0, 0, cols)] = Candy(anchor, CandyKind.NORMAL, ids.next())
        cells[BoardEngine.indexOf(1, 0, cols)] = Candy(anchor, CandyKind.NORMAL, ids.next())
        cells[BoardEngine.indexOf(2, 1, cols)] = Candy(anchor, CandyKind.NORMAL, ids.next())
        return cells
    }
}
