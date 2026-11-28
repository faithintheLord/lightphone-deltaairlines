package io.github.faithinthelord.delta.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.faithinthelord.delta.domain.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DeltaPreferences(private val dataStore: DataStore<Preferences>) {
    val session: Flow<Session?> = dataStore.data.map { prefs ->
        val token = prefs[KEY_TOKEN] ?: return@map null
        Session(
            token = token,
            skymilesMasked = prefs[KEY_SKYMILES_MASKED].orEmpty(),
            displayName = prefs[KEY_DISPLAY_NAME].orEmpty(),
            medallionTier = prefs[KEY_MEDALLION].orEmpty(),
        )
    }

    val apiBaseUrl: Flow<String> = dataStore.data.map { it[KEY_API_BASE].orEmpty() }

    suspend fun saveSession(session: Session) {
        dataStore.edit {
            it[KEY_TOKEN] = session.token
            it[KEY_SKYMILES_MASKED] = session.skymilesMasked
            it[KEY_DISPLAY_NAME] = session.displayName
            it[KEY_MEDALLION] = session.medallionTier
        }
    }

    suspend fun clearSession() {
        dataStore.edit {
            it.remove(KEY_TOKEN)
            it.remove(KEY_SKYMILES_MASKED)
            it.remove(KEY_DISPLAY_NAME)
            it.remove(KEY_MEDALLION)
        }
    }

    suspend fun setApiBaseUrl(url: String) {
        val normalized = ApiBaseUrl.normalize(url).getOrThrow()
        dataStore.edit { it[KEY_API_BASE] = normalized }
    }

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("session_token")
        private val KEY_SKYMILES_MASKED = stringPreferencesKey("skymiles_masked")
        private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        private val KEY_MEDALLION = stringPreferencesKey("medallion")
        private val KEY_API_BASE = stringPreferencesKey("api_base")
    }
}