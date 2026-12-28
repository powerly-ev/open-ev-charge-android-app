package com.powerly.core.database.model

import com.powerly.core.domain.model.location.Country
import kotlinx.serialization.Serializable

/** On-disk representation of [Country]. */
@Serializable
internal data class CountryEntity(
    val id: Int,
    val name: String,
    val iso: String
)

internal fun CountryEntity.asCountry() = Country(
    id = id,
    name = name,
    iso = iso
)

internal fun Country.asEntity() = CountryEntity(
    id = id,
    name = name,
    iso = iso
)