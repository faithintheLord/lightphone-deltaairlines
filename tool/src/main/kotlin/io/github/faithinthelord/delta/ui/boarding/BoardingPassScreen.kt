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
import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.util.QrBitmap

class BoardingPassScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, BoardingPassViewModel>(sealedActivity) {

    override val viewModelClass = BoardingPassViewModel::class.java
    override fun createViewModel() = BoardingPassViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val pass = DeltaApp.get().boardingPass

        LightTheme(colors = themeColors) {
            Column(Modifier.fillMaxSize().background(LightThemeTokens.colors.background)) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Boarding pass"),
                )
                LightScrollView(Modifier.weight(1f).padding(horizontal = 1f.gridUnitsAsDp())) {
                    if (pass == null) {
                        LightText("Open this screen after check-in.", LightTextVariant.Paragraph)
                    } else {
                        LightText(pass.passenger, LightTextVariant.Heading)
                        LightText("${pass.flightNumber} · ${pass.confirmation}", LightTextVariant.Paragraph)
                        LightText("${pass.origin} → ${pass.destination}", LightTextVariant.Paragraph)
                        LightText("Gate ${pass.gate} · Zone ${pass.zone}", LightTextVariant.Heading, modifier = Modifier.padding(top = 1f.gridUnitsAsDp()))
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

class BoardingPassViewModel(lightContext: com.thelightphone.sdk.SealedLightContext) :
    com.thelightphone.sdk.LightViewModel<Unit>()