package com.maha.zenblockpuzzle

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.maha.zenblockpuzzle.R
import com.maha.zenblockpuzzle.game.BlockShape
import com.maha.zenblockpuzzle.util.Constants
class GameBoardView@JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val boardSize = Constants.BOARD_SIZE
    private var cells: Array<IntArray> = Array(boardSize) { IntArray(boardSize) { 0 } }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = ContextCompat.getColor(context, R.color.grid_line)
    }

    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.board_bg)
    }

    private val validPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x5534D399
    }

    private val invalidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x55FB7185
    }

    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private var previewBlock: BlockShape? = null
    private var previewX = -1
    private var previewY = -1
    private var previewValid = false

    fun getCellSize(): Float = width / boardSize.toFloat()

    fun pointToCell(x: Float, y: Float): Pair<Int, Int> {
        val cellSize = getCellSize()
        return Pair((x / cellSize).toInt(), (y / cellSize).toInt())
    }

    fun setBoard(newBoard: Array<IntArray>) {
        cells = Array(boardSize) { y -> newBoard[y].clone() }
        invalidate()
    }

    fun setPreview(block: BlockShape?, x: Int, y: Int, valid: Boolean) {
        previewBlock = block
        previewX = x
        previewY = y
        previewValid = valid
        invalidate()
    }

    fun clearPreview() {
        previewBlock = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cellSize = width / boardSize.toFloat()

        for (y in 0 until boardSize) {
            for (x in 0 until boardSize) {
                val left = x * cellSize
                val top = y * cellSize
                val right = left + cellSize
                val bottom = top + cellSize

                canvas.drawRect(left, top, right, bottom, emptyPaint)

                if (cells[y][x] != 0) {
                    cellPaint.color = cells[y][x]
                    canvas.drawRect(left + 4, top + 4, right - 4, bottom - 4, cellPaint)
                }

                canvas.drawRect(left, top, right, bottom, gridPaint)
            }
        }

        previewBlock?.let { block ->
            for ((dx, dy) in block.cells) {
                val x = previewX + dx
                val y = previewY + dy
                if (x in 0 until boardSize && y in 0 until boardSize) {
                    val left = x * cellSize
                    val top = y * cellSize
                    val right = left + cellSize
                    val bottom = top + cellSize
                    canvas.drawRect(
                        left + 4,
                        top + 4,
                        right - 4,
                        bottom - 4,
                        if (previewValid) validPaint else invalidPaint
                    )
                }
            }
        }
    }
}