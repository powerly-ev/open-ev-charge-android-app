package com.powerly.location

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import org.koin.core.annotation.Single
import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleLanguageCode
import platform.Foundation.currentLocale

/** The API key must allow this app's bundle ID. */
@Single(binds = [PlacesSearch::class])
internal class IosPlacesSearch : PlacesWebService() {

    override val language: String
        get() = NSLocale.currentLocale.objectForKey(NSLocaleLanguageCode) as? String ?: "en"

    override fun HttpRequestBuilder.appHeaders() =
        header("X-Ios-Bundle-Identifier", NSBundle.mainBundle.bundleIdentifier.orEmpty())
}
