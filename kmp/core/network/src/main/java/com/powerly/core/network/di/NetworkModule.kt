package com.powerly.core.network.di

import com.powerly.http.createHttpEngine
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan("com.powerly.core.network")
class NetworkModule {
    @Single
    fun provideHttpEngine(): HttpClientEngine = createHttpEngine()
}
