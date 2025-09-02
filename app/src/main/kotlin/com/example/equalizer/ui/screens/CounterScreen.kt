package com.example.equalizer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.equalizer.R
import com.example.equalizer.clock.ClockManager
import com.example.equalizer.clock.PlayerId
import com.example.equalizer.clock.ui.ChessClockScreen
import com.example.equalizer.data.model.Player
import com.example.equalizer.game.LocalPlayer
import com.example.equalizer.game.SoundVolume
import com.example.equalizer.game.ai.AIPlayer
import com.example.equalizer.ui.components.*
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.NidoTheme
import com.example.equalizer.utils.Constants
import com.example.equalizer.utils.Constants.GAME_DEFAULT_POINT_LIMIT
import com.example.equalizer.utils.Constants.GAME_MIN_PLAYERS
import com.example.equalizer.utils.Debug
import com.example.equalizer.utils.LanguagePicker
import java.util.UUID
import com.example.equalizer.game.SoundEffect

@Composable
fun CounterScreen(
    initialPlayers: List<Player>,
    initialPointLimit: Int,
    debug: Debug,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aiPlayers = listOf(
        "Thorstein" to "⚡", "Erik" to "🪓", "Bjorn" to "🐻",
        "Lagertha" to "🛡", "Freydis" to "🔥", "Astrid" to "🌙"
    )

    var selectedPlayers by rememberSaveable { mutableStateOf(initialPlayers) }
    var selectedPointLimit by rememberSaveable { mutableStateOf(initialPointLimit) }
    var displayAIsHands by rememberSaveable { mutableStateOf(debug.displayAIsHands) }
    var aiDontAutoPlay by rememberSaveable { mutableStateOf(debug.doNotAutoPlayerAI) }
    var selectedLanguage by rememberSaveable { mutableStateOf(debug.language) }

    // 🔄 Animations preset + durée (ms) synchronisée
    var aiTimerPreset by rememberSaveable { mutableStateOf(AITimerPreset.fromDuration(debug.aiTimerDuration)) }
    var aiTimerDuration by rememberSaveable { mutableStateOf(aiTimerPreset.durationMs) }

    val context = LocalContext.current

    val stepSizePointLimit = 5
    val validStepsPointLimit = (Constants.GAME_MIN_POINT_LIMIT..Constants.GAME_MAX_POINT_LIMIT step stepSizePointLimit).toList()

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
            /*
            // Centered headline
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = context.getString(R.string.game_counter),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Players line (inchangé)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.players, selectedPlayers.size), style = DEFAULT_TEXT_STYLE)
                EditablePlayerName(
                    name = selectedPlayers[0].name,
                    onNameChange = { newName ->
                        selectedPlayers = selectedPlayers.toMutableList().also {
                            it[0] = it[0].copy(name = newName)
                        }
                    }
                )
                selectedPlayers.drop(1).forEach { player ->
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${player.avatar} ${player.name}", fontSize = 18.sp)
                }
            }
            */

            ChessClockRoute(onDone)

            // Point Limit + Animations
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Point Limit
                Row(modifier = Modifier, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.point_limit),
                        style = DEFAULT_TEXT_STYLE,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Debug options (inchangé sauf style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguagePicker(
                    selectedLanguage = selectedLanguage,
                    onSelected = { selectedLanguage = it },
                )

                Spacer(Modifier.width(16.dp))
                NumberStepperPill(
                    value = selectedPointLimit,
                    values = validStepsPointLimit,
                    onValueChange = { selectedPointLimit = it },
                    modifier = Modifier
                        .widthIn(min = 56.dp, max = 120.dp)
                        .height(40.dp),
                    wrapAround = false
                ) { v ->
                    Text(
                        text = v.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
        Row(modifier = Modifier.align(Alignment.BottomEnd)) {
            Spacer(modifier = Modifier.weight(1f))
            VersionLabel(modifier = Modifier.align(Alignment.CenterVertically), option = VersionOptions.TAG)
        }
    }
}

// In CounterScreen.kt (route composable that hosts the screen + dialog)
@Composable
fun ChessClockRoute(onDone : () -> Unit) {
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
                onDone()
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
private fun SummaryDialog(
    stats: com.example.equalizer.clock.GameStats,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Session summary") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Total duration: ${formatMs(stats.sinceFirstMoveMs)}")
                Text("Paused: ${formatMs(stats.totalPausedMs)}")
                Text("Effective play: ${formatMs(stats.effectivePlayMs)}")
                Divider()
                Text("Player A – time: ${formatMs(stats.aPlayMs)}, moves: ${stats.aMoves}, avg: ${formatMs(stats.aAvgMs)}")
                Text("Player B – time: ${formatMs(stats.bPlayMs)}, moves: ${stats.bMoves}, avg: ${formatMs(stats.bAvgMs)}")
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
