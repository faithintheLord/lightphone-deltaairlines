package io.github.faithinthelord.delta.ui.trip

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.DeltaRepository
import io.github.faithinthelord.delta.domain.Trip
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TripDetailUiState(val loading: Boolean = true, val trip: Trip? = null, val error: String? = null)

class TripDetailViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val repository = DeltaRepository(
        DeltaApp.ensureInitialized(DeltaPreferences(lightContext.dataStore)),
        DeltaPreferences(lightContext.dataStore),
    )

    private val _uiState = MutableStateFlow(TripDetailUiState())
    val uiState: StateFlow<TripDetailUiState> = _uiState.asStateFlow()

    override fun onScreenShow(screen: com.thelightphone.sdk.SimpleLightScreen<Unit>) {
        viewModelScope.launch(io) { load() }
    }

    private suspend fun load() {
        val tripId = DeltaApp.get().activeTripId
        val session = repository.session()
        if (tripId == null || session == null) {
            _uiState.value = TripDetailUiState(loading = false, error = "Trip unavailable.")
            return
        }
        repository.gateway().getTrip(session, tripId)
            .onSuccess { _uiState.value = TripDetailUiState(loading = false, trip = it) }
            .onFailure { _uiState.value = TripDetailUiState(loading = false, error = it.message) }
    }
}