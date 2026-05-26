package com.maha.zenblockpuzzle

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


import android.view.MotionEvent
import android.view.View

import com.maha.zenblockpuzzle.data.PrefsHelper
import com.maha.zenblockpuzzle.databinding.ActivityMainBinding
import com.maha.zenblockpuzzle.game.BlockGenerator
import com.maha.zenblockpuzzle.game.BlockShape
import com.maha.zenblockpuzzle.game.GameEngine
import com.maha.zenblockpuzzle.game.GameState
import com.maha.zenblockpuzzle.util.Constants

class MainActivity : AppCompatActivity() {

    private  lateinit var binding: ActivityMainBinding
    private lateinit var gameEngine: GameEngine

    private var gameState = GameState.START
    private var currentBlocks: MutableList<BlockShape?> = mutableListOf()

    private var selectedBlockIndex: Int = -1
    private var selectedBlock: BlockShape? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gameEngine = GameEngine(Constants.BOARD_SIZE)

        setupListeners()
        showStartOverlay()
        updateHighScore()
        resetVisualState()
    }

    private fun setupListeners() {
        binding.btnStart.setOnClickListener { startGame() }
        binding.btnRestart.setOnClickListener { startGame() }
        binding.btnPlayAgain.setOnClickListener { startGame() }

        val blockViews = listOf(binding.block1, binding.block2, binding.block3)

        blockViews.forEachIndexed { index, blockView ->
            blockView.setOnTouchListener { v, event ->
                if (gameState != GameState.PLAYING) return@setOnTouchListener false
                val block = currentBlocks[index] ?: return@setOnTouchListener false

                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        selectedBlockIndex = index
                        selectedBlock = block
                        v.alpha = 0.5f
                        blockView.setDragging(true)
                        true
                    }

                    MotionEvent.ACTION_MOVE -> true

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.alpha = 1f
                        blockView.setDragging(false)
                        true
                    }

                    else -> true
                }
            }
        }

        binding.gameBoardView.setOnTouchListener { _, event ->
            if (gameState != GameState.PLAYING) return@setOnTouchListener false
            val block = selectedBlock ?: return@setOnTouchListener false

            when (event.actionMasked) {
                MotionEvent.ACTION_MOVE, MotionEvent.ACTION_DOWN -> {
                    val (cellX, cellY) = binding.gameBoardView.pointToCell(event.x, event.y)
                    val insideBoard = cellX in 0 until Constants.BOARD_SIZE && cellY in 0 until Constants.BOARD_SIZE
                    val valid = insideBoard && gameEngine.canPlace(block, cellX, cellY)
                    binding.gameBoardView.setPreview(block, cellX, cellY, valid)
                    true
                }

                MotionEvent.ACTION_UP -> {
                    val (cellX, cellY) = binding.gameBoardView.pointToCell(event.x, event.y)
                    val insideBoard = cellX in 0 until Constants.BOARD_SIZE && cellY in 0 until Constants.BOARD_SIZE

                    val placed = if (insideBoard) {
                        placeBlockAt(block, cellX, cellY)
                    } else {
                        false
                    }

                    binding.gameBoardView.clearPreview()
                    clearSelection()

                    placed
                }

                else -> false
            }
        }
    }

    private fun startGame() {
        gameState = GameState.PLAYING
        binding.startOverlay.visibility = View.GONE
        binding.gameOverOverlay.visibility = View.GONE

        gameEngine.reset()
        binding.gameBoardView.setBoard(gameEngine.board)

        currentBlocks = BlockGenerator.generateThree().toMutableList()
        bindBlocks()
        updateScore()
        resetVisualState()
    }

    private fun resetVisualState() {
        binding.gameBoardView.clearPreview()
        selectedBlockIndex = -1
        selectedBlock = null

        val views = listOf(binding.block1, binding.block2, binding.block3)
        views.forEach { view ->
            view.alpha = 1f
            view.setDragging(false)
        }
    }

    private fun clearSelection() {
        if (selectedBlockIndex in 0..2) {
            val views = listOf(binding.block1, binding.block2, binding.block3)
            views[selectedBlockIndex].alpha = if (currentBlocks[selectedBlockIndex] == null) 0.3f else 1f
            views[selectedBlockIndex].setDragging(false)
        }
        selectedBlockIndex = -1
        selectedBlock = null
    }

    private fun bindBlocks() {
        val views = listOf(binding.block1, binding.block2, binding.block3)
        views.forEachIndexed { index, view ->
            view.setBlock(currentBlocks[index])
            view.alpha = if (currentBlocks[index] == null) 0.3f else 1f
            view.setDragging(false)
        }
    }

    private fun placeBlockAt(block: BlockShape, x: Int, y: Int): Boolean {
        val result = gameEngine.place(block, x, y)
        if (!result.success) {
            if (selectedBlockIndex in 0..2) {
                val views = listOf(binding.block1, binding.block2, binding.block3)
                views[selectedBlockIndex].shake()
            }
            return false
        }

        binding.gameBoardView.setBoard(gameEngine.board)

        if (selectedBlockIndex != -1) {
            currentBlocks[selectedBlockIndex] = null
            bindBlocks()
        }

        updateScore()

        if (result.pointsGained > 0) {
            binding.scorePopupView.show("+${result.pointsGained}")
        }

        if (currentBlocks.all { it == null }) {
            currentBlocks = BlockGenerator.generateThree().toMutableList()
            bindBlocks()
        }

        if (!gameEngine.hasAnyValidMove(currentBlocks.filterNotNull())) {
            finishGame()
        }

        return true
    }

    private fun finishGame() {
        gameState = GameState.GAME_OVER
        binding.tvFinalScore.text = "Score: ${gameEngine.score}"
        binding.gameOverOverlay.visibility = View.VISIBLE

        val highScore = PrefsHelper.getHighScore(this)
        if (gameEngine.score > highScore) {
            PrefsHelper.saveHighScore(this, gameEngine.score)
            updateHighScore()
        }

        resetVisualState()
    }

    private fun updateScore() {
        binding.tvScore.text = "Score: ${gameEngine.score}"
    }

    private fun updateHighScore() {
        binding.tvHighScore.text = "High Score: ${PrefsHelper.getHighScore(this)}"
    }

    private fun showStartOverlay() {
        binding.startOverlay.visibility = View.VISIBLE
        binding.gameOverOverlay.visibility = View.GONE
    }
}