package io.github.faithinthelord.delta.ui.bags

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
import io.github.faithinthelord.delta.ui.payment.PaymentScreen

class BagsScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, BagsViewModel>(sealedActivity) {

    override val viewModelClass = BagsViewModel::class.java
    override fun createViewModel() = BagsViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.uiState.collectAsState()

        LightTheme(colors = themeColors) {
            Column(Modifier.fillMaxSize().background(LightThemeTokens.colors.background)) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Bags"),
                )
                LightScrollView(Modifier.weight(1f).padding(horizontal = 1f.gridUnitsAsDp())) {
                    LightText("Checked bags for this trip", LightTextVariant.Detail, lighten = true)
                    LightText("Count: ${state.count}", LightTextVariant.Heading, modifier = Modifier.padding(top = 1f.gridUnitsAsDp()))
                    LightText(
                        "−",
                        LightTextVariant.Copy,
                        modifier = Modifier.clickable { viewModel.setCount(state.count - 1) },
                    )
                    LightText(
                        "+",
                        LightTextVariant.Copy,
                        modifier = Modifier.clickable { viewModel.setCount(state.count + 1) },
                    )
                    state.selection?.offers?.forEach { offer ->
                        val price = if (offer.priceCents == 0) "Included" else formatUsd(offer.priceCents)
                        LightText("${offer.label}: $price", LightTextVariant.Paragraph)
                    }
                    state.selection?.let {
                        LightText("Bag total: ${formatUsd(it.totalCents)}", LightTextVariant.Heading, modifier = Modifier.padding(top = 1f.gridUnitsAsDp()))
                    }
                    state.error?.let { LightText(it, LightTextVariant.Paragraph) }
                }
                LightBottomBar(
                    items = listOf(
                        LightBarButton.Text(text = "CONTINUE", onClick = { navigateTo(::PaymentScreen) }),
                    ),
                )
            }
        }
    }
}