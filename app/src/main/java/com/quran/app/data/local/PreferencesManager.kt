package com.quran.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        private val LAST_READ_SURAH  = intPreferencesKey("last_read_surah")
        private val LAST_READ_AYAH   = intPreferencesKey("last_read_ayah")
        private val LAST_READ_NAME   = stringPreferencesKey("last_read_name")
    }

    val lastReadSurah: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[LAST_READ_SURAH] ?: 1 }

    val lastReadAyah: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[LAST_READ_AYAH] ?: 1 }

    val lastReadName: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[LAST_READ_NAME] ?: "Al-Fatihah" }

    suspend fun saveLastRead(surahNumber: Int, ayahNumber: Int, surahName: String) {
        context.dataStore.edit { prefs ->
            prefs[LAST_READ_SURAH] = surahNumber
            prefs[LAST_READ_AYAH]  = ayahNumber
            prefs[LAST_READ_NAME]  = surahName
        }
    }
}
