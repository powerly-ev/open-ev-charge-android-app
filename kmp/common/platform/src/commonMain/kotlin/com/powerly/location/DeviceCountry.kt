package com.powerly.location

/** The country codes the device knows, ex: `JO`. */
interface DeviceCountry {

    /** The country of the mobile network. Android only. */
    val networkIso: String?

    /** The country of the device's region setting. iOS and web only. */
    val regionIso: String?
}
