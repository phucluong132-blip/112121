package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.StorePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ldpDataStore: DataStore<Preferences> by preferencesDataStore(name = "ldp_store_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val AUTO_UPDATE = booleanPreferencesKey("auto_update")
        val REDUCE_BLUR = booleanPreferencesKey("reduce_blur")
        val REMOTE_FEED_URL = stringPreferencesKey("remote_feed_url")
        val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")
        val PURGED_LEGACY = booleanPreferencesKey("purged_v2_empty")
        val OFFICIAL_LDP_VPN_SEEDED = booleanPreferencesKey("official_ldp_vpn_seeded")
    }

    val preferencesFlow: Flow<StorePreferences> = context.ldpDataStore.data.map { prefs ->
        StorePreferences(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            autoUpdate = prefs[Keys.AUTO_UPDATE] ?: true,
            reduceBlur = prefs[Keys.REDUCE_BLUR] ?: false,
            remoteFeedUrl = prefs[Keys.REMOTE_FEED_URL] ?: "",
            lastSyncTime = prefs[Keys.LAST_SYNC_TIME] ?: 0L
        )
    }

    val isLegacyPurgedFlow: Flow<Boolean> = context.ldpDataStore.data.map { prefs ->
        prefs[Keys.PURGED_LEGACY] ?: false
    }

    val isOfficialVpnSeededFlow: Flow<Boolean> = context.ldpDataStore.data.map { prefs ->
        prefs[Keys.OFFICIAL_LDP_VPN_SEEDED] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.ldpDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setAutoUpdate(enabled: Boolean) {
        context.ldpDataStore.edit { it[Keys.AUTO_UPDATE] = enabled }
    }

    suspend fun setReduceBlur(enabled: Boolean) {
        context.ldpDataStore.edit { it[Keys.REDUCE_BLUR] = enabled }
    }

    suspend fun setRemoteFeedUrl(url: String) {
        context.ldpDataStore.edit { it[Keys.REMOTE_FEED_URL] = url.trim() }
    }

    suspend fun setLastSyncTime(timestamp: Long) {
        context.ldpDataStore.edit { it[Keys.LAST_SYNC_TIME] = timestamp }
    }

    suspend fun markLegacyPurged() {
        context.ldpDataStore.edit { it[Keys.PURGED_LEGACY] = true }
    }

    suspend fun markOfficialVpnSeeded() {
        context.ldpDataStore.edit { it[Keys.OFFICIAL_LDP_VPN_SEEDED] = true }
    }
}
