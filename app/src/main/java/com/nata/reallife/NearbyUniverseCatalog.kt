package com.nata.reallife

/**
 * Nearby-universe reference anchors. Each record is a real galaxy with a catalogued
 * ICRS/J2000 sky position and an independently estimated heliocentric distance.
 * The associated group/cluster is contextual metadata: the galaxy coordinate is NOT
 * presented as a measured dynamical centroid of that larger structure.
 */
data class NearbyUniverseRecord(
    val id: String,
    val name: String,
    val structureName: String,
    val anchorRole: String,
    val distanceLightYears: Double,
    val distanceUncertaintyLightYears: Double?,
    val rightAscensionDegrees: Double,
    val declinationDegrees: Double,
    val description: String,
    val distanceSource: String
) {
    init {
        require(id.isNotBlank() && name.isNotBlank() && structureName.isNotBlank())
        require(distanceLightYears > 0.0 && distanceLightYears.isFinite())
        require(distanceUncertaintyLightYears == null ||
            (distanceUncertaintyLightYears >= 0.0 && distanceUncertaintyLightYears.isFinite()))
        require(rightAscensionDegrees.isFinite() && rightAscensionDegrees in 0.0..360.0)
        require(declinationDegrees.isFinite() && declinationDegrees in -90.0..90.0)
    }

    /** Heliocentric line-of-sight vector in million light-years, equatorial axes. */
    fun positionMly(): Vector3Mly {
        val ra = Math.toRadians(rightAscensionDegrees)
        val dec = Math.toRadians(declinationDegrees)
        val distanceMly = distanceLightYears / 1_000_000.0
        return Vector3Mly(
            x = distanceMly * kotlin.math.cos(dec) * kotlin.math.cos(ra),
            y = distanceMly * kotlin.math.sin(dec),
            z = distanceMly * kotlin.math.cos(dec) * kotlin.math.sin(ra)
        )
    }
}

object NearbyUniverseCatalog {
    const val DATA_EPOCH = "ICRS/J2000 positions; published distance estimates"
    const val WORLD_UNITS_PER_MLY = 0.08f

    // Distances are converted from published Mpc values where applicable (1 Mpc = 3.26156 Mly).
    // Coordinates are for the named anchor galaxies, not calculated group/cluster centroids.
    val anchors = listOf(
        NearbyUniverseRecord(
            id = "m81", name = "M81 / NGC 3031", structureName = "M81 Group",
            anchorRole = "Brightest-member anchor",
            distanceLightYears = 11_990_000.0, distanceUncertaintyLightYears = 160_000.0,
            rightAscensionDegrees = 148.8882208, declinationDegrees = 69.0652944,
            description = "A spiral galaxy and the brightest member of the nearby M81 Group.",
            distanceSource = "NASA/IPAC Extragalactic Database value reported in the cited object compilation: 11.99 ± 0.16 Mly."
        ),
        NearbyUniverseRecord(
            id = "ngc253", name = "NGC 253", structureName = "Sculptor Group",
            anchorRole = "Bright-member anchor",
            distanceLightYears = 12_850_000.0, distanceUncertaintyLightYears = 1_210_000.0,
            rightAscensionDegrees = 11.8880583, declinationDegrees = -25.2888000,
            description = "A prominent spiral galaxy associated with the Sculptor Group.",
            distanceSource = "Published estimate 3.94 Mpc; converted to 12.85 Mly (uncertainty 0.37 Mpc)."
        ),
        NearbyUniverseRecord(
            id = "centaurus-a", name = "Centaurus A / NGC 5128", structureName = "Centaurus A Group",
            anchorRole = "Brightest-member anchor",
            distanceLightYears = 12_400_000.0, distanceUncertaintyLightYears = 326_000.0,
            rightAscensionDegrees = 201.3650625, declinationDegrees = -43.0191128,
            description = "A nearby peculiar radio galaxy and the brightest member of its galaxy group.",
            distanceSource = "Harris, Rejkuba & Harris (2010): 3.8 ± 0.1 Mpc, converted to 12.40 ± 0.33 Mly."
        ),
        NearbyUniverseRecord(
            id = "m87", name = "M87 / NGC 4486", structureName = "Virgo Cluster",
            anchorRole = "Core-galaxy anchor; not the measured cluster centroid",
            distanceLightYears = 53_830_000.0, distanceUncertaintyLightYears = null,
            rightAscensionDegrees = 187.7059308, declinationDegrees = 12.3911232,
            description = "A giant elliptical galaxy near the centre of the Virgo Cluster.",
            distanceSource = "Published Virgo Cluster distance adopted in the cited HST study: 16.5 Mpc, converted to 53.83 Mly."
        )
    )

    fun byId(id: String): NearbyUniverseRecord = anchors.first { it.id == id }
}
