package com.powerly.core.database.di

import com.powerly.core.database.LocalDataSource
import com.powerly.core.database.StorageManager
import com.powerly.platform.ioDispatcher
import com.powerly.storage.SecureStorage
import com.russhwolf.settings.Settings
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

/** Needs `PlatformModule` of `common:platform`. */
@Module
@ComponentScan("com.powerly.core.database")
class DatabaseModule {
    @Single
    fun provideStorageManager(
        settings: Settings,
        secureStorage: SecureStorage,
        localDataSource: LocalDataSource
    ): StorageManager {
        return StorageManager(
            settings = settings,
            secureStorage = secureStorage,
            localDataSource = localDataSource,
            ioDispatcher = ioDispatcher
        )
    }
}
