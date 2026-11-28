package io.github.faithinthelord.delta.ui.boarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SealedLightContext
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.DeltaRepository
import io.github.faithinthelord.delta.domain.BoardingPass
import io.github.faithinthelord.delta.util.QrBitmap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BoardingPassUiState(
    val loading: Boolean = true,
    val pass: BoardingPass? = null,
    val error: String? = null,
)

class BoardingPassScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, BoardingPassViewModel>(sealedActivity) {

    override val viewModelClass = BoardingPassViewModel::class.java
    override fun createViewModel() = BoardingPassViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.uiState.collectAsState()

        LightTheme(colors = themeColors) {
            Column(Modifier.fillMaxSize().background(LightThemeTokens.colors.background)) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Boarding pass"),
                )
                LightScrollView(Modifier.weight(1f).padding(horizontal = 1f.gridUnitsAsDp())) {
                    when {
                        state.loading -> LightText("Loading boarding pass…", LightTextVariant.Paragraph)
                        state.error != null -> LightText(state.error!!, LightTextVariant.Paragraph)
                        state.pass == null -> LightText(
                            "Open this screen after check-in.",
                            LightTextVariant.Paragraph,
                        )
                        else -> {
                            val pass = state.pass!!
                            LightText(pass.passenger, LightTextVariant.Heading)
                            LightText("${pass.flightNumber} · ${pass.confirmation}", LightTextVariant.Paragraph)
                            LightText("${pass.origin} → ${pass.destination}", LightTextVariant.Paragraph)
                            LightText(
                                "Gate ${pass.gate} · Zone ${pass.zone}",
                                LightTextVariant.Heading,
                                modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                            )
                            LightText("Seat ${pass.seat} · Board ${pass.boardingTime}", LightTextVariant.Paragraph)
                            val bitmap = remember(pass.barcodePayload) { QrBitmap.encode(pass.barcodePayload, 200) }
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Boarding pass QR",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12f.gridUnitsAsDp())
                                    .padding(vertical = 1f.gridUnitsAsDp()),
                            )
                        }
                    }
                }
            }
        }
    }
}

class BoardingPassViewModel(
    lightContext: SealedLightContext,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : LightViewModel<Unit>() {
    private val prefs = DeltaPreferences(lightContext.dataStore)
    private val repository = DeltaRepository(DeltaApp.ensureInitialized(prefs), prefs)

    private val _uiState = MutableStateFlow(BoardingPassUiState())
    val uiState: StateFlow<BoardingPassUiState> = _uiState.asStateFlow()

    override fun onScreenShow(screen: SimpleLightScreen<Unit>) {
        viewModelScope.launch(io) { load() }
    }

    private suspend fun load() {
        val app = DeltaApp.get()
        val cached = app.boardingPass
        if (cached != null) {
            _uiState.value = BoardingPassUiState(loading = false, pass = cached)
            return
        }
        val tripId = app.activeTripId
        val session = repository.session()
        if (tripId == null || session == null) {
            _uiState.value = BoardingPassUiState(
                loading = false,
                error = "Boarding pass unavailable. Sign in and open the trip again.",
            )
            return
        }
        _uiState.value = BoardingPassUiState(loading = true)
        repository.gateway().getBoardingPass(session, tripId)
            .onSuccess {
                app.boardingPass = it
                _uiState.value = BoardingPassUiState(loading = false, pass = it)
            }
            .onFailure {
                _uiState.value = BoardingPassUiState(
                    loading = false,
                    error = it.message ?: "Boarding pass unavailable.",
                )
            }
    }
}
