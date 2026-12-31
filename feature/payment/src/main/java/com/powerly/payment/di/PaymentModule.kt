package com.powerly.payment.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** Needs `PlatformModule` of `common:platform`. */
@Module
@ComponentScan("com.powerly.payment")
class PaymentModule
