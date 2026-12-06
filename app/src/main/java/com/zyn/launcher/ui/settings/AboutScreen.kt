package com.zyn.launcher.ui.settings

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.zyn.launcher.R
import com.zyn.launcher.ui.onboarding.AppLogo

private const val CREDITS_WHATSAPP_URL = "https://wa.me/5598981564948"
private const val CREDITS_WHATSAPP_NUMBER = "+55 98 98156-4948"
private const val CREDITS_GITHUB_URL = "https://github.com/sharkzzkk"
private const val CREDITS_GITHUB_USER = "sharkzzkk"

/** About: the launcher's credits (Shark) with links to his WhatsApp and GitHub, opened in the apps that handle them. */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    fun open(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    SettingsPage(title = stringResource(R.string.row_about), onBack = onBack) {
        item {
            SettingsCard {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AppLogo(size = 84.dp)
                    Spacer(Modifier.height(14.dp))
                    Text(stringResource(R.string.app_name), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.about_credits),
                        color = SettingsStyle.SecondaryText,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        item { SectionGap() }
        item {
            SettingsCard {
                NavRow(
                    Icons.Rounded.Phone,
                    stringResource(R.string.about_whatsapp),
                    onClick = { open(CREDITS_WHATSAPP_URL) },
                    value = CREDITS_WHATSAPP_NUMBER,
                    tileColor = SettingsStyle.Tile.Green,
                )
                NavRow(
                    Icons.Rounded.Code,
                    stringResource(R.string.about_github),
                    onClick = { open(CREDITS_GITHUB_URL) },
                    value = CREDITS_GITHUB_USER,
                    tileColor = SettingsStyle.Tile.Indigo,
                )
            }
        }
    }
}
