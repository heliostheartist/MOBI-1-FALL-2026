package com.example.blow_nexus

import android.app.Application
import com.example.blow_nexus.core.di.AppContainer

class NexusApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
