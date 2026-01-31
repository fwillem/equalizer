package com.example.equalizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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

import com.example.equalizer.data.model.Player
import com.example.equalizer.game.SoundEffect
import com.example.equalizer.game.SoundVolume
import com.example.equalizer.ui.components.NidoScreenScaffold
import com.example.equalizer.ui.components.SoundSideEffectHandler
import com.example.equalizer.ui.components.SimpleNumberKeypad
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp
import com.example.equalizer.ui.theme.NidoTheme
import com.example.equalizer.utils.Debug

// Remove misplaced imports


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

    // 🏆 Winner selection dialog state
    var showWinnerSelection by remember { mutableStateOf(false) }
    var selectedWinner by remember { mutableStateOf<PlayerId?>(null) }
    var scoreA by remember { mutableStateOf(0) }
    var scoreB by remember { mutableStateOf(0) }

    // UI
    ChessClockScreen(
        state = state,
        onPlayerPressed = { vm.clock.onPlayerPressed(it) },
        onReset = { showReset = true   },
        onPause = { vm.clock.pause() },
        onExit = {
            vm.clock.pause() // Pause when exiting
            showWinnerSelection = true
        }
    )

    // 1. Who won?
    if (showWinnerSelection) {
        WinnerSelectionDialog(
            playerAName = state.a.name ?: "Player A",
            playerBName = state.b.name ?: "Player B",
            initialScoreA = scoreA,
            initialScoreB = scoreB,
            onScoresConfirmed = { sA, sB ->
                scoreA = sA
                scoreB = sB
                selectedWinner = if (sA > sB) PlayerId.A else PlayerId.B
                showWinnerSelection = false
                
                // Now prepare summary
                summary = vm.clock.snapshotStats()
                vm.clock.playSound(SOUND_SUMMARY)
                showSummary = true
            },
            onDismiss = { showWinnerSelection = false }
        )
    }

    // 2. Summary
    if (showSummary && summary != null && selectedWinner != null) {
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

                    winner = selectedWinner!!, // Use manual selection
                    aScore = scoreA,
                    bScore = scoreB
                )




                onDone(result)
            }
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
private fun WinnerSelectionDialog(
    playerAName: String,
    playerBName: String,
    initialScoreA: Int,
    initialScoreB: Int,
    onScoresConfirmed: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    // Start empty if 0 to avoid "delete the zero" issue
    var rawA by remember { mutableStateOf(if (initialScoreA > 0) initialScoreA.toString() else "") }
    var rawB by remember { mutableStateOf(if (initialScoreB > 0) initialScoreB.toString() else "") }
    
    // Track which field is currently receiving input
    var activePlayer by remember { mutableStateOf(PlayerId.A) }
    var showKeypad by remember { mutableStateOf(false) }

    val valA = rawA.toIntOrNull()
    val valB = rawB.toIntOrNull()
    val isValid = valA != null && valB != null && valA != valB

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Box(Modifier.fillMaxWidth()) {
                Text(
                    text = "Who won?",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Score Display Area
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Player A Field
                    ScoreDisplayField(
                        name = playerAName,
                        score = rawA,
                        isActive = false, // No visual active state needed if popup is used
                        onClick = { activePlayer = PlayerId.A; showKeypad = true },
                        modifier = Modifier.weight(1f)
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))

                    // Player B Field
                    ScoreDisplayField(
                        name = playerBName,
                        score = rawB,
                        isActive = false,
                        onClick = { activePlayer = PlayerId.B; showKeypad = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
             Button(
                onClick = { 
                     if (isValid) {
                         onScoresConfirmed(valA!!, valB!!)
                     }
                },
                enabled = isValid
            ) {
                val winnerName = if (valA != null && valB != null) {
                     if (valA > valB) playerAName else playerBName
                } else "?"
                Text(if (isValid) "OK ($winnerName won)" else "Enter valid scores")
            }
        },
        dismissButton = {
             TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showKeypad) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showKeypad = false }) {
            androidx.compose.material3.Surface(
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Player name and score on same line
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (activePlayer == PlayerId.A) playerAName else playerBName,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        // Fixed-size box for 3 digits
                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (if (activePlayer == PlayerId.A) rawA else rawB).ifEmpty { " " },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    SimpleNumberKeypad(
                        onNumber = { num ->
                            if (activePlayer == PlayerId.A) {
                                if (rawA.length < 3) rawA += num
                            } else {
                                if (rawB.length < 3) rawB += num
                            }
                        },
                        onBackspace = {
                            if (activePlayer == PlayerId.A) {
                                if (rawA.isNotEmpty()) rawA = rawA.dropLast(1)
                            } else {
                                if (rawB.isNotEmpty()) rawB = rawB.dropLast(1)
                            }
                        },
                        onOk = { showKeypad = false },
                        isOkEnabled = true
                    )
                }
            }
        }
    }
}


@Composable
private fun ScoreDisplayField(
    name: String,
    score: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = score.ifEmpty { "" }, // Empty string if empty
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SummaryDialog(
    stats: com.example.equalizer.clock.GameStats,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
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
        )
    }
}
