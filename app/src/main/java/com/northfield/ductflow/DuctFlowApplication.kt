package com.northfield.ductflow

import android.app.Application
import com.northfield.ductflow.data.AppContainer

class DuctFlowApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.entitlementRepository.initialize()
    }
}
