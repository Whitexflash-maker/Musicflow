package com.musicflow.app.playback

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Returns [history] with [id] moved to the front, keeping at most [max] entries. */
fun addToHistory(history: List<String>, id: String, max: Int = 20): List<String> =
    (listOf(id) + history.filter { it != id }).take(max)

/** Remembers, on this phone only, which songs were played last (newest first). */
@Singleton
class RecentlyPlayed @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val preferences = context.getSharedPreferences("recently_played", Context.MODE_PRIVATE)

    private val _ids = MutableStateFlow(
        preferences.getString(KEY, null)?.split(',')?.filter { it.isNotEmpty() }.orEmpty(),
    )
    val ids: StateFlow<List<String>> = _ids.asStateFlow()

    fun add(id: String) {
        if (id.isEmpty()) return
        val updated = addToHistory(_ids.value, id)
        _ids.value = updated
        preferences.edit().putString(KEY, updated.joinToString(",")).apply()
    }

    private companion object {
        const val KEY = "ids"
    }
}
