package com.example.equalizer.ui.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.example.equalizer.data.model.Hand
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.stringResource
import com.example.equalizer.R
import com.example.equalizer.events.GameDialogEvent
import com.example.equalizer.game.LocalPlayer
import com.example.equalizer.game.ai.AIPlayer
import com.example.equalizer.game.FakeGameManager
import com.example.equalizer.ui.LocalGameManager
import com.example.equalizer.ui.preview.EqualizerPreview

@Composable
fun RoundOverDialog(event: GameDialogEvent.RoundOver, onExit: () -> Unit) { // 🚀 Updated to use playersHandScore as List<Pair<Player, Int>>
    val gameManager = LocalGameManager.current

    AlertDialog(
        onDismissRequest = { gameManager.clearGameDialogEvent() ; onExit()},
        title = {
            Text(stringResource(R.string.won_this_round, event.winner.name))
        },
        text = {
            Column {
                // 🚀 Display each player's score from the list of pairs
                event.playersHandScore.forEach { (player, score) ->
                    Text(text = "${player.name}: $score", fontSize = 16.sp)

                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { gameManager.clearGameDialogEvent() ; onExit()}
            ) {
                Text(stringResource(R.string.ok))
            }
        },
        containerColor = Color.White.copy(alpha = 0.7f)
    )
}




// 🚀 Dummy implementations of Player for preview purposes.

private val dummyLocalPlayer = LocalPlayer(
    id = "1",
    name = "Alice",
    avatar = "",
    score = 80,
    hand = Hand(mutableStateListOf())
)

private val dummyAIPlayer1 = AIPlayer(
    id = "2",
    name = "Bob",
    avatar = "",
    score = 60,
    hand = Hand(mutableStateListOf())
)

private val dummyAIPlayer2 = AIPlayer(
    id = "3",
    name = "Carol",
    avatar = "",
    score = 70,
    hand = Hand(mutableStateListOf())
)




//
@EqualizerPreview(name = "SetupScreen")
@Composable
fun PreviewRoundOverDialog() {
    val fakeGameManager = FakeGameManager()

    val dummyEvent = GameDialogEvent.RoundOver(
        winner = fakeGameManager.gameState.value.players.first(), // ✅ Use FakeGameManager player
        playersHandScore = fakeGameManager.getPlayerHandScores()  // ✅ Use FakeGameManager data
    )

    RoundOverDialog(event = dummyEvent, onExit = {})
}