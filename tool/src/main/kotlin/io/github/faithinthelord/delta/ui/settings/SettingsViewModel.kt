package io.github.faithinthelord.delta.ui.settings

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import io.github.faithinthelord.delta.data.DeltaPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class SettingsUiState(val apiBase: String = "", val signedIn: Boolean = false)

class SettingsViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val preferences = DeltaPreferences(lightContext.dataStore)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(io) {
            combine(preferences.apiBaseUrl, preferences.session) { base, session ->
                SettingsUiState(apiBase = base, signedIn = session != null)
            }.collect { _uiState.value = it }
        }
    }

    fun setApiBase(url: String) {
        viewModelScope.launch(io) { preferences.setApiBaseUrl(url) }
    }

    fun signOut() {
        viewModelScope.launch(io) { preferences.clearSession() }
    }
}