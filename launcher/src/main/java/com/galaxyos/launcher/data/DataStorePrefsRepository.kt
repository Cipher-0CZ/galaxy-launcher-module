package com.galaxyos.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.galaxyos.launcher.domain.LauncherPrefs
import com.galaxyos.launcher.domain.Pinning
import com.galaxyos.launcher.domain.PrefsRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_prefs")

class DataStorePrefsRepository(context: Context) : PrefsRepository {

    private val store = context.applicationContext.launcherDataStore

    override val prefs: Flow<LauncherPrefs> = store.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { read(it) }

    override suspend fun update(transform: (LauncherPrefs) -> LauncherPrefs) {
        store.edit { p -> write(p, transform(read(p))) }
    }

    private fun read(p: Preferences) = LauncherPrefs(
        pinned = Pinning.decode(p[PINNED]),
        hidden = p[HIDDEN] ?: emptySet(),
        keyboardInSearch = p[KEYBOARD] ?: true,
        launchOnSingleMatch = p[SINGLE_MATCH] ?: false,
        showHidden = p[SHOW_HIDDEN] ?: false,
    )

    private fun write(p: MutablePreferences, v: LauncherPrefs) {
        p[PINNED] = Pinning.encode(v.pinned)
        p[HIDDEN] = v.hidden
        p[KEYBOARD] = v.keyboardInSearch
        p[SINGLE_MATCH] = v.launchOnSingleMatch
        p[SHOW_HIDDEN] = v.showHidden
    }

    private companion object {
        val PINNED = stringPreferencesKey("pinned")
        val HIDDEN = stringSetPreferencesKey("hidden")
        val KEYBOARD = booleanPreferencesKey("keyboard_in_search")
        val SINGLE_MATCH = booleanPreferencesKey("launch_on_single_match")
        val SHOW_HIDDEN = booleanPreferencesKey("show_hidden")
    }
}
