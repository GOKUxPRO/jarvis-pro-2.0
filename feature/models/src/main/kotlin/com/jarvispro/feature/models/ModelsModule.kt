package com.jarvispro.feature.models

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val modelsModule = module {
    viewModelOf(::ModelsViewModel)
}
