package com.example.equalizer.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.equalizer.clock.PartyResult
import com.example.equalizer.clock.toDebugListString
import com.example.equalizer.clock.toDebugString
import com.example.equalizer.data.SavedPlayer
import com.example.equalizer.data.NidoPreferences
import com.example.equalizer.data.model.Hand
import com.example.equalizer.data.model.PlayerType
import com.example.equalizer.utils.Constants
import com.example.equalizer.utils.TRACE
import com.example.equalizer.utils.TraceLogLevel.*
import kotlinx.coroutines.launch
import com.example.equalizer.utils.Debug
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest

class GameViewModel(app: Application) : AndroidViewModel(app), IGameViewModelPreview {

    // Persistent State via DataStore
    private val context = app.applicationContext

    private val _savedPlayers = MutableStateFlow<List<SavedPlayer>>(emptyList())
    override val savedPlayers: StateFlow<List<SavedPlayer>> = _savedPlayers

    private val _savedPointLimit = MutableStateFlow(Constants.GAME_MAX_POINT_LIMIT)
    override val savedPointLimit: StateFlow<Int> = _savedPointLimit

    private val _savedDebug = MutableStateFlow(Debug())
    override val savedDebug: StateFlow<Debug> = _savedDebug

    private val _savedPartyResults = MutableStateFlow<List<PartyResult>>(emptyList())
    override val savedPartyResults: StateFlow<List<PartyResult>> = _savedPartyResults

    private val _activeHistoryStore = MutableStateFlow(1)
    override val activeHistoryStore: StateFlow<Int> = _activeHistoryStore

    private var resultsJob: Job? = null

    // Désormais, le ViewModel expose simplement l'état du GameManager
    override val gameState = GameManager.gameState


