package com.powerly.core.domain.model.location

class Target(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
) {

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
