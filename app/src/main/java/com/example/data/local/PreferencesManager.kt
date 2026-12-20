package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "famapp_prefs")

data class AppPreferences(
    val isLoggedIn: Boolean = true,
    val hideBalance: Boolean = false,
    val appLockEnabled: Boolean = false,
    val alertsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val biometricEnabled: Boolean = true
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val HIDE_BALANCE = booleanPreferencesKey("hide_balance")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val ALERTS_ENABLED = booleanPreferencesKey("alerts_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: true,
            hideBalance = prefs[Keys.HIDE_BALANCE] ?: false,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            alertsEnabled = prefs[Keys.ALERTS_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true
        )
    }

    suspend fun setLoggedIn(value: Boolean) {
        context.dataStore.edit { it[Keys.IS_LOGGED_IN] = value }
    }

    suspend fun setHideBalance(value: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_BALANCE] = value }
    }

    suspend fun setAppLockEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.APP_LOCK_ENABLED] = value }
    }

    suspend fun setAlertsEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.ALERTS_ENABLED] = value }
    }

    suspend fun setHapticsEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = value }
    }

    suspend fun setBiometricEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_ENABLED] = value }
    }
}
