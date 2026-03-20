package com.cidadeatenta.app

import android.app.Application

class App : Application() {
    
    // Simplest manual DI container
    companion object {
        lateinit var container: AppContainer
    }

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}

// Manual Dependency Injection
interface AppContainer {
    val reportRepository: com.cidadeatenta.app.data.repository.ReportRepository
}

class DefaultAppContainer : AppContainer {
    private val api = com.cidadeatenta.app.data.api.MockCidadeAtentaApi()
    override val reportRepository = com.cidadeatenta.app.data.repository.ReportRepository(api)
}
