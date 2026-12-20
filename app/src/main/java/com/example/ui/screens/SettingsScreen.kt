package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppSettingsEntity
import com.example.ui.components.AmbientPurpleCanvas
import com.example.ui.components.FunPayLogoMark
import com.example.ui.components.GlassCard
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DebitRose
import com.example.ui.theme.NeonViolet
import com.example.util.AppStrings

@Composable
fun SettingsScreen(
    settings: AppSettingsEntity,
    strings: AppStrings,
    onBack: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onResetAllDemoData: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientPurpleCanvas()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("settings_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SettingSwitchRow(
                        icon = Icons.Rounded.DarkMode,
                        title = strings.darkMode,
                        subtitle = "Obsidian electric purple dark theme",
                        checked = settings.darkMode,
                        testTag = "setting_dark_mode_switch",
                        onCheckedChange = onToggleDarkMode
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        icon = Icons.Rounded.VolumeUp,
                        title = strings.soundEffects,
                        subtitle = "Play offline chimes on demo actions",
                        checked = settings.soundEffectsEnabled,
                        testTag = "setting_sound_switch",
                        onCheckedChange = onToggleSound
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        icon = Icons.Rounded.Notifications,
                        title = strings.notifications,
                        subtitle = "Show in-app simulated payment alerts",
                        checked = settings.notificationsEnabled,
                        testTag = "setting_notifications_switch",
                        onCheckedChange = onToggleNotifications
                    )
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = NeonViolet)
                        Text(strings.language, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("EN" to "English", "HI" to "हिन्दी", "ES" to "Español").forEach { (code, label) ->
                            FilterChip(
                                selected = settings.languageCode == code,
                                onClick = { onSelectLanguage(code) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lang_chip_$code")
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SettingActionRow(
                        icon = Icons.Rounded.Info,
                        title = strings.aboutFunPay,
                        subtitle = "Version 1.0 • 100% Free • Offline",
                        tint = NeonViolet,
                        testTag = "setting_about_button",
                        onClick = { showAboutDialog = true }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingActionRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = strings.privacyPolicy,
                        subtitle = "No banks, UPI PINs, OTPs, or tracking",
                        tint = CrownGold,
                        testTag = "setting_privacy_button",
                        onClick = { showPrivacyDialog = true }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingActionRow(
                        icon = Icons.Rounded.RestartAlt,
                        title = strings.resetDemoData,
                        subtitle = "Restore starter balance, history, offers & profile",
                        tint = DebitRose,
                        testTag = "setting_reset_all_button",
                        onClick = { showResetDialog = true }
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Demo Data?") },
            text = { Text("This resets your wallet, history, coupons, profile, and settings back to FunPay defaults.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllDemoData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DebitRose),
                    modifier = Modifier.testTag("confirm_reset_all_button")
                ) { Text("Reset Everything") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FunPayLogoMark(size = 36.dp, glowIntensity = 0.4f)
                    Text("About FUNPAY")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.about_summary))
                    Text("Tagline: Pay • Send • Enjoy\nPricing: 100% Free Forever\nMode: Fully Offline Room Database", color = NeonViolet)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy") },
            text = { Text(stringResource(R.string.privacy_summary)) },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Got It") }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = NeonViolet, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = tint)
    }
}
