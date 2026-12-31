package com.powerly.location

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PhotonPlacesSearchTest {

    private fun response(properties: String) = """
        {"type":"FeatureCollection","features":[{"type":"Feature","properties":{$properties},
        "geometry":{"type":"Point","coordinates":[55.2789516,25.197044]}}]}
    """.trimIndent()

    @Test
    fun aPlaceHasItsNameAddressAndLocation() {
        val place = parsePhotonPlaces(
            response(
                """"osm_id":1,"name":"The Dubai Mall","street":"Financial Center Street",
                "city":"Dubai","state":"Dubai","country":"United Arab Emirates""""
            )
        ).single()

        assertEquals("The Dubai Mall", place.primary)
        assertEquals("Financial Center Street, Dubai, United Arab Emirates", place.secondary)
        assertEquals(DeviceLocation(25.197044, 55.2789516), photonLocation(place.placeId))
    }

    @Test
    fun anAddressWithoutANameShowsItsStreet() {
        val place = parsePhotonPlaces(
            response(""""street":"Main Street","housenumber":"5","city":"Cairo"""")
        ).single()

        assertEquals("Main Street 5", place.primary)
        assertEquals("Cairo", place.secondary)
    }

    @Test
    fun aPlaceWithoutANameOrStreetIsSkipped() {
        assertEquals(emptyList(), parsePhotonPlaces(response(""""country":"Egypt"""")))
    }

    @Test
    fun otherIdsHaveNoLocation() {
        assertNull(photonLocation("ChIJRcbZaklDXz4RYlEphFBu5r0"))
        assertNull(photonLocation(""))
    }
}
