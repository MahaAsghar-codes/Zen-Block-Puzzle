package com.maha.zenblockpuzzle.game

data class BlockShape(
    val cells: List<Pair<Int, Int>>,
    val colorRes: Int
) {
    val width: Int = (cells.maxOfOrNull { it.first } ?: 0) + 1
    val height: Int = (cells.maxOfOrNull { it.second } ?: 0) + 1
}
