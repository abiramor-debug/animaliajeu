package com.animalia.game

import android.content.Context

/** Sauvegarde de la progression et des paramètres (écrit en Kotlin). */
object Prefs {
    private const val FILE = "animalia_prefs"

    private fun sp(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    @JvmStatic fun isMusicOn(c: Context): Boolean = sp(c).getBoolean("music", true)
    @JvmStatic fun setMusicOn(c: Context, on: Boolean) = sp(c).edit().putBoolean("music", on).apply()

    @JvmStatic fun isSoundOn(c: Context): Boolean = sp(c).getBoolean("sound", true)
    @JvmStatic fun setSoundOn(c: Context, on: Boolean) = sp(c).edit().putBoolean("sound", on).apply()

    @JvmStatic fun getBestScore(c: Context): Int = sp(c).getInt("best", 0)
    @JvmStatic fun setBestScore(c: Context, score: Int) {
        if (score > getBestScore(c)) sp(c).edit().putInt("best", score).apply()
    }

    @JvmStatic fun getDiscovered(c: Context): Set<String> =
        HashSet<String>(sp(c).getStringSet("discovered", emptySet<String>()) ?: emptySet<String>())

    @JvmStatic fun addDiscovered(c: Context, key: String) {
        val s = HashSet<String>(getDiscovered(c))
        if (s.add(key)) sp(c).edit().putStringSet("discovered", s).apply()
    }
}
