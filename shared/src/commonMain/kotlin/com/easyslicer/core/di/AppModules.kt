package com.easyslicer.core.di

import com.easyslicer.feature.slicer.di.slicerModule
import org.koin.core.module.Module

/**
 * Lista única de módulos Koin de la app. Añadir una feature es sumar su módulo aquí.
 */
val appModules: List<Module> = listOf(
    coreModule,
    slicerModule,
)
