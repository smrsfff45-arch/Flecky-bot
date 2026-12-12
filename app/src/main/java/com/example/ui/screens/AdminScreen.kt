package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AdminPermission
import com.example.model.Dimension
import com.example.model.DurationUnit
import com.example.ui.components.FleckyOutlinedField
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SectionLabel
import com.example.ui.theme.FleckyTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.FleckyUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    uiState: FleckyUiState,
    onUnlockAdmin: (String) -> Unit,
    onLockAdmin: () -> Unit,
    onForceStartAll: () -> Unit,
    onEmergencyStopAll: () -> Unit,
    onInjectResources: () -> Unit,
    onBroadcast: (String) -> Unit,
    onToggleBypassLock: (Boolean) -> Unit,
    onGenerateCustomKey: (String, DurationUnit, String) -> Unit,
    onRevokeKey: (String) -> Unit,
    onRotateBotCode: (String) -> Unit,
    onGenerateStandaloneCode: () -> Unit,
    onApplyCoordinates: (String, Int, Int, Int, Dimension) -> Unit,
    onRandomizeCoordinates: (String) -> Unit,
    onAddUser: (String) -> Unit,
    onToggleUserAdmin: (String) -> Unit,
    onToggleUserPermission: (String, AdminPermission) -> Unit,
    onToast: (String) -> Unit,
) {
    val colors = FleckyTheme.colors
    val context = LocalContext.current

    var adminPasscode by rememberSaveable { mutableStateOf("") }
    var broadcastMsg by rememberSaveable { mutableStateOf("") }

    // Custom Duration Key Generator state
    var durationAmount by rememberSaveable { mutableStateOf("30") }
    var durationUnitName by rememberSaveable { mutableStateOf(DurationUnit.DAYS.name) }
    val selectedUnit = DurationUnit.valueOf(durationUnitName)
    val deviceLimits = listOf("1 Device", "3 Devices", "5 Devices", "Unlimited")
    var selectedDeviceLimit by rememberSaveable { mutableStateOf("3 Devices") }

    // Coordinates Manager state
    var coordBotId by rememberSaveable { mutableStateOf(uiState.activeBotId) }
    val coordBot = uiState.bots.firstOrNull { it.id == coordBotId } ?: uiState.activeBot
    var coordX by rememberSaveable { mutableStateOf(coordBot.coordinates.x.toString()) }
    var coordY by rememberSaveable { mutableStateOf(coordBot.coordinates.y.toString()) }
    var coordZ by rememberSaveable { mutableStateOf(coordBot.coordinates.z.toString()) }
    var coordDimName by rememberSaveable { mutableStateOf(coordBot.coordinates.dimension.name) }

    LaunchedEffect(coordBot.id, coordBot.coordinates) {
        coordX = coordBot.coordinates.x.toString()
        coordY = coordBot.coordinates.y.toString()
        coordZ = coordBot.coordinates.z.toString()
        coordDimName = coordBot.coordinates.dimension.name
    }

    var newUserText by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = colors.electricPurple,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                SectionLabel(text = stringResource(R.string.admin_panel_header))
            }
            if (uiState.adminUnlocked) {
                TextButton(
                    onClick = onLockAdmin,
                    modifier = Modifier.testTag("lock_admin_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.softLavender,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lock Panel", color = colors.softLavender)
                }
            }
        }

        if (!uiState.adminUnlocked) {
            ObsidianCard(
                withTopRightGlow = true,
                borderColor = colors.borderBright,
                contentPadding = PaddingValues(18.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = colors.electricPurple,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Master Admin Access Required",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enter the FleckyLabs Master Admin Key to manage license keys, bot codes, coordinates, and operator permissions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                FleckyOutlinedField(
                    value = adminPasscode,
                    onValueChange = { adminPasscode = it },
                    label = "Master Admin Key",
                    placeholder = "FLECKY-ADMIN-2026",
                    modifier = Modifier.testTag("admin_passcode_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { adminPasscode = "FLECKY-ADMIN-2026" },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.borderBright),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("fill_admin_key_button"),
                    ) {
                        Text("Fill Key", color = colors.softLavender)
                    }
                    PurpleGradientButton(
                        text = "Unlock Admin",
                        onClick = { onUnlockAdmin(adminPasscode) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("unlock_admin_button"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                    )
                }
            }
            return@Column
        }

        // 1. Global Bot & Economy Overrides
        ObsidianCard(
            withTopRightGlow = true,
            borderColor = colors.borderBright,
            contentPadding = PaddingValues(16.dp),
        ) {
            Text(
                text = "Global Bot & Economy Overrides",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PurpleGradientButton(
                    text = "Force Start All",
                    onClick = onForceStartAll,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_force_start_all"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(17.dp),
                        )
                    },
                )
                Button(
                    onClick = onEmergencyStopAll,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.stopSurface,
                        contentColor = colors.stopText,
                    ),
                    border = BorderStroke(1.dp, colors.stopBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_emergency_stop"),
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop All", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onInjectResources,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.electricPurple.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.pillBg,
                    contentColor = colors.textPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("admin_inject_resources"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = colors.softLavender,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Inject +10,000 Bones & +$50.0K Balance",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bypass License Lock",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Allow bots to farm without active key",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                Switch(
                    checked = uiState.licenseState.bypassLock,
                    onCheckedChange = onToggleBypassLock,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.textPrimary,
                        checkedTrackColor = colors.electricPurple,
                        uncheckedTrackColor = colors.cardElevated,
                    ),
                    modifier = Modifier.testTag("admin_bypass_switch"),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FleckyOutlinedField(
                    value = broadcastMsg,
                    onValueChange = { broadcastMsg = it },
                    placeholder = "Global console broadcast...",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_broadcast_input"),
                )
                PurpleGradientButton(
                    text = "Send",
                    onClick = {
                        if (broadcastMsg.isNotBlank()) {
                            onBroadcast(broadcastMsg)
                            broadcastMsg = ""
                        }
                    },
                    modifier = Modifier
                        .width(96.dp)
                        .testTag("admin_broadcast_button"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            }
        }

        // 2. License Key Generator (Custom Duration)
        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = null,
                    tint = colors.electricPurple,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "License Key Generator (Custom Duration)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Preset & Custom Duration Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selectedUnit != DurationUnit.LIFETIME) {
                    FleckyOutlinedField(
                        value = durationAmount,
                        onValueChange = { durationAmount = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = "Duration",
                        placeholder = "30",
                        modifier = Modifier
                            .width(105.dp)
                            .testTag("custom_duration_value"),
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    DurationUnit.entries.forEach { unit ->
                        val active = unit == selectedUnit
                        Surface(
                            onClick = { durationUnitName = unit.name },
                            shape = RoundedCornerShape(50),
                            color = if (active) colors.farmingPillBg else colors.terminalBg,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.electricPurple else colors.border,
                            ),
                            modifier = Modifier.testTag("duration_unit_${unit.name.lowercase()}"),
                        ) {
                            Text(
                                text = unit.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) colors.textPrimary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Device Limits
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                deviceLimits.forEach { limit ->
                    val active = limit == selectedDeviceLimit
                    Surface(
                        onClick = { selectedDeviceLimit = limit },
                        shape = RoundedCornerShape(50),
                        color = if (active) colors.pillBg else colors.terminalBg,
                        border = BorderStroke(1.dp, if (active) colors.softLavender else colors.border),
                    ) {
                        Text(
                            text = limit,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) colors.textPrimary else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val previewLabel = if (selectedUnit == DurationUnit.LIFETIME) {
                "Lifetime"
            } else {
                val qty = durationAmount.toIntOrNull()?.coerceIn(1, 9999) ?: 30
                "$qty ${if (qty == 1) selectedUnit.label.dropLast(1) else selectedUnit.label}"
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.terminalBg,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Preview: FL-XXXX-XXXX-XXXX-XXXX • $previewLabel • $selectedDeviceLimit",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = colors.softLavender,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            PurpleGradientButton(
                text = "Generate Custom Key",
                onClick = { onGenerateCustomKey(durationAmount, selectedUnit, selectedDeviceLimit) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_custom_key_button"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Issued Keys List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.issuedKeys.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.terminalBg,
                        border = BorderStroke(
                            1.dp,
                            if (entry.revoked) colors.stopBorder else colors.border,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.key,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    textDecoration = if (entry.revoked) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (entry.revoked) colors.textDim else colors.textPrimary,
                                )
                                Text(
                                    text = "${entry.durationLabel} • ${entry.deviceLimit} • ${if (entry.revoked) "REVOKED" else entry.createdAt}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 11.sp,
                                    color = if (entry.revoked) colors.stopText else colors.textSecondary,
                                )
                            }
                            IconButton(
                                onClick = {
                                    copyText(context, "FleckyBot License Key", entry.key)
                                    onToast("Key copied.")
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy key",
                                    tint = colors.softLavender,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            TextButton(onClick = { onRevokeKey(entry.key) }) {
                                Text(
                                    text = if (entry.revoked) "Restore" else "Revoke",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (entry.revoked) colors.softLavender else colors.stopText,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Bot Codes Inspector & Generator
        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = null,
                        tint = colors.electricPurple,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bot Codes",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                }
                OutlinedButton(
                    onClick = onGenerateStandaloneCode,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, colors.electricPurple.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("generate_bot_code_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.softLavender, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Code", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.bots.forEach { bot ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.terminalBg,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bot.botName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = bot.botCode,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.softLavender,
                                )
                            }
                            IconButton(
                                onClick = {
                                    copyText(context, "Bot Code", bot.botCode)
                                    onToast("Bot code copied.")
                                },
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy bot code", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onRotateBotCode(bot.id) },
                                modifier = Modifier.testTag("rotate_code_${bot.id}"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Rotate code", tint = colors.softLavender, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                uiState.standaloneBotCodes.take(3).forEach { code ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.cardElevated,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Unassigned • $code",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                            )
                            IconButton(
                                onClick = {
                                    copyText(context, "Bot Code", code)
                                    onToast("Bot code copied.")
                                },
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy standalone code", tint = colors.softLavender, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // 4. Bot Coordinates Manager
        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = colors.electricPurple,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Bot Coordinates Manager",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.bots.forEach { bot ->
                    val selected = bot.id == coordBot.id
                    Surface(
                        onClick = { coordBotId = bot.id },
                        shape = RoundedCornerShape(50),
                        color = if (selected) colors.farmingPillBg else colors.terminalBg,
                        border = BorderStroke(1.dp, if (selected) colors.electricPurple else colors.border),
                    ) {
                        Text(
                            text = bot.botName,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.textPrimary else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FleckyOutlinedField(
                    value = coordX,
                    onValueChange = { coordX = it.filter { ch -> ch.isDigit() || ch == '-' }.take(6) },
                    label = "X",
                    placeholder = "0",
                    modifier = Modifier.weight(1f),
                )
                FleckyOutlinedField(
                    value = coordY,
                    onValueChange = { coordY = it.filter { ch -> ch.isDigit() || ch == '-' }.take(4) },
                    label = "Y",
                    placeholder = "64",
                    modifier = Modifier.weight(1f),
                )
                FleckyOutlinedField(
                    value = coordZ,
                    onValueChange = { coordZ = it.filter { ch -> ch.isDigit() || ch == '-' }.take(6) },
                    label = "Z",
                    placeholder = "0",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Dimension.entries.forEach { dim ->
                    val active = dim.name == coordDimName
                    Surface(
                        onClick = { coordDimName = dim.name },
                        shape = RoundedCornerShape(50),
                        color = if (active) colors.pillBg else colors.terminalBg,
                        border = BorderStroke(1.dp, if (active) colors.softLavender else colors.border),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = dim.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) colors.textPrimary else colors.textSecondary,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onRandomizeCoordinates(coordBot.id) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.borderBright),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_random_coords_button"),
                ) {
                    Icon(Icons.Rounded.Casino, contentDescription = null, tint = colors.softLavender, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Random", color = colors.textPrimary)
                }
                PurpleGradientButton(
                    text = "Apply Coords",
                    onClick = {
                        onApplyCoordinates(
                            coordBot.id,
                            coordX.toIntOrNull() ?: coordBot.coordinates.x,
                            coordY.toIntOrNull() ?: coordBot.coordinates.y,
                            coordZ.toIntOrNull() ?: coordBot.coordinates.z,
                            Dimension.valueOf(coordDimName),
                        )
                    },
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("admin_apply_coords_button"),
                )
            }
        }

        // 5. User & Role Permission Matrix
        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "User & Role Permission Matrix",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FleckyOutlinedField(
                    value = newUserText,
                    onValueChange = { newUserText = it },
                    placeholder = "Add operator username...",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_add_user_input"),
                )
                PurpleGradientButton(
                    text = "Add",
                    onClick = {
                        if (newUserText.isNotBlank()) {
                            onAddUser(newUserText)
                            newUserText = ""
                        }
                    },
                    modifier = Modifier
                        .width(86.dp)
                        .testTag("admin_add_user_button"),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.adminUsers.forEach { user ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.terminalBg,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "@${user.username}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                )
                                Surface(
                                    onClick = { onToggleUserAdmin(user.id) },
                                    shape = RoundedCornerShape(50),
                                    color = if (user.isAdmin) colors.farmingPillBg else colors.cardElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (user.isAdmin) colors.electricPurple else colors.border,
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Text(
                                        text = if (user.isAdmin) "Admin: ON" else "Admin: OFF",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (user.isAdmin) colors.softLavender else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AdminPermission.entries.forEach { perm ->
                                    val granted = perm in user.permissions
                                    Surface(
                                        onClick = { onToggleUserPermission(user.id, perm) },
                                        shape = RoundedCornerShape(50),
                                        color = if (granted) colors.pillBg else colors.cardBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (granted) colors.softLavender.copy(alpha = 0.7f) else colors.border,
                                        ),
                                    ) {
                                        Text(
                                            text = perm.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (granted) colors.textPrimary else colors.textDim,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}
