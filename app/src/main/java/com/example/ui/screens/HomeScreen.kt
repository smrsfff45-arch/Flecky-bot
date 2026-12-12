package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BotProfile
import com.example.model.BotStatus
import com.example.model.YieldPoint
import kotlin.math.roundToInt
import com.example.ui.components.BotStatusPill
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SectionLabel
import com.example.ui.theme.FleckyTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.viewmodel.FleckyUiState
import com.example.viewmodel.formatCurrency
import com.example.viewmodel.formatNumber

@Composable
fun HomeScreen(
    uiState: FleckyUiState,
    onStartBot: () -> Unit,
    onStopBot: () -> Unit,
    onRestartBot: () -> Unit,
    onOpenConsole: () -> Unit,
    onHowToUse: () -> Unit,
    onSelectBot: (String) -> Unit,
    onRtpCoords: () -> Unit,
    onToast: (String) -> Unit,
) {
    val colors = FleckyTheme.colors
    val bot = uiState.activeBot
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Active Bot Hero Card with Top-Right Purple Ambient Glow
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
                    SectionLabel(text = stringResource(R.string.active_bot_label))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bot.botName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${bot.username} • ${bot.serverHost}:${bot.serverPort} (MC ${bot.mcVersion})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                BotStatusPill(status = bot.status)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Live Bone Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = formatNumber(bot.bonesCount),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        lineHeight = 46.sp,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.bones_unit),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.softLavender,
                        letterSpacing = 1.6.sp,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.pillBg,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = colors.electricPurple,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (bot.status == BotStatus.FARMING) "+${bot.bonesPerMin}/min" else "0/min",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.textPrimary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Controls Row: Start bot + Stop
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PurpleGradientButton(
                    text = if (bot.status == BotStatus.PAUSED) stringResource(R.string.btn_resume_bot) else stringResource(R.string.btn_start_bot),
                    onClick = onStartBot,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("start_bot_button"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )

                Button(
                    onClick = onStopBot,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.stopSurface,
                        contentColor = colors.stopText,
                    ),
                    border = BorderStroke(1.dp, colors.stopBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("stop_bot_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_stop),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary Controls Row: Restart bot, Open console, How to use
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SecondaryActionChip(
                    label = stringResource(R.string.btn_restart_bot),
                    icon = Icons.Rounded.Refresh,
                    onClick = onRestartBot,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("restart_bot_button"),
                )
                SecondaryActionChip(
                    label = stringResource(R.string.btn_open_console),
                    icon = Icons.Rounded.Terminal,
                    onClick = onOpenConsole,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_console_button"),
                )
                SecondaryActionChip(
                    label = stringResource(R.string.btn_how_to_use),
                    icon = Icons.Outlined.HelpOutline,
                    onClick = onHowToUse,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("how_to_use_button"),
                )
            }
        }

        // YOUR BOTS Switcher
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel(text = stringResource(R.string.your_bots_header))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                uiState.bots.forEach { item ->
                    BotSwitcherPill(
                        bot = item,
                        selected = item.id == uiState.activeBotId,
                        onClick = { onSelectBot(item.id) },
                    )
                }
            }
        }

        // YIELD RATE OVER TIME Chart Card
        YieldRateChartCard(
            bot = bot,
            points = bot.yieldHistory,
        )

        // COORDINATES Card
        ObsidianCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = colors.electricPurple,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    SectionLabel(text = stringResource(R.string.coordinates_header))
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.pillBg,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Text(
                        text = bot.coordinates.dimension.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.softLavender,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CoordAxisPill(axis = "X", value = bot.coordinates.x, modifier = Modifier.weight(1f))
                CoordAxisPill(axis = "Y", value = bot.coordinates.y, modifier = Modifier.weight(1f))
                CoordAxisPill(axis = "Z", value = bot.coordinates.z, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onRtpCoords,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.electricPurple.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.pillBg,
                        contentColor = colors.textPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("rtp_coords_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = colors.softLavender,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_rtp_coords),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.cardElevated,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    IconButton(
                        onClick = {
                            copyText(context, "Bot Coordinates", bot.coordinates.formatted())
                            onToast("Coordinates copied.")
                        },
                        modifier = Modifier.testTag("copy_coords_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy coordinates",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // 2x2 PROGRESS Stats Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel(text = stringResource(R.string.progress_header))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatTile(
                    title = "Balance",
                    value = formatCurrency(bot.balance),
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accent = colors.softLavender,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    title = "Earned",
                    value = "+${formatCurrency(bot.earned)}",
                    icon = Icons.Rounded.TrendingUp,
                    accent = colors.emeraldOnline,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatTile(
                    title = "Bones Bought",
                    value = formatNumber(bot.bonesBought.toLong()),
                    icon = Icons.Rounded.ShoppingCart,
                    accent = colors.electricPurple,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    title = "Drops",
                    value = formatNumber(bot.dropsCount.toLong()),
                    icon = Icons.Rounded.Inventory2,
                    accent = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun SecondaryActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FleckyTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colors.cardElevated,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.softLavender,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BotSwitcherPill(
    bot: BotProfile,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = FleckyTheme.colors
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) colors.farmingPillBg else colors.cardBg,
        border = BorderStroke(
            1.dp,
            if (selected) colors.electricPurple else colors.border,
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag("bot_pill_${bot.id}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        when (bot.status) {
                            BotStatus.FARMING -> colors.electricPurple
                            BotStatus.PAUSED -> colors.textSecondary
                            BotStatus.CONNECTING -> colors.amberWarning
                            BotStatus.STOPPED -> colors.stopText
                        },
                    ),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = bot.botName,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.textPrimary else colors.textSecondary,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = formatNumber(bot.bonesCount),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = if (selected) colors.softLavender else colors.textDim,
            )
        }
    }
}

@Composable
private fun CoordAxisPill(axis: String, value: Int, modifier: Modifier = Modifier) {
    val colors = FleckyTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.terminalBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "$axis:",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = colors.softLavender,
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = value.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.textPrimary,
            )
        }
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val colors = FleckyTheme.colors
    ObsidianCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun YieldRateChartCard(
    bot: BotProfile,
    points: List<YieldPoint>,
) {
    val colors = FleckyTheme.colors
    var selectedIndex by remember(bot.id, points.size) {
        mutableIntStateOf((points.size - 1).coerceAtLeast(0))
    }

    val safeIndex = selectedIndex.coerceIn(0, (points.size - 1).coerceAtLeast(0))
    val selectedPoint = points.getOrNull(safeIndex)
    val avgRate = if (points.isNotEmpty()) points.map { it.bonesPerMin }.average().roundToInt() else 0
    val peakRate = points.maxOfOrNull { it.bonesPerMin } ?: 0

    ObsidianCard(
        withTopRightGlow = false,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.testTag("yield_rate_chart_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.ShowChart,
                    contentDescription = null,
                    tint = colors.electricPurple,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                SectionLabel(text = "BONE YIELD RATE")
            }

            if (selectedPoint != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.farmingPillBg,
                    border = BorderStroke(1.dp, colors.electricPurple.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = "${selectedPoint.label} • ${selectedPoint.bonesPerMin}/min",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.softLavender,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            YieldSummaryPill(label = "Avg", value = "$avgRate/min", modifier = Modifier.weight(1f))
            YieldSummaryPill(label = "Peak", value = "$peakRate/min", modifier = Modifier.weight(1f))
            YieldSummaryPill(
                label = "Now",
                value = if (bot.status == BotStatus.FARMING) "${bot.bonesPerMin}/min" else "0/min",
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (points.size < 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.terminalBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Collecting farming yield samples...",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    color = colors.textDim,
                )
            }
        } else {
            val minVal = ((points.minOf { it.bonesPerMin } - 15).coerceAtLeast(0)).toFloat()
            val maxVal = ((points.maxOf { it.bonesPerMin } + 15).coerceAtLeast(minVal.toInt() + 20)).toFloat()
            val valueSpan = (maxVal - minVal).coerceAtLeast(1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.terminalBg)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                val stepX = size.width.toFloat() / (points.size - 1).coerceAtLeast(1)
                                val idx = (offset.x / stepX).roundToInt().coerceIn(0, points.lastIndex)
                                selectedIndex = idx
                            }
                        },
                ) {
                    val w = size.width
                    val h = size.height
                    val topPad = 10.dp.toPx()
                    val bottomPad = 10.dp.toPx()
                    val chartHeight = (h - topPad - bottomPad).coerceAtLeast(1f)

                    // Horizontal dashed gridlines
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    for (i in 0..2) {
                        val y = topPad + chartHeight * (i / 2f)
                        drawLine(
                            color = colors.border,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                    }

                    val coords = points.mapIndexed { index, pt ->
                        val x = if (points.size == 1) w / 2f else (index.toFloat() / points.lastIndex) * w
                        val normalized = (pt.bonesPerMin - minVal) / valueSpan
                        val y = topPad + chartHeight * (1f - normalized)
                        Offset(x, y)
                    }

                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, h)
                        lineTo(coords.first().x, h)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.electricPurple.copy(alpha = 0.36f),
                                colors.electricPurple.copy(alpha = 0.04f),
                                Color.Transparent,
                            ),
                            startY = topPad,
                            endY = h,
                        ),
                    )

                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(colors.softLavender, colors.electricPurple),
                        ),
                        style = Stroke(
                            width = 2.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    // Vertical crosshair for selected point
                    val activeOffset = coords.getOrNull(safeIndex)
                    if (activeOffset != null) {
                        drawLine(
                            color = colors.softLavender.copy(alpha = 0.45f),
                            start = Offset(activeOffset.x, topPad),
                            end = Offset(activeOffset.x, h),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                    }

                    // Data node dots
                    coords.forEachIndexed { idx, ptOffset ->
                        val isSelected = idx == safeIndex
                        drawCircle(
                            color = if (isSelected) colors.electricPurple.copy(alpha = 0.35f) else Color.Transparent,
                            radius = if (isSelected) 10.dp.toPx() else 0f,
                            center = ptOffset,
                        )
                        drawCircle(
                            color = if (isSelected) colors.textPrimary else colors.electricPurple,
                            radius = if (isSelected) 4.5.dp.toPx() else 2.8.dp.toPx(),
                            center = ptOffset,
                        )
                        if (isSelected) {
                            drawCircle(
                                color = colors.electricPurple,
                                radius = 4.5.dp.toPx(),
                                center = ptOffset,
                                style = Stroke(width = 1.8.dp.toPx()),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = points.first().label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = colors.textDim,
                )
                Text(
                    text = "Tap any point to inspect",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 10.sp,
                    color = colors.textDim,
                )
                Text(
                    text = points.last().label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = colors.textDim,
                )
            }
        }
    }
}

@Composable
private fun YieldSummaryPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = FleckyTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.terminalBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$label ",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = colors.textPrimary,
            )
        }
    }
}

fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
