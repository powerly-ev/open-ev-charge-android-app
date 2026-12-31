package com.powerly.http

import io.ktor.client.engine.HttpClientEngine

/** Creates the platform's HTTP engine. Requests time out after 60 seconds on Android and iOS. */
expect fun createHttpEngine(): HttpClientEngine
