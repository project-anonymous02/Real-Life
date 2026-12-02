package com.nata.reallife

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import java.io.BufferedInputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Offline JPL Horizons DE441 osculating elements.
 *
 * The asset contains monthly Sun-centred elements in the J2000 ecliptic frame.
 * At sample epochs these elements reconstruct the Horizons geometric state vector.
 * Between samples, elements are interpolated and Kepler's equation is solved.
 * This is not a direct DE441 numerical integration between the stored epochs.
 */
@Immutable
internal class SolarSystemEphemeris private constructor(
    private val samplesByPlanet: Map<String, List<Sample>>,
    val minJulianDate: Double,
    val maxJulianDate: Double
) {
    companion object {
        const val EPOCH_JULIAN_DATE = 2461376.5 // 2026-12-02 00:00 TDB
        const val DEFAULT_MAX_JULIAN_DATE = 2469777.5 // 2049-12-02 00:00 TDB
        const val EPOCH_LABEL = "2026-12-02 TDB"
        const val END_LABEL = "2049-12-02 TDB"
        const val ASSET_PATH = "ephemeris/solar_system_de441.csv.gz"
        const val EXPECTED_SAMPLES_PER_PLANET = 277
        private const val HEADER =
            "planet,jd_tdb,semi_major_axis_au,eccentricity,inclination_deg,ascending_node_deg,argument_of_periapsis_deg,mean_anomaly_deg,mean_motion_deg_day"
        private const val DEG_TO_RAD = PI / 180.0

        val PLANET_NAMES = listOf(
            "Mercury", "Venus", "Earth", "Mars",
            "Jupiter", "Saturn", "Uranus", "Neptune"
        )

        fun load(input: InputStream, expectedSamplesPerPlanet: Int = EXPECTED_SAMPLES_PER_PLANET): SolarSystemEphemeris {
            val grouped = linkedMapOf<String, MutableList<Sample>>()
            GZIPInputStream(BufferedInputStream(input)).bufferedReader(Charsets.UTF_8).useLines { lines ->
                val iterator = lines.iterator()
                require(iterator.hasNext() && iterator.next() == HEADER) {
                    "Unrecognized JPL Horizons ephemeris header"
                }
                while (iterator.hasNext()) {
                    val line = iterator.next()
                    if (line.isBlank()) continue
                    val fields = line.split(',')
                    require(fields.size == 9) { "Invalid JPL Horizons row" }
                    val name = fields[0].trim()
                    val sample = Sample(
                        julianDate = fields[1].trim().toDouble(),
                        semiMajorAxisAu = fields[2].trim().toDouble(),
                        eccentricity = fields[3].trim().toDouble(),
                        inclinationDeg = fields[4].trim().toDouble(),
                        ascendingNodeDeg = fields[5].trim().toDouble(),
                        argumentOfPeriapsisDeg = fields[6].trim().toDouble(),
                        meanAnomalyDeg = fields[7].trim().toDouble(),
                        meanMotionDegPerDay = fields[8].trim().toDouble()
                    )
                    require(sample.isValid()) { "Invalid orbital element values for $name" }
                    grouped.getOrPut(name) { mutableListOf() }.add(sample)
                }
            }

            require(grouped.keys == PLANET_NAMES.toSet()) {
                "JPL ephemeris must contain all eight planets"
            }
            val ordered = PLANET_NAMES.associateWith { name ->
                val rows = grouped.getValue(name).sortedBy { it.julianDate }
                require(rows.size == expectedSamplesPerPlanet) {
                    "Unexpected sample count for $name: expected $expectedSamplesPerPlanet, got " + rows.size
                }
                require(rows.zipWithNext().all { (a, b) -> b.julianDate > a.julianDate }) {
                    "Ephemeris timestamps must be strictly increasing for $name"
                }
                rows.toList()
            }
            val referenceTimes = ordered.getValue("Mercury").map { it.julianDate }
            require(ordered.values.all { rows -> rows.map { it.julianDate } == referenceTimes }) {
                "Planet ephemeris sample times are not aligned"
            }
            require(referenceTimes.first() == EPOCH_JULIAN_DATE) {
                "Unexpected JPL Horizons start epoch"
            }
            if (expectedSamplesPerPlanet == EXPECTED_SAMPLES_PER_PLANET) {
                require(referenceTimes.last() == DEFAULT_MAX_JULIAN_DATE) {
                    "Unexpected JPL Horizons end epoch"
                }
            }
            return SolarSystemEphemeris(
                samplesByPlanet = ordered,
                minJulianDate = referenceTimes.first(),
                maxJulianDate = referenceTimes.last()
            )
        }
    }

    data class Elements(
        val name: String,
        val semiMajorAxisAu: Double,
        val eccentricity: Double,
        val inclinationDeg: Double,
        val ascendingNodeDeg: Double,
        val argumentOfPeriapsisDeg: Double,
        val meanAnomalyDeg: Double,
        val meanMotionDegPerDay: Double
    )

    data class HeliocentricPosition(
        val xAu: Double,
        val yAu: Double,
        val zAu: Double
    ) {
        fun scaled(factor: Double) = HeliocentricPosition(
            xAu * factor, yAu * factor, zAu * factor
        )

        val distanceAu: Double
            get() = sqrt(xAu * xAu + yAu * yAu + zAu * zAu)
    }

    private data class Sample(
        val julianDate: Double,
        val semiMajorAxisAu: Double,
        val eccentricity: Double,
        val inclinationDeg: Double,
        val ascendingNodeDeg: Double,
        val argumentOfPeriapsisDeg: Double,
        val meanAnomalyDeg: Double,
        val meanMotionDegPerDay: Double
    ) {
        fun isValid(): Boolean =
            listOf(
                julianDate, semiMajorAxisAu, eccentricity, inclinationDeg,
                ascendingNodeDeg, argumentOfPeriapsisDeg, meanAnomalyDeg,
                meanMotionDegPerDay
            ).all { it.isFinite() } &&
                semiMajorAxisAu > 0.0 &&
                eccentricity >= 0.0 && eccentricity < 1.0 &&
                meanMotionDegPerDay > 0.0
    }

    fun elementsAt(name: String, julianDate: Double): Elements {
        require(julianDate.isFinite() && julianDate in minJulianDate..maxJulianDate) {
            "JPL Horizons data covers $minJulianDate to $maxJulianDate TDB"
        }
        val rows = samplesByPlanet[name]
            ?: throw IllegalArgumentException("Unknown planet: $name")

        var low = 0
        var high = rows.lastIndex
        while (low + 1 < high) {
            val middle = (low + high) ushr 1
            if (rows[middle].julianDate <= julianDate) low = middle else high = middle
        }
        val first = rows[low]
        val second = rows[minOf(low + 1, rows.lastIndex)]
        val span = second.julianDate - first.julianDate
        val fraction = if (span > 0.0) {
            ((julianDate - first.julianDate) / span).coerceIn(0.0, 1.0)
        } else {
            0.0
        }

        return Elements(
            name = name,
            semiMajorAxisAu = lerp(first.semiMajorAxisAu, second.semiMajorAxisAu, fraction),
            eccentricity = lerp(first.eccentricity, second.eccentricity, fraction),
            inclinationDeg = lerp(first.inclinationDeg, second.inclinationDeg, fraction),
            ascendingNodeDeg = interpolateAngle(first.ascendingNodeDeg, second.ascendingNodeDeg, fraction),
            argumentOfPeriapsisDeg = interpolateAngle(
                first.argumentOfPeriapsisDeg, second.argumentOfPeriapsisDeg, fraction
            ),
            meanAnomalyDeg = first.meanAnomalyDeg +
                forwardAngleDelta(first.meanAnomalyDeg, second.meanAnomalyDeg) * fraction,
            meanMotionDegPerDay = lerp(
                first.meanMotionDegPerDay, second.meanMotionDegPerDay, fraction
            )
        )
    }

    fun positionAt(name: String, julianDate: Double): HeliocentricPosition =
        positionAt(elementsAt(name, julianDate))

    fun positionAt(elements: Elements): HeliocentricPosition {
        val meanAnomaly = normalizeSignedDegrees(elements.meanAnomalyDeg) * DEG_TO_RAD
        val eccentricAnomaly = solveKepler(meanAnomaly, elements.eccentricity)
        return positionAtEccentricAnomaly(elements, eccentricAnomaly)
    }

    fun orbitPathAt(
        name: String,
        julianDate: Double,
        segments: Int = 96
    ): List<HeliocentricPosition> {
        require(segments >= 12) { "An orbit path needs at least 12 segments" }
        val elements = elementsAt(name, julianDate)
        return (0..segments).map { index ->
            positionAtEccentricAnomaly(elements, 2.0 * PI * index / segments)
        }
    }

    fun orbitalPeriodDays(elements: Elements): Double =
        360.0 / elements.meanMotionDegPerDay

    /**
     * Display-only compression. A uniform scale is applied to an entire orbit,
     * preserving eccentricity and orbital orientation, but not interplanetary ratios.
     */
    fun displaySemiMajorAxis(semiMajorAxisAu: Double): Double {
        require(semiMajorAxisAu.isFinite() && semiMajorAxisAu > 0.0)
        return 0.38 + ln(semiMajorAxisAu + 1.0) * 0.56
    }

    private fun positionAtEccentricAnomaly(
        elements: Elements,
        eccentricAnomaly: Double
    ): HeliocentricPosition {
        val a = elements.semiMajorAxisAu
        val e = elements.eccentricity
        val inclination = elements.inclinationDeg * DEG_TO_RAD
        val node = elements.ascendingNodeDeg * DEG_TO_RAD
        val perihelionArgument = elements.argumentOfPeriapsisDeg * DEG_TO_RAD

        val xOrbit = a * (cos(eccentricAnomaly) - e)
        val yOrbit = a * sqrt(1.0 - e * e) * sin(eccentricAnomaly)

        val cosW = cos(perihelionArgument)
        val sinW = sin(perihelionArgument)
        val cosO = cos(node)
        val sinO = sin(node)
        val cosI = cos(inclination)
        val sinI = sin(inclination)

        val x = (cosW * cosO - sinW * sinO * cosI) * xOrbit +
            (-sinW * cosO - cosW * sinO * cosI) * yOrbit
        val y = (cosW * sinO + sinW * cosO * cosI) * xOrbit +
            (-sinW * sinO + cosW * cosO * cosI) * yOrbit
        val z = sinW * sinI * xOrbit + cosW * sinI * yOrbit

        return HeliocentricPosition(x, y, z)
    }

    private fun solveKepler(meanAnomaly: Double, eccentricity: Double): Double {
        require(eccentricity >= 0.0 && eccentricity < 1.0)
        var eccentricAnomaly = meanAnomaly + eccentricity * sin(meanAnomaly)
        repeat(12) {
            val residual = eccentricAnomaly -
                eccentricity * sin(eccentricAnomaly) - meanAnomaly
            val correction = residual / (1.0 - eccentricity * cos(eccentricAnomaly))
            eccentricAnomaly -= correction
            if (abs(correction) <= 1e-13) return eccentricAnomaly
        }
        return eccentricAnomaly
    }

    private fun interpolateAngle(from: Double, to: Double, fraction: Double): Double {
        var delta = (to - from) % 360.0
        if (delta > 180.0) delta -= 360.0
        if (delta < -180.0) delta += 360.0
        return normalizePositiveDegrees(from + delta * fraction)
    }

    private fun forwardAngleDelta(from: Double, to: Double): Double {
        var delta = (to - from) % 360.0
        if (delta < 0.0) delta += 360.0
        return delta
    }

    private fun normalizePositiveDegrees(value: Double): Double {
        val result = value % 360.0
        return if (result < 0.0) result + 360.0 else result
    }

    private fun normalizeSignedDegrees(value: Double): Double {
        var result = value % 360.0
        if (result > 180.0) result -= 360.0
        if (result < -180.0) result += 360.0
        return result
    }

    private fun lerp(a: Double, b: Double, fraction: Double): Double =
        a + (b - a) * fraction
}

