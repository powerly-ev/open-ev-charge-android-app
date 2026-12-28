package com.powerly.shared

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
