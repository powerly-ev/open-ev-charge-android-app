package com.powerly

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.version(name: String): String = findVersion(name).get().toString()

internal fun VersionCatalog.versionInt(name: String): Int = version(name).toInt()

internal fun VersionCatalog.library(name: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(name).get()

internal val VersionCatalog.jvmTarget: JvmTarget
    get() = JvmTarget.fromTarget(version("java-version"))

/**
 * The module's package, the same as in the Android app:
 * - `:app:shared` -> `com.powerly.shared`
 * - `:core:network` -> `com.powerly.core.network`
 * - `:common:ui` -> `com.powerly.ui`
 * - `:feature:main:account` -> `com.powerly.account`
 * - `:feature:power-source:details` -> `com.powerly.powersource.details`
 */
internal val Project.moduleNamespace: String
    get() {
        val module = path
            .removePrefix(":app")
            .removePrefix(":common")
            .removePrefix(":feature")
            .replace(Regex("^:main(?=:)"), "")
        return libs.version("project-packageName") + module.replace(':', '.').replace("-", "")
    }
