package com.poupoinc.app.di

import android.content.Context
import com.poupoinc.app.data.export.PdfReportGenerator
import com.poupoinc.app.data.local.PoupOincDatabase
import com.poupoinc.app.data.preferences.UserPreferencesRepository
import com.poupoinc.app.data.repository.PiggyBankRepository
import com.poupoinc.app.domain.audio.SoundEffectsManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: PoupOincDatabase by lazy {
        PoupOincDatabase.getInstance(appContext)
    }

    val piggyBankRepository: PiggyBankRepository by lazy {
        PiggyBankRepository(database)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val soundEffectsManager: SoundEffectsManager by lazy {
        SoundEffectsManager(appContext, userPreferencesRepository)
    }

    val pdfReportGenerator: PdfReportGenerator by lazy {
        PdfReportGenerator()
    }
}
