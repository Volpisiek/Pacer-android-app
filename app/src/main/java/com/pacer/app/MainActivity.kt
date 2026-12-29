package com.pacer.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pacer.app.ui.PacerRoot
import com.pacer.app.ui.theme.PacerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencesRepository = (application as PacerApplication).container.preferencesRepository

        setContent {
            val preferences by preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = null)
            val scope = rememberCoroutineScope()

            val currentPreferences = preferences ?: return@setContent

            PacerTheme(theme = currentPreferences.selectedTheme) {
                PacerRoot(
                    preferences = currentPreferences,
                    onSelectTheme = { theme ->
                        scope.launch { preferencesRepository.setTheme(theme) }
                    },
                    onCompleteOnboarding = {
                        scope.launch { preferencesRepository.setOnboardingCompleted(true) }
                    }
                )
            }
        }
    }
}
