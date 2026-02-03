package com.example.equalizer.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.equalizer.clock.PartyResult
import com.example.equalizer.utils.Constants.DATASTORE_NAME
import com.example.equalizer.utils.Debug
import com.example.equalizer.utils.TRACE
import com.example.equalizer.utils.TraceLogLevel.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Extension property to get the DataStore instance
val Context.dataStore by preferencesDataStore(name = DATASTORE_NAME)

object EqualizerPreferences {
    private val PLAYERS_KEY = stringPreferencesKey("players_json")
    private val POINT_LIMIT_KEY = intPreferencesKey("point_limit")
    private val DEBUG_KEY = stringPreferencesKey("debug")
    private val ACTIVE_HISTORY_STORE_KEY = intPreferencesKey("active_history_store")
    private val PARTY_RESULTS_KEY = stringPreferencesKey("party_results")
    private val PARTY_RESULTS_KEY_2 = stringPreferencesKey("party_results_2")
    private val SCHEMA_VERSION_KEY = intPreferencesKey("schema_version")

    private fun getResultsKey(store: Int) = if (store == 2) PARTY_RESULTS_KEY_2 else PARTY_RESULTS_KEY


    // ----- Flow for Saved Players (nullable!) -----
    fun playersFlow(context: Context): Flow<List<SavedPlayer>?> =
        context.dataStore.data.map { prefs ->
            val json = prefs[PLAYERS_KEY]
            if (json.isNullOrBlank()) {
                TRACE(INFO) { "No players found in DataStore (key missing or blank)" }
                null
            } else {
                try {
                    val players = Json.decodeFromString<List<SavedPlayer>>(json)
                    TRACE(DEBUG) { "Decoded players from DataStore: $players" }
                    players
                } catch (e: Exception) {
                    TRACE(ERROR) { "Failed to decode players from DataStore: $e" }
                    null
                }
            }
        }

    // ----- Save Players -----
    suspend fun setPlayers(context: Context, players: List<SavedPlayer>) {
        val json = Json.encodeToString(players)
        context.dataStore.edit { prefs ->
            prefs[PLAYERS_KEY] = json
        }
        TRACE(DEBUG) { "Saved players to DataStore: $players" }
    }

    // ----- Flow for Point Limit (nullable!) -----
    fun pointLimitFlow(context: Context): Flow<Int?> =
        context.dataStore.data.map { prefs ->
            val value = prefs[POINT_LIMIT_KEY]
            if (value == null) {
                TRACE(INFO) { "No point limit found in DataStore (key missing)" }
            } else {
                TRACE(DEBUG) { "Loaded point limit from DataStore: $value" }
            }
            value
        }


    // ----- Save Point Limit -----
    suspend fun setPointLimit(context: Context, limit: Int) {
        context.dataStore.edit { prefs ->
            prefs[POINT_LIMIT_KEY] = limit
        }
        TRACE(DEBUG) { "Saved point limit to DataStore: $limit" }
    }

    // ----- Flow Debug (i.e. restore debug red from memory) (nullable!) -----
    fun debugFlow(context: Context): Flow<Debug?> =
        context.dataStore.data.map { prefs ->
            val json = prefs[DEBUG_KEY]
            (if (json == null) {
                TRACE(INFO) { "No debug found in DataStore (key missing or blank)" }
                null
            } else {
                try {
                    val debug = Json.decodeFromString<Debug>(json)
                    TRACE(DEBUG) { "Decoded debug from DataStore: $debug" }
                    debug
                } catch (e: Exception) {
                    TRACE(ERROR) { "Failed to decode debug from DataStore: $e" }
                    null
                }
            }) as Debug?
        }



    // ----- Save Debug -----
    suspend fun setDebug(context: Context, debug: Debug) {
        val json = Json.encodeToString(debug)
        context.dataStore.edit { prefs ->
            prefs[DEBUG_KEY] = json
        }
        TRACE(DEBUG) { "Saved debug to DataStore: $debug" }
    }

    // Flow for active history store (1 or 2)
    fun activeHistoryStoreFlow(context: Context): Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs[ACTIVE_HISTORY_STORE_KEY] ?: 1
        }

    suspend fun setActiveHistoryStore(context: Context, store: Int) {
        context.dataStore.edit { prefs ->
            prefs[ACTIVE_HISTORY_STORE_KEY] = store
        }
    }

    // Flow party Results for a specific store
    fun partyResultsFlow(context: Context, store: Int): Flow<List<PartyResult>?> =
        context.dataStore.data.map { prefs ->
            val json = prefs[getResultsKey(store)]
            if (json.isNullOrBlank()) {
                TRACE(INFO) { "No party results found in Store $store" }
                null
            } else {
                try {
                    val partyResults = Json.decodeFromString<List<PartyResult>>(json)
                    TRACE(DEBUG) { "Decoded party results from Store $store: ${partyResults.size}" }
                    partyResults
                } catch (e: Exception) {
                    TRACE(ERROR) { "Failed to decode party results from Store $store: $e" }
                    null
                }
            }
        }

    // Save Party Results to a specific store
    suspend fun setPartyResults(context: Context, store: Int, partyResults: List<PartyResult>) {
        val json = Json.encodeToString(partyResults)
        context.dataStore.edit { prefs ->
            prefs[getResultsKey(store)] = json
        }
    }

    // --- Schema Version Support ---

    /**
     * Reads the current schema version.
     * Returns 0 (or missing) if no version is stored.
     */
    fun schemaVersionFlow(context: Context): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[SCHEMA_VERSION_KEY] ?: 0
        }
    }

    suspend fun setSchemaVersion(context: Context, version: Int) {
        context.dataStore.edit { preferences ->
            preferences[SCHEMA_VERSION_KEY] = version
        }
    }

    suspend fun debugClearAll(context: Context) {
        context.dataStore.edit { it.clear() }
    }

}
