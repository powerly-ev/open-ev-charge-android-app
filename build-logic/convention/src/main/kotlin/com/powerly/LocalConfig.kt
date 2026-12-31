package com.powerly

import org.gradle.api.Project
import java.io.File
import java.util.Properties

/** Every key read from the `secrets.*.properties` files. Each one becomes a `BuildInfo` constant. */
private val secretKeys = listOf(
    "PLACES_API_KEY",
    "STRIP_PUBLISHABLE_KEY",
    "API_BASE_URL",
    "API_KEY",
    "PUSHER_HOST",
    "PUSHER_APP_KEY",
    "PRIVACY_POLICY_URL",
    "TERMS_AND_CONDITIONS_URL",
    "SUPPORT_NUMBER",
)

private fun File.loadProperties(): Properties = Properties().also { properties ->
    if (isFile) inputStream().use { properties.load(it) }
}

private fun Properties.value(key: String): String? =
    getProperty(key)?.trim()?.removeSurrounding("\"")?.trim()?.takeIf { it.isNotEmpty() }

private fun Project.localProperty(key: String): String? =
    rootDir.resolve("local.properties").loadProperties().value(key)

/** `PACKAGE_NAME` of `local.properties`, or the catalog's application id. */
val Project.appId: String
    get() = localProperty("PACKAGE_NAME") ?: libs.version("project-applicationId")

/** `VERSION_NAME` of `local.properties`, or the catalog's version. */
val Project.appVersionName: String
    get() = localProperty("VERSION_NAME") ?: libs.version("project-versionName")

/** `VERSION_CODE` of `local.properties`, or the catalog's version code. */
val Project.appVersionCode: Int
    get() = localProperty("VERSION_CODE")?.toIntOrNull() ?: libs.versionInt("project-versionCode")

/** `APP_STORE_ID` of `local.properties`, where empty means none, or the catalog's id. */
internal val Project.appStoreId: String
    get() = rootDir.resolve("local.properties").loadProperties().getProperty("APP_STORE_ID")
        ?.trim()?.removeSurrounding("\"")
        ?: libs.version("project-appStoreId")

/** The theme colors of `local.properties`, ex: `#008CE9`. Empty when they aren't set. */
internal val Project.themeColors: Map<String, String>
    get() = listOf("PRIMARY_COLOR", "SECONDARY_COLOR").associateWith { localProperty(it).orEmpty() }

/**
 * Reads the secrets of [type]. A key missing from its file is read from
 * `secrets.default.properties`, and is empty when it isn't there either.
 */
internal fun Project.secrets(type: AppBuildType): Map<String, String> {
    val files = listOf(type.secretsFile, "secrets.default.properties")
        .map { rootDir.resolve(it).loadProperties() }
    return secretKeys.associateWith { key ->
        files.firstNotNullOfOrNull { it.value(key) }.orEmpty()
    }
}

/** The Google key of the current build, for the map on Android. Empty when it isn't set. */
val Project.mapsApiKey: String
    get() = secrets(appBuildType).getValue("PLACES_API_KEY")

data class SigningCredentials(
    val storeFile: File,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String,
)

/**
 * Resolves `<prefix>_STORE_FILE`, `_STORE_PASSWORD`, `_KEY_ALIAS` and `_KEY_PASSWORD` from
 * `local.properties`, or from environment variables on CI.
 *
 * A relative store file is resolved from the `app` folder. Returns null unless every value is present
 * and the keystore exists.
 */
fun Project.signingCredentials(prefix: String): SigningCredentials? {
    val sources = listOf<(String) -> String?>(
        { key -> localProperty(key) },
        { key -> providers.environmentVariable(key).orNull?.takeIf { it.isNotBlank() } },
    )

    return sources.firstNotNullOfOrNull { value ->
        val storeFile = value("${prefix}_STORE_FILE")
            ?.let { rootDir.resolve("app").resolve(it).normalize() }
            ?.takeIf { it.isFile }
        val storePassword = value("${prefix}_STORE_PASSWORD")
        val keyAlias = value("${prefix}_KEY_ALIAS")
        val keyPassword = value("${prefix}_KEY_PASSWORD")
        if (storeFile != null && storePassword != null && keyAlias != null && keyPassword != null) {
            SigningCredentials(storeFile, storePassword, keyAlias, keyPassword)
        } else null
    }
}
