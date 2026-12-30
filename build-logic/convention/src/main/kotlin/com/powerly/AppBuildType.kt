package com.powerly

import org.gradle.api.Project

enum class AppBuildType(val id: String, internal val secretsFile: String) {
    DEBUG("debug", "secrets.debug.properties"),
    PRE_RELEASE("preRelease", "secrets.production.properties"),
    RELEASE("release", "secrets.production.properties"),
}

/**
 * The build type of the current Gradle run, taken from the requested task names, or from Xcode's
 * `CONFIGURATION` when Xcode builds the iOS framework.
 *
 * Shared modules have no build types, so build one type per run: `assemble` counts as debug.
 */
val Project.appBuildType: AppBuildType
    get() {
        val tasks = gradle.startParameter.taskNames
        fun requested(name: String) = tasks.any { it.contains(name, ignoreCase = true) }

        val xcodeRelease = requested("AppleFrameworkForXcode") &&
                providers.environmentVariable("CONFIGURATION").orNull
                    .orEmpty().contains("Release", ignoreCase = true)

        return when {
            requested("preRelease") -> AppBuildType.PRE_RELEASE
            requested("Release") || xcodeRelease -> AppBuildType.RELEASE
            requested("Benchmark") -> AppBuildType.RELEASE
            // the production web tasks have no "Release" in their names
            requested("BrowserDistribution") || requested("BrowserProduction") -> AppBuildType.RELEASE
            requested("bundle") && !requested("Debug") -> AppBuildType.RELEASE
            else -> AppBuildType.DEBUG
        }
    }
