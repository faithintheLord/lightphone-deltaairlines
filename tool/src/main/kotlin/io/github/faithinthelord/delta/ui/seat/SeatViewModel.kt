package io.github.faithinthelord.delta.ui.seat

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.DeltaRepository
import io.github.faithinthelord.delta.domain.CheckInDraft
import io.github.faithinthelord.delta.domain.SeatMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SeatUiState(val loading: Boolean = true, val map: SeatMap? = null, val error: String? = null, val busy: Boolean = false)

class SeatViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val prefs = DeltaPreferences(lightContext.dataStore)
    private val repository = DeltaRepository(DeltaApp.ensureInitialized(prefs), prefs)

    private val _uiState = MutableStateFlow(SeatUiState())
    val uiState: StateFlow<SeatUiState> = _uiState.asStateFlow()

    override fun onScreenShow(screen: com.thelightphone.sdk.SimpleLightScreen<Unit>) {
        viewModelScope.launch(io) { load() }
    }

    private suspend fun load() {
        val tripId = DeltaApp.get().activeTripId ?: return
        val session = repository.session() ?: return
        repository.gateway().seatMap(session, tripId)
            .onSuccess { _uiState.value = SeatUiState(loading = false, map = it) }
            .onFailure { _uiState.value = SeatUiState(loading = false, error = it.message) }
    }

    fun selectSeat(code: String, onDone: () -> Unit) {
        if (_uiState.value.busy) return
        viewModelScope.launch(io) {
            if (_uiState.value.busy) return@launch
            val tripId = DeltaApp.get().activeTripId ?: return@launch
            val session = repository.session() ?: return@launch
            _uiState.value = _uiState.value.copy(busy = true)
            repository.gateway().selectSeat(session, tripId, code)
                .onSuccess {
                    val draft = DeltaApp.get().checkInDraft ?: CheckInDraft(tripId)
                    DeltaApp.get().checkInDraft = draft.copy(seatCode = code)
                    _uiState.value = _uiState.value.copy(busy = false)
                    onDone()
                }
                .onFailure { _uiState.value = _uiState.value.copy(busy = false, error = it.message) }
        }
    }
}