package io.github.faithinthelord.delta.ui.payment

import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.DeltaRepository
import io.github.faithinthelord.delta.domain.CheckInDraft
import io.github.faithinthelord.delta.domain.PaymentQuote
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PaymentUiState(
    val loading: Boolean = true,
    val quote: PaymentQuote? = null,
    val error: String? = null,
    val busy: Boolean = false,
)

class PaymentViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val prefs = DeltaPreferences(lightContext.dataStore)
    private val repository = DeltaRepository(DeltaApp.ensureInitialized(prefs), prefs)

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    override fun onScreenShow(screen: com.thelightphone.sdk.SimpleLightScreen<Unit>) {
        viewModelScope.launch(io) { buildQuote() }
    }

    private suspend fun buildQuote() {
        val app = DeltaApp.get()
        val tripId = app.activeTripId ?: return
        val draft = app.checkInDraft ?: CheckInDraft(tripId)
        val session = repository.session() ?: return
        repository.gateway().buildPaymentQuote(session, tripId, draft)
            .onSuccess {
                app.pendingQuote = it
                app.checkInDraft = draft.copy(paymentQuoteId = it.id)
                _uiState.value = PaymentUiState(loading = false, quote = it)
            }
            .onFailure { _uiState.value = PaymentUiState(loading = false, error = it.message) }
    }

    fun pay(onDone: () -> Unit) {
        if (_uiState.value.busy) return
        val current = _uiState.value
        if (current.loading || current.quote == null) return
        viewModelScope.launch(io) {
            if (_uiState.value.busy) return@launch
            val app = DeltaApp.get()
            val tripId = app.activeTripId ?: return@launch
            val session = repository.session() ?: return@launch
            val quote = app.pendingQuote ?: return@launch
            val draft = app.checkInDraft ?: return@launch
            _uiState.value = _uiState.value.copy(busy = true, error = null)
            if (quote.totalCents > 0) {
                repository.gateway().pay(session, tripId, quote.id)
                    .onFailure {
                        _uiState.value = _uiState.value.copy(busy = false, error = it.message)
                        return@launch
                    }
            }
            repository.gateway().completeCheckIn(session, tripId, draft)
                .onSuccess {
                    app.boardingPass = it
                    _uiState.value = _uiState.value.copy(busy = false)
                    onDone()
                }
                .onFailure { _uiState.value = _uiState.value.copy(busy = false, error = it.message) }
        }
    }
}
