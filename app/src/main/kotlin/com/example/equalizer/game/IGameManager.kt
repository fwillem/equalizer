package com.example.equalizer.game

import com.example.equalizer.data.model.Hand
import com.example.equalizer.events.AppDialogEvent
import com.example.equalizer.events.GameDialogEvent
import com.example.equalizer.game.multiplayer.MultiplayerState

interface IGameManager : IGameStateProvider, IGameActions {
    fun updatePlayerHand(playerIndex: Int, hand: Hand)
    fun setAppDialogEvent(event: AppDialogEvent)
    fun clearAppDialogEvent()

    fun setGameDialogEvent(event: GameDialogEvent)
    fun clearGameDialogEvent()

    /** Consume a one-shot sound so it won’t replay on recomposition. */
    fun consumeSound(effect: SoundEffect)
    fun consumeMusic(cmd: MusicCommand)
    fun consumeNotice(notice: UiNotice)

    // 🟢 Network related actions
    /** Send a lightweight chat/ping message to a specific remote player. */
    fun chatWithRemotePlayer(remotePlayerId: String, text: String)

    /** Convenience: ping a predefined test peer if available (loopback scenario). */
    fun pingTestPeerIfPossible()

    // Multiplayer state wiring (kept in GameState)
    fun setMultiplayerState(state: MultiplayerState?)
    fun getMultiplayerState(): MultiplayerState?

    // Quick actions for tests (no UI list, auto-pick the first open room)
    fun hostQuickRoom(myUid: String)
    fun joinQuickRoom(myUid: String)

    fun autoQuickConnect(myUid: String)

    }