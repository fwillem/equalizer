package com.example.equalizer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.equalizer.ui.components.EqualizerScreenScaffold
import com.example.equalizer.ui.components.VersionLabel
import com.example.equalizer.ui.components.VersionOptions
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.EqualizerColors
import com.example.equalizer.ui.theme.EqualizerTheme
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.equalizer.R
// import com.example.equalizer.ui.LocalGameManager

@Composable
fun LandingScreen(
    onSetup: () -> Unit,
    onHistory: () -> Unit,
    onCounterScreen: () -> Unit,
    onQuit : () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonBoxSize = 300.dp
    val imageSize = buttonBoxSize.value.dp

    EqualizerScreenScaffold {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Headline
            Text(
                text = stringResource(id = R.string.daring_to_challenge_the_gods),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .padding(bottom = 8.dp)
            )

            // Logo + Buttons horizontally aligned
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                // Logo Placeholder or Text
                Box(
                    modifier = Modifier
                        .size(imageSize)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⏰", style = MaterialTheme.typography.displayLarge)
                }

                // Button Box
                Box(
                    modifier = Modifier
                        .size(buttonBoxSize)
                        .background(
                            color = EqualizerColors.LandingButtonsBackground,
                            shape = RoundedCornerShape(32.dp)
                        )
                        .border(
                            width = 4.dp,
                            color = EqualizerColors.LandingMainStroke,
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Button(
                            onClick = onCounterScreen,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(text = stringResource(R.string.gameclock)) }
                        Button(
                            onClick = onHistory,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(text = stringResource(R.string.history)) }
                        Button(
                            onClick = onSetup,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(text = stringResource(R.string.settings)) }
                        Button(
                            onClick = onQuit,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(text = stringResource(R.string.quit)) }
                    }
                }
            }
        }
        
        // Version Label at bottom right
        Row(modifier = Modifier.align(Alignment.BottomEnd)) {
            Spacer(modifier = Modifier.weight(1f))
            VersionLabel(modifier = Modifier.align(Alignment.CenterVertically), option = VersionOptions.TAG)
        }
    }
}

// @Preview(showBackground = true)
@EqualizerPreview(name = "LandingScreen")
@Composable
fun LandingScreenPreview() {
    EqualizerTheme {
        LandingScreen(
            onSetup = {},
            onHistory = {},
            onCounterScreen = {},
            onQuit = {},
        )
    }
}
