package com.nata.reallife

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class LocalGroupCatalogTest {
    @Test fun cartesianPositionPreservesCatalogDistance() {
        LocalGroupCatalog.galaxies.forEach { galaxy ->
            assertEquals(
                galaxy.distanceLightYears / 1_000_000.0,
                galaxy.positionMly().magnitude(),
                1e-9
            )
        }
    }

    @Test fun nearbySatellitesAreMuchCloserThanAndromeda() {
        val lmc = LocalGroupCatalog.byId("lmc").positionMly().magnitude()
        val smc = LocalGroupCatalog.byId("smc").positionMly().magnitude()
        val andromeda = LocalGroupCatalog.byId("m31").positionMly().magnitude()
        assertTrue(andromeda / lmc > 15.0)
        assertTrue(andromeda / smc > 12.0)
    }

    @Test fun milkyWayCentreIsNearTheSolarSystemComparedWithExternalGalaxies() {
        val centre = LocalGroupCatalog.byId("milky-way").positionMly().magnitude()
        val lmc = LocalGroupCatalog.byId("lmc").positionMly().magnitude()
        assertEquals(0.026, centre, 1e-9)
        assertTrue(centre < lmc)
    }

    @Test fun rightAscensionWrapsAtTheZeroMeridian() {
        val m31 = LocalGroupCatalog.byId("m31").positionMly()
        assertTrue(m31.x > 0.0)
        assertTrue(abs(m31.z) < m31.x)
    }
}
