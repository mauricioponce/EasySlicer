package com.easyslicer.feature.slicer.di

import com.easyslicer.feature.slicer.domain.BuildGuideGeometry
import com.easyslicer.feature.slicer.domain.ClampSlices
import com.easyslicer.feature.slicer.domain.DescribeGuide
import com.easyslicer.feature.slicer.domain.RotateGuide
import com.easyslicer.feature.slicer.presentation.SlicerViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Módulo Koin de la feature slicer. */
val slicerModule = module {
    factory { ClampSlices() }
    factory { RotateGuide() }
    factory { BuildGuideGeometry() }
    factory { DescribeGuide() }
    viewModel {
        SlicerViewModel(
            clampSlices = get(),
            rotateGuide = get(),
            buildGuideGeometry = get(),
            describeGuide = get(),
        )
    }
}
