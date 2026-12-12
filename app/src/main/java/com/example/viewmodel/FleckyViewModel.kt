package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FleckyPreferencesRepository
import com.example.model.AdminPermission
import com.example.model.AdminUser
import com.example.model.AdvancedSettings
import com.example.model.BotCoordinates
import com.example.model.BotProfile
import com.example.model.BotStatus
import com.example.model.BotTab
import com.example.model.ConsoleLogEntry
import com.example.model.Dimension
import com.example.model.DurationUnit
import com.example.model.LicenseKeyEntry
import com.example.model.LicenseState
import com.example.model.LogLevel
import com.example.model.YieldPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class FleckyUiState(
    val currentTab: BotTab = BotTab.HOME,
    val bots: List<BotProfile> = defaultBots(),
    val activeBotId: String = "bot_1",
    val logs: List<ConsoleLogEntry> = defaultLogs(),
    val licenseState: LicenseState = LicenseState(),
    val adminUnlocked: Boolean = true,
    val issuedKeys: List<LicenseKeyEntry> = defaultIssuedKeys(),
    val adminUsers: List<AdminUser> = defaultAdminUsers(),
    val standaloneBotCodes: List<String> = listOf("FL-BOT-9942-X7K1", "FL-BOT-4810-P3M9"),
    val advancedSettings: AdvancedSettings = AdvancedSettings(),
    val toastMessage: String? = null,
    val showHowToUseDialog: Boolean = false,
) {
    val activeBot: BotProfile
        get() = bots.firstOrNull { it.id == activeBotId } ?: bots.first()
}

private fun defaultBots(): List<BotProfile> = listOf(
    BotProfile(
        id = "bot_1",
        botName = ".badking",
        username = "BadKing_YT",
        passwordMasked = "••••••••••",
        serverHost = "bananasmp.net",
        serverPort = 25565,
        mcVersion = "1.21.4",
        status = BotStatus.FARMING,
        bonesCount = 14820L,
        bonesPerMin = 128,
        balance = 184500.0,
        earned = 42800.0,
        bonesBought = 3420,
        dropsCount = 918,
        botCode = "FL-BOT-7421-BADK",
        coordinates = BotCoordinates(x = -412, y = 64, z = 1288, dimension = Dimension.OVERWORLD),
        yieldHistory = listOf(
            YieldPoint("22:36", 84),
            YieldPoint("22:37", 96),
            YieldPoint("22:38", 112),
            YieldPoint("22:39", 105),
            YieldPoint("22:40", 124),
            YieldPoint("22:41", 119),
            YieldPoint("22:42", 136),
            YieldPoint("22:43", 128),
        ),
        autoFarm = true,
        showChatInLog = true,
        autoStartOnOpen = true,
    ),
    BotProfile(
        id = "bot_2",
        botName = ".flecky_alt",
        username = "FleckyMiner99",
        passwordMasked = "••••••••••",
        serverHost = "bananasmp.net",
        serverPort = 25565,
        mcVersion = "1.21.1",
        status = BotStatus.PAUSED,
        bonesCount = 6340L,
        bonesPerMin = 96,
        balance = 76250.0,
        earned = 19400.0,
        bonesBought = 1150,
        dropsCount = 412,
        botCode = "FL-BOT-3109-ALTF",
        coordinates = BotCoordinates(x = 845, y = 38, z = -614, dimension = Dimension.NETHER),
        yieldHistory = listOf(
            YieldPoint("22:36", 72),
            YieldPoint("22:37", 88),
            YieldPoint("22:38", 94),
            YieldPoint("22:39", 91),
            YieldPoint("22:40", 102),
            YieldPoint("22:41", 96),
        ),
        autoFarm = true,
        showChatInLog = false,
        autoStartOnOpen = false,
    ),
)

