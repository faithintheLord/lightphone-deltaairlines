package io.github.faithinthelord.delta.ui.trip

import androidx.compose.foundation.background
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
import com.thelightphone.sdk.ui.LightBottomBar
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
import io.github.faithinthelord.delta.ui.boarding.BoardingPassScreen
import io.github.faithinthelord.delta.ui.upgrade.UpgradeScreen

class TripDetailScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, TripDetailViewModel>(sealedActivity) {

    override val viewModelClass = TripDetailViewModel::class.java
    override fun createViewModel() = TripDetailViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.uiState.collectAsState()
        val trip = state.trip

        LightTheme(colors = themeColors) {
            Column(
                Modifier.fillMaxSize().background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Trip"),
                )
                LightScrollView(Modifier.weight(1f).padding(horizontal = 1f.gridUnitsAsDp())) {
                    when {
                        state.loading -> LightText("Loading…", LightTextVariant.Paragraph)
                        state.error != null -> LightText(state.error!!, LightTextVariant.Paragraph)
                        trip != null -> {
                            LightText(trip.confirmationCode, LightTextVariant.Heading)
                            trip.flights.forEach { seg ->
                                LightText(seg.flightNumber, LightTextVariant.Heading, modifier = Modifier.padding(top = 1f.gridUnitsAsDp()))
                                LightText("${seg.origin} → ${seg.destination}", LightTextVariant.Paragraph)
                                LightText("${seg.departLocal} · ${seg.aircraft}", LightTextVariant.Detail, lighten = true)
                            }
                        }
                    }
                }
                val tripSafe = trip
                if (tripSafe != null) {
                    when {
                        tripSafe.checkInComplete -> LightBottomBar(
                            items = listOf(
                                LightBarButton.Text(
                                    text = "BOARDING PASS",
                                    onClick = { navigateTo(::BoardingPassScreen) },
                                ),
                            ),
                        )
                        tripSafe.checkInEligible -> LightBottomBar(
                            items = listOf(
                                LightBarButton.Text(
                                    text = "CHECK IN",
                                    onClick = {
                                        DeltaApp.get().resetCheckIn(tripSafe.id)
                                        navigateTo(::UpgradeScreen)
                                    },
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }
}