package com.example.racinggameadisimhony

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ScoreManager {
    private const val PREFS_NAME = "racing_scores"
    private const val KEY_SCORES = "scores_list"
    private const val MAX_SCORES = 10
    private val gson = Gson()

    fun getScores(context: Context): List<ScoreEntry> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_SCORES, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ScoreEntry>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addScore(context: Context, entry: ScoreEntry) {
        val scores = getScores(context).toMutableList()
        scores.add(entry)
        scores.sortByDescending { it.score }
        val trimmed = scores.take(MAX_SCORES)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SCORES, gson.toJson(trimmed))
            .apply()
    }

    /** Returns true if `score` would make it into the top-10 list. */
    fun isTopScore(context: Context, score: Int): Boolean {
        val scores = getScores(context)
        return scores.size < MAX_SCORES || score > (scores.minByOrNull { it.score }?.score ?: 0)
    }
}