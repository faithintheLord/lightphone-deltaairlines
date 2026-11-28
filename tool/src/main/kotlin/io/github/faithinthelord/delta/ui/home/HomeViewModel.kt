package io.github.faithinthelord.delta.ui.home

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import com.thelightphone.sdk.SimpleLightScreen
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.DeltaRepository
import io.github.faithinthelord.delta.domain.Session
import io.github.faithinthelord.delta.domain.Trip
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val session: Session? = null,
    val trips: List<Trip> = emptyList(),
    val error: String? = null,
)

class HomeViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val preferences = DeltaPreferences(lightContext.dataStore)
    private val app = DeltaApp.ensureInitialized(preferences)
    private val repository = DeltaRepository(app, preferences)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(io) {
            combine(preferences.session, preferences.apiBaseUrl) { session, _ -> session }
                .collect { session ->
                    if (session == null) {
                        _uiState.value = HomeUiState(loading = false, session = null)
                    } else {
                        refreshTrips(session)
                    }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch(io) {
            val session = repository.session() ?: return@launch
            refreshTrips(session)
        }
    }

    private suspend fun refreshTrips(session: Session) {
        _uiState.value = _uiState.value.copy(loading = true, error = null, session = session)
        repository.gateway().listTrips(session)
            .onSuccess { trips ->
                _uiState.value = HomeUiState(loading = false, session = session, trips = trips)
            }
            .onFailure { e ->
                _uiState.value = HomeUiState(
                    loading = false,
                    session = session,
                    error = e.message ?: "Could not load trips.",
                )
            }
    }
}