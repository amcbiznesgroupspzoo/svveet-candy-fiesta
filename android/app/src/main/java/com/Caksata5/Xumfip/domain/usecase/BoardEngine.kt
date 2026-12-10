package com.Caksata5.Xumfip.domain.usecase

import com.Caksata5.Xumfip.domain.model.Candy
import com.Caksata5.Xumfip.domain.model.CandyKind
import com.Caksata5.Xumfip.domain.model.CandyType

data class CandyRun(val indices: List<Int>, val type: CandyType)

object BoardEngine {

    fun indexOf(col: Int, row: Int, cols: Int): Int = row * cols + col

    fun colOf(index: Int, cols: Int): Int = index % cols

    fun rowOf(index: Int, cols: Int): Int = index / cols

    fun areAdjacent(first: Int, second: Int, cols: Int): Boolean {
        val rowDelta = rowOf(first, cols) - rowOf(second, cols)
        val colDelta = colOf(first, cols) - colOf(second, cols)
        val distance = (if (rowDelta < 0) -rowDelta else rowDelta) + (if (colDelta < 0) -colDelta else colDelta)
        return distance == 1
    }

    fun findRuns(cells: List<Candy>, cols: Int, rows: Int): List<CandyRun> {
        val runs = ArrayList<CandyRun>()
        for (row in 0 until rows) {
            var start = 0
            while (start < cols) {
                var end = start + 1
                val type = cells[indexOf(start, row, cols)].type
                while (end < cols && cells[indexOf(end, row, cols)].type == type) {
                    end += 1
                }
                if (end - start >= 3) {
                    val group = ArrayList<Int>()
                    for (col in start until end) {
                        group.add(indexOf(col, row, cols))
                    }
                    runs.add(CandyRun(group, type))
                }
                start = end
            }
        }
        for (col in 0 until cols) {
            var start = 0
            while (start < rows) {
                var end = start + 1
                val type = cells[indexOf(col, start, cols)].type
                while (end < rows && cells[indexOf(col, end, cols)].type == type) {
                    end += 1
                }
                if (end - start >= 3) {
                    val group = ArrayList<Int>()
                    for (row in start until end) {
                        group.add(indexOf(col, row, cols))
                    }
                    runs.add(CandyRun(group, type))
                }
                start = end
            }
        }
        return runs
    }

    fun findMatches(cells: List<Candy>, cols: Int, rows: Int): Set<Int> {
        val matched = LinkedHashSet<Int>()
        for (run in findRuns(cells, cols, rows)) {
            matched.addAll(run.indices)
        }
        return matched
    }

    fun findFirstValidSwap(cells: List<Candy>, cols: Int, rows: Int): Pair<Int, Int>? {
        val working = ArrayList(cells)
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val here = indexOf(col, row, cols)
                if (col + 1 < cols) {
                    val right = indexOf(col + 1, row, cols)
                    if (swapCreatesMatch(working, cols, rows, here, right)) {
                        return here to right
                    }
                }
                if (row + 1 < rows) {
                    val below = indexOf(col, row + 1, cols)
                    if (swapCreatesMatch(working, cols, rows, here, below)) {
                        return here to below
                    }
                }
            }
        }
        return null
    }

    fun hasValidSwap(cells: List<Candy>, cols: Int, rows: Int): Boolean =
        findFirstValidSwap(cells, cols, rows) != null

    private fun swapCreatesMatch(
        working: MutableList<Candy>,
        cols: Int,
        rows: Int,
        first: Int,
        second: Int
    ): Boolean {
        swap(working, first, second)
        val matched = findMatches(working, cols, rows).isNotEmpty()
        swap(working, first, second)
        return matched
    }

    fun swap(cells: MutableList<Candy>, first: Int, second: Int) {
        val keep = cells[first]
        cells[first] = cells[second]
        cells[second] = keep
    }

    fun expandSpecials(cells: List<Candy>, cols: Int, rows: Int, seed: Set<Int>): Set<Int> {
        val result = LinkedHashSet(seed)
        val queue = ArrayDeque(seed)
        while (queue.isNotEmpty()) {
            val index = queue.removeFirst()
            val candy = cells[index]
            if (candy.kind == CandyKind.STRIPED) {
                val row = rowOf(index, cols)
                val col = colOf(index, cols)
                val horizontal = index % 2 == 0
                if (horizontal) {
                    for (c in 0 until cols) {
                        val target = indexOf(c, row, cols)
                        if (result.add(target)) {
                            queue.addLast(target)
                        }
                    }
                } else {
                    for (r in 0 until rows) {
                        val target = indexOf(col, r, cols)
                        if (result.add(target)) {
                            queue.addLast(target)
                        }
                    }
                }
            } else if (candy.kind == CandyKind.PINATA) {
                for (target in cells.indices) {
                    if (cells[target].type == candy.type && result.add(target)) {
                        queue.addLast(target)
                    }
                }
            }
        }
        return result
    }
}
