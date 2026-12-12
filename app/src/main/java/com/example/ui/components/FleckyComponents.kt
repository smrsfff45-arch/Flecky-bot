package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BotStatus
import com.example.model.BotTab
import com.example.ui.theme.FleckyTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun FleckyTopBar(
    adminUnlocked: Boolean,
    onAdminBadgeClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val colors = FleckyTheme.colors
    Surface(
        color = colors.voidBlack.copy(alpha = 0.94f),
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Purple Gradient "F" Badge
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.electricPurple, colors.deepPurple),
                            ),
                        )
                        .border(1.dp, colors.softLavender.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "F",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = colors.textPrimary,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.brand_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // ADMIN status badge
                Surface(
                    onClick = onAdminBadgeClick,
                    shape = RoundedCornerShape(50),
                    color = if (adminUnlocked) colors.farmingPillBg else colors.cardElevated,
                    border = BorderStroke(
                        1.dp,
                        if (adminUnlocked) colors.electricPurple.copy(alpha = 0.7f) else colors.border,
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("header_admin_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (adminUnlocked) Icons.Rounded.Shield else Icons.Rounded.Lock,
                            contentDescription = "Admin status",
                            tint = if (adminUnlocked) colors.softLavender else colors.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (adminUnlocked) stringResource(R.string.badge_admin_unlocked) else stringResource(R.string.badge_admin_locked),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (adminUnlocked) colors.textPrimary else colors.textSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("header_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Open Settings",
                        tint = colors.textPrimary,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.border),
            )
        }
    }
}

@Composable
fun FleckyBottomNavBar(
    currentTab: BotTab,
    onSelectTab: (BotTab) -> Unit,
) {
    val colors = FleckyTheme.colors
    Surface(
        color = colors.cardBg,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.border),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BotTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val icon = when (tab) {
                        BotTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                        BotTab.CONSOLE -> if (selected) Icons.Rounded.Terminal else Icons.Outlined.Terminal
                        BotTab.ADD_BOT -> if (selected) Icons.Rounded.AddCircle else Icons.Outlined.AddCircleOutline
                        BotTab.ADMIN -> if (selected) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
                        BotTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab) }
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 6.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) colors.electricPurple.copy(alpha = 0.22f)
                                    else Color.Transparent,
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = if (selected) colors.softLavender else colors.textSecondary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 10.sp,
                            color = if (selected) colors.textPrimary else colors.textSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ObsidianCard(
    modifier: Modifier = Modifier,
    withTopRightGlow: Boolean = false,
    borderColor: Color = FleckyTheme.colors.border,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = FleckyTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.cardBg)
            .then(
                if (withTopRightGlow) {
                    Modifier.drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(colors.glowPurple, Color.Transparent),
                                center = Offset(size.width * 0.92f, size.height * 0.08f),
                                radius = size.maxDimension * 0.72f,
                            ),
                            center = Offset(size.width * 0.92f, size.height * 0.08f),
                            radius = size.maxDimension * 0.72f,
                        )
                    }
                } else {
                    Modifier
                },
            )
            .border(1.dp, borderColor, shape)
            .padding(contentPadding),
    ) {
        Column(content = content)
    }
}

@Composable
fun PurpleGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
) {
    val colors = FleckyTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = colors.textPrimary,
            disabledContainerColor = colors.cardElevated,
            disabledContentColor = colors.textDim,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.height(48.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(shape)
                .background(
                    if (enabled) {
                        Brush.horizontalGradient(
                            colors = listOf(colors.electricPurple, colors.deepPurple),
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(colors.cardElevated, colors.cardElevated),
                        )
                    },
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) colors.textPrimary else colors.textDim,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun BotStatusPill(status: BotStatus) {
    val colors = FleckyTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    val (bg, border, textColor, dotColor) = when (status) {
        BotStatus.FARMING -> QuadColor(
            colors.farmingPillBg,
            colors.electricPurple.copy(alpha = 0.65f),
            colors.softLavender,
            colors.electricPurple.copy(alpha = pulseAlpha),
        )
        BotStatus.CONNECTING -> QuadColor(
            colors.amberSurface,
            colors.amberWarning.copy(alpha = 0.5f),
            colors.amberWarning,
            colors.amberWarning.copy(alpha = pulseAlpha),
        )
        BotStatus.PAUSED -> QuadColor(
            colors.cardElevated,
            colors.borderBright,
            colors.textSecondary,
            colors.textSecondary,
        )
        BotStatus.STOPPED -> QuadColor(
            colors.stopSurface,
            colors.stopBorder,
            colors.stopText,
            colors.stopText,
        )
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = status.label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = textColor,
            )
        }
    }
}

private data class QuadColor(
    val bg: Color,
    val border: Color,
    val text: Color,
    val dot: Color,
)

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val colors = FleckyTheme.colors
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = colors.textSecondary,
        letterSpacing = 1.2.sp,
        modifier = modifier,
    )
}

@Composable
fun fleckyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = FleckyTheme.colors.textPrimary,
    unfocusedTextColor = FleckyTheme.colors.textPrimary,
    focusedContainerColor = FleckyTheme.colors.terminalBg,
    unfocusedContainerColor = FleckyTheme.colors.terminalBg,
    focusedBorderColor = FleckyTheme.colors.electricPurple,
    unfocusedBorderColor = FleckyTheme.colors.border,
    cursorColor = FleckyTheme.colors.electricPurple,
    focusedLabelColor = FleckyTheme.colors.softLavender,
    unfocusedLabelColor = FleckyTheme.colors.textSecondary,
    focusedPlaceholderColor = FleckyTheme.colors.textDim,
    unfocusedPlaceholderColor = FleckyTheme.colors.textDim,
)

@Composable
fun FleckyOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    singleLine: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = if (label != null) {
            { Text(label, style = MaterialTheme.typography.bodyMedium) }
        } else null,
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        colors = fleckyTextFieldColors(),
        trailingIcon = trailingIcon,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun FloatingToastBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FleckyTheme.colors
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically { -it / 2 },
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = colors.cardElevated,
            border = BorderStroke(1.dp, colors.electricPurple.copy(alpha = 0.8f)),
            shadowElevation = 10.dp,
            modifier = Modifier
                .clickable(onClick = onDismiss)
                .testTag("floating_toast"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = colors.softLavender,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary,
                )
            }
        }
    }
}

@Composable
fun HowToUseDialog(onDismiss: () -> Unit) {
    val colors = FleckyTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardElevated,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "How to use FleckyBot",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = colors.textSecondary,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GuideStep("1. Home & Bot Switcher", "Tap Start bot to begin live bone farming on your selected bot. Switch profiles anytime in YOUR BOTS.")
                GuideStep("2. Live Console", "Monitor real-time Lifesteal SMP logs or tap Farm, Pause, Balance, RTP, and Position for instant commands.")
                GuideStep("3. Coordinates & Add Bot", "Track X, Y, Z coordinates or create new bots with custom MC versions and auto-generated FL-BOT codes.")
                GuideStep("4. Admin & FleckyLabs Key", "Unlock Admin (FLECKY-ADMIN-2026) to generate custom-duration FL-XXXX keys, rotate bot codes, and manage permissions.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = colors.softLavender, fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
private fun GuideStep(title: String, body: String) {
    val colors = FleckyTheme.colors
    Column {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = body, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
    }
}
