package com.example.equalizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.equalizer.clock.ClocksUiState
import com.example.equalizer.clock.GameStats
import com.example.equalizer.clock.PartyResult
import com.example.equalizer.clock.PlayerId
import com.example.equalizer.clock.ui.ChessClockScreen
import com.example.equalizer.clock.ui.PartyResultsListDialog
import com.example.equalizer.data.model.Player
import com.example.equalizer.game.SoundEffect
import com.example.equalizer.game.SoundVolume
import com.example.equalizer.ui.components.NidoScreenScaffold
import com.example.equalizer.ui.components.SoundSideEffectHandler
import com.example.equalizer.ui.theme.NidoTheme
import com.example.equalizer.utils.Debug

@Composable
fun CounterScreen(
    partyResults: List<PartyResult>,
    onDone: (PartyResult) -> Unit,
    modifier: Modifier = Modifier
) {



    NidoScreenScaffold(
        maxContentWidth = 700.dp,
        maxContentHeight = null,
        outerPaddingHorizontal = 8.dp,
        outerPaddingVertical= 8.dp,
        cardInnerPaddingHorizontal = 8.dp,
        cardInnerPaddingVertical= 8.dp,
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(0.dp)
        ) {
                ChessClockRoute(onDone = onDone, partyResults = partyResults)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }



    }




// In CounterScreen.kt (route composable that hosts the screen + dialog)
@Composable
fun ChessClockRoute(onDone: (PartyResult) -> Unit, partyResults: List<PartyResult>) {
    val vm: CounterViewModel = viewModel()
    val state = vm.clock.ui.collectAsState().value

    // 🔊 Play flip sound via SoundPool
    val pendingSfx by vm.clock.effects.collectAsState(emptyList())
    SoundSideEffectHandler(
        pending = pendingSfx,
        volume = SoundVolume.High, // can be driven by settings later
        onConsumed = { e -> vm.clock.consumeEffect(e) }
    )

    // 💥 Stronger haptic on flip
    val haptics = LocalHapticFeedback.current
    var lastActive by remember { mutableStateOf(state.active) }
    LaunchedEffect(state.active, state.paused) {
        val flipped = lastActive != null && state.active != null && state.active != lastActive
        if (flipped && !state.paused) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        lastActive = state.active
    }

    // 🧾 Summary dialog state
    var showSummary by remember { mutableStateOf(false) }
    var summary by remember { mutableStateOf<com.example.equalizer.clock.GameStats?>(null) }

    // 🆕 Reset dialog state
    var showReset by remember { mutableStateOf(false) }   // <--- NEW

    // 🆕 History dialog state
    var showHistory by remember { mutableStateOf(false) }

    if (showHistory) {
      PartyResultsListDialog(
          results = partyResults,
          onDismiss = { showHistory = false }
      )
    }

    // UI
    ChessClockScreen(
        state = state,
        onPlayerPressed = { vm.clock.onPlayerPressed(it) },
        onReset = { showReset = true   },
        onPause = { vm.clock.pause() },
        onExit = {
            summary = vm.clock.snapshotStats()
            vm.clock.playSound(SOUND_SUMMARY)   // enqueue one-shot sound
            showSummary = true
        }
    )

    if (showSummary && summary != null) {
        SummaryDialog(
            stats = summary!!,
            onDismiss = { showSummary = false },
            onConfirm = {
                showSummary = false


                val stats = summary!! // safe here
                val result = PartyResult(
                    partyDateMs = System.currentTimeMillis(),

                    aPlayName = state.a.name ?: "Player A",
                    bPlayName = state.b.name ?: "Player B",

                    totalDuration = stats.sinceFirstMoveMs,
                    pausesDuration = stats.totalPausedMs,
                    effectivePlayDuration = stats.effectivePlayMs,

                    aAvgMs = stats.aAvgMs,
                    bAvgMs = stats.bAvgMs,

                    aPlayMs = stats.aPlayMs,
                    bPlayMs = stats.bPlayMs,

                    aMoves = stats.aMoves,
                    bMoves = stats.bMoves,

                    winner = computeWinner(state, stats)
                )




                onDone(result)
            },
            onShowHistory = { showHistory = true }
        )
    }

    // 🆕 Afficher la confirmation Reset
    if (showReset) {
        ResetDialog(
            onDismiss = { showReset = false },
            onConfirm = {
                vm.clock.playSound(SOUND_RESET) // small click on confirm
                vm.clock.reset()
                showReset = false
            }
        )
    }
}

// ---- Summary dialog ----
private val SOUND_SUMMARY: SoundEffect = SoundEffect.GameOverWin // small click
private val SOUND_RESET : SoundEffect = SoundEffect.Skip

@Composable
private fun SummaryDialog(
    stats: com.example.equalizer.clock.GameStats,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onShowHistory: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Game summary") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Total duration: ${formatMs(stats.sinceFirstMoveMs)}")
                Text("Paused: ${formatMs(stats.totalPausedMs)}")
                Text("Effective play: ${formatMs(stats.effectivePlayMs)}")
                Divider()
                Text("${stats.aName} – time: ${formatMs(stats.aPlayMs)}, moves: ${stats.aMoves}, avg: ${formatMs(stats.aAvgMs)}")
                Text("${stats.bName} – time: ${formatMs(stats.bPlayMs)}, moves: ${stats.bMoves}, avg: ${formatMs(stats.bAvgMs)}")
                
                Spacer(modifier = Modifier.height(8.dp))
                // History Button
                TextButton(
                     onClick = onShowHistory,
                     modifier = Modifier.align(Alignment.End)
                ) {
                   Text("View History") 
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Back") }
        }
    )
}


@Composable
private fun ResetDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset the counters ?") },
        text = { Text("This will clear both timers and session stats. Do you want to proceed?") },
        confirmButton = { TextButton(onClick = { onConfirm() }) { Text("Reset") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

/** Simple mm:ss or h:mm:ss formatter for the dialog. */
private fun formatMs(ms: Long): String {
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}


private fun computeWinner(state: ClocksUiState, stats: GameStats): PlayerId {
    // If someone lost on time, the other wins.
    if (state.a.lostOnTime) return PlayerId.B
    if (state.b.lostOnTime) return PlayerId.A

    // Otherwise pick the one with lower total time (more remaining).
    return if (stats.aPlayMs <= stats.bPlayMs) PlayerId.A else PlayerId.B
}

@Preview
@Composable
private fun SummaryDialogPreview() {
    NidoTheme {
        SummaryDialog(
            stats = GameStats(
                sinceFirstMoveMs = 123456L,
                totalPausedMs = 12345L,
                effectivePlayMs = 111111L,
                aPlayMs = 50000L,
                bPlayMs = 61111L,
                aMoves = 10,
                bMoves = 12,
                aAvgMs = 5000L,
                bAvgMs = 5092L,
                aName = "Player A",
                bName = "Player B"
            ),
            onDismiss = {},
            onConfirm = {},
            onShowHistory = {}
        )
    }
}
