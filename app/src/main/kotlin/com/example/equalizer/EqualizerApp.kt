package com.example.equalizer

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.equalizer.ui.AppScreen
import com.example.equalizer.ui.screens.CounterScreen
import com.example.equalizer.ui.screens.HistoryScreen
import com.example.equalizer.ui.screens.LandingScreen
import com.example.equalizer.ui.screens.SplashScreen
import com.example.equalizer.ui.dialogs.QuitGameDialog
import com.example.equalizer.utils.TRACE
import com.example.equalizer.viewmodel.AppViewModel

@Composable
fun EqualizerApp(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
    initialRoute: String = AppScreen.Routes.SPLASH
) {
    val partyResults by viewModel.savedPartyResults.collectAsState()

    // Current navigation route
    val currentRoute = rememberSaveable { mutableStateOf(initialRoute) }
    // Store previous route to return correctly from History
    val previousRoute = rememberSaveable { mutableStateOf<String?>(null) }

    // Activity handle (used for exit)
    val context = LocalContext.current
    val activity = context as? Activity
    
    // Local state for app-level quit dialog
    var showQuitDialog by remember { mutableStateOf(false) }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        when (currentRoute.value) {
            AppScreen.Routes.SPLASH -> SplashScreen(
                onExit = { currentRoute.value = AppScreen.Routes.LANDING },
                modifier = modifier.padding(innerPadding)
            )

            AppScreen.Routes.LANDING -> LandingScreen(
                onSetup = { currentRoute.value = AppScreen.Routes.SETUP },
                onHistory = { 
                    previousRoute.value = AppScreen.Routes.LANDING
                    currentRoute.value = AppScreen.Routes.HISTORY 
                },
                onCounterScreen = {
                    currentRoute.value = AppScreen.Routes.COUNTER_SCREEN
                },
                onQuit = {
                    showQuitDialog = true
                },
                modifier = modifier.padding(innerPadding)
            )

            AppScreen.Routes.SETUP -> {
                val savedPlayers by viewModel.savedPlayers.collectAsState()
                val activeStore by viewModel.activeHistoryStore.collectAsState()
                
                com.example.equalizer.ui.screens.SetupScreen(
                    savedPlayers = savedPlayers,
                    activeStore = activeStore,
                    onSavePlayers = { viewModel.savePlayers(it) },
                    onSwitchStore = { viewModel.saveActiveHistoryStore(it) },
                    onViewHistory = { 
                        previousRoute.value = AppScreen.Routes.SETUP
                        currentRoute.value = AppScreen.Routes.HISTORY 
                    },
                    onDone = { currentRoute.value = AppScreen.Routes.LANDING },
                    onCancel = { currentRoute.value = AppScreen.Routes.LANDING },
                    modifier = modifier.padding(innerPadding)
                )
            }
            
            AppScreen.Routes.HISTORY -> {
                 val activeStore by viewModel.activeHistoryStore.collectAsState()
                 HistoryScreen(
                    partyResults = partyResults,
                    activeStore = activeStore,
                    onSwitchStore = { viewModel.saveActiveHistoryStore(it) },
                    onBack = { 
                        currentRoute.value = previousRoute.value ?: AppScreen.Routes.LANDING
                    },
                    onClearHistory = {
                        TRACE(com.example.equalizer.utils.TraceLogLevel.DEBUG) { "Clearing game history in store $activeStore..." }
                        viewModel.savePartyResults(emptyList())
                    },
                    onDeletePartyResult = { result ->
                        TRACE(com.example.equalizer.utils.TraceLogLevel.DEBUG) { "Deleting party result from store $activeStore" }
                        viewModel.deletePartyResult(result)
                    },
                    modifier = modifier.padding(innerPadding)
                )
            }

            AppScreen.Routes.COUNTER_SCREEN -> {
                val activeStore by viewModel.activeHistoryStore.collectAsState()
                val savedPlayers by viewModel.savedPlayers.collectAsState()
                
                CounterScreen(
                    partyResults = partyResults,
                    activeStore = activeStore,
                    savedPlayers = savedPlayers,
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
        }
    }

    // ── Global UI Components ──

    // ── Quit Dialog ──
    if (showQuitDialog) {
        QuitGameDialog(
            onConfirm = {
                showQuitDialog = false
                activity?.finish()
            },
            onCancel = { showQuitDialog = false }
        )
    }
}