/**
 * Frame-clock driven simulation state. It is deliberately not Compose state:
 * Filament node transforms are updated from SceneView per-node onFrame callbacks.
 */
@Stable
internal class SolarSystemAnimationController(
    private val maxJulianDate: Double = SolarSystemEphemeris.DEFAULT_MAX_JULIAN_DATE
) {
    private var elapsedDaysValue = 0.0
    private var speedDaysPerSecond = 20.0
    private var isRunning = true
    private var previousFrameNanos = 0L

    fun elapsedDays(): Double = elapsedDaysValue

    fun isPlaybackRunning(): Boolean = isRunning

    fun isAtEnd(): Boolean = julianDate() >= maxJulianDate

    fun julianDate(): Double =
        (SolarSystemEphemeris.EPOCH_JULIAN_DATE + elapsedDaysValue)
            .coerceAtMost(maxJulianDate)

    fun setRunning(value: Boolean) {
        if (isRunning != value) {
            isRunning = value
            previousFrameNanos = 0L
        }
    }

    fun setSpeed(value: Double) {
        require(value.isFinite() && value > 0.0)
        speedDaysPerSecond = value
    }

    fun reset() {
        elapsedDaysValue = 0.0
        previousFrameNanos = 0L
    }

    fun advance(frameTimeNanos: Long) {
        if (!isRunning) {
            previousFrameNanos = 0L
            return
        }
        val previous = previousFrameNanos
        previousFrameNanos = frameTimeNanos
        if (previous == 0L || frameTimeNanos <= previous) return

        val deltaSeconds = (frameTimeNanos - previous) / 1_000_000_000.0
        // Ignore lifecycle stalls / debugger pauses rather than jumping the ephemeris.
        if (!deltaSeconds.isFinite() || deltaSeconds <= 0.0 || deltaSeconds > 0.5) return

        val maxElapsedDays = maxJulianDate - SolarSystemEphemeris.EPOCH_JULIAN_DATE
        elapsedDaysValue = (elapsedDaysValue + deltaSeconds * speedDaysPerSecond)
            .coerceAtMost(maxElapsedDays)
    }
}
