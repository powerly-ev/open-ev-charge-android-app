package com.powerly.core.managers.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** Needs `PlatformModule` of `common:platform`. */
@Module
@ComponentScan("com.powerly.core.managers")
class ManagersModule
