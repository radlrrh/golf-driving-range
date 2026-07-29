package com.elitefairway.golf

import android.app.Application
import com.elitefairway.golf.di.ServiceLocator


class GolfApplication : Application() {

    lateinit var locator: ServiceLocator
        private set

    override fun onCreate() {
        super.onCreate()
        locator = ServiceLocator(this)
    }
}
