package com.jarvispro.feature.chat

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val chatModule = module {
    viewModel { params ->
        ChatViewModel(
            args = params.get(),
            chatRepository = get(),
            modelRepository = get(),
        )
    }
}
