package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AdvancedSettings
import com.example.ui.components.FleckyOutlinedField
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SectionLabel
import com.example.ui.theme.FleckyTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.FleckyUiState

@Composable
fun SettingsScreen(
    uiState: FleckyUiState,
    onActivateKey: (String) -> Unit,
    onDeactivateKey: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onUpdateAdvanced: (AdvancedSettings) -> Unit,
    onResetDemoData: () -> Unit,
    buildShareSummary: () -> String,
    onToast: (String) -> Unit,
) {
    val colors = FleckyTheme.colors
    val context = LocalContext.current
    var keyInput by rememberSaveable { mutableStateOf(uiState.licenseState.activeKey) }
    var advancedExpanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionLabel(text = stringResource(R.string.settings_header))

        // FleckyLabs Activation Card
        ObsidianCard(
            withTopRightGlow = true,
            borderColor = colors.borderBright,
            contentPadding = PaddingValues(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FleckyLabs",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.softLavender,
                    )
                    Text(
                        text = "Activate FleckyBot",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (uiState.licenseState.isActivated) colors.farmingPillBg else colors.stopSurface,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.licenseState.isActivated) colors.electricPurple else colors.stopBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = if (uiState.licenseState.isActivated) colors.softLavender else colors.stopText,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = uiState.licenseState.planTitle,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.licenseState.isActivated) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.terminalBg,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Active License • ${uiState.licenseState.remainingLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = uiState.licenseState.activeKey,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = colors.softLavender,
                            )
                        }
                        TextButton(onClick = onDeactivateKey) {
                            Text("Clear", color = colors.stopText)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            FleckyOutlinedField(
                value = keyInput,
                onValueChange = { keyInput = it },
                label = "License Key",
                placeholder = "FL-XXXX-XXXX-XXXX-XXXX",
                modifier = Modifier.testTag("license_key_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { keyInput = "FL-9942-FLECKY-2026-PROX" },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.borderBright),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("fill_demo_key_button"),
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = colors.softLavender, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Demo Key", color = colors.textPrimary)
                }

                PurpleGradientButton(
                    text = "Activate",
                    onClick = { onActivateKey(keyInput) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("activate_license_button"),
                )
            }
        }

        // Open Admin Shortcut Card
        ObsidianCard(
            modifier = Modifier
                .clickable(onClick = onOpenAdminPanel)
                .testTag("settings_open_admin_card"),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.farmingPillBg,
                        border = BorderStroke(1.dp, colors.electricPurple.copy(alpha = 0.5f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = colors.softLavender,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Open Admin Panel",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = if (uiState.adminUnlocked) "Unlocked • Keys, Codes, Coords & Roles" else "Locked • Tap to unlock",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = "Open Admin",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Share Bot Profile & Server Details Card
        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "Share Bot Config",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Copy or share ${uiState.activeBot.botName}'s server host, bot code, and coordinates.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        copyText(context, "FleckyBot Config", buildShareSummary())
                        onToast("Profile copied to clipboard.")
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.borderBright),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_profile_button"),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = colors.softLavender, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy", color = colors.textPrimary)
                }

                PurpleGradientButton(
                    text = "Share Profile",
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, buildShareSummary())
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share FleckyBot Profile"))
                    },
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("share_profile_button"),
                    leadingIcon = {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(17.dp))
                    },
                )
            }
        }

        // Expandable Advanced Drawer
        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { advancedExpanded = !advancedExpanded }
                    .testTag("advanced_drawer_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Advanced",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Reconnect, Anti-AFK, Packet Delay (${uiState.advancedSettings.packetDelayMs}ms)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                Icon(
                    imageVector = if (advancedExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Toggle Advanced",
                    tint = colors.softLavender,
                )
            }

            AnimatedVisibility(visible = advancedExpanded) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AdvancedSwitchRow(
                        title = "Auto-Reconnect",
                        subtitle = "Reconnect automatically if kicked from SMP",
                        checked = uiState.advancedSettings.autoReconnect,
                        onCheckedChange = {
                            onUpdateAdvanced(uiState.advancedSettings.copy(autoReconnect = it))
                        },
                    )
                    AdvancedSwitchRow(
                        title = "Anti-AFK Micro-Steps",
                        subtitle = "Subtle movement ticks while farming spawners",
                        checked = uiState.advancedSettings.antiAfkMovement,
                        onCheckedChange = {
                            onUpdateAdvanced(uiState.advancedSettings.copy(antiAfkMovement = it))
                        },
                    )
                    AdvancedSwitchRow(
                        title = "Low-Latency Packet Mode",
                        subtitle = "Prioritize bone pickup & hopper sync",
                        checked = uiState.advancedSettings.lowLatencyMode,
                        onCheckedChange = {
                            onUpdateAdvanced(uiState.advancedSettings.copy(lowLatencyMode = it))
                        },
                    )

                    Column {
                        Text(
                            text = "Packet Delay: ${uiState.advancedSettings.packetDelayMs} ms",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                        )
                        Slider(
                            value = uiState.advancedSettings.packetDelayMs.toFloat(),
                            onValueChange = {
                                onUpdateAdvanced(uiState.advancedSettings.copy(packetDelayMs = it.toInt()))
                            },
                            valueRange = 50f..500f,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.electricPurple,
                                activeTrackColor = colors.electricPurple,
                                inactiveTrackColor = colors.border,
                            ),
                        )
                    }

                    OutlinedButton(
                        onClick = onResetDemoData,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.stopBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.stopSurface,
                            contentColor = colors.stopText,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("reset_demo_data_button"),
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Demo Data")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun AdvancedSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = FleckyTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.textPrimary,
                checkedTrackColor = colors.electricPurple,
                uncheckedTrackColor = colors.cardElevated,
            ),
        )
    }
}
