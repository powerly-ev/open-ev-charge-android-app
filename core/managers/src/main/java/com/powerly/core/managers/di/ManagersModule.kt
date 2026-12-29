package com.powerly.core.managers.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** Needs `locationModule` of `common:location` and `notificationsModule` of `common:notifications`. */
@Module
@ComponentScan("com.powerly.core.managers")
class ManagersModule
