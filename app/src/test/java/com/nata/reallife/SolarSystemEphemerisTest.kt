package com.nata.reallife

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPOutputStream

class SolarSystemEphemerisTest {
    private data class BaseElements(
        val a: Double,
        val e: Double,
        val inclination: Double,
        val node: Double,
        val periapsis: Double,
        val meanAnomaly: Double,
        val meanMotion: Double,
        val x: Double,
        val y: Double,
        val z: Double
    )

    private val actualEpochElements = mapOf(
        "Mercury" to BaseElements(
            0.3870974532409176, 0.2056374486154081, 7.003370297379255,
            48.29714247729561, 29.20046531233712, 88.58486115289323,
            4.092358188694393, -0.3946517796560068, -0.06505786156210719, 0.03087913181246264
        ),
        "Venus" to BaseElements(
            0.7233332064151019, 0.006738834786403467, 3.394460081981869,
            76.60305145975708, 55.01251164924427, 321.7066713865999,
            1.602127227155502, -0.03531332156156394, 0.7185544050547694, 0.01191252590980437
        ),
        "Earth" to BaseElements(
            1.000092090552787, 0.01655654877384438, 0.003523052998442415,
            143.8788842945538, 317.9451111380474, 328.613446725735,
            0.9854730164627942, 0.3464177593116514, 0.9231768828888747, -0.00005841002179623129
        ),
        "Mars" to BaseElements(
            1.523770926950873, 0.09338546577887369, 1.847420328889245,
            49.4794799857044, 286.6791340887899, 131.3256255653514,
            0.5239919551292529, -0.6840146049718993, 1.472780928161777, 0.04763591776415441
        ),
        "Jupiter" to BaseElements(
            5.202457564714288, 0.04825324330289747, 1.303695136857948,
            100.5209774707905, 273.5225264739035, 117.2407383253797,
            0.08309950615238437, -3.834905924991098, 3.696135829104659, 0.07044728359935808
        ),
        "Saturn" to BaseElements(
            9.53412877279307, 0.05512837944867553, 2.487259340231113,
            113.552190268481, 339.4739797910116, 286.0853647863416,
            0.03348456094874371, 9.168881403004, 2.104296399546557, -0.4016259191961011
        ),
        "Uranus" to BaseElements(
            19.26039293476146, 0.04768167777356948, 0.7715863122487507,
            74.03243620672363, 92.6471055581669, 262.0412517495904,
            0.01166046418588161, 8.71128672183513, 17.36769055004, -0.04844881344512263
        ),
        "Neptune" to BaseElements(
            30.05062066405317, 0.00949785368798278, 1.774074265431619,
            131.9406765964324, 283.9556640964689, 308.0047016415706,
            0.005983221597322158, 29.8263252302332, 1.575524213602502, -0.7197878095416818
        )
    )

    private fun createFixture(
        mercuryStartMeanAnomaly: Double? = null,
        mercuryEndMeanAnomaly: Double? = null
    ): SolarSystemEphemeris {
        val lines = mutableListOf(
            "planet,jd_tdb,semi_major_axis_au,eccentricity,inclination_deg,ascending_node_deg,argument_of_periapsis_deg,mean_anomaly_deg,mean_motion_deg_day"
        )
        actualEpochElements.forEach { (name, base) ->
            val startMean = if (name == "Mercury") mercuryStartMeanAnomaly ?: base.meanAnomaly else base.meanAnomaly
            val endMean = if (name == "Mercury" && mercuryEndMeanAnomaly != null) {
                mercuryEndMeanAnomaly
            } else {
                (startMean + base.meanMotion * 30.0) % 360.0
            }
            fun row(jd: Double, mean: Double) = listOf(
                name, jd.toString(), base.a.toString(), base.e.toString(),
                base.inclination.toString(), base.node.toString(),
                base.periapsis.toString(), mean.toString(), base.meanMotion.toString()
            ).joinToString(",")
            lines += row(SolarSystemEphemeris.EPOCH_JULIAN_DATE, startMean)
            lines += row(SolarSystemEphemeris.EPOCH_JULIAN_DATE + 30.0, endMean)
        }
        val output = ByteArrayOutputStream()
        GZIPOutputStream(output).use { it.write((lines.joinToString("\n") + "\n").toByteArray()) }
        return SolarSystemEphemeris.load(ByteArrayInputStream(output.toByteArray()), expectedSamplesPerPlanet = 2)
    }

