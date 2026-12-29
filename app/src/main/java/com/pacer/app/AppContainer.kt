package com.pacer.app

import android.content.Context
import com.pacer.app.data.preferences.PacerPreferencesRepository
import com.pacer.app.data.preferences.PreferencesRepository

interface AppContainer {
    val preferencesRepository: PreferencesRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val preferencesRepository: PreferencesRepository by lazy {
        PacerPreferencesRepository(context)
    }

    // Room database oraz repozytoria zadań/sesji zostaną podłączone w Kroku B.
}
