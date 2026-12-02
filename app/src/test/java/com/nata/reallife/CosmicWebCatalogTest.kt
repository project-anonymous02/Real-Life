package com.nata.reallife

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CosmicWebCatalogTest {
    @Test
    fun downsampledGridDimensionsMatchTheSourceAndBlockFactor() {
        assertEquals(89, CosmicWebCatalog.GRID_NX)
        assertEquals(150, CosmicWebCatalog.GRID_NY)
        assertEquals(91, CosmicWebCatalog.GRID_NZ)
        assertEquals(1_214_850, CosmicWebCatalog.GRID_NX * CosmicWebCatalog.GRID_NY * CosmicWebCatalog.GRID_NZ)
    }

    @Test
    fun sourceDimensionsAreExactlyDivisibleByTheDownsampleFactor() {
        assertEquals(0, CosmicWebCatalog.ORIGINAL_NX % CosmicWebCatalog.DOWNSAMPLE_FACTOR)
        assertEquals(0, CosmicWebCatalog.ORIGINAL_NY % CosmicWebCatalog.DOWNSAMPLE_FACTOR)
        assertEquals(0, CosmicWebCatalog.ORIGINAL_NZ % CosmicWebCatalog.DOWNSAMPLE_FACTOR)
    }

    @Test
    fun sourceCellSizesAreConsistentAcrossCartesianAxes() {
        val cells = CosmicWebCatalog.derivedCellSizeMpc
        assertEquals(cells[0], cells[1], 0.00001)
        assertEquals(cells[1], cells[2], 0.00001)
        assertEquals(6.25043, cells[0], 0.0001)
    }

    @Test
    fun traceThresholdsIncreaseWithTheirPercentiles() {
        val levels = CosmicWebCatalog.levels
        assertEquals(listOf(80, 85, 90), levels.map { it.percentile })
        assertEquals(listOf("p80", "p85", "p90"), levels.map { it.id })
        assertTrue(levels.zipWithNext().all { (a, b) -> a.threshold < b.threshold })
    }

    @Test
    fun everyLevelHasAnExistingAssetConventionAndBoundedMeshBudget() {
        CosmicWebCatalog.levels.forEach { level ->
            assertTrue(level.assetPath.startsWith("models/cosmic_web_"))
            assertTrue(level.assetPath.endsWith(".glb"))
            assertEquals(level.id, level.assetPath.substringAfterLast("cosmic_web_").removeSuffix(".glb"))
            assertTrue(level.triangleCount in 1..50_000)
        }
    }

    @Test
    fun meshExtractionUsesTheDocumentedTwoVoxelStep() {
        assertEquals(2, CosmicWebCatalog.ISOSURFACE_STEP_SIZE)
    }

    @Test
    fun gridCenterIsThePublishedSdssCartesianCenter() {
        assertEquals(-239.469, CosmicWebCatalog.gridCenterMpc[0], 1e-9)
        assertEquals(-16.5618, CosmicWebCatalog.gridCenterMpc[1], 1e-9)
        assertEquals(201.275, CosmicWebCatalog.gridCenterMpc[2], 1e-9)
    }
}
