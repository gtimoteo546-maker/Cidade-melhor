package com.cidadeatenta.app

import android.app.Application
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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
    private val retrofit = Retrofit.Builder()
        // 127.0.0.1 funciona via cabo USB usando 'adb reverse tcp:8000 tcp:8000'
        .baseUrl("http://127.0.0.1:8000/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(com.cidadeatenta.app.data.api.CidadeAtentaApi::class.java)
    override val reportRepository = com.cidadeatenta.app.data.repository.ReportRepository(api)
}
