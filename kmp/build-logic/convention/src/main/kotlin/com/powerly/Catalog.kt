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

/** The module's package, ex: `:feature:power-source:details` -> `com.powerly.feature.powersource.details`. */
internal val Project.moduleNamespace: String
    get() = libs.version("project-packageName") + path.replace(':', '.').replace("-", "")
