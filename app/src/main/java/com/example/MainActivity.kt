package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.BotTab
import com.example.ui.components.FleckyBottomNavBar
import com.example.ui.components.FleckyTopBar
import com.example.ui.components.FloatingToastBanner
import com.example.ui.components.HowToUseDialog
import com.example.ui.screens.AddBotScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.ConsoleScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.FleckyBotTheme
import com.example.ui.theme.FleckyTheme
import com.example.viewmodel.FleckyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            FleckyBotTheme {
                FleckyBotApp()
            }
        }
    }
}

@Composable
fun FleckyBotApp(
    viewModel: FleckyViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = FleckyTheme.colors

    BackHandler(enabled = uiState.currentTab != BotTab.HOME) {
        viewModel.switchTab(BotTab.HOME)
    }

    Scaffold(
        containerColor = colors.voidBlack,
        topBar = {
            FleckyTopBar(
                adminUnlocked = uiState.adminUnlocked,
                onAdminBadgeClick = { viewModel.switchTab(BotTab.ADMIN) },
                onSettingsClick = { viewModel.switchTab(BotTab.SETTINGS) },
            )
        },
        bottomBar = {
            FleckyBottomNavBar(
                currentTab = uiState.currentTab,
                onSelectTab = viewModel::switchTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.voidBlack)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
            ) {
                Crossfade(
                    targetState = uiState.currentTab,
                    animationSpec = tween(180),
                    label = "tab_crossfade",
                ) { tab ->
                    when (tab) {
                        BotTab.HOME -> HomeScreen(
                            uiState = uiState,
                            onStartBot = viewModel::startActiveBot,
                            onStopBot = viewModel::stopActiveBot,
                            onRestartBot = viewModel::restartActiveBot,
                            onOpenConsole = { viewModel.switchTab(BotTab.CONSOLE) },
                            onHowToUse = { viewModel.setHowToUseVisible(true) },
                            onSelectBot = viewModel::selectBot,
                            onRtpCoords = viewModel::rtpActiveCoordinates,
                            onToast = viewModel::showToast,
                        )

                        BotTab.CONSOLE -> ConsoleScreen(
                            uiState = uiState,
                            onQuickCommand = viewModel::runQuickCommand,
                            onSendCommand = viewModel::sendConsoleCommand,
                            onClearConsole = viewModel::clearConsole,
                        )

                        BotTab.ADD_BOT -> AddBotScreen(
                            onRandomUsername = viewModel::generateRandomUsername,
                            onCreateAndLaunch = viewModel::addBot,
                        )

                        BotTab.ADMIN -> AdminScreen(
                            uiState = uiState,
                            onUnlockAdmin = viewModel::unlockAdmin,
                            onLockAdmin = viewModel::lockAdmin,
                            onForceStartAll = viewModel::forceStartAllBots,
                            onEmergencyStopAll = viewModel::emergencyStopAllBots,
                            onInjectResources = viewModel::injectAdminResources,
                            onBroadcast = viewModel::broadcastGlobal,
                            onToggleBypassLock = viewModel::toggleBypassLicenseLock,
                            onGenerateCustomKey = viewModel::generateCustomLicenseKey,
                            onRevokeKey = viewModel::revokeLicenseKey,
                            onRotateBotCode = viewModel::rotateBotCode,
                            onGenerateStandaloneCode = viewModel::generateStandaloneBotCode,
                            onApplyCoordinates = viewModel::updateBotCoordinates,
                            onRandomizeCoordinates = viewModel::randomizeBotCoordinates,
                            onAddUser = viewModel::addAdminUser,
                            onToggleUserAdmin = viewModel::toggleUserAdmin,
                            onToggleUserPermission = viewModel::toggleUserPermission,
                            onToast = viewModel::showToast,
                        )

                        BotTab.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onActivateKey = viewModel::activateLicense,
                            onDeactivateKey = viewModel::deactivateLicense,
                            onOpenAdminPanel = { viewModel.switchTab(BotTab.ADMIN) },
                            onUpdateAdvanced = viewModel::updateAdvancedSettings,
                            onResetDemoData = viewModel::resetDemoData,
                            buildShareSummary = viewModel::buildShareableProfileSummary,
                            onToast = viewModel::showToast,
                        )
                    }
                }
            }

            FloatingToastBanner(
                message = uiState.toastMessage,
                onDismiss = viewModel::dismissToast,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp),
            )
        }
    }

    if (uiState.showHowToUseDialog) {
        HowToUseDialog(onDismiss = { viewModel.setHowToUseVisible(false) })
    }
}
