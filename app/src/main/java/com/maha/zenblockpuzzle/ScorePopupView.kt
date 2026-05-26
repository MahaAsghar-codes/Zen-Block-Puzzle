package com.maha.zenblockpuzzle

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.TranslateAnimation

class ScorePopupView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 48f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private var message: String = ""
    private var visibleText = false

    fun show(text: String) {
        message = text
        visibleText = true
        visibility = VISIBLE
        alpha = 1f
        translationY = 0f

        val fade = AlphaAnimation(1f, 0f).apply {
            duration = 700
            fillAfter = true
        }

        val rise = TranslateAnimation(0f, 0f, 0f, -80f).apply {
            duration = 700
            fillAfter = true
        }

        val combined = object : Animation() {}
        startAnimation(fade)
        startAnimation(rise)

        postDelayed({
            visibleText = false
            visibility = GONE
            clearAnimation()
        }, 700)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!visibleText) return

        canvas.drawText(
            message,
            width / 2f,
            height / 2f,
            textPaint
        )
    }
}