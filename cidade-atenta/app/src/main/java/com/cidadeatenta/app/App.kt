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
    // Para o MVP rodar no celular físico sem precisar de servidor local exposto, 
    // usamos o Mock como padrão. Para usar a API real, basta trocar para CidadeAtentaApi.
    private val api = com.cidadeatenta.app.data.api.MockCidadeAtentaApi()
    override val reportRepository = com.cidadeatenta.app.data.repository.ReportRepository(api)
}
