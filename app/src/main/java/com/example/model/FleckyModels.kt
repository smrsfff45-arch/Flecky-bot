package com.example.model

enum class BotTab(val label: String) {
    HOME("Home"),
    CONSOLE("Console"),
    ADD_BOT("Add bot"),
    ADMIN("Admin"),
    SETTINGS("Settings"),
}

enum class BotStatus(val label: String) {
    FARMING("FARMING"),
    PAUSED("PAUSED"),
    CONNECTING("CONNECTING"),
    STOPPED("STOPPED"),
}

enum class Dimension(val label: String) {
    OVERWORLD("Overworld"),
    NETHER("Nether"),
    END("The End"),
}

data class BotCoordinates(
    val x: Int,
    val y: Int,
    val z: Int,
    val dimension: Dimension = Dimension.OVERWORLD,
) {
    fun formatted(): String = "X: $x  Y: $y  Z: $z"
}

data class YieldPoint(
    val label: String,
    val bonesPerMin: Int,
)

data class BotProfile(
    val id: String,
    val botName: String,
    val username: String,
    val passwordMasked: String,
    val serverHost: String,
    val serverPort: Int,
    val mcVersion: String,
    val status: BotStatus,
    val bonesCount: Long,
    val bonesPerMin: Int,
    val balance: Double,
    val earned: Double,
    val bonesBought: Int,
    val dropsCount: Int,
    val botCode: String,
    val coordinates: BotCoordinates,
    val yieldHistory: List<YieldPoint> = emptyList(),
    val autoFarm: Boolean = true,
    val showChatInLog: Boolean = true,
    val autoStartOnOpen: Boolean = false,
)

enum class LogLevel {
    INFO,
    FARM,
    CHAT,
    CMD,
    WARN,
    ADMIN,
}

data class ConsoleLogEntry(
    val id: String,
    val timestamp: String,
    val level: LogLevel,
    val message: String,
)

enum class DurationUnit(val label: String) {
    HOURS("Hours"),
    DAYS("Days"),
    WEEKS("Weeks"),
    MONTHS("Months"),
    LIFETIME("Lifetime"),
}

data class LicenseKeyEntry(
    val key: String,
    val durationLabel: String,
    val deviceLimit: String,
    val createdAt: String,
    val revoked: Boolean = false,
)

enum class AdminPermission(val label: String) {
    MANAGE_KEYS("Manage Keys"),
    BROADCAST("Broadcast"),
    FORCE_BOTS("Force Bots"),
    BYPASS_LIMITS("Bypass Limits"),
}

data class AdminUser(
    val id: String,
    val username: String,
    val isAdmin: Boolean,
    val permissions: Set<AdminPermission>,
)

data class LicenseState(
    val isActivated: Boolean = true,
    val planTitle: String = "Pro • 30 Days",
    val activeKey: String = "FL-9942-FLECKY-2026-PROX",
    val remainingLabel: String = "30 Days",
    val bypassLock: Boolean = false,
)

data class AdvancedSettings(
    val autoReconnect: Boolean = true,
    val antiAfkMovement: Boolean = true,
    val lowLatencyMode: Boolean = false,
    val packetDelayMs: Int = 120,
)
