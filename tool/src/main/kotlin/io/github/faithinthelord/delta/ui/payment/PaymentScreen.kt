package io.github.faithinthelord.delta.ui.payment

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
import io.github.faithinthelord.delta.ui.formatUsd
import io.github.faithinthelord.delta.ui.boarding.BoardingPassScreen

class PaymentScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, PaymentViewModel>(sealedActivity) {

    override val viewModelClass = PaymentViewModel::class.java
    override fun createViewModel() = PaymentViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.uiState.collectAsState()

        LightTheme(colors = themeColors) {
            Column(Modifier.fillMaxSize().background(LightThemeTokens.colors.background)) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Payment"),
                )
                LightScrollView(Modifier.weight(1f).padding(horizontal = 1f.gridUnitsAsDp())) {
                    when {
                        state.loading -> LightText("Preparing total…", LightTextVariant.Paragraph)
                        state.quote == null -> LightText(state.error ?: "No quote.", LightTextVariant.Paragraph)
                        else -> {
                            state.quote!!.lines.forEach { line ->
                                LightText("${line.description}: ${formatUsd(line.amountCents)}", LightTextVariant.Paragraph)
                            }
                            LightText(
                                "Total: ${formatUsd(state.quote!!.totalCents)}",
                                LightTextVariant.Heading,
                                modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                            )
                            if (state.quote!!.totalCents > 0) {
                                LightText(
                                    "Charged to card ending ${state.quote!!.cardLast4} on file at Delta.",
                                    LightTextVariant.Detail,
                                    lighten = true,
                                )
                            } else {
                                LightText("Nothing to charge.", LightTextVariant.Detail, lighten = true)
                            }
                        }
                    }
                    state.error?.let { LightText(it, LightTextVariant.Paragraph) }
                }
                val canPay = !state.loading && !state.busy && state.quote != null
                LightBottomBar(
                    items = listOf(
                        LightBarButton.Text(
                            text = if (state.busy) "…" else "PAY & CHECK IN",
                            onClick = {
                                if (canPay) viewModel.pay { navigateTo(::BoardingPassScreen) }
                            },
                        ),
                    ),
                )
            }
        }
    }
}