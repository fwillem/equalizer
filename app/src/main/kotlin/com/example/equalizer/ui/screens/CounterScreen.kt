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
import com.example.equalizer.data.model.Player
import com.example.equalizer.game.LocalPlayer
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
import com.example.equalizer.R
import com.example.equalizer.clock.ClockManager
import com.example.equalizer.clock.PlayerId
import com.example.equalizer.clock.ui.ChessClockScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.equalizer.game.SoundVolume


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
//        outerPaddingHorizontal = 16.dp,
//    outerPaddingVertical= 16.dp,
        outerPaddingHorizontal = 4.dp,
        outerPaddingVertical= 4.dp,
        cardInnerPaddingHorizontal = 4.dp,
        cardInnerPaddingVertical= 4.dp,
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

            Spacer(modifier = Modifier.height(16.dp))

            // 3 action buttons (inchangé)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (selectedPlayers.size < Constants.GAME_MAX_PLAYERS) {
                            val nextAI = aiPlayers[selectedPlayers.size - 1]
                            selectedPlayers += AIPlayer(
                                id = UUID.randomUUID().toString(),
                                name = nextAI.first,
                                avatar = nextAI.second
                            )
                        }
                    },
                    enabled = selectedPlayers.size < Constants.GAME_MAX_PLAYERS
                ) { Text(stringResource(R.string.add_AI_player)) }
/*
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (selectedPlayers.size < Constants.GAME_MAX_PLAYERS) {
                            val remoteId = UUID.randomUUID().toString()
                            val name = context.getString(R.string.remote_player)
                            selectedPlayers += RemotePlayer(id = remoteId, name = name, avatar = "🌍")
                        }
                    },
                    enabled = selectedPlayers.none { it.playerType == PlayerType.REMOTE } &&
                            selectedPlayers.size < Constants.GAME_MAX_PLAYERS
                ) { Text(stringResource(R.string.add_remote_player)) }
*/
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { if (selectedPlayers.size > 1) selectedPlayers = selectedPlayers.dropLast(1) },
                    enabled = selectedPlayers.size > (GAME_MIN_PLAYERS - 1)
                ) { Text(stringResource(R.string.remove_player)) }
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

// In your Screen / MainActivity content
// In CounterScreen.kt (or ChessClockRoute)

@Composable
fun ChessClockRoute(onDone : () -> Unit) {
    val vm: CounterViewModel = viewModel()
    val state = vm.clock.ui.collectAsState().value

    // 🔊 Play flip sound via SoundPool

    // 🔊 Play flip sound via SoundPool
    val pendingSfx by vm.clock.effects.collectAsState(emptyList())
    SoundSideEffectHandler(
        pending = pendingSfx,
        volume = SoundVolume.High, // adjust to taste or make it a setting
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


    ChessClockScreen(
        state = state,
        onPlayerPressed = { vm.clock.onPlayerPressed(it) },
        onReset = { vm.clock.reset() },
        onPause = { vm.clock.pause() },
        onExit = { onDone() }
    )
}

// Preview intacte
@EqualizerPreview(name = "CounterScreen")
@Composable
fun CounterScreenPreview() {
    NidoTheme {
        CounterScreen(
            initialPlayers = listOf(
                LocalPlayer(id = "0", name = "Jil", avatar = "👤"),
                AIPlayer(id = "1", name = "Thorstein", avatar = "⚡"),
                AIPlayer(id = "2", name = "Erik", avatar = "🪓"),
                AIPlayer(id = "3", name = "Bjorn", avatar = "🐻"),
            ),
            initialPointLimit = GAME_DEFAULT_POINT_LIMIT,
            debug = Debug(displayAIsHands = true, doNotAutoPlayerAI = false),
            onDone = { },
       )
    }
}
