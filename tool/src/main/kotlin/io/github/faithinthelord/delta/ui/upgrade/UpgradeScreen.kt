package io.github.faithinthelord.delta.ui.upgrade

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
import io.github.faithinthelord.delta.ui.formatUsd
import io.github.faithinthelord.delta.ui.seat.SeatScreen

class UpgradeScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, UpgradeViewModel>(sealedActivity) {

    override val viewModelClass = UpgradeViewModel::class.java
    override fun createViewModel() = UpgradeViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.uiState.collectAsState()

        LightTheme(colors = themeColors) {
            Column(Modifier.fillMaxSize().background(LightThemeTokens.colors.background)) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Upgrade"),
                )
                LightScrollView(Modifier.weight(1f).padding(horizontal = 1f.gridUnitsAsDp())) {
                    LightText("Optional cabin upgrade before seats.", LightTextVariant.Detail, lighten = true)
                    state.offers.forEach { offer ->
                        Column(
                            Modifier.fillMaxWidth()
                                .clickable(enabled = !state.busy) { viewModel.select(offer.id) { navigateTo(::SeatScreen) } }
                                .padding(vertical = 0.75f.gridUnitsAsDp()),
                        ) {
                            LightText(offer.cabin, LightTextVariant.Heading)
                            LightText(formatUsd(offer.priceCents), LightTextVariant.Paragraph)
                        }
                    }
                    state.error?.let { LightText(it, LightTextVariant.Paragraph) }
                }
                LightBottomBar(
                    items = listOf(
                        LightBarButton.Text(
                            text = "SKIP",
                            onClick = {
                                viewModel.skip()
                                navigateTo(::SeatScreen)
                            },
                        ),
                    ),
                )
            }
        }
    }
}