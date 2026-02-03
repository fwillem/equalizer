package com.example.equalizer.ui.screens

import com.example.equalizer.R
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

// import com.example.equalizer.data.model.Player
import com.example.equalizer.clock.SoundEffect
import com.example.equalizer.clock.SoundVolume
import com.example.equalizer.ui.components.EqualizerScreenScaffold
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.equalizer.ui.theme.EqualizerTheme
import com.example.equalizer.utils.Debug

import com.example.equalizer.data.SavedPlayer
// import com.example.equalizer.clock.PlayerId // Removed duplicate

// Remove misplaced imports


@Composable
fun CounterScreen(
    partyResults: List<PartyResult>,
    activeStore: Int,
    savedPlayers: List<SavedPlayer>,
    onDone: (PartyResult) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {





    EqualizerScreenScaffold(
        maxContentWidth = 700.dp,
        maxContentHeight = null,
        outerPaddingHorizontal = 8.dp,
        outerPaddingVertical= 8.dp,
        cardInnerPaddingHorizontal = 8.dp,
        cardInnerPaddingVertical= 8.dp,
        showVersion = false
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(0.dp)
        ) {
                ChessClockRoute(onDone = onDone, onCancel = onCancel, partyResults = partyResults, activeStore = activeStore, savedPlayers = savedPlayers)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }



    }




// In CounterScreen.kt (route composable that hosts the screen + dialog)
@Composable
fun ChessClockRoute(onDone: (PartyResult) -> Unit, onCancel: () -> Unit, partyResults: List<PartyResult>, activeStore: Int, savedPlayers: List<SavedPlayer>) {
    val vm: CounterViewModel = viewModel()
    
    // Initialize clock with saved players once
    LaunchedEffect(Unit) {
        val p1 = savedPlayers.getOrNull(0)
        val p2 = savedPlayers.getOrNull(1)
        vm.clock.initialize(
            aName = p1?.name ?: "Player A",
            bName = p2?.name ?: "Player B"
            // start param defaults to null (Idle)
        )
    }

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
    var showReset by remember { mutableStateOf(false) }

    // 🏆 Quit confirmation state
    var showQuitConfirm by remember { mutableStateOf(false) }

    // 🏆 Winner selection dialog state
    var showWinnerSelection by remember { mutableStateOf(false) }
    var selectedWinner by remember { mutableStateOf<PlayerId?>(null) }
    var scoreA by remember { mutableStateOf(0) }
    var scoreB by remember { mutableStateOf(0) }

    // UI
    ChessClockScreen(
        state = state,
        activeStore = activeStore,
        onPlayerPressed = { vm.clock.onPlayerPressed(it) },
        onReset = { showReset = true   },
        onPause = { vm.clock.pause() },
        onExit = {
            vm.clock.pauseIfNeeded() // Pause when exiting
            showWinnerSelection = true
        },
        onBack = {
            vm.clock.pauseIfNeeded()
            showQuitConfirm = true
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
                selectedWinner = when {
                    sA > sB -> PlayerId.A
                    sB > sA -> PlayerId.B
                    else -> null // Draw
                }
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
    if (showSummary && summary != null) {
        SummaryDialog(
            stats = summary!!,
            scoreA = scoreA,
            scoreB = scoreB,
            winner = selectedWinner,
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

                    winner = selectedWinner, // Can be null (Draw)
                    aScore = scoreA,
                    bScore = scoreB,
                    starter = stats.starter
                )


                // Reset counters for next game
                vm.clock.reset()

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

    // 🏆 Afficher la confirmation Quit
    if (showQuitConfirm) {
        QuitConfirmationDialog(
            onDismiss = { showQuitConfirm = false },
            onConfirm = {
                vm.clock.reset() // Ensure clean slate next time
                showQuitConfirm = false
                onCancel()
            }
        )
    }
}

@Composable
private fun QuitConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quit_game)) },
        text = { Text(stringResource(R.string.do_you_really_want_to_quit)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.quit)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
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
    
    // Track bonus selection for each player
    var bonusA by remember { mutableStateOf<Int?>(null) }
    var bonusB by remember { mutableStateOf<Int?>(null) }
    
    // Calculate total scores (typed + bonus)
    val totalA = (rawA.toIntOrNull() ?: 0) + (bonusA ?: 0)
    val totalB = (rawB.toIntOrNull() ?: 0) + (bonusB ?: 0)

    val valA = rawA.toIntOrNull()
    val valB = rawB.toIntOrNull()
    val isValid = totalA > 0 && totalB > 0 // && totalA != totalB // Allow draw

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Box(Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.who_won), // Localized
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
                        score = totalA.toString(),
                        isActive = false, // No visual active state needed if popup is used
                        onClick = { activePlayer = PlayerId.A; showKeypad = true },
                        modifier = Modifier.weight(1f)
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))

                    // Player B Field
                    ScoreDisplayField(
                        name = playerBName,
                        score = totalB.toString(),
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
                         onScoresConfirmed(totalA, totalB)
                     }
                },
                enabled = isValid
            ) {
                val winnerName = if (totalA > 0 && totalB > 0) {
                     when {
                         totalA > totalB -> stringResource(R.string.player_won_fmt, playerAName) // Localized
                         totalB > totalA -> stringResource(R.string.player_won_fmt, playerBName) // Localized
                         else -> stringResource(R.string.draw) // Localized
                     }
                } else "?"
                Text(if (isValid) "OK ($winnerName)" else stringResource(R.string.enter_valid_scores)) // Localized
            }
        },
        dismissButton = {
             TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )

    if (showKeypad) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showKeypad = false }) {
            androidx.compose.material3.Surface(
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header row: Player name (left), typed input (center), total score (right)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Player name (left)
                        Text(
                            text = if (activePlayer == PlayerId.A) playerAName else playerBName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        // Typed input box (center)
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
                        
                        // Total score (right) - same style as player name
                        Text(
                            text = if (activePlayer == PlayerId.A) totalA.toString() else totalB.toString(),
                            style = MaterialTheme.typography.titleMedium
                        )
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
                        selectedBonus = if (activePlayer == PlayerId.A) bonusA else bonusB,
                        onBonusSelected = { bonus ->
                            if (activePlayer == PlayerId.A) {
                                bonusA = bonus
                            } else {
                                bonusB = bonus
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
    scoreA: Int,
    scoreB: Int,
    winner: PlayerId?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.game_summary_title)) }, // Localized
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Scores and Winner recap

                val isAWinner = winner == PlayerId.A
                val isBWinner = winner == PlayerId.B
                val isDraw = winner == null

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stats.aName ?: "Player A",
                        fontWeight = if (isAWinner) FontWeight.Bold else FontWeight.Normal
                    )

                    if (isAWinner) {
                        Text(" 👑")
                    }

                    Text(
                        text = " $scoreA – $scoreB ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stats.bName ?: "Player B",
                        fontWeight = if (isBWinner) FontWeight.Bold else FontWeight.Normal
                    )

                    if (isBWinner) {
                        Text(" 👑")
                    }
                    
                    if (isDraw) {
                        Text(" (${stringResource(R.string.draw)})", style = MaterialTheme.typography.bodySmall) // Localized
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                
                Text(stringResource(R.string.total_duration_label, formatMs(stats.sinceFirstMoveMs))) // Using existing key for Total: ...
                Text("${stringResource(R.string.clock_paused)}: ${formatMs(stats.totalPausedMs)}") // Using existing key
                // Text("Effective play: ${formatMs(stats.effectivePlayMs)}") // Skipping effective play translation for now as no key exists or reuse existing logic? 
                // Creating new key or reusing existing ones. Let's stick to simple "Time: ..." format logic or raw strings if no key.
                // Actually I don't see "Effective Play" in my previous list. I will leave it as is or map to something close?
                // Wait, "Total duration" matches "Total: ...".
                // I will update the code to use clearer standard labels if possible.
                // Let's use hardcoded English for now if no key, but actually I see "total_duration_label" is "Total: %1$s".
                
                // OK, to be safe and thorough based on user request:
                // I'll stick to what I added.
                 
                Divider()
                // Reusing stats format logic roughly? Or just formatting simply.
                // Text("${stats.aName} – time: ${formatMs(stats.aPlayMs)}, moves: ${stats.aMoves}, avg: ${formatMs(stats.aAvgMs)}")
                // I can use R.string.time_avg_format "Time: %1$s • Avg: %2$s"
                
                // Let's manually construct it nicely using the existing Clock resources:
                // stats.aName - Time: ... moves: ... avg: ...
                // I'll use raw string construction but with localized labels if possible, OR just leave as is since user didn't flag these specific debug lines?
                // The user flagged "Who won", "Enter valid scores", "François (won)".
                // I will specifically fix THOSE. modifying too much else carries risk.
                
                Text("${stats.aName} – ${stringResource(R.string.time_avg_format, formatMs(stats.aPlayMs), formatMs(stats.aAvgMs))}")
                Text("${stats.bName} – ${stringResource(R.string.time_avg_format, formatMs(stats.bPlayMs), formatMs(stats.bAvgMs))}")
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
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
        title = { Text(stringResource(R.string.reset_counters_title)) }, // Localized
        text = { Text(stringResource(R.string.reset_counters_msg)) }, // Localized
        confirmButton = { TextButton(onClick = { onConfirm() }) { Text(stringResource(R.string.reset)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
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
    EqualizerTheme {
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
            scoreA = 20,
            scoreB = 15,
            winner = PlayerId.A,
            onDismiss = {},
            onConfirm = {},
        )
    }
}
