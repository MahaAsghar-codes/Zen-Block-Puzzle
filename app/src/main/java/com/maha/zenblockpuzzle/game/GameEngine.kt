package com.maha.zenblockpuzzle.game

import com.maha.zenblockpuzzle.util.Constants

class GameEngine (private val boardSize: Int = Constants.BOARD_SIZE) {

    val board: Array<IntArray> = Array(boardSize) { IntArray(boardSize) { 0 } }

    var score: Int = 0
        private set

    fun reset() {
        for (y in 0 until boardSize) {
            for (x in 0 until boardSize) {
                board[y][x] = 0
            }
        }
        score = 0
    }

    fun canPlace(block: BlockShape, startX: Int, startY: Int): Boolean {
        for ((dx, dy) in block.cells) {
            val x = startX + dx
            val y = startY + dy

            if (x !in 0 until boardSize || y !in 0 until boardSize) return false
            if (board[y][x] != 0) return false
        }
        return true
    }

    fun place(block: BlockShape, startX: Int, startY: Int): PlaceResult {
        if (!canPlace(block, startX, startY)) return PlaceResult(false, 0, 0)

        for ((dx, dy) in block.cells) {
            val x = startX + dx
            val y = startY + dy
            board[y][x] = block.colorRes
        }

        var clearedRows = 0
        var clearedCols = 0

        val rowsToClear = mutableListOf<Int>()
        val colsToClear = mutableListOf<Int>()

        for (y in 0 until boardSize) {
            if (board[y].all { it != 0 }) rowsToClear.add(y)
        }

        for (x in 0 until boardSize) {
            var full = true
            for (y in 0 until boardSize) {
                if (board[y][x] == 0) {
                    full = false
                    break
                }
            }
            if (full) colsToClear.add(x)
        }

        rowsToClear.forEach { row ->
            for (x in 0 until boardSize) board[row][x] = 0
            clearedRows++
        }

        colsToClear.forEach { col ->
            for (y in 0 until boardSize) board[y][col] = 0
            clearedCols++
        }

        val gained =
            (block.cells.size * Constants.POINTS_PER_BLOCK_CELL) +
                    ((clearedRows + clearedCols) * Constants.POINTS_PER_LINE_CLEAR)

        score += gained

        return PlaceResult(
            success = true,
            pointsGained = gained,
            linesCleared = clearedRows + clearedCols
        )
    }

    fun hasAnyValidMove(blocks: List<BlockShape>): Boolean {
        for (block in blocks) {
            for (y in 0 until boardSize) {
                for (x in 0 until boardSize) {
                    if (canPlace(block, x, y)) return true
                }
            }
        }
        return false
    }
}

data class PlaceResult(
    val success: Boolean,
    val pointsGained: Int,
    val linesCleared: Int
)