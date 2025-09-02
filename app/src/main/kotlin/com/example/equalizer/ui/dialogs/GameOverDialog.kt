package com.example.equalizer.ui.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.equalizer.R
import com.example.equalizer.events.GameDialogEvent
import com.example.equalizer.game.FakeGameManager
import com.example.equalizer.ui.LocalGameManager
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.NidoTheme

@Composable
fun GameOverDialog(event: GameDialogEvent.GameOver, onExit : () -> Unit) {
    val gameManager = LocalGameManager.current

    AlertDialog(
        onDismissRequest = { gameManager.clearGameDialogEvent() ; onExit()},
        title = {
            // Display the name of the top-ranked player in the title.
            Text(
                stringResource(
                    R.string.game_over_congrats,
                    event.playerRankings.first().first.name
                ))
        },
        text = {
            /*
            // Wrap the text in a Column so each ranking is on its own line.
            Column {
                event.playerRankings.forEachIndexed { index, playerRanking ->
                    Text(
                        "${index + 1}. ${playerRanking.first.name} - Score: ${playerRanking.second}",
                        fontSize = 16.sp
                    )
                }
            }

             */
        },
        confirmButton = {
            TextButton(
                onClick = { gameManager.clearGameDialogEvent(); onExit() }
            ) {
                Text("OK")
            }
        },
        containerColor = Color.White.copy(alpha = 0.7f)
    )
}

@EqualizerPreview(name = "GameOverDialog")
@Composable
fun PreviewGameOverDialog() {
    NidoTheme {
        val fakeGameManager = FakeGameManager() // Create a single instance to avoid inconsistencies
        val players = fakeGameManager.gameState.value.players // Retrieve players safely

        CompositionLocalProvider(LocalGameManager provides fakeGameManager) {
            GameOverDialog(
                event = GameDialogEvent.GameOver(
                    playerRankings = fakeGameManager.getPlayerRankings()
                ),
                onExit = {  }
            )
        }
    }
}