    @Test
    fun allEightPlanetPositionsAtEpochReconstructJplHorizonsDe441Vectors() {
        val ephemeris = createFixture()
        actualEpochElements.forEach { (name, expected) ->
            val actual = ephemeris.positionAt(name, SolarSystemEphemeris.EPOCH_JULIAN_DATE)
            assertEquals("$name x", expected.x, actual.xAu, 2e-12)
            assertEquals("$name y", expected.y, actual.yAu, 2e-12)
            assertEquals("$name z", expected.z, actual.zAu, 2e-12)
        }
    }

    @Test
    fun monthlyInterpolationHandlesMeanAnomalyWrappingAcrossZeroDegrees() {
        val ephemeris = createFixture(
            mercuryStartMeanAnomaly = 350.0,
            mercuryEndMeanAnomaly = 10.0
        )
        val midpoint = ephemeris.elementsAt("Mercury", SolarSystemEphemeris.EPOCH_JULIAN_DATE + 15.0)
        assertEquals(360.0, midpoint.meanAnomalyDeg, 1e-10)
        assertTrue(ephemeris.positionAt(midpoint).distanceAu.isFinite())
    }

    @Test
    fun orbitPathClosesAndDisplayCompressionPreservesEccentricity() {
        val ephemeris = createFixture()
        val elements = ephemeris.elementsAt("Mercury", SolarSystemEphemeris.EPOCH_JULIAN_DATE)
        val raw = ephemeris.orbitPathAt("Mercury", SolarSystemEphemeris.EPOCH_JULIAN_DATE, 96)
        val scale = ephemeris.displaySemiMajorAxis(elements.semiMajorAxisAu) / elements.semiMajorAxisAu
        val display = raw.map { it.scaled(scale) }

        assertEquals(97, raw.size)
        assertEquals(raw.first().xAu, raw.last().xAu, 1e-12)
        assertEquals(raw.first().yAu, raw.last().yAu, 1e-12)
        assertEquals(raw.first().zAu, raw.last().zAu, 1e-12)
        assertEquals(
            raw.first().distanceAu / raw[48].distanceAu,
            display.first().distanceAu / display[48].distanceAu,
            1e-10
        )
        assertTrue(raw.any { kotlin.math.abs(it.zAu) > 0.01 })
    }

    @Test
    fun periodIsDerivedFromHorizonsMeanMotion() {
        val ephemeris = createFixture()
        val earth = ephemeris.elementsAt("Earth", SolarSystemEphemeris.EPOCH_JULIAN_DATE)
        assertEquals(365.306805956, ephemeris.orbitalPeriodDays(earth), 1e-8)
    }

    @Test
    fun loaderRequiresEightPlanetsAndAlignedMonthlyTimestamps() {
        val ephemeris = createFixture()
        assertEquals(SolarSystemEphemeris.EPOCH_JULIAN_DATE, ephemeris.minJulianDate, 0.0)
        assertEquals(SolarSystemEphemeris.EPOCH_JULIAN_DATE + 30.0, ephemeris.maxJulianDate, 0.0)
        assertThrows(IllegalArgumentException::class.java) {
            ephemeris.elementsAt("Pluto", SolarSystemEphemeris.EPOCH_JULIAN_DATE)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ephemeris.elementsAt("Earth", ephemeris.maxJulianDate + 1.0)
        }
    }

    @Test
    fun frameDrivenClockAdvancesPausesAndClampsAtDatasetEnd() {
        val clock = SolarSystemAnimationController(SolarSystemEphemeris.EPOCH_JULIAN_DATE + 1.0)
        clock.setSpeed(120.0)
        clock.advance(1_000_000_000L)
        clock.advance(1_500_000_000L)
        assertEquals(1.0, clock.elapsedDays(), 1e-9)

        clock.setRunning(false)
        clock.advance(2_000_000_000L)
        assertEquals(1.0, clock.elapsedDays(), 1e-9)

        clock.reset()
        assertEquals(0.0, clock.elapsedDays(), 0.0)
    }
}
