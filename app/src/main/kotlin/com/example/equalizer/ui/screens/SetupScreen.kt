package com.example.equalizer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.equalizer.R
import com.example.equalizer.data.SavedPlayer
import com.example.equalizer.ui.components.EqualizerScreenScaffold
import com.example.equalizer.ui.components.VersionLabel
import com.example.equalizer.ui.components.VersionOptions
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.EqualizerTheme
import com.example.equalizer.utils.AppLanguage
import com.example.equalizer.utils.LanguagePicker
import com.example.equalizer.utils.LocaleUtils
import com.example.equalizer.utils.getLabel

@Composable
fun SetupScreen(
    savedPlayers: List<SavedPlayer>,
    activeStore: Int,
    onSavePlayers: (List<SavedPlayer>) -> Unit,
    onSwitchStore: (Int) -> Unit,
    onViewHistory: () -> Unit,
    onDone: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    var player1Name by remember(savedPlayers) { 
        mutableStateOf(savedPlayers.getOrNull(0)?.name ?: "") 
    }
    var player2Name by remember(savedPlayers) { 
        mutableStateOf(savedPlayers.getOrNull(1)?.name ?: "") 
    }
    
    fun saveCurrentPlayers() {
        if (savedPlayers.size >= 2) {
            val p1 = savedPlayers[0].copy(name = player1Name)
            val p2 = savedPlayers[1].copy(name = player2Name)
            onSavePlayers(listOf(p1, p2))
        }
    }

    EqualizerScreenScaffold(
        cardInnerPaddingVertical = 16.dp,
        maxContentWidth = 600.dp,
        maxContentHeight = null
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // --- Row 1: Player Names ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = player1Name,
                    onValueChange = { player1Name = it },
                    label = { Text(stringResource(R.string.player_1)) }, // Simplified label for compactness
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = player2Name,
                    onValueChange = { player2Name = it },
                    label = { Text(stringResource(R.string.player_2)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // --- Row 2: Store / Language / History ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max), // Force all children to same height
                verticalAlignment = Alignment.CenterVertically // Align containers
            ) {
                // 1. Storage Selection (Left)
                com.example.equalizer.ui.components.LabelledContainer(
                    label = stringResource(R.string.storage),
                    labelBackgroundColor = com.example.equalizer.ui.theme.EqualizerColors.LandingMainBackground, // Match card background
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight() // Fill the Intrinsic Height
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center // Center buttons in the container
                    ) {
                        val selectedColors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        // Use compact buttons to fit
                         if (activeStore == 1) {
                             Button(
                                 onClick = { /* Do nothing */ },
                                 colors = selectedColors,
                                 contentPadding = PaddingValues(horizontal = 4.dp), // Reduce padding
                                 modifier = Modifier.height(36.dp).weight(1f)
                             ) { Text(stringResource(R.string.storage_normal), style = MaterialTheme.typography.labelSmall) }
                        } else {
                             OutlinedButton(
                                 onClick = { onSwitchStore(1) },
                                 contentPadding = PaddingValues(horizontal = 4.dp),
                                 modifier = Modifier.height(36.dp).weight(1f)
                             ) { Text(stringResource(R.string.storage_normal), style = MaterialTheme.typography.labelSmall) }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        if (activeStore == 2) {
                            Button(
                                onClick = { /* Do nothing */ },
                                colors = selectedColors,
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                modifier = Modifier.height(36.dp).weight(1f)
                            ) { Text(stringResource(R.string.storage_beta), style = MaterialTheme.typography.labelSmall) }
                        } else {
                            OutlinedButton(
                                onClick = { onSwitchStore(2) },
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                modifier = Modifier.height(36.dp).weight(1f)
                            ) { Text(stringResource(R.string.storage_beta), style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 2. Language Selection (Middle)
                com.example.equalizer.ui.components.LabelledContainer(
                    label = stringResource(R.string.language),
                    labelBackgroundColor = com.example.equalizer.ui.theme.EqualizerColors.LandingMainBackground, // Match card background
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight() // Fill the Intrinsic Height
                ) {
                    val currentLangCode = LocaleUtils.getSavedLanguage(context) ?: AppLanguage.ENGLISH.code
                    LanguagePicker(
                        selectedLanguage = currentLangCode,
                        onSelected = { newLang ->
                            if (newLang != currentLangCode) {
                                LocaleUtils.saveLanguage(context, newLang)
                                val activity = context as? android.app.Activity
                                if (activity != null) {
                                    LocaleUtils.setAppLocaleAndHardRestart(activity, newLang)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // 3. History Button (Right)
                com.example.equalizer.ui.components.LabelledContainer(
                     label = stringResource(R.string.history),
                     labelBackgroundColor = com.example.equalizer.ui.theme.EqualizerColors.LandingMainBackground, // Match card background
                     modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight() // Fill the Intrinsic Height
                ) {
                    OutlinedButton(
                        onClick = onViewHistory,
                        modifier = Modifier.fillMaxWidth().height(48.dp), // Standard clickable height inside container
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(stringResource(R.string.view_button_label))
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            // --- Row 3: Buttons (Cancel | Confirm) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text(stringResource(R.string.cancel))
                }
                
                Button(
                    onClick = { 
                        saveCurrentPlayers()
                        onDone() 
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text(stringResource(R.string.confirm))
                }
            }
        }
        
        
    }
}

@EqualizerPreview
@Composable
fun SetupScreenPreview() {
    val dummyPlayers = listOf(
         SavedPlayer("Alice", "A", com.example.equalizer.data.model.PlayerType.LOCAL),
         SavedPlayer("Bob", "B", com.example.equalizer.data.model.PlayerType.AI)
    )
    EqualizerTheme {
        SetupScreen(
            savedPlayers = dummyPlayers,
            activeStore = 1,
            onSavePlayers = {},
            onSwitchStore = {},
            onViewHistory = {},
            onDone = {},
            onCancel = {}
        )
    }
}
