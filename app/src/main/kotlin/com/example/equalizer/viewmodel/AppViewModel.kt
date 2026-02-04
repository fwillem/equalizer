package com.example.equalizer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.equalizer.clock.PartyResult
import com.example.equalizer.data.EqualizerPreferences
import com.example.equalizer.data.SavedPlayer
import com.example.equalizer.data.model.PlayerType
import com.example.equalizer.utils.Constants
import com.example.equalizer.utils.Debug
import com.example.equalizer.utils.TRACE
import com.example.equalizer.utils.TraceLogLevel.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {

    // Persistent State via DataStore
    private val context = app.applicationContext

    private val _savedPlayers = MutableStateFlow<List<SavedPlayer>>(emptyList())
    val savedPlayers: StateFlow<List<SavedPlayer>> = _savedPlayers

    private val _savedPointLimit = MutableStateFlow(Constants.GAME_MAX_POINT_LIMIT)
    val savedPointLimit: StateFlow<Int> = _savedPointLimit

    private val _savedDebug = MutableStateFlow(Debug())
    val savedDebug: StateFlow<Debug> = _savedDebug

    private val _savedPartyResults = MutableStateFlow<List<PartyResult>>(emptyList())
    val savedPartyResults: StateFlow<List<PartyResult>> = _savedPartyResults

    private val _activeHistoryStore = MutableStateFlow(1)
    val activeHistoryStore: StateFlow<Int> = _activeHistoryStore

    private var resultsJob: Job? = null

    init {
        // --- DATA MIGRATION CHECK ---
        viewModelScope.launch {
            com.example.equalizer.data.MigrationManager.checkAndMigrate(context)
        }

        // Load DataStore values as soon as ViewModel is created!
        viewModelScope.launch {
            EqualizerPreferences.playersFlow(context).collect { playersOrNull ->
                if (playersOrNull == null) {
                    TRACE(INFO) { "No players found in DataStore. Using default players." }
                    _savedPlayers.value = listOf(
                        SavedPlayer(
                            Constants.DEFAULT_LOCAL_PLAYER_NAME,
                            Constants.DEFAULT_LOCAL_PLAYER_AVATAR, PlayerType.LOCAL
                        ),
                        SavedPlayer(
                            Constants.DEFAULT_SECOND_PLAYER_NAME,
                            Constants.DEFAULT_SECOND_PLAYER_AVATAR,
                            PlayerType.AI // Labelled AI but just "Player 2" in this context
                        )
                    )
                } else {
                    _savedPlayers.value = playersOrNull
                }
            }
        }

        viewModelScope.launch {
            EqualizerPreferences.pointLimitFlow(context).collect { limitOrNull ->
                if (limitOrNull == null) {
                    TRACE(INFO) { "No point limit found in DataStore. Using default pointLimit = ${Constants.GAME_DEFAULT_POINT_LIMIT}." }
                    _savedPointLimit.value = Constants.GAME_DEFAULT_POINT_LIMIT
                } else {
                    TRACE(DEBUG) { "Loaded pointLimit from DataStore: $limitOrNull" }
                    _savedPointLimit.value = limitOrNull
                }
            }
        }

        viewModelScope.launch {
            EqualizerPreferences.debugFlow(context).collect { debugOrNull ->
                if (debugOrNull == null) {
                    TRACE(INFO) { "No debug found in DataStore. Using default debug = ${Debug()}." }
                    _savedDebug.value = Debug()
                } else {
                    TRACE(DEBUG) { "Loaded debug from DataStore: $debugOrNull" }
                    _savedDebug.value = debugOrNull
                }
            }
        }

        viewModelScope.launch {
            EqualizerPreferences.activeHistoryStoreFlow(context).collect { store ->
                _activeHistoryStore.value = store
                // When store changes, re-boot the results flow
                resultsJob?.cancel()
                resultsJob = viewModelScope.launch {
                    EqualizerPreferences.partyResultsFlow(context, store).collect { resultsOrNull ->
                        if (resultsOrNull.isNullOrEmpty()) {
                            TRACE(INFO) { "No party results found in Store $store. Starting empty." }
                            _savedPartyResults.value = emptyList()

                        } else {
                            TRACE(DEBUG) { "Loaded party results from Store $store: ${resultsOrNull.size}" }
                            _savedPartyResults.value = resultsOrNull
                        }
                    }
                }
            }
        }
    }

    fun savePlayers(players: List<SavedPlayer>) {
        _savedPlayers.value = players
        viewModelScope.launch {
            EqualizerPreferences.setPlayers(context, players)
            TRACE(DEBUG) { "💾 Saved players: $players" }
        }
    }

    fun savePartyResults(partyResults: List<PartyResult>) {
        _savedPartyResults.value = partyResults
        viewModelScope.launch {
            EqualizerPreferences.setPartyResults(context, _activeHistoryStore.value, partyResults)
            TRACE(DEBUG) { "💾 Saved party results to Store ${_activeHistoryStore.value}: $partyResults" }
        }
    }

    fun appendPartyResult(result: PartyResult) {
        val newList = (_savedPartyResults.value + result)
            .takeLast(Constants.MAX_PARTY_RESULTS)

        _savedPartyResults.value = newList

        viewModelScope.launch {
            EqualizerPreferences.setPartyResults(context, _activeHistoryStore.value, newList)
            TRACE(DEBUG) { "💾 Saved party result to Store ${_activeHistoryStore.value}. Total=${newList.size}" }
        }
    }

    fun saveActiveHistoryStore(store: Int) {
        viewModelScope.launch {
            EqualizerPreferences.setActiveHistoryStore(context, store)
        }
    }

    fun savePointLimit(limit: Int) {
        _savedPointLimit.value = limit
        viewModelScope.launch {
            EqualizerPreferences.setPointLimit(context, limit)
            TRACE(DEBUG) { "💾 Saved pointLimit: $limit" }
        }
    }

    fun saveDebug(debug: Debug) {
        _savedDebug.value = debug
        viewModelScope.launch {
            EqualizerPreferences.setDebug(context, debug)
            TRACE(DEBUG) { "💾 Saved Debug: $debug" }
        }
    }

    fun deletePartyResult(result: PartyResult) {
        val currentList = _savedPartyResults.value
        val newList = currentList.filter { it.partyDateMs != result.partyDateMs }
        _savedPartyResults.value = newList
        
        viewModelScope.launch {
            EqualizerPreferences.setPartyResults(context, _activeHistoryStore.value, newList)
            TRACE(DEBUG) { "🗑️ Deleted party result. New Total=${newList.size}" }
        }
    }
}
