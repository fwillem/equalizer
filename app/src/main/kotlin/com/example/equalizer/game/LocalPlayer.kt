package com.example.equalizer.game


import com.example.equalizer.data.model.*
import com.example.equalizer.utils.Constants
import com.example.equalizer.utils.TRACE
import com.example.equalizer.utils.TraceLogLevel.*
import java.util.UUID



class LocalPlayer(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String,
    override val avatar: String,
    override var score: Int = Constants.GAME_DEFAULT_POINT_LIMIT,
    override val hand: Hand = Hand(),
) : Player {
    override val playerType: PlayerType = PlayerType.LOCAL

    override fun play(gameManager: IGameManager): PlayerAction {
        // For LocalPlayer, the UI handles moves.
        // Return a default SKIP action
        TRACE(FATAL) { "LocalPlayer.play() should not be called!" }

        return PlayerAction(
            actionType = PlayerActionType.SKIP,
            comment = "Local move is handled by UI"
        )
    }

    override fun copy(
        id: String,
        name: String,
        avatar: String,
        score: Int,
        hand: Hand,
    ): Player {
        return LocalPlayer(id, name, avatar, score, hand)
    }

    override fun toString(): String {
        return "LocalPlayer(id='$id', name='$name', avatar='$avatar', playerType=$playerType, score=$score, hand=$hand)"
    }
}
