package com.easyslicer.core.di

import com.easyslicer.core.dispatchers.DefaultDispatcherProvider
import com.easyslicer.core.dispatchers.DispatcherProvider
import org.koin.dsl.module

/**
 * Módulo Koin raíz: provee dependencias transversales (`core`).
 * El dominio no conoce Koin (ver skill `dependency-injection-koin`).
 */
val coreModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }
}
