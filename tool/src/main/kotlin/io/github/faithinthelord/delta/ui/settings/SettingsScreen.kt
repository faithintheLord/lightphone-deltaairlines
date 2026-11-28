package io.github.faithinthelord.delta.ui.settings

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
import com.thelightphone.sdk.textentry.LightTextEditResult
import com.thelightphone.sdk.ui.LightTextField
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp

class SettingsScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, SettingsViewModel>(sealedActivity) {

    override val viewModelClass = SettingsViewModel::class.java
    override fun createViewModel() = SettingsViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.uiState.collectAsState()

        LightTheme(colors = themeColors) {
            Column(Modifier.fillMaxSize().background(LightThemeTokens.colors.background)) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Settings"),
                )
                LightScrollView(Modifier.weight(1f).padding(horizontal = 1f.gridUnitsAsDp())) {
                    LightText(
                        "This tool is not affiliated with Delta Air Lines. Trip data leaves the device only when you set an API base URL.",
                        LightTextVariant.Detail,
                        lighten = true,
                    )
                    LightTextField(
                        label = "API base (optional)",
                        value = state.apiBase.ifBlank { "Blank = demo backend" },
                        placeholder = "https://…",
                        onClick = {
                            editText(title = "API base", text = state.apiBase, singleLine = true) { result ->
                                if (result is LightTextEditResult.Submitted) viewModel.setApiBase(result.text)
                            }
                        },
                        modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                    )
                    state.error?.let {
                        LightText(
                            it,
                            LightTextVariant.Paragraph,
                            modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                        )
                    }
                    if (state.signedIn) {
                        LightText(
                            "SIGN OUT",
                            LightTextVariant.Copy,
                            modifier = Modifier
                                .padding(top = 1.5f.gridUnitsAsDp())
                                .clickable { viewModel.signOut() },
                        )
                    }
                }
            }
        }
    }
}