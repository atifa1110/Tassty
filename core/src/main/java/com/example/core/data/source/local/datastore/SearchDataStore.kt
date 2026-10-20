package com.example.core.data.source.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.core.di.SearchDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchDataStore @Inject constructor(
    @SearchDataStore private val dataStore: DataStore<Preferences>
) {
    companion object {
        val SEARCH_HISTORY_KEY = stringPreferencesKey("search_history")
    }

    // 1. Observe search history in real time
    val searchHistoryFlow: Flow<List<String>> = dataStore.data
        .map { preferences ->
            val historyString = preferences[SEARCH_HISTORY_KEY] ?: ""
            if (historyString.isBlank()) emptyList() else historyString.split(",")
        }

    // 2. Save search history using FIFO logic with a maximum of 5 items
    suspend fun saveSearchQuery(query: String) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) return

        dataStore.edit { preferences ->
            val currentString = preferences[SEARCH_HISTORY_KEY] ?: ""
            val currentList = if (currentString.isBlank()) {
                mutableListOf()
            } else {
                currentString.split(",").toMutableList()
            }

            // Remove the query if it already exists so it moves to the top when searched again
            currentList.remove(trimmedQuery)

            // Insert the query at the beginning of the list (index 0)
            currentList.add(0, trimmedQuery)

            // Limit the history to 5 items; the oldest items at the bottom are automatically removed
            val limitedList = currentList.take(5)

            preferences[SEARCH_HISTORY_KEY] = limitedList.joinToString(",")
        }
    }
}