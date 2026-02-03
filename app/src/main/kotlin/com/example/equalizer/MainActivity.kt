package com.example.equalizer

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.equalizer.ui.AppScreen
import com.example.equalizer.ui.theme.EqualizerTheme
import com.example.equalizer.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        // Apply saved locale as early as possible so all resources load with the right language
        val lang = com.example.equalizer.utils.LocaleUtils.getSavedLanguage(newBase)
            ?: com.example.equalizer.utils.AppLanguage.ENGLISH.code
        val context = com.example.equalizer.utils.LocaleUtils.setLocale(newBase, lang)
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fullscreen / edge-to-edge setup
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        // Optional: jump directly to landing when restarting the app with a flag
        val forceLanding = intent.getBooleanExtra("force_landing", false)

        setContent {
            EqualizerTheme {
                // AppViewModel handles global state (history, players)
                val viewModel: AppViewModel = viewModel()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var initialRoute = AppScreen.Routes.SPLASH
                    if (forceLanding) initialRoute = AppScreen.Routes.LANDING

                    EqualizerApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding),
                        initialRoute = initialRoute
                    )
                }
            }
        }
    }
}
