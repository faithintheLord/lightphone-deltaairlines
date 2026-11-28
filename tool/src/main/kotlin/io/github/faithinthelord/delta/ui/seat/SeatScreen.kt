package io.github.faithinthelord.delta.ui.seat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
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
import io.github.faithinthelord.delta.domain.SeatCell
import io.github.faithinthelord.delta.ui.formatUsd
import io.github.faithinthelord.delta.ui.bags.BagsScreen

class SeatScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, SeatViewModel>(sealedActivity) {

    override val viewModelClass = SeatViewModel::class.java
    override fun createViewModel() = SeatViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.uiState.collectAsState()

        LightTheme(colors = themeColors) {
            Column(Modifier.fillMaxSize().background(LightThemeTokens.colors.background)) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Seat"),
                )
                LightScrollView(Modifier.weight(1f).padding(horizontal = 1f.gridUnitsAsDp())) {
                    state.map?.rows?.forEach { row ->
                        LightText("Row ${row.rowNumber}", LightTextVariant.Detail, lighten = true)
                        row.seats.forEach { seat ->
                            when (seat) {
                                is SeatCell.Available -> {
                                    val label = if (seat.premiumCents > 0) {
                                        "${seat.code} · ${formatUsd(seat.premiumCents)}"
                                    } else {
                                        seat.code
                                    }
                                    LightText(
                                        label,
                                        LightTextVariant.Paragraph,
                                        modifier = Modifier.clickable(enabled = !state.busy) {
                                            viewModel.selectSeat(seat.code) { navigateTo(::BagsScreen) }
                                        },
                                    )
                                }
                                is SeatCell.Current -> LightText("${seat.code} (current)", LightTextVariant.Heading)
                                is SeatCell.Taken -> LightText("${seat.code} taken", LightTextVariant.Detail, lighten = true)
                            }
                        }
                    }
                    state.error?.let { LightText(it, LightTextVariant.Paragraph) }
                }
            }
        }
    }
}