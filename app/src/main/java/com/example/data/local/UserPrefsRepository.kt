package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "akij_khata_prefs")

data class UserPreferencesState(
    val activeProfileId: Long = 0L,
    val lastRouteName: String = "",
    val lastClusterName: String = "",
    val tableZoom: Float = 1.0f,
    val sampleDataSeeded: Boolean = false,
    val sampleDataCleared: Boolean = false,
    val lastBackupAt: Long = 0L
)

class UserPrefsRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_PROFILE_ID = longPreferencesKey("active_profile_id")
        val LAST_ROUTE = stringPreferencesKey("last_route_name")
        val LAST_CLUSTER = stringPreferencesKey("last_cluster_name")
        val TABLE_ZOOM = floatPreferencesKey("table_zoom")
        val SAMPLE_SEEDED = booleanPreferencesKey("sample_data_seeded")
        val SAMPLE_CLEARED = booleanPreferencesKey("sample_data_cleared")
        val LAST_BACKUP_AT = longPreferencesKey("last_backup_at")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        UserPreferencesState(
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: 0L,
            lastRouteName = prefs[Keys.LAST_ROUTE] ?: "",
            lastClusterName = prefs[Keys.LAST_CLUSTER] ?: "",
            tableZoom = prefs[Keys.TABLE_ZOOM] ?: 1.0f,
            sampleDataSeeded = prefs[Keys.SAMPLE_SEEDED] ?: false,
            sampleDataCleared = prefs[Keys.SAMPLE_CLEARED] ?: false,
            lastBackupAt = prefs[Keys.LAST_BACKUP_AT] ?: 0L
        )
    }

    suspend fun setActiveProfileId(id: Long) {
        context.dataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = id }
    }

    suspend fun setLastRouteAndCluster(route: String, cluster: String) {
        context.dataStore.edit {
            it[Keys.LAST_ROUTE] = route
            it[Keys.LAST_CLUSTER] = cluster
        }
    }

    suspend fun setTableZoom(zoom: Float) {
        context.dataStore.edit { it[Keys.TABLE_ZOOM] = zoom.coerceIn(0.70f, 1.55f) }
    }

    suspend fun markSampleSeeded() {
        context.dataStore.edit {
            it[Keys.SAMPLE_SEEDED] = true
            it[Keys.SAMPLE_CLEARED] = false
        }
    }

    suspend fun markSampleCleared() {
        context.dataStore.edit {
            it[Keys.SAMPLE_CLEARED] = true
        }
    }

    suspend fun setLastBackupAt(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_BACKUP_AT] = timestamp }
    }
}
