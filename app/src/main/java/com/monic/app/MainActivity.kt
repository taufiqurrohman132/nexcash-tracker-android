package com.monic.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monic.app.core.i18n.withAppLocale
import com.monic.app.core.navigations.Route
import com.monic.app.core.notification.NotificationHelper
import com.monic.app.feature.settings.domain.model.AppThemeMode
import com.monic.app.ui.theme.NexCashApplicationTheme
import com.monic.app.ui.theme.toComposeColor
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "MainActivity"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainActivityViewModel by viewModels()

    /**
     * Tujuan dari notifikasi yang di-tap. State di Activity (bukan composable) supaya
     * `onNewIntent` saat aplikasi sudah berjalan tetap bisa mengisinya.
     */
    private val pendingDestination = mutableStateOf<Route?>(null)

    /**
     * Resources Activity harus mengikuti bahasa aplikasi (`values-in`, `values-en`, dst.).
     * Dibungkus di sini karena Application context tidak ikut ter-wrap oleh ini — cukup
     * Activity, tempat seluruh Compose UI membaca string resource.
     */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withAppLocale())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingDestination.value = intent.toDestinationRoute()

        // Tahan splash screen sampai preferensi tema dan warna selesai dibaca dari DataStore
        splashScreen.setKeepOnScreenCondition {
            viewModel.uiState.value is MainActivityUiState.Loading
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val settings = (uiState as? MainActivityUiState.Success)?.settings ?: return@setContent

            NexCashApplicationTheme(
                darkTheme = when (settings.themeMode) {
                    AppThemeMode.LIGHT -> false
                    AppThemeMode.DARK -> true
                    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                },
                accentColor = settings.color.toComposeColor(),
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NexcashApp(
                        pendingDestination = pendingDestination.value,
                        onDestinationConsumed = { pendingDestination.value = null },
                    )
                }
            }
        }
    }

    /** Aplikasi sudah terbuka lalu notifikasi di-tap — launchMode singleTop masuk ke sini. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent) // supaya rekreasi Activity nanti memakai intent terbaru
        pendingDestination.value = intent.toDestinationRoute()
    }
}

/** Terjemahkan extra yang ditanam `NotificationHelper.post` menjadi route aplikasi. */
private fun Intent?.toDestinationRoute(): Route? =
    when (this?.getStringExtra(NotificationHelper.EXTRA_DESTINATION)) {
        NotificationHelper.DEST_NOTIFICATIONS -> Route.NotificationRoute.Main
        else -> null
    }
