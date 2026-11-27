package com.jarvispro.core.data.di

import com.jarvispro.core.common.repository.ChatRepository
import com.jarvispro.core.common.repository.ModelRepository
import com.jarvispro.core.common.repository.PreferencesRepository
import com.jarvispro.core.common.system.ConnectivityObserver
import com.jarvispro.core.common.system.PermissionChecker
import com.jarvispro.core.data.chat.InMemoryChatRepository
import com.jarvispro.core.data.model.InMemoryModelRepository
import com.jarvispro.core.data.preferences.DataStorePreferencesRepository
import com.jarvispro.core.data.system.AndroidConnectivityObserver
import com.jarvispro.core.data.system.AndroidPermissionChecker
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    singleOf(::InMemoryChatRepository) { bind<ChatRepository>() }
    singleOf(::InMemoryModelRepository) { bind<ModelRepository>() }
    singleOf(::DataStorePreferencesRepository) { bind<PreferencesRepository>() }
    singleOf(::AndroidConnectivityObserver) { bind<ConnectivityObserver>() }
    singleOf(::AndroidPermissionChecker) { bind<PermissionChecker>() }
}
