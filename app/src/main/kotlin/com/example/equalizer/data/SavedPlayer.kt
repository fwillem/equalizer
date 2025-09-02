package com.example.equalizer.data

import androidx.compose.runtime.mutableStateListOf
import com.example.equalizer.data.model.Player
import com.example.equalizer.data.model.PlayerType
import com.example.equalizer.game.LocalPlayer
import com.example.equalizer.game.ai.AIPlayer
import com.example.equalizer.game.multiplayer.RemotePlayer

import kotlinx.serialization.Serializable

@Serializable
data class SavedPlayer(
    val name: String,
    val avatar: String,
    val playerType: PlayerType
) {
    // Convert SavedPlayer back to a real Player instance
    fun toPlayer(id: String): Player =
        when (playerType) {
            PlayerType.LOCAL -> LocalPlayer(
                id = id,
                name = name,
                avatar = avatar,
                score = 0, // or your desired default
                hand = com.example.equalizer.data.model.Hand(mutableStateListOf()),
            )
            PlayerType.AI -> AIPlayer(
                id = id,
                name = name,
                avatar = avatar,
                score = 0, // or your desired default
                hand = com.example.equalizer.data.model.Hand(mutableStateListOf()),
            )
            PlayerType.REMOTE -> RemotePlayer(
                id = id,
                name = name,
                avatar = avatar,
                score = 0, // or your desired default
                hand = com.example.equalizer.data.model.Hand(mutableStateListOf()),
            )
        }

    companion object {
        // Convert from a Player to a SavedPlayer
        fun fromPlayer(player: Player): SavedPlayer = SavedPlayer(
            name = player.name,
            avatar = player.avatar,
            playerType = player.playerType
        )
    }
}