private fun defaultLogs(): List<ConsoleLogEntry> = listOf(
    ConsoleLogEntry("l1", "22:41:02", LogLevel.INFO, "[FleckyBot] Connected to bananasmp.net:25565 (MC 1.21.4)"),
    ConsoleLogEntry("l2", "22:41:05", LogLevel.INFO, "[FleckyBot] Authenticated session as .badking (BadKing_YT)"),
    ConsoleLogEntry("l3", "22:41:08", LogLevel.FARM, "[FleckyBot] Skeleton spawner chunk loaded at X:-412 Y:64 Z:1288"),
    ConsoleLogEntry("l4", "22:41:14", LogLevel.FARM, "[FleckyBot] Auto-farm active • +14 Bones collected • Drops cleared"),
    ConsoleLogEntry("l5", "22:41:21", LogLevel.CHAT, "[Lifesteal] [VIP]Kxro: selling 2 dubs of bones /ah"),
    ConsoleLogEntry("l6", "22:41:28", LogLevel.INFO, "[FleckyBot] Balance synced: $184.5K • Anti-AFK micro-step OK"),
)

private fun defaultIssuedKeys(): List<LicenseKeyEntry> = listOf(
    LicenseKeyEntry("FL-9942-FLECKY-2026-PROX", "30 Days", "3 Devices", "Today"),
    LicenseKeyEntry("FL-8810-VORTEX-7721-LIFE", "Lifetime", "Unlimited", "Yesterday"),
)

private fun defaultAdminUsers(): List<AdminUser> = listOf(
    AdminUser(
        id = "u1",
        username = "badking",
        isAdmin = true,
        permissions = AdminPermission.entries.toSet(),
    ),
    AdminUser(
        id = "u2",
        username = "flecky_owner",
        isAdmin = true,
        permissions = AdminPermission.entries.toSet(),
    ),
    AdminUser(
        id = "u3",
        username = "mod_kairo",
        isAdmin = false,
        permissions = setOf(AdminPermission.BROADCAST),
    ),
)

class FleckyViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = FleckyPreferencesRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(FleckyUiState())
    val uiState: StateFlow<FleckyUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var tickCount = 0

    init {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { persisted ->
                _uiState.update { state ->
                    state.copy(
                        licenseState = persisted.licenseState,
                        adminUnlocked = persisted.adminUnlocked,
                        advancedSettings = persisted.advancedSettings,
                    )
                }
            }
        }
        startSimulationLoop()
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(2000L)
                tickCount++
                val current = _uiState.value
                val anyFarming = current.bots.any { it.status == BotStatus.FARMING }
                if (!anyFarming) continue

                val newEntries = mutableListOf<ConsoleLogEntry>()
                val updatedBots = current.bots.map { bot ->
                    if (bot.status != BotStatus.FARMING) {
                        bot
                    } else {
                        val boneDelta = Random.nextInt(4, 13)
                        val dropDelta = if (Random.nextFloat() > 0.35f) Random.nextInt(1, 4) else 0
                        val boughtDelta = if (tickCount % 5 == 0) Random.nextInt(2, 7) else 0
                        val cashGain = boneDelta * 22.5 + dropDelta * 18.0
                        val moveX = if (current.advancedSettings.antiAfkMovement && tickCount % 3 == 0) {
                            bot.coordinates.x + Random.nextInt(-1, 2)
                        } else {
                            bot.coordinates.x
                        }
                        val moveZ = if (current.advancedSettings.antiAfkMovement && tickCount % 4 == 0) {
                            bot.coordinates.z + Random.nextInt(-1, 2)
                        } else {
                            bot.coordinates.z
                        }

                        if (bot.id == current.activeBotId) {
                            if (tickCount % 2 == 0) {
                                newEntries.add(
                                    makeLog(
                                        LogLevel.FARM,
                                        "[FleckyBot] ${bot.botName} harvested +$boneDelta Bones (+$${String.format(Locale.US, "%.0f", cashGain)}) at X:$moveX Y:${bot.coordinates.y} Z:$moveZ",
                                    ),
                                )
                            } else if (bot.showChatInLog && tickCount % 3 == 0) {
                                val chatSamples = listOf(
                                    "[Lifesteal] DarkVoid_: tp to bone farm?",
                                    "[Lifesteal] [MVP]Sora: /ah bones 50k stack",
                                    "[Lifesteal] Server: ClearLag in 45s — items safe in hopper",
                                    "[Lifesteal] Kxro: buying 5k bones msg me",
                                )
                                newEntries.add(makeLog(LogLevel.CHAT, chatSamples.random()))
                            }
                        }

                        val nextRate = (boneDelta * 14).coerceIn(72, 168)
                        val timeLabel = SimpleDateFormat("mm:ss", Locale.US).format(Date())
                        val updatedHistory = (bot.yieldHistory + YieldPoint(timeLabel, nextRate)).takeLast(14)

                        bot.copy(
                            bonesCount = bot.bonesCount + boneDelta,
                            bonesPerMin = nextRate,
                            balance = bot.balance + cashGain,
                            earned = bot.earned + cashGain,
                            bonesBought = bot.bonesBought + boughtDelta,
                            dropsCount = bot.dropsCount + dropDelta,
                            coordinates = bot.coordinates.copy(x = moveX, z = moveZ),
                            yieldHistory = updatedHistory,
                        )
                    }
                }

                _uiState.update { state ->
                    state.copy(
                        bots = updatedBots,
                        logs = (state.logs + newEntries).takeLast(120),
                    )
                }
            }
        }
    }

    fun switchTab(tab: BotTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun setHowToUseVisible(visible: Boolean) {
        _uiState.update { it.copy(showHowToUseDialog = visible) }
    }

    fun selectBot(botId: String) {
        val target = _uiState.value.bots.firstOrNull { it.id == botId } ?: return
        _uiState.update { state ->
            state.copy(
                activeBotId = botId,
                logs = (state.logs + makeLog(LogLevel.INFO, "[FleckyBot] Switched active bot to ${target.botName} (${target.serverHost})")).takeLast(120),
            )
        }
    }

    fun startActiveBot() {
        val state = _uiState.value
        if (!state.licenseState.isActivated && !state.licenseState.bypassLock) {
            showToast("Activate FleckyBot in Settings or enable Bypass Lock in Admin.")
            return
        }
        val active = state.activeBot
        updateBot(active.id) { it.copy(status = BotStatus.FARMING) }
        appendLog(LogLevel.FARM, "[FleckyBot] Started farming on ${active.botName} (${active.serverHost}:${active.serverPort})")
        showToast("Saved and applied.")
    }

    fun stopActiveBot() {
        val active = _uiState.value.activeBot
        updateBot(active.id) { it.copy(status = BotStatus.STOPPED) }
        appendLog(LogLevel.WARN, "[FleckyBot] Stopped ${active.botName}.")
        showToast("Bot stopped.")
    }

    fun restartActiveBot() {
        val active = _uiState.value.activeBot
        updateBot(active.id) { it.copy(status = BotStatus.CONNECTING) }
        appendLog(LogLevel.INFO, "[FleckyBot] Reconnecting ${active.botName} to ${active.serverHost}:${active.serverPort}...")
        viewModelScope.launch {
            delay(1100L)
            updateBot(active.id) { it.copy(status = BotStatus.FARMING) }
            appendLog(LogLevel.FARM, "[FleckyBot] ${active.botName} reconnected & resumed farming.")
            showToast("Bot restarted.")
        }
    }

    fun rtpActiveCoordinates() {
        val active = _uiState.value.activeBot
        randomizeBotCoordinates(active.id)
        showToast("Saved and applied.")
    }

    fun runQuickCommand(command: String) {
        val active = _uiState.value.activeBot
        appendLog(LogLevel.CMD, "> /$command")
        when (command.lowercase(Locale.US)) {
            "farm" -> {
                updateBot(active.id) { it.copy(status = BotStatus.FARMING) }
                appendLog(LogLevel.FARM, "[FleckyBot] ${active.botName} set to FARMING mode.")
            }
            "pause" -> {
                updateBot(active.id) { it.copy(status = BotStatus.PAUSED) }
                appendLog(LogLevel.WARN, "[FleckyBot] ${active.botName} paused at ${active.coordinates.formatted()}.")
            }
            "balance" -> {
                appendLog(
                    LogLevel.INFO,
                    "[FleckyBot] ${active.botName} Balance: ${formatCurrency(active.balance)} (Session Earned: +${formatCurrency(active.earned)})",
                )
            }
            "rtp" -> {
                randomizeBotCoordinates(active.id)
            }
            "position" -> {
                appendLog(
                    LogLevel.INFO,
                    "[FleckyBot] ${active.botName} Position: ${active.coordinates.formatted()} [${active.coordinates.dimension.label}]",
                )
            }
        }
        showToast("Saved and applied.")
    }

    fun sendConsoleCommand(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return
        val normalized = trimmed.removePrefix("/").lowercase(Locale.US)
        when (normalized) {
            "farm", "pause", "balance", "bal", "rtp", "pos", "position" -> {
                val mapped = when (normalized) {
                    "bal" -> "balance"
                    "pos" -> "position"
                    else -> normalized
                }
                runQuickCommand(mapped)
            }
            "clear" -> {
                clearConsole()
                showToast("Console cleared.")
            }
            "help" -> {
                appendLog(LogLevel.CMD, "> /help")
                appendLog(LogLevel.INFO, "[FleckyBot] Commands: /farm, /pause, /balance, /rtp, /position, /clear")
            }
            else -> {
                val active = _uiState.value.activeBot
                appendLog(LogLevel.CMD, "> $trimmed")
                appendLog(LogLevel.CHAT, "[${active.username}] $trimmed")
                showToast("Sent to ${active.botName}.")
            }
        }
    }

    fun clearConsole() {
        _uiState.update { state ->
            state.copy(logs = listOf(makeLog(LogLevel.INFO, "[FleckyBot] Console buffer cleared.")))
        }
    }

    fun addBot(
        botName: String,
        username: String,
        password: String,
        host: String,
        port: Int,
        mcVersion: String,
        autoFarm: Boolean,
        showChatInLog: Boolean,
        autoStartOnOpen: Boolean,
    ) {
        val cleanName = botName.trim().ifEmpty { ".flecky_${Random.nextInt(10, 99)}" }
        val formattedName = if (cleanName.startsWith(".")) cleanName else ".$cleanName"
        val cleanUser = username.trim().ifEmpty { generateRandomUsername() }
        val cleanHost = host.trim().ifEmpty { "bananasmp.net" }
        val validPort = if (port in 1..65535) port else 25565

        val newId = "bot_${System.currentTimeMillis()}"
        val newCode = generateBotCodeString()
        val newCoords = BotCoordinates(
            x = Random.nextInt(-2500, 2500),
            y = Random.nextInt(32, 92),
            z = Random.nextInt(-2500, 2500),
            dimension = Dimension.OVERWORLD,
        )
        val newBot = BotProfile(
            id = newId,
            botName = formattedName,
            username = cleanUser,
            passwordMasked = if (password.isBlank()) "••••••••" else "•".repeat(password.length.coerceIn(6, 12)),
            serverHost = cleanHost,
            serverPort = validPort,
            mcVersion = mcVersion,
            status = if (autoFarm) BotStatus.FARMING else BotStatus.PAUSED,
            bonesCount = 0L,
            bonesPerMin = if (autoFarm) 115 else 0,
            balance = 5000.0,
            earned = 0.0,
            bonesBought = 0,
            dropsCount = 0,
            botCode = newCode,
            coordinates = newCoords,
            yieldHistory = listOf(
                YieldPoint("Init", if (autoFarm) 115 else 0),
            ),
            autoFarm = autoFarm,
            showChatInLog = showChatInLog,
            autoStartOnOpen = autoStartOnOpen,
        )

        _uiState.update { state ->
            state.copy(
                bots = state.bots + newBot,
                activeBotId = newId,
                currentTab = BotTab.HOME,
                logs = (state.logs + makeLog(
                    LogLevel.INFO,
                    "[FleckyBot] Added $formattedName ($cleanUser) • Code: $newCode • Spawn: ${newCoords.formatted()}",
                )).takeLast(120),
            )
        }
        showToast("Bot $formattedName launched.")
    }

    fun generateRandomUsername(): String {
        val prefixes = listOf("Flecky", "Bone", "Shadow", "Violet", "Nether", "Skull", "Phantom", "Kairo")
        val suffixes = listOf("Miner", "King", "Reaper", "SMP", "Alt", "Grinder", "Pro", "XD")
        return "${prefixes.random()}${suffixes.random()}${Random.nextInt(10, 999)}"
    }

    // --- Admin Panel Actions ---

    fun unlockAdmin(passcode: String) {
        if (passcode.trim().equals("FLECKY-ADMIN-2026", ignoreCase = true)) {
            viewModelScope.launch { prefsRepo.saveAdminUnlocked(true) }
            _uiState.update { it.copy(adminUnlocked = true) }
            appendLog(LogLevel.ADMIN, "[ADMIN] Super Admin access unlocked.")
            showToast("Admin panel unlocked.")
        } else {
            showToast("Invalid Master Admin Key.")
        }
    }

    fun lockAdmin() {
        viewModelScope.launch { prefsRepo.saveAdminUnlocked(false) }
        _uiState.update { it.copy(adminUnlocked = false) }
        showToast("Admin panel locked.")
    }

    fun forceStartAllBots() {
        _uiState.update { state ->
            state.copy(
                bots = state.bots.map { it.copy(status = BotStatus.FARMING) },
                logs = (state.logs + makeLog(LogLevel.ADMIN, "[ADMIN] Force Start All executed across ${state.bots.size} bots.")).takeLast(120),
            )
        }
        showToast("All bots started.")
    }

    fun emergencyStopAllBots() {
        _uiState.update { state ->
            state.copy(
                bots = state.bots.map { it.copy(status = BotStatus.STOPPED) },
                logs = (state.logs + makeLog(LogLevel.WARN, "[ADMIN] EMERGENCY STOP ALL executed.")).takeLast(120),
            )
        }
        showToast("All bots stopped.")
    }

    fun injectAdminResources() {
        val active = _uiState.value.activeBot
        updateBot(active.id) {
            it.copy(
                bonesCount = it.bonesCount + 10_000L,
                balance = it.balance + 50_000.0,
                earned = it.earned + 50_000.0,
            )
        }
        appendLog(LogLevel.ADMIN, "[ADMIN] Injected +10,000 Bones & +$50.0K Balance to ${active.botName}.")
        showToast("Injected +10K Bones & +$50K.")
    }

    fun broadcastGlobal(message: String) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        appendLog(LogLevel.ADMIN, "[ADMIN BROADCAST] $clean")
        showToast("Broadcast sent.")
    }

    fun toggleBypassLicenseLock(enabled: Boolean) {
        val updated = _uiState.value.licenseState.copy(bypassLock = enabled)
        _uiState.update { it.copy(licenseState = updated) }
        viewModelScope.launch { prefsRepo.saveLicenseState(updated) }
        appendLog(LogLevel.ADMIN, "[ADMIN] Bypass License Lock: ${if (enabled) "ON" else "OFF"}")
        showToast("Saved and applied.")
    }

    fun generateCustomLicenseKey(amountText: String, unit: DurationUnit, deviceLimit: String) {
        val durationLabel = if (unit == DurationUnit.LIFETIME) {
            "Lifetime"
        } else {
            val amount = amountText.toIntOrNull()?.coerceIn(1, 9999) ?: 30
            val singular = unit.label.dropLast(1)
            "$amount ${if (amount == 1) singular else unit.label}"
        }
        val seg1 = randomAlnum(4)
        val seg2 = randomAlnum(4)
        val seg3 = randomAlnum(4)
        val seg4 = randomAlnum(4)
        val newKey = "FL-$seg1-$seg2-$seg3-$seg4"
        val entry = LicenseKeyEntry(
            key = newKey,
            durationLabel = durationLabel,
            deviceLimit = deviceLimit,
            createdAt = currentTimeShort(),
        )
        _uiState.update { state ->
            state.copy(
                issuedKeys = listOf(entry) + state.issuedKeys,
                logs = (state.logs + makeLog(LogLevel.ADMIN, "[ADMIN] Issued key $newKey ($durationLabel, $deviceLimit)")).takeLast(120),
            )
        }
        showToast("Generated key ($durationLabel).")
    }

    fun revokeLicenseKey(key: String) {
        _uiState.update { state ->
            state.copy(
                issuedKeys = state.issuedKeys.map {
                    if (it.key == key) it.copy(revoked = !it.revoked) else it
                },
            )
        }
        showToast("Key status updated.")
    }

    fun rotateBotCode(botId: String) {
        val newCode = generateBotCodeString()
        val botName = _uiState.value.bots.firstOrNull { it.id == botId }?.botName ?: "Bot"
        updateBot(botId) { it.copy(botCode = newCode) }
        appendLog(LogLevel.ADMIN, "[ADMIN] Rotated bot code for $botName -> $newCode")
        showToast("Bot code rotated.")
    }

    fun generateStandaloneBotCode() {
        val newCode = generateBotCodeString()
        _uiState.update { state ->
            state.copy(
                standaloneBotCodes = listOf(newCode) + state.standaloneBotCodes,
                logs = (state.logs + makeLog(LogLevel.ADMIN, "[ADMIN] Generated bot code: $newCode")).takeLast(120),
            )
        }
        showToast("Generated $newCode")
    }

    fun updateBotCoordinates(botId: String, x: Int, y: Int, z: Int, dimension: Dimension) {
        val botName = _uiState.value.bots.firstOrNull { it.id == botId }?.botName ?: "Bot"
        val coords = BotCoordinates(x = x, y = y.coerceIn(-64, 320), z = z, dimension = dimension)
        updateBot(botId) { it.copy(coordinates = coords) }
        appendLog(LogLevel.FARM, "[FleckyBot] $botName teleported to ${coords.formatted()} [${dimension.label}]")
        showToast("Coordinates applied.")
    }

    fun randomizeBotCoordinates(botId: String) {
        val currentDim = _uiState.value.bots.firstOrNull { it.id == botId }?.coordinates?.dimension ?: Dimension.OVERWORLD
        updateBotCoordinates(
            botId = botId,
            x = Random.nextInt(-4500, 4500),
            y = Random.nextInt(16, 110),
            z = Random.nextInt(-4500, 4500),
            dimension = currentDim,
        )
    }

    fun addAdminUser(username: String) {
        val clean = username.trim()
        if (clean.isEmpty()) return
        val newUser = AdminUser(
            id = "u_${System.currentTimeMillis()}",
            username = clean,
            isAdmin = false,
            permissions = setOf(AdminPermission.BROADCAST),
        )
        _uiState.update { state ->
            state.copy(adminUsers = state.adminUsers + newUser)
        }
        appendLog(LogLevel.ADMIN, "[ADMIN] Added operator $clean to permission matrix.")
        showToast("Added $clean.")
    }

    fun toggleUserAdmin(userId: String) {
        _uiState.update { state ->
            state.copy(
                adminUsers = state.adminUsers.map { user ->
                    if (user.id == userId) {
                        val nextAdmin = !user.isAdmin
                        user.copy(
                            isAdmin = nextAdmin,
                            permissions = if (nextAdmin) AdminPermission.entries.toSet() else user.permissions,
                        )
                    } else {
                        user
                    }
                },
            )
        }
        showToast("Admin role updated.")
    }

    fun toggleUserPermission(userId: String, permission: AdminPermission) {
        _uiState.update { state ->
            state.copy(
                adminUsers = state.adminUsers.map { user ->
                    if (user.id == userId) {
                        val updated = if (permission in user.permissions) {
                            user.permissions - permission
                        } else {
                            user.permissions + permission
                        }
                        user.copy(permissions = updated)
                    } else {
                        user
                    }
                },
            )
        }
    }

    // --- Settings & Activation Actions ---

    fun activateLicense(keyInput: String) {
        val clean = keyInput.trim().uppercase(Locale.US)
        if (clean.isEmpty()) {
            showToast("Enter a FleckyLabs license key.")
            return
        }
        val matched = _uiState.value.issuedKeys.firstOrNull { it.key.equals(clean, ignoreCase = true) }
        if (matched != null && matched.revoked) {
            showToast("This license key has been revoked.")
            return
        }
        val isValidPrefix = clean.startsWith("FL-") || clean.startsWith("BL-") || matched != null
        if (!isValidPrefix || clean.length < 8) {
            showToast("Invalid key format. Expected FL-XXXX-XXXX-XXXX-XXXX.")
            return
        }
        val duration = matched?.durationLabel ?: if (clean.contains("LIFE")) "Lifetime" else "30 Days"
        val planTitle = if (duration == "Lifetime") "Lifetime • Pro" else "Pro • $duration"
        val updated = _uiState.value.licenseState.copy(
            isActivated = true,
            planTitle = planTitle,
            activeKey = clean,
            remainingLabel = duration,
        )
        _uiState.update { it.copy(licenseState = updated) }
        viewModelScope.launch { prefsRepo.saveLicenseState(updated) }
        appendLog(LogLevel.INFO, "[FleckyLabs] Activated key $clean ($planTitle)")
        showToast("FleckyBot activated ($planTitle).")
    }

    fun deactivateLicense() {
        val updated = _uiState.value.licenseState.copy(
            isActivated = false,
            planTitle = "Unactivated",
            activeKey = "",
            remainingLabel = "0 Days",
        )
        _uiState.update { it.copy(licenseState = updated) }
        viewModelScope.launch { prefsRepo.saveLicenseState(updated) }
        showToast("License cleared.")
    }

    fun updateAdvancedSettings(updated: AdvancedSettings) {
        _uiState.update { it.copy(advancedSettings = updated) }
        viewModelScope.launch { prefsRepo.saveAdvancedSettings(updated) }
    }

    fun resetDemoData() {
        viewModelScope.launch { prefsRepo.resetDefaults() }
        _uiState.value = FleckyUiState(currentTab = BotTab.SETTINGS)
        showToast("Demo data restored.")
    }

    fun buildShareableProfileSummary(): String {
        val bot = _uiState.value.activeBot
        return buildString {
            appendLine("FleckyBot Profile (${bot.botName})")
            appendLine("Username: ${bot.username}")
            appendLine("Server: ${bot.serverHost}:${bot.serverPort} (MC ${bot.mcVersion})")
            appendLine("Bot Code: ${bot.botCode}")
            appendLine("Coordinates: ${bot.coordinates.formatted()} [${bot.coordinates.dimension.label}]")
            append("Bones: ${formatNumber(bot.bonesCount)} | Balance: ${formatCurrency(bot.balance)}")
        }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2200L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun updateBot(botId: String, transform: (BotProfile) -> BotProfile) {
        _uiState.update { state ->
            state.copy(
                bots = state.bots.map { if (it.id == botId) transform(it) else it },
            )
        }
    }

    private fun appendLog(level: LogLevel, message: String) {
        _uiState.update { state ->
            state.copy(logs = (state.logs + makeLog(level, message)).takeLast(120))
        }
    }

    private fun makeLog(level: LogLevel, message: String): ConsoleLogEntry {
        return ConsoleLogEntry(
            id = "log_${System.nanoTime()}",
            timestamp = currentTimeShort(),
            level = level,
            message = message,
        )
    }

    private fun currentTimeShort(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.US)
        return sdf.format(Date())
    }

    private fun generateBotCodeString(): String {
        return "FL-BOT-${Random.nextInt(1000, 9999)}-${randomAlnum(4)}"
    }

    private fun randomAlnum(length: Int): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString {
            repeat(length) { append(chars.random()) }
        }
    }
}

fun formatNumber(value: Long): String {
    return String.format(Locale.US, "%,d", value)
}

fun formatCurrency(amount: Double): String {
    return if (amount >= 1000.0) {
        String.format(Locale.US, "$%.1fK", amount / 1000.0)
    } else {
        String.format(Locale.US, "$%.0f", amount)
    }
}
