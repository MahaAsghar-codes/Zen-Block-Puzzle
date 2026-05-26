package com.maha.zenblockpuzzle.game

import com.maha.zenblockpuzzle.R

object BlockGenerator {
    private val blockShapes = listOf(
        listOf(0 to 0),
        listOf(0 to 0, 1 to 0),
        listOf(0 to 0, 1 to 0, 2 to 0),
        listOf(0 to 0, 0 to 1),
        listOf(0 to 0, 1 to 0, 0 to 1),
        listOf(0 to 0, 1 to 0, 2 to 0, 2 to 1),
        listOf(0 to 0, 1 to 0, 1 to 1),
        listOf(0 to 0, 1 to 0, 2 to 0, 1 to 1),
        listOf(0 to 0, 1 to 0, 0 to 1, 1 to 1)
    )

    private val colors = listOf(
        R.color.block_cyan,
        R.color.block_purple,
        R.color.block_pink,
        R.color.block_green,
        R.color.block_yellow,
        R.color.block_orange
    )

    fun randomShape(): BlockShape {
        return BlockShape(
            cells = blockShapes.random(),
            colorRes = colors.random()
        )
    }

    fun generateThree(): List<BlockShape> {
        return List(3) { randomShape() }
    }
}