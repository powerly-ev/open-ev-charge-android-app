package com.powerly.location

import android.content.Context
import android.telephony.TelephonyManager
import org.koin.core.annotation.Single

@Single(binds = [DeviceCountry::class])
internal class AndroidDeviceCountry(private val context: Context) : DeviceCountry {
    override val networkIso: String?
        get() {
            val manager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            return manager?.networkCountryIso
        }

    override val regionIso: String? = null
}
