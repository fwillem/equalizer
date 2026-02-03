package com.example.equalizer.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.example.equalizer.ui.dialogs.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.equalizer.ui.components.VersionLabel
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.EqualizerTheme
import com.example.equalizer.utils.Constants.SPLASH_SCREEN_TIMEOUT
import com.example.equalizer.R


@Composable
fun SplashScreen(onExit: () -> Unit, modifier: Modifier = Modifier) {
    // Kick off a 2 second timer
    LaunchedEffect(Unit) {
        delay(SPLASH_SCREEN_TIMEOUT)
        onExit()
    }

    // Full-screen image
    Box(
        modifier = Modifier
            .clickable { onExit() }
            .fillMaxSize()
            .background(Color.White) // or whatever your bg is
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxHeight(0.53f),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = stringResource(R.string.tap_to_start),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(modifier = Modifier.align(Alignment.BottomEnd)) {
            Spacer(modifier = Modifier.weight(1f))
            VersionLabel(modifier = Modifier.align(Alignment.CenterVertically))
        }
    }
}


// @Preview(showBackground = true)
@EqualizerPreview(name = "SetupScreen")
@Composable
fun SplashScreenPreview() {
    EqualizerTheme {
        SplashScreen(onExit = {})
    }
}