    init {
        // Load DataStore values as soon as ViewModel is created!
        viewModelScope.launch {
            NidoPreferences.playersFlow(context).collect { playersOrNull ->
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
                            PlayerType.AI // Assuming the second player is AI by default
                        )
                    )
                } else {
                    _savedPlayers.value = playersOrNull
                }
            }
        }

        viewModelScope.launch {
            NidoPreferences.pointLimitFlow(context).collect { limitOrNull ->
                if (limitOrNull == null) {
                    TRACE(INFO) { "No point limit found in DataStore. Using default pointLimit = ${Constants.GAME_DEFAULT_POINT_LIMIT}." }
                    _savedPointLimit.value = Constants.GAME_DEFAULT_POINT_LIMIT
                } else {
                    TRACE(DEBUG) { "Loaded pointLimit from DataStore: $limitOrNull" }
                    _savedPointLimit.value = limitOrNull
                }
                TRACE(VERBOSE) { "Current savedPointLimit state: ${_savedPointLimit.value}" }
            }
        }

        viewModelScope.launch {
            NidoPreferences.debugFlow(context).collect { debugOrNull ->
                if (debugOrNull == null) {
                    TRACE(INFO) { "No debug found in DataStore. Using default debug = ${Debug()}." }
                    _savedDebug.value = Debug()
                } else {
                    TRACE(DEBUG) { "Loaded pointLimit from DataStore: $debugOrNull" }
                    _savedDebug.value = debugOrNull
                }
                TRACE(VERBOSE) { "Current savedDebug state: ${_savedDebug.value}" }
            }
        }

        viewModelScope.launch {
            NidoPreferences.activeHistoryStoreFlow(context).collect { store ->
                _activeHistoryStore.value = store
                // When store changes, re-boot the results flow
                resultsJob?.cancel()
                resultsJob = viewModelScope.launch {
                    NidoPreferences.partyResultsFlow(context, store).collect { resultsOrNull ->
                        if (resultsOrNull == null) {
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


    override fun savePlayers(players: List<SavedPlayer>) {
        _savedPlayers.value = players
        viewModelScope.launch {
            NidoPreferences.setPlayers(context, players)
            TRACE(DEBUG) { "💾 Saved players: $players" }
        }
    }

    override fun savePartyResults(partyResults: List<PartyResult>) {
        _savedPartyResults.value = partyResults
        viewModelScope.launch {
            NidoPreferences.setPartyResults(context, _activeHistoryStore.value, partyResults)
            TRACE(DEBUG) { "💾 Saved party results to Store ${_activeHistoryStore.value}: $partyResults" }
        }
    }


    override fun appendPartyResult(result: PartyResult) {
        val newList = (_savedPartyResults.value + result)
            .takeLast(Constants.MAX_PARTY_RESULTS)

        _savedPartyResults.value = newList

        viewModelScope.launch {
            NidoPreferences.setPartyResults(context, _activeHistoryStore.value, newList)
            TRACE(DEBUG) { "💾 Saved party result to Store ${_activeHistoryStore.value}. Total=${newList.size}" }
        }
    }

    override fun saveActiveHistoryStore(store: Int) {
        viewModelScope.launch {
            NidoPreferences.setActiveHistoryStore(context, store)
        }
    }

    override fun savePointLimit(limit: Int) {
        _savedPointLimit.value = limit
        viewModelScope.launch {
            NidoPreferences.setPointLimit(context, limit)
            TRACE(DEBUG) { "💾 Saved pointLimit: $limit" }
        }
    }

    override fun saveDebug(debug: Debug) {
        _savedDebug.value = debug

        viewModelScope.launch {
            NidoPreferences.setDebug(context, debug)
            TRACE(DEBUG) { "💾 Saved Debug: $debug" }
        }
    }



    override fun updateGameState(newState: GameState) {
        val oldState = gameState.value  // Get the previous state

        // Log the full new state.
        TRACE(VERBOSE) { "🔄 Updating GameState: $newState" }

        // Detect changes and log only those.
        val changes = mutableListOf<String>()

        // Compare players individually.
        oldState.players.zip(newState.players).forEach { (oldPlayer, newPlayer) ->
            val playerChanges = mutableListOf<String>()
            if (oldPlayer.hand != newPlayer.hand) playerChanges.add("🃏 hand: ${oldPlayer.hand} ➝ ${newPlayer.hand}")
            if (oldPlayer.score != newPlayer.score) playerChanges.add("🏆 score: ${oldPlayer.score} ➝ ${newPlayer.score}")
            if (oldPlayer.playerType != newPlayer.playerType) playerChanges.add("👤 playerType: ${oldPlayer.playerType} ➝ ${newPlayer.playerType}")

            if (playerChanges.isNotEmpty()) {
                changes.add("👤 Player '${oldPlayer.name}':\n  ${playerChanges.joinToString("\n  ")}")
            }
        }

        // Compare other fields in GameState.
        if (oldState.deck != newState.deck) changes.add("🎴 deck: ${oldState.deck} ➝ ${newState.deck}")
        if (oldState.discardPile != newState.discardPile) changes.add("🗑 discardPile: ${oldState.discardPile} ➝ ${newState.discardPile}")
        if (oldState.startingPlayerIndex != newState.startingPlayerIndex) changes.add("🔢 startingPlayerIndex: ${oldState.startingPlayerIndex} ➝ ${newState.startingPlayerIndex}")
        if (oldState.currentPlayerIndex != newState.currentPlayerIndex) changes.add("🎯 currentPlayerIndex: ${oldState.currentPlayerIndex} ➝ ${newState.currentPlayerIndex}")
        if (oldState.currentPlayerId != newState.currentPlayerId) changes.add("🆔 currentPlayerId: ${oldState.currentPlayerId} ➝ ${newState.currentPlayerId}")
        if (oldState.multiplayerState != newState.multiplayerState) changes.add("🌐 multiplayerState: ${oldState.multiplayerState} ➝ ${newState.multiplayerState}")
        if (oldState.currentCombinationOnMat != newState.currentCombinationOnMat) changes.add("🟨 currentCombinationOnMat: ${oldState.currentCombinationOnMat} ➝ ${newState.currentCombinationOnMat}")
        if (oldState.gameDialogEvent != newState.gameDialogEvent) changes.add("🎲 gameDialogEvent: ${oldState.gameDialogEvent} ➝ ${newState.gameDialogEvent}")
        if (oldState.appDialogEvent != newState.appDialogEvent) changes.add("🎲 appDialogEvent: ${oldState.appDialogEvent} ➝ ${newState.appDialogEvent}")
        if (oldState.skipCount != newState.skipCount) changes.add("⏭ skipCount: ${oldState.skipCount} ➝ ${newState.skipCount}")
        if (oldState.pointLimit != newState.pointLimit) changes.add("🎯 pointLimit: ${oldState.pointLimit} ➝ ${newState.pointLimit}")
        if (oldState.soundEffectVolume != newState.soundEffectVolume) changes.add("🔊 soundEffectVolume: ${oldState.soundEffectVolume} ➝ ${newState.soundEffectVolume}")
        if (oldState.soundMusicVolume != newState.soundMusicVolume) changes.add("🎵 soundMusicVolume: ${oldState.soundMusicVolume} ➝ ${newState.soundMusicVolume}")
        if (oldState.pendingSounds != newState.pendingSounds) changes.add("🔊 pendingSounds: ${oldState.pendingSounds} ➝ ${newState.pendingSounds}")
        if (oldState.pendingMusic != newState.pendingMusic) changes.add("🎵 pendingMusic: ${oldState.pendingMusic} ➝ ${newState.pendingMusic}")
        if (oldState.aiTimerDuration != newState.aiTimerDuration) changes.add("⏱ aiTimerDuration: ${oldState.aiTimerDuration} ➝ ${newState.aiTimerDuration}")

        if (oldState.turnId != newState.turnId) changes.add("🔄 turnId: ${oldState.turnId} ➝ ${newState.turnId}")
        if (oldState.turnHintMsg != newState.turnHintMsg) changes.add("💬 turnHintMsg: ${oldState.turnHintMsg} ➝ ${newState.turnHintMsg}")
        if (oldState.bannerMsg != newState.bannerMsg) changes.add("📢 bannerMsg: ${oldState.bannerMsg} ➝ ${newState.bannerMsg}")
        if (oldState.turnInfo != newState.turnInfo) changes.add("💡 turnInfo: ${oldState.turnInfo} ➝ ${newState.turnInfo}")

        // Print only changed values.
        if (changes.isNotEmpty()) {
            TRACE(VERBOSE) { "🔄 GameState changes:\n${changes.joinToString("\n")}" }
        } else {
            TRACE(VERBOSE) { "🔄 No changes in GameState." }
        }

        // Apply the new state.
        GameManager.updateGameState(
            players = if (newState.players.isNotEmpty()) newState.players else oldState.players,
            deck = if (newState.deck.isNotEmpty()) newState.deck else oldState.deck,
            discardPile = newState.discardPile,
            startingPlayerIndex = newState.startingPlayerIndex,
            currentPlayerIndex = newState.currentPlayerIndex,
            multiplayerState = newState.multiplayerState,
            currentPlayerId = newState.currentPlayerId,
            currentCombinationOnMat = newState.currentCombinationOnMat,
            skipCount = newState.skipCount,
            turnInfo = newState.turnInfo,
            pointLimit = newState.pointLimit,
            soundEffectVolume = newState.soundEffectVolume,
            soundMusicVolume = newState.soundMusicVolume,
            pendingSounds = newState.pendingSounds,
            pendingMusic = newState.pendingMusic,
            appDialogEvent = newState.appDialogEvent,
            gameDialogEvent = newState.gameDialogEvent,
            turnId = newState.turnId,
        )
    }

    override fun updatePlayerHand(playerIndex: Int, newHand: Hand) {
        GameManager.updatePlayerHand(playerIndex, newHand)
        TRACE(DEBUG) { "🔃 Updated Player($playerIndex) hand: ${newHand.cards}" }
    }
}
