package com.powerly.storage

import org.koin.core.module.Module

/** Provides `Settings` and [SecureStorage]. On Android it needs the `Context` in Koin. */
expect val storageModule: Module
