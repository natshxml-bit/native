package com.tsukinest.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class RecentRead(
    val slug: String,
    val title: String,
    val thumb: String,
    val chapter: String,
    val timestamp: Long
)

/**
 * Local equivalent of the web app's `tsukinest_recent_reads` localStorage key.
 * Native has no browser storage, so this persists the same shape via SharedPreferences.
 */
object RecentReadsStore {
    private const val PREFS_NAME = "tsukinest_prefs"
    private const val KEY = "recent_reads"
    private const val MAX_ENTRIES = 20

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getAll(): List<RecentRead> {
        if (!::prefs.isInitialized) return emptyList()
        val json = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<RecentRead>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun record(slug: String, title: String, thumb: String, chapter: String) {
        if (!::prefs.isInitialized) return
        val current = getAll().toMutableList()
        current.removeAll { it.slug == slug }
        current.add(0, RecentRead(slug, title, thumb, chapter, System.currentTimeMillis()))
        val trimmed = current.take(MAX_ENTRIES)
        prefs.edit().putString(KEY, gson.toJson(trimmed)).apply()
    }
}
