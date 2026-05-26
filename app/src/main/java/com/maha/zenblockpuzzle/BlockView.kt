package com.maha.zenblockpuzzle

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.maha.zenblockpuzzle.R
import com.maha.zenblockpuzzle.game.BlockShape

import android.view.animation.AnimationUtils



class BlockView  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var blockShape: BlockShape? = null
    private var isDragging = false

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.board_bg)
    }

    fun setBlock(block: BlockShape?) {
        blockShape = block
        invalidate()
    }

    fun getBlock(): BlockShape? = blockShape

    fun setDragging(dragging: Boolean) {
        isDragging = dragging
        alpha = if (dragging) 0.5f else 1f
        invalidate()
    }

    fun shake() {
        val anim = AnimationUtils.loadAnimation(context, R.anim.shake)
        startAnimation(anim)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val block = blockShape ?: return
        val cellSize = width / 4f
        val startX = (width - block.width * cellSize) / 2f
        val startY = (height - block.height * cellSize) / 2f

        canvas.drawRoundRect(16f, 16f, width - 16f, height - 16f, 24f, 24f, bgPaint)

        block.cells.forEach { (dx, dy) ->
            val left = startX + dx * cellSize
            val top = startY + dy * cellSize
            paint.color = ContextCompat.getColor(context, block.colorRes)
            canvas.drawRoundRect(
                left + 4,
                top + 4,
                left + cellSize - 4,
                top + cellSize - 4,
                12f,
                12f,
                paint
            )
        }
    }
}