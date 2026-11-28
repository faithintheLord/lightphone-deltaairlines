package io.github.faithinthelord.delta.ui.login

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.DeltaRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val skymiles: String = "",
    val password: String = "",
    val busy: Boolean = false,
    val error: String? = null,
)

class LoginViewModel(
    lightContext: SealedLightContext,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val preferences = DeltaPreferences(lightContext.dataStore)
    private val repository = DeltaRepository(DeltaApp.ensureInitialized(preferences), preferences)

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun setSkymiles(value: String) {
        _uiState.value = _uiState.value.copy(skymiles = value, error = null)
    }

    fun setPassword(value: String) {
        _uiState.value = _uiState.value.copy(password = value, error = null)
    }

    fun submit(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.busy) return
        viewModelScope.launch(ioDispatcher) {
            _uiState.value = state.copy(busy = true, error = null)
            val gateway = repository.gateway()
            gateway.login(state.skymiles.trim(), state.password)
                .onSuccess { session ->
                    repository.saveSession(session)
                    _uiState.value = _uiState.value.copy(busy = false)
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(busy = false, error = e.message)
                }
        }
    }
}