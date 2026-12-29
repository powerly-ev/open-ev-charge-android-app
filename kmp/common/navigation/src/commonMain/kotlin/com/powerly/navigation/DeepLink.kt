package com.powerly.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The station that an opened notification or web link points to. */
object DeepLink {
    private val _powerSourceId = MutableStateFlow<String?>(null)

    /** The identifier of the station to open, or null. */
    val powerSourceId: StateFlow<String?> = _powerSourceId.asStateFlow()

    fun openPowerSource(identifier: String) {
        _powerSourceId.value = identifier
    }

    /** Call it once the station is opened. */
    fun clear() {
        _powerSourceId.value = null
    }
}
