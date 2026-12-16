package com.easyslicer

import android.app.Application
import com.easyslicer.core.di.appModules
import org.koin.core.context.startKoin

/** Punto de entrada Android: inicializa el grafo de dependencias de Koin. */
class EasySlicerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(appModules)
        }
    }
}
