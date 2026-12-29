package com.powerly.platform

import kotlinx.coroutines.CoroutineDispatcher

/** The dispatcher for storage and network work. */
expect val ioDispatcher: CoroutineDispatcher
