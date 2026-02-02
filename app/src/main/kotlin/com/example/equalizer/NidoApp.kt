package com.example.equalizer

import WaitingRoomScreen
import android.app.Activity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.equalizer.data.SavedPlayer
import com.example.equalizer.data.model.PlayerType
import com.example.equalizer.events.AppDialogEvent
import com.example.equalizer.game.GameManager
import com.example.equalizer.game.GameViewModel
import com.example.equalizer.game.SoundEffect
import com.example.equalizer.ui.AppScreen
import com.example.equalizer.ui.LocalGameManager
import com.example.equalizer.ui.components.MusicSideEffectHandler
import com.example.equalizer.ui.components.SoundSideEffectHandler
import com.example.equalizer.ui.components.NoticeHost

import com.example.equalizer.ui.dialogs.BlueScreenOfDeathDialog
import com.example.equalizer.ui.dialogs.QuitGameDialog
import com.example.equalizer.ui.screens.CounterScreen
import com.example.equalizer.ui.screens.LandingScreen
import com.example.equalizer.ui.screens.MainScreen
import com.example.equalizer.ui.screens.ScoreScreen
import com.example.equalizer.ui.screens.HistoryScreen
import com.example.equalizer.ui.screens.SplashScreen
import com.example.equalizer.utils.LocaleUtils
import com.example.equalizer.utils.copyDebugReport
import com.example.equalizer.utils.hardRestartApp
import java.util.UUID
import com.google.firebase.Firebase
import com.google.firebase.auth.auth


/**
 * Hardcoded flag controlling BSOD behavior:
 *
 * - true  => "terrifying" BSOD UI + HARD RESTART the app when user confirms
 * - false => "cool" BSOD UI + CRASH the app when user confirms
 */
private const val BSOD_IS_TERRIFYING: Boolean = true

@Composable
fun NidoApp(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
    initialRoute: String = AppScreen.Routes.SPLASH // allows entering the app at a specific screen
) {
    val gameManager = LocalGameManager.current
    val gameState by viewModel.gameState.collectAsState()
    val partyResults by viewModel.savedPartyResults.collectAsState()

    // Current navigation route
    var currentRoute = rememberSaveable { mutableStateOf(initialRoute) }

    // Activity handle (used for hard restarts)
    val context = LocalContext.current
    val activity = context as? Activity

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        when (currentRoute.value) {
            AppScreen.Routes.SPLASH -> SplashScreen(
                onExit = { currentRoute.value = AppScreen.Routes.LANDING },
                modifier = modifier.padding(innerPadding)
            )

            AppScreen.Routes.LANDING -> LandingScreen(
                onSetup = { currentRoute.value = AppScreen.Routes.SETUP },

                onCounterScreen = {

                    // We shall Init the game here

                    currentRoute.value = AppScreen.Routes.COUNTER_SCREEN

                },
                onQuit = {
                    gameManager.setAppDialogEvent(AppDialogEvent.QuitApp)
                },
                modifier = modifier.padding(innerPadding)
            )

            AppScreen.Routes.SETUP -> {
                val activeStore by viewModel.activeHistoryStore.collectAsState()
                HistoryScreen(
                    partyResults = partyResults,
                    activeStore = activeStore,
                    onSwitchStore = { viewModel.saveActiveHistoryStore(it) },
                    onBack = { currentRoute.value = AppScreen.Routes.LANDING },
                    onClearHistory = {
                        com.example.equalizer.utils.TRACE(com.example.equalizer.utils.TraceLogLevel.DEBUG) { "Clearing game history in store $activeStore..." }
                        viewModel.savePartyResults(emptyList())
                    },
                    modifier = modifier.padding(innerPadding)
                )
            }

            AppScreen.Routes.GAME -> MainScreen(
                onEndGame = { currentRoute.value = AppScreen.Routes.SCORE },
                onQuitGame = { currentRoute.value = AppScreen.Routes.LANDING },
                modifier = modifier.padding(innerPadding),
                viewModel = viewModel,
                debug = viewModel.savedDebug.value
            )

            AppScreen.Routes.COUNTER_SCREEN -> {
                val activeStore by viewModel.activeHistoryStore.collectAsState()
                CounterScreen(
                    partyResults = partyResults,
                    activeStore = activeStore,
                    onDone = { partyResult ->
                        currentRoute.value = AppScreen.Routes.LANDING
                        viewModel.appendPartyResult(partyResult)
                    },
                    onCancel = {
                        currentRoute.value = AppScreen.Routes.LANDING
                    },
                    modifier = modifier.padding(innerPadding)
                )
            }

            AppScreen.Routes.SCORE -> ScoreScreen(
                onContinue = { currentRoute.value = AppScreen.Routes.LANDING },
                onEndGame = { currentRoute.value = AppScreen.Routes.LANDING },
                modifier = modifier.padding(innerPadding)
            )
        }
    }

    // ── Global UI Components ── SnackBars, Dialogs, Notifications, etc.
    NoticeHost()   // Notice host inside Scaffold so it overlays any screen



    // ── Centralized Dialog Observer ──
    val appEvent = gameState.appDialogEvent
    if (appEvent != null) {
        when (appEvent) {
            is AppDialogEvent.QuitApp -> QuitGameDialog(
                onConfirm = {
                    gameManager.clearAppDialogEvent()
                    activity?.finish()
                },
                onCancel = { gameManager.clearAppDialogEvent() }
            )

            is AppDialogEvent.BlueScreenOfDeath -> {
                val isTerrifying = BSOD_IS_TERRIFYING

                BlueScreenOfDeathDialog(
                    tag = appEvent.tag,
                    message = appEvent.message,
                    isTerrifying = isTerrifying,
                    onExit = {
                        gameManager.clearAppDialogEvent()
                        val act = activity
                        if (isTerrifying) {
                            if (act != null) hardRestartApp(act, forceLanding = true)
                            else error(appEvent.message())
                        } else {
                            error(appEvent.message())
                        }
                    },
                    onCopyReport = {
                        // User explicitly asked for a rich report → copy ONLY (no restart/crash)
                        activity?.let { act ->
                            copyDebugReport(
                                act,
                                tag = appEvent.tag,
                                message = appEvent.message(),
                                gameStateDump = gameState.toString() // or a compact dump you prefer
                            )
                        }
                    }
                )
            }
        }
    }

    // 🔊 Minimal SFX handler (plays pending sounds and consumes them)
    SoundSideEffectHandler(
        pending = gameState.pendingSounds,
        volume = gameState.soundEffectVolume,           // Low/Medium/High/off
        onConsumed = { effect: SoundEffect ->
            // Remove it from state so it won't replay on recomposition
            gameManager.consumeSound(effect)
        }
    )

    // NidoApp.kt (dans @Composable NidoApp)
    MusicSideEffectHandler(
        pending = gameState.pendingMusic,
        volume  = gameState.soundMusicVolume,
        onConsumed = { cmd -> gameManager.consumeMusic(cmd) }
    )


}
