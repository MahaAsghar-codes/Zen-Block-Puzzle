package com.maha.zenblockpuzzle.data

import android.content.Context
import com.maha.zenblockpuzzle.util.Constants

object PrefsHelper {
    fun saveHighScore(context: Context, score: Int) {
        val prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(Constants.KEY_HIGH_SCORE, score).apply()
    }

    fun getHighScore(context: Context): Int {
        val prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(Constants.KEY_HIGH_SCORE, 0)
    }
}