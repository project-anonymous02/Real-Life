package com.nata.reallife

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NearbyUniverseCatalogTest {
    @Test fun cartesianPositionsPreservePublishedHeliocentricDistances() {
        NearbyUniverseCatalog.anchors.forEach { anchor ->
            assertEquals(
                anchor.distanceLightYears / 1_000_000.0,
                anchor.positionMly().magnitude(),
                1e-9
            )
        }
    }

    @Test fun nearbyGroupAnchorsAndVirgoRemainOnSeparateDistanceScales() {
        val nearby = NearbyUniverseCatalog.anchors.filter { it.id != "m87" }
        val virgo = NearbyUniverseCatalog.byId("m87").positionMly().magnitude()
        nearby.forEach { anchor ->
            val distance = anchor.positionMly().magnitude()
            assertTrue("${anchor.name} unexpectedly outside nearby volume", distance in 10.0..15.0)
            assertTrue("Virgo must be substantially farther than ${anchor.name}", virgo > distance * 3.5)
        }
    }

    @Test fun catalogueDirectionsPlaceAnchorsInExpectedEquatorialQuadrants() {
        val m81 = NearbyUniverseCatalog.byId("m81").positionMly()
        assertTrue(m81.x < 0.0 && m81.y > 0.0 && m81.z > 0.0)

        val sculptor = NearbyUniverseCatalog.byId("ngc253").positionMly()
        assertTrue(sculptor.x > 0.0 && sculptor.y < 0.0 && sculptor.z > 0.0)

        val virgo = NearbyUniverseCatalog.byId("m87").positionMly()
        assertTrue(virgo.x < 0.0 && virgo.y > 0.0 && virgo.z < 0.0)
    }

    @Test fun ngc253UsesTheMoreRecentTrgbDistanceEstimate() {
        assertEquals(11.41, NearbyUniverseCatalog.byId("ngc253").distanceLightYears / 1_000_000.0, 1e-9)
    }

    @Test fun uncertaintyIsPresentOnlyWhereTheCitedEstimateProvidesIt() {
        assertEquals(160_000.0, NearbyUniverseCatalog.byId("m81").distanceUncertaintyLightYears!!, 1e-6)
        assertEquals(326_000.0, NearbyUniverseCatalog.byId("centaurus-a").distanceUncertaintyLightYears!!, 1e-6)
        assertEquals(326_000.0, NearbyUniverseCatalog.byId("ngc253").distanceUncertaintyLightYears!!, 1e-6)
        assertEquals(null, NearbyUniverseCatalog.byId("m87").distanceUncertaintyLightYears)
    }
}
