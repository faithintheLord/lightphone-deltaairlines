package io.github.faithinthelord.delta.ui.settings

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.ApiBaseUrl
import io.github.faithinthelord.delta.data.DeltaPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class SettingsUiState(
    val apiBase: String = "",
    val signedIn: Boolean = false,
    val error: String? = null,
)

class SettingsViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val preferences = DeltaPreferences(lightContext.dataStore)
    private val app = DeltaApp.ensureInitialized(preferences)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(io) {
            combine(preferences.apiBaseUrl, preferences.session) { base, session ->
                SettingsUiState(
                    apiBase = base,
                    signedIn = session != null,
                    error = _uiState.value.error,
                )
            }.collect { _uiState.value = it }
        }
    }

    fun setApiBase(url: String) {
        viewModelScope.launch(io) {
            ApiBaseUrl.normalize(url)
                .onSuccess {
                    preferences.setApiBaseUrl(it)
                    _uiState.value = _uiState.value.copy(apiBase = it, error = null)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(error = e.message)
                }
        }
    }

    fun signOut() {
        viewModelScope.launch(io) {
            preferences.clearSession()
            app.clearInMemorySession()
        }
    }
}
