package com.powerly.payment.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** Needs `stripeModule` of `common:stripe`. */
@Module
@ComponentScan("com.powerly.payment")
class PaymentModule
