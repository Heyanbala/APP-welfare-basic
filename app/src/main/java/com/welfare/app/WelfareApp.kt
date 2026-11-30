package com.welfare.app

import android.app.Application
import com.welfare.app.util.ServiceLocator

/**
 * Application entry point.
 *
 * We don't use Hilt/Dagger here on purpose — for a student project a manual
 * ServiceLocator is easier to follow. It builds the Room database, repositories
 * and SessionManager once and exposes them to the rest of the app.
 */
class WelfareApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
