package com.pronews.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Application class annotated with @HiltAndroidApp to enable Hilt DI.
 * Timber is initialised here for structured logging (debug builds only).
 */
@HiltAndroidApp
class ProNewsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
