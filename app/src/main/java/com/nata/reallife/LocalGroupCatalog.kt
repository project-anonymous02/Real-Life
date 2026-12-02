package com.nata.reallife

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Curated Local Group reference set. Distances are approximate heliocentric values;
 * sky coordinates are ICRS/J2000 catalog positions. Cartesian coordinates are in Mly
 * with the Solar System as the origin. This is a spatial reference map, not an orbit
 * integration or a complete census of Local Group dwarf galaxies.
 */
data class GalaxyRecord(
    val id: String,
    val name: String,
    val distanceLightYears: Double,
    val rightAscensionDegrees: Double,
    val declinationDegrees: Double,
    val diameterLightYears: Double,
    val description: String
) {
    init {
        require(distanceLightYears > 0.0 && distanceLightYears.isFinite())
        require(rightAscensionDegrees.isFinite() && rightAscensionDegrees in 0.0..360.0)
        require(declinationDegrees.isFinite() && declinationDegrees in -90.0..90.0)
        require(diameterLightYears > 0.0 && diameterLightYears.isFinite())
    }

    /** ICRS/J2000 line-of-sight vector relative to the Solar System, in million light-years. */
    fun positionMly(): Vector3Mly {
        val ra = Math.toRadians(rightAscensionDegrees)
        val dec = Math.toRadians(declinationDegrees)
        val distanceMly = distanceLightYears / 1_000_000.0
        return Vector3Mly(
            x = distanceMly * cos(dec) * cos(ra),
            y = distanceMly * sin(dec),
            z = distanceMly * cos(dec) * sin(ra)
        )
    }
}

data class Vector3Mly(val x: Double, val y: Double, val z: Double) {
    fun magnitude(): Double = sqrt(x * x + y * y + z * z)
}

object LocalGroupCatalog {
    const val DATA_EPOCH = "J2000 / approximate distance compilation"
    const val WORLD_UNITS_PER_MLY = 0.9f

    // Distances are rounded educational reference values, not precision astrometry.
    val galaxies = listOf(
        GalaxyRecord(
            id = "milky-way", name = "Milky Way centre", distanceLightYears = 26_000.0,
            rightAscensionDegrees = 266.4051, declinationDegrees = -28.936175,
            diameterLightYears = 100_000.0,
            description = "Our home galaxy. The Solar System is about 26,000 light-years from its centre."
        ),
        GalaxyRecord(
            id = "lmc", name = "Large Magellanic Cloud", distanceLightYears = 163_000.0,
            rightAscensionDegrees = 80.8942, declinationDegrees = -69.7561,
            diameterLightYears = 32_000.0,
            description = "A satellite dwarf galaxy of the Milky Way."
        ),
        GalaxyRecord(
            id = "smc", name = "Small Magellanic Cloud", distanceLightYears = 206_000.0,
            rightAscensionDegrees = 13.1583, declinationDegrees = -72.8003,
            diameterLightYears = 18_000.0,
            description = "A nearby satellite dwarf galaxy in the Magellanic system."
        ),
        GalaxyRecord(
            id = "m31", name = "Andromeda (M31)", distanceLightYears = 2_500_000.0,
            rightAscensionDegrees = 10.684708, declinationDegrees = 41.268750,
            diameterLightYears = 220_000.0,
            description = "The nearest major spiral galaxy to the Milky Way."
        ),
        GalaxyRecord(
            id = "m33", name = "Triangulum (M33)", distanceLightYears = 3_000_000.0,
            rightAscensionDegrees = 23.462069, declinationDegrees = 30.660175,
            diameterLightYears = 60_000.0,
            description = "A spiral galaxy and one of the largest members of the Local Group."
        )
    )

    fun byId(id: String): GalaxyRecord = galaxies.first { it.id == id }
}
