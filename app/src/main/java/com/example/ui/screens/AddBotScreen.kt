package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.FleckyOutlinedField
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SectionLabel
import com.example.ui.components.fleckyTextFieldColors
import com.example.ui.theme.FleckyTheme

@Composable
fun AddBotScreen(
    onRandomUsername: () -> String,
    onCreateAndLaunch: (
        botName: String,
        username: String,
        password: String,
        host: String,
        port: Int,
        mcVersion: String,
        autoFarm: Boolean,
        showChatInLog: Boolean,
        autoStartOnOpen: Boolean,
    ) -> Unit,
) {
    val colors = FleckyTheme.colors
    var botName by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var host by rememberSaveable { mutableStateOf("bananasmp.net") }
    var portText by rememberSaveable { mutableStateOf("25565") }
    val versions = listOf("1.21.4", "1.21.1", "1.20.6", "1.20.4", "1.19.4")
    var selectedVersion by rememberSaveable { mutableStateOf(versions.first()) }
    var versionMenuExpanded by rememberSaveable { mutableStateOf(false) }

    var autoFarm by rememberSaveable { mutableStateOf(true) }
    var showChatInLog by rememberSaveable { mutableStateOf(true) }
    var autoStartOnOpen by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionLabel(text = stringResource(R.string.add_bot_header))

        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "Bot Identity",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(10.dp))

            FleckyOutlinedField(
                value = botName,
                onValueChange = { botName = it },
                label = "Bot name",
                placeholder = ".skelly_farm",
                modifier = Modifier.testTag("add_bot_name_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FleckyOutlinedField(
                    value = username,
                    onValueChange = { username = it },
                    label = "Minecraft username",
                    placeholder = "PlayerName123",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_bot_username_input"),
                )
                Surface(
                    onClick = { username = onRandomUsername() },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.pillBg,
                    border = BorderStroke(1.dp, colors.electricPurple.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .height(56.dp)
                        .padding(top = 4.dp)
                        .testTag("random_username_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = "Random username",
                            tint = colors.softLavender,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Random",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Account password", style = MaterialTheme.typography.bodyMedium) },
                placeholder = { Text("Optional cracked/session pass", style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                colors = fleckyTextFieldColors(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle password visibility",
                            tint = colors.textSecondary,
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_bot_password_input"),
            )
        }

        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "Server Connection",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FleckyOutlinedField(
                    value = host,
                    onValueChange = { host = it },
                    label = "Server host",
                    placeholder = "bananasmp.net",
                    modifier = Modifier
                        .weight(1.6f)
                        .testTag("add_bot_host_input"),
                )
                FleckyOutlinedField(
                    value = portText,
                    onValueChange = { portText = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = "Port",
                    placeholder = "25565",
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("add_bot_port_input"),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Minecraft Version Dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { versionMenuExpanded = true },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.terminalBg,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mc_version_dropdown"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Minecraft version",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Java Edition $selectedVersion",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Select version",
                            tint = colors.softLavender,
                        )
                    }
                }

                DropdownMenu(
                    expanded = versionMenuExpanded,
                    onDismissRequest = { versionMenuExpanded = false },
                ) {
                    versions.forEach { ver ->
                        DropdownMenuItem(
                            text = { Text("Minecraft $ver") },
                            onClick = {
                                selectedVersion = ver
                                versionMenuExpanded = false
                            },
                        )
                    }
                }
            }
        }

        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "Automation Options",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            PurpleCheckboxRow(
                label = "Farm bones automatically",
                checked = autoFarm,
                onCheckedChange = { autoFarm = it },
                tag = "checkbox_auto_farm",
            )
            PurpleCheckboxRow(
                label = "Show chat in the log",
                checked = showChatInLog,
                onCheckedChange = { showChatInLog = it },
                tag = "checkbox_show_chat",
            )
            PurpleCheckboxRow(
                label = "Start this bot when the app opens",
                checked = autoStartOnOpen,
                onCheckedChange = { autoStartOnOpen = it },
                tag = "checkbox_auto_start",
            )
        }

        PurpleGradientButton(
            text = stringResource(R.string.btn_add_launch_bot),
            onClick = {
                onCreateAndLaunch(
                    botName,
                    username,
                    password,
                    host,
                    portText.toIntOrNull() ?: 25565,
                    selectedVersion,
                    autoFarm,
                    showChatInLog,
                    autoStartOnOpen,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("create_launch_bot_button"),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            },
        )

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun PurpleCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    val colors = FleckyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = colors.electricPurple,
                uncheckedColor = colors.borderBright,
                checkmarkColor = colors.textPrimary,
            ),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
        )
    }
}
