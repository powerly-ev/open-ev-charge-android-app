package com.powerly.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/**
 * Provides storage, location, notifications and payments, from the classes of each platform.
 * Needs the `Context` on Android.
 */
@Module
@ComponentScan(
    "com.powerly.storage",
    "com.powerly.location",
    "com.powerly.notifications",
    "com.powerly.stripe"
)
class PlatformModule
