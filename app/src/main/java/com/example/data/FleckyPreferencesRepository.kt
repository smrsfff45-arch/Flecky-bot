package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AdvancedSettings
import com.example.model.LicenseState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fleckyDataStore: DataStore<Preferences> by preferencesDataStore(name = "fleckybot_prefs")

data class PersistedSettings(
    val licenseState: LicenseState = LicenseState(),
    val adminUnlocked: Boolean = true,
    val advancedSettings: AdvancedSettings = AdvancedSettings(),
)

class FleckyPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_ACTIVATED = booleanPreferencesKey("is_activated")
        val PLAN_TITLE = stringPreferencesKey("plan_title")
        val ACTIVE_KEY = stringPreferencesKey("active_key")
        val REMAINING_LABEL = stringPreferencesKey("remaining_label")
        val BYPASS_LOCK = booleanPreferencesKey("bypass_lock")
        val ADMIN_UNLOCKED = booleanPreferencesKey("admin_unlocked")
        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
        val ANTI_AFK = booleanPreferencesKey("anti_afk")
        val LOW_LATENCY = booleanPreferencesKey("low_latency")
        val PACKET_DELAY_MS = intPreferencesKey("packet_delay_ms")
    }

    val settingsFlow: Flow<PersistedSettings> = context.fleckyDataStore.data.map { prefs ->
        PersistedSettings(
            licenseState = LicenseState(
                isActivated = prefs[Keys.IS_ACTIVATED] ?: true,
                planTitle = prefs[Keys.PLAN_TITLE] ?: "Pro • 30 Days",
                activeKey = prefs[Keys.ACTIVE_KEY] ?: "FL-9942-FLECKY-2026-PROX",
                remainingLabel = prefs[Keys.REMAINING_LABEL] ?: "30 Days",
                bypassLock = prefs[Keys.BYPASS_LOCK] ?: false,
            ),
            adminUnlocked = prefs[Keys.ADMIN_UNLOCKED] ?: true,
            advancedSettings = AdvancedSettings(
                autoReconnect = prefs[Keys.AUTO_RECONNECT] ?: true,
                antiAfkMovement = prefs[Keys.ANTI_AFK] ?: true,
                lowLatencyMode = prefs[Keys.LOW_LATENCY] ?: false,
                packetDelayMs = prefs[Keys.PACKET_DELAY_MS] ?: 120,
            ),
        )
    }

    suspend fun saveLicenseState(state: LicenseState) {
        context.fleckyDataStore.edit { prefs ->
            prefs[Keys.IS_ACTIVATED] = state.isActivated
            prefs[Keys.PLAN_TITLE] = state.planTitle
            prefs[Keys.ACTIVE_KEY] = state.activeKey
            prefs[Keys.REMAINING_LABEL] = state.remainingLabel
            prefs[Keys.BYPASS_LOCK] = state.bypassLock
        }
    }

    suspend fun saveAdminUnlocked(unlocked: Boolean) {
        context.fleckyDataStore.edit { prefs ->
            prefs[Keys.ADMIN_UNLOCKED] = unlocked
        }
    }

    suspend fun saveAdvancedSettings(settings: AdvancedSettings) {
        context.fleckyDataStore.edit { prefs ->
            prefs[Keys.AUTO_RECONNECT] = settings.autoReconnect
            prefs[Keys.ANTI_AFK] = settings.antiAfkMovement
            prefs[Keys.LOW_LATENCY] = settings.lowLatencyMode
            prefs[Keys.PACKET_DELAY_MS] = settings.packetDelayMs
        }
    }

    suspend fun resetDefaults() {
        context.fleckyDataStore.edit { it.clear() }
    }
}
