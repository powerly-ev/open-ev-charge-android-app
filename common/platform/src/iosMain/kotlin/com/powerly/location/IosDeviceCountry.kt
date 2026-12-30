package com.powerly.location

import org.koin.core.annotation.Single
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCountryCode
import platform.Foundation.currentLocale

@Single(binds = [DeviceCountry::class])
internal class IosDeviceCountry : DeviceCountry {

    // iOS no longer tells apps the network's country
    override val networkIso: String? = null

    override val regionIso: String?
        get() = NSLocale.currentLocale.objectForKey(NSLocaleCountryCode) as? String
}
