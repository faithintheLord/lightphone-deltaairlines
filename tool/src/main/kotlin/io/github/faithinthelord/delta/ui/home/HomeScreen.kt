package io.github.faithinthelord.delta.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.thelightphone.sdk.InitialScreen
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
import io.github.faithinthelord.delta.ui.login.LoginScreen
import io.github.faithinthelord.delta.ui.settings.SettingsScreen
import io.github.faithinthelord.delta.ui.trip.TripDetailScreen

@InitialScreen
class HomeScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, HomeViewModel>(sealedActivity) {

    override val viewModelClass = HomeViewModel::class.java

    override fun createViewModel() = HomeViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.uiState.collectAsState()

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    center = LightTopBarCenter.Text("Trips"),
                    rightButton = LightBarButton.LightIcon(
                        icon = LightIcons.SETTINGS,
                        onClick = { navigateTo(::SettingsScreen) },
                    ),
                )
                LightScrollView(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 1f.gridUnitsAsDp()),
                ) {
                    when {
                        state.loading -> LightText("Loading trips…", LightTextVariant.Paragraph)
                        state.session == null -> {
                            LightText(
                                "Sign in with your SkyMiles account to see upcoming trips and check in.",
                                LightTextVariant.Paragraph,
                            )
                            LightText(
                                "Demo account: ${io.github.faithinthelord.delta.data.InProcessDeltaGateway.DEMO_SKYMILES} / demo",
                                LightTextVariant.Detail,
                                lighten = true,
                                modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                            )
                        }
                        state.error != null -> {
                            LightText(state.error!!, LightTextVariant.Paragraph)
                            LightText(
                                "REFRESH",
                                LightTextVariant.Copy,
                                modifier = Modifier
                                    .padding(top = 1f.gridUnitsAsDp())
                                    .clickable { viewModel.refresh() },
                            )
                        }
                        else -> {
                            LightText(
                                text = state.session?.displayName.orEmpty(),
                                variant = LightTextVariant.Heading,
                            )
                            LightText(
                                text = state.session?.medallionTier.orEmpty(),
                                variant = LightTextVariant.Detail,
                                lighten = true,
                                modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
                            )
                            state.trips.forEach { trip ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            DeltaApp.get().activeTripId = trip.id
                                            navigateTo(::TripDetailScreen)
                                        }
                                        .padding(vertical = 0.75f.gridUnitsAsDp()),
                                ) {
                                    LightText(
                                        "${trip.confirmationCode} · ${trip.flights.firstOrNull()?.flightNumber.orEmpty()}",
                                        LightTextVariant.Heading,
                                    )
                                    trip.flights.firstOrNull()?.let { seg ->
                                        LightText(
                                            "${seg.origin} → ${seg.destination}",
                                            LightTextVariant.Paragraph,
                                        )
                                        LightText(
                                            seg.departLocal,
                                            LightTextVariant.Detail,
                                            lighten = true,
                                        )
                                    }
                                    if (trip.checkInComplete) {
                                        LightText("Checked in", LightTextVariant.Detail)
                                    }
                                }
                            }
                        }
                    }
                }
                if (state.session == null) {
                    LightBottomBar(
                        items = listOf(
                            LightBarButton.Text(text = "SIGN IN", onClick = { navigateTo(::LoginScreen) }),
                        ),
                    )
                }
            }
        }
    }
}