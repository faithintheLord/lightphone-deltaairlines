package io.github.faithinthelord.delta.ui.bags

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.DeltaRepository
import io.github.faithinthelord.delta.domain.BagSelection
import io.github.faithinthelord.delta.domain.CheckInDraft
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BagsUiState(
    val count: Int = 1,
    val selection: BagSelection? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

class BagsViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val prefs = DeltaPreferences(lightContext.dataStore)
    private val repository = DeltaRepository(DeltaApp.ensureInitialized(prefs), prefs)

    private val _uiState = MutableStateFlow(BagsUiState())
    val uiState: StateFlow<BagsUiState> = _uiState.asStateFlow()

    override fun onScreenShow(screen: com.thelightphone.sdk.SimpleLightScreen<Unit>) {
        viewModelScope.launch(io) { refresh(_uiState.value.count) }
    }

    fun setCount(count: Int) {
        viewModelScope.launch(io) { refresh(count.coerceIn(0, 3)) }
    }

    private suspend fun refresh(count: Int) {
        val tripId = DeltaApp.get().activeTripId ?: return
        val session = repository.session() ?: return
        _uiState.value = _uiState.value.copy(loading = true, count = count)
        repository.gateway().bagOffers(session, tripId, count)
            .onSuccess { selection ->
                val draft = DeltaApp.get().checkInDraft ?: CheckInDraft(tripId)
                DeltaApp.get().checkInDraft = draft.copy(bagCount = count)
                _uiState.value = BagsUiState(count = count, selection = selection, loading = false)
            }
            .onFailure { _uiState.value = BagsUiState(count = count, loading = false, error = it.message) }
    }
}