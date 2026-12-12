package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LogLevel
import com.example.ui.components.BotStatusPill
import com.example.ui.components.FleckyOutlinedField
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SectionLabel
import com.example.ui.theme.FleckyTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.FleckyUiState

@Composable
fun ConsoleScreen(
    uiState: FleckyUiState,
    onQuickCommand: (String) -> Unit,
    onSendCommand: (String) -> Unit,
    onClearConsole: () -> Unit,
) {
    val colors = FleckyTheme.colors
    var commandText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val bot = uiState.activeBot

    LaunchedEffect(uiState.logs.size) {
        if (uiState.logs.isNotEmpty()) {
            listState.animateScrollToItem(uiState.logs.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Console Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = colors.electricPurple,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    SectionLabel(text = stringResource(R.string.console_header))
                    Text(
                        text = "${bot.botName} • ${bot.coordinates.formatted()}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = colors.textSecondary,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                BotStatusPill(status = bot.status)
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onClearConsole,
                    modifier = Modifier.testTag("clear_console_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear console",
                        tint = colors.textSecondary,
                    )
                }
            }
        }

        // Terminal Stream Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.terminalBg)
                .padding(1.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.terminalBg,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (uiState.logs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No console logs yet. Tap a command below.",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textDim,
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(uiState.logs, key = { it.id }) { entry ->
                            val lineColor = when (entry.level) {
                                LogLevel.INFO -> colors.textPrimary
                                LogLevel.FARM -> colors.softLavender
                                LogLevel.CHAT -> colors.textSecondary
                                LogLevel.CMD -> colors.electricPurple
                                LogLevel.WARN -> colors.stopText
                                LogLevel.ADMIN -> colors.amberWarning
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "[${entry.timestamp}] ",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.textDim,
                                )
                                Text(
                                    text = entry.message,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = lineColor,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Command Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val quickCommands = listOf("Farm", "Pause", "Balance", "RTP", "Position")
            quickCommands.forEach { cmd ->
                Surface(
                    onClick = { onQuickCommand(cmd) },
                    shape = RoundedCornerShape(50),
                    color = colors.pillBg,
                    border = BorderStroke(1.dp, colors.borderBright),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quick_cmd_${cmd.lowercase()}"),
                ) {
                    Text(
                        text = cmd,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }

        // Command Input + Send Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FleckyOutlinedField(
                value = commandText,
                onValueChange = { commandText = it },
                placeholder = stringResource(R.string.console_hint),
                modifier = Modifier
                    .weight(1f)
                    .testTag("console_command_input"),
            )
            PurpleGradientButton(
                text = stringResource(R.string.btn_send),
                onClick = {
                    if (commandText.isNotBlank()) {
                        onSendCommand(commandText)
                        commandText = ""
                    }
                },
                modifier = Modifier
                    .width(96.dp)
                    .testTag("console_send_button"),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )
        }
    }
}
