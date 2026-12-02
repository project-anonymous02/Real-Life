package com.nata.reallife

/**
 * Provenance and display metadata for the SDSS DR17 Cosmic Slime MCPM trace cube.
 * Positions are expressed in the Cartesian frame used by the official pyslime reader.
 */
data class CosmicWebLevel(
    val id: String,
    val shortLabel: String,
    val title: String,
    val description: String,
    val percentile: Int,
    val threshold: Double,
    val triangleCount: Int,
    val assetPath: String
)

object CosmicWebCatalog {
    const val SOURCE_VERSION = "v1_0_1"
    const val VOLUME_ID = "SDSS_z_44-476mpc"
    const val SOURCE_DATASET = "SDSS DR17 Cosmic Slime MCPM trace cube"

    const val ORIGINAL_NX = 712
    const val ORIGINAL_NY = 1200
    const val ORIGINAL_NZ = 728
    const val DOWNSAMPLE_FACTOR = 8
    const val ISOSURFACE_STEP_SIZE = 2

    const val GRID_NX = ORIGINAL_NX / DOWNSAMPLE_FACTOR
    const val GRID_NY = ORIGINAL_NY / DOWNSAMPLE_FACTOR
    const val GRID_NZ = ORIGINAL_NZ / DOWNSAMPLE_FACTOR

    val physicalSizeMpc = listOf(556.288, 937.564, 568.789)
    val gridCenterMpc = listOf(-239.469, -16.5618, 201.275)
    val derivedCellSizeMpc = listOf(
        physicalSizeMpc[0] / GRID_NX,
        physicalSizeMpc[1] / GRID_NY,
        physicalSizeMpc[2] / GRID_NZ
    )

    const val WORLD_MAX_EXTENT = 5.0f
    val worldUnitsPerMpc = WORLD_MAX_EXTENT / physicalSizeMpc.maxOrNull()!!.toFloat()

    val levels = listOf(
        CosmicWebLevel(
            id = "p80",
            shortLabel = "80% · Broad",
            title = "Broad connected trace network",
            description = "The 80th-percentile isosurface shows the broad connected regions of the reconstructed trace field.",
            percentile = 80,
            threshold = 96.5,
            triangleCount = 49_999,
            assetPath = "models/cosmic_web_p80.glb"
        ),
        CosmicWebLevel(
            id = "p85",
            shortLabel = "85% · Structure",
            title = "Main trace structures",
            description = "The 85th-percentile isosurface isolates the stronger connected structures in the trace field.",
            percentile = 85,
            threshold = 130.875,
            triangleCount = 35_000,
            assetPath = "models/cosmic_web_p85.glb"
        ),
        CosmicWebLevel(
            id = "p90",
            shortLabel = "90% · Dense",
            title = "High-intensity trace ridges",
            description = "The 90th-percentile surface highlights the highest-intensity ridges in this selected range.",
            percentile = 90,
            threshold = 177.125,
            triangleCount = 25_000,
            assetPath = "models/cosmic_web_p90.glb"
        )
    )

    fun byId(id: String): CosmicWebLevel = levels.first { it.id == id }
}
