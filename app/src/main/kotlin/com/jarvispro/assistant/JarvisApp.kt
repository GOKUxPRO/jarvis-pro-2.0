package com.jarvispro.assistant

import android.app.Application
import com.jarvispro.core.data.di.coreDataModule
import com.jarvispro.feature.chat.chatModule
import com.jarvispro.feature.home.homeModule
import com.jarvispro.feature.models.modelsModule
import com.jarvispro.feature.settings.settingsModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JarvisApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@JarvisApp)
            modules(
                coreDataModule,
                homeModule,
                chatModule,
                modelsModule,
                settingsModule,
            )
        }
    }
}
