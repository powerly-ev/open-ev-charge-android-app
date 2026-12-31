package com.powerly.core.domain.model.location

import com.powerly.core.domain.util.roundTo2Decimals
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class Target(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
) {

    /** The distance to [other] in kilometers, with two decimals. */
    fun distanceTo(other: Target): Double {
        val earthRadius = 6371.0
        val lat1 = latitude * PI / 180
        val lat2 = other.latitude * PI / 180
        val diffLat = lat2 - lat1
        val diffLon = (other.longitude - longitude) * PI / 180
        val a = sin(diffLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(diffLon / 2).pow(2)
        return (earthRadius * 2 * atan2(sqrt(a), sqrt(1 - a))).roundTo2Decimals()
    }

    override fun toString(): String = "$latitude, $longitude"

    override fun equals(other: Any?): Boolean {
        if (other is Target) {
            return other.latitude == this.latitude && other.longitude == this.longitude
        }
        return super.equals(other)
    }

    override fun hashCode(): Int {
        var result = latitude.hashCode()
        result = 31 * result + longitude.hashCode()
        return result
    }
}
