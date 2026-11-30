package com.welfare.app.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.welfare.app.domain.model.Role
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session_prefs")

/**
 * Persists the logged-in user across app restarts using DataStore Preferences.
 * Staff sessions also track [LAST_ACTIVITY] to support an idle-timeout (default 30 minutes).
 */
class SessionManager(private val context: Context) {

    data class Session(val userId: Long, val role: Role, val displayName: String)

    val sessionFlow: Flow<Session?> = context.dataStore.data.map { prefs ->
        val id = prefs[USER_ID] ?: return@map null
        val role = prefs[USER_ROLE]?.let { runCatching { Role.valueOf(it) }.getOrNull() } ?: return@map null
        val name = prefs[USER_NAME] ?: ""
        Session(id, role, name)
    }

    suspend fun current(): Session? = sessionFlow.first()

    suspend fun save(userId: Long, role: Role, displayName: String) {
        context.dataStore.edit {
            it[USER_ID] = userId
            it[USER_ROLE] = role.name
            it[USER_NAME] = displayName
            it[LAST_ACTIVITY] = System.currentTimeMillis()
        }
    }

    suspend fun touch() {
        context.dataStore.edit { it[LAST_ACTIVITY] = System.currentTimeMillis() }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }

    /** Returns true if a staff session has expired due to inactivity. */
    suspend fun isStaffSessionExpired(timeoutMs: Long = 30 * 60_000): Boolean {
        val prefs = context.dataStore.data.first()
        val role = prefs[USER_ROLE]?.let { runCatching { Role.valueOf(it) }.getOrNull() } ?: return false
        if (!role.isStaff()) return false
        val last = prefs[LAST_ACTIVITY] ?: return false
        return System.currentTimeMillis() - last > timeoutMs
    }

    companion object {
        private val USER_ID = longPreferencesKey("user_id")
        private val USER_ROLE = stringPreferencesKey("user_role")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val LAST_ACTIVITY = longPreferencesKey("last_activity")
    }
}
