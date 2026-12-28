package com.powerly.core.network

import com.powerly.core.config.BuildInfo
import com.powerly.core.domain.model.AppInfo
import com.powerly.platform.device
import org.koin.core.annotation.Single

@Single(binds = [AppInfo::class])
class DeviceHelper : AppInfo {

    override suspend fun isOnline(): Boolean = device.isOnline()

    override val appVersion: String = BuildInfo.VERSION_NAME
    val deviceModel: String get() = device.model
    val deviceType: Int = device.type
    override val buildType: String get() = BuildInfo.BUILD_TYPE
    val apiKey = BuildInfo.API_KEY
    val apiBaseUrl = BuildInfo.API_BASE_URL
    val pusherHost = BuildInfo.PUSHER_HOST
    val pusherKey = BuildInfo.PUSHER_APP_KEY
    override val privacyPolicyUrl: String = BuildInfo.PRIVACY_POLICY_URL
    override val termsAndConditionsUrl: String = BuildInfo.TERMS_AND_CONDITIONS_URL
    override val supportNumber: String = BuildInfo.SUPPORT_NUMBER
    val appType = BuildInfo.APP_TYPE
    val deviceVersion: String get() = device.version

    val isTest: Boolean get() = BuildInfo.IS_TEST
    val isDebug: Boolean get() = BuildInfo.DEBUG
    val googlePlacesApiKey: String get() = BuildInfo.PLACES_API_KEY
    val publishableKey: String get() = BuildInfo.STRIP_PUBLISHABLE_KEY
    val supportMap: Boolean get() = googlePlacesApiKey.isNotBlank()
    override val appLink: String get() = device.appLink(BuildInfo.APPLICATION_ID)
}
