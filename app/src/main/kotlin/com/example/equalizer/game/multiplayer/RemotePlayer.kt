package com.example.equalizer.game.multiplayer

import com.example.equalizer.data.model.*
import com.example.equalizer.game.IGameManager
import com.example.equalizer.utils.Constants
import com.example.equalizer.utils.TRACE
import com.example.equalizer.utils.TraceLogLevel.*
import java.util.UUID


class RemotePlayer(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String,
    override val avatar: String,
    override var score: Int = Constants.GAME_DEFAULT_POINT_LIMIT,
    override val hand: Hand = Hand(),
) : Player {
    override val playerType: PlayerType = PlayerType.REMOTE

    override fun play(gameManager: IGameManager): PlayerAction {
        // TODO need to implement it
        // Return a default SKIP action
        TRACE(ERROR) { "Not implemented yet" }

        return PlayerAction(
            actionType = PlayerActionType.SKIP,
            comment = "Remote move isn't supported yet !!!"
        )
    }


    override fun copy(
        id: String,
        name: String,
        avatar: String,
        score: Int,
        hand: Hand,
    ): Player {
        return RemotePlayer(id, name, avatar, score, hand)
    }

    override fun toString(): String {
        return "RemotePlayer(id='$id', name='$name', avatar='$avatar', playerType=$playerType, score=$score, hand=$hand)"
    }
}
