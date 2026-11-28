package io.github.faithinthelord.delta.ui.login

import androidx.compose.foundation.background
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
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.textentry.LightTextEditResult
import com.thelightphone.sdk.ui.LightTextField
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp

class LoginScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, LoginViewModel>(sealedActivity) {

    override val viewModelClass = LoginViewModel::class.java
    override fun createViewModel() = LoginViewModel(lightContext)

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
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Sign in"),
                )
                Column(Modifier.padding(horizontal = 1f.gridUnitsAsDp())) {
                    LightText(
                        "SkyMiles credentials stay on this device until you sign out. " +
                            "For a live account, point Settings at your own Delta proxy.",
                        LightTextVariant.Detail,
                        lighten = true,
                    )
                    LightTextField(
                        label = "SkyMiles #",
                        value = state.skymiles.ifBlank { "Tap to enter" },
                        placeholder = "SkyMiles number",
                        onClick = {
                            editText(title = "SkyMiles", text = state.skymiles, singleLine = true) { result ->
                                if (result is LightTextEditResult.Submitted) viewModel.setSkymiles(result.text)
                            }
                        },
                        modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                    )
                    LightTextField(
                        label = "Password",
                        value = if (state.password.isBlank()) "Tap to enter" else "••••••",
                        placeholder = "Password",
                        onClick = {
                            editText(title = "Password", text = state.password, password = true) { result ->
                                if (result is LightTextEditResult.Submitted) viewModel.setPassword(result.text)
                            }
                        },
                        modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                    )
                    state.error?.let {
                        LightText(it, LightTextVariant.Paragraph, modifier = Modifier.padding(top = 1f.gridUnitsAsDp()))
                    }
                }
                LightBottomBar(
                    items = listOf(
                        LightBarButton.Text(
                            text = if (state.busy) "…" else "SIGN IN",
                            onClick = { viewModel.submit { goBack() } },
                        ),
                    ),
                )
            }
        }
    }
}