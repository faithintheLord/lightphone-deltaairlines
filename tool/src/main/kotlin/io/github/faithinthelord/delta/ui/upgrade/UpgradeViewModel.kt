package io.github.faithinthelord.delta.ui.upgrade

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.DeltaRepository
import io.github.faithinthelord.delta.domain.CheckInDraft
import io.github.faithinthelord.delta.domain.UpgradeOffer
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UpgradeUiState(
    val loading: Boolean = true,
    val offers: List<UpgradeOffer> = emptyList(),
    val error: String? = null,
    val busy: Boolean = false,
)

class UpgradeViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val prefs = DeltaPreferences(lightContext.dataStore)
    private val repository = DeltaRepository(DeltaApp.ensureInitialized(prefs), prefs)

    private val _uiState = MutableStateFlow(UpgradeUiState())
    val uiState: StateFlow<UpgradeUiState> = _uiState.asStateFlow()

    override fun onScreenShow(screen: com.thelightphone.sdk.SimpleLightScreen<Unit>) {
        viewModelScope.launch(io) { load() }
    }

    private suspend fun load() {
        val tripId = DeltaApp.get().activeTripId ?: return
        val session = repository.session() ?: return
        repository.gateway().listUpgrades(session, tripId)
            .onSuccess { _uiState.value = UpgradeUiState(loading = false, offers = it) }
            .onFailure { _uiState.value = UpgradeUiState(loading = false, error = it.message) }
    }

    fun skip() {
        val tripId = DeltaApp.get().activeTripId ?: return
        DeltaApp.get().checkInDraft = DeltaApp.get().checkInDraft?.copy(upgradeId = null)
            ?: CheckInDraft(tripId)
    }

    fun select(offerId: String, onDone: () -> Unit) {
        if (_uiState.value.busy) return
        viewModelScope.launch(io) {
            if (_uiState.value.busy) return@launch
            val tripId = DeltaApp.get().activeTripId ?: return@launch
            val session = repository.session() ?: return@launch
            _uiState.value = _uiState.value.copy(busy = true)
            repository.gateway().selectUpgrade(session, tripId, offerId)
                .onSuccess {
                    val draft = DeltaApp.get().checkInDraft ?: CheckInDraft(tripId)
                    DeltaApp.get().checkInDraft = draft.copy(upgradeId = offerId)
                    _uiState.value = _uiState.value.copy(busy = false)
                    onDone()
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(busy = false, error = it.message)
                }
        }
    }
}