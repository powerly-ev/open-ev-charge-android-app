package com.powerly.core.managers

import com.powerly.core.domain.model.location.MyAddress
import com.powerly.core.domain.model.location.Target
import com.powerly.location.DeviceAddress
import com.powerly.location.DeviceLocation

internal fun DeviceLocation.toTarget() = Target(latitude, longitude)

internal fun DeviceAddress.toMyAddress() = MyAddress(
    addressLine1 = addressLine,
    city = city,
    state = state,
    zipcode = zipcode,
    countryCode = countryCode
)
