package com.nata.reallife

import kotlin.math.PI
import kotlin.math.sqrt
import kotlin.math.sin
import kotlin.math.cos

/**
 * Deterministic educational models using SI units.
 * These are idealized equations, not a general-purpose numerical solver.
 */
object PhysicsEngine {
    const val STANDARD_GRAVITY = 9.80665
    const val GRAVITATIONAL_CONSTANT = 6.67430e-11
    const val SPEED_OF_LIGHT = 299_792_458.0

    data class ProjectileState(val x: Double, val y: Double, val vx: Double, val vy: Double)
    data class ProjectileSummary(val flightTime: Double, val range: Double, val maxHeight: Double)

    private fun finite(vararg values: Double) {
        require(values.all { it.isFinite() }) { "Inputs must be finite numbers" }
    }

    private fun finiteResult(value: Double): Double {
        require(value.isFinite()) { "Result exceeds the supported numeric range" }
        return value
    }

    fun weight(massKg: Double, gravity: Double): Double {
        finite(massKg, gravity)
        require(massKg >= 0.0 && gravity >= 0.0)
        return finiteResult(massKg * gravity)
    }

    fun freeFallDistance(timeSeconds: Double, gravity: Double, initialVelocity: Double = 0.0): Double {
        finite(timeSeconds, gravity, initialVelocity)
        require(timeSeconds >= 0.0 && gravity >= 0.0)
        return finiteResult(initialVelocity * timeSeconds + 0.5 * gravity * timeSeconds * timeSeconds)
    }

    /** Small-angle approximation for an ideal simple pendulum. */
    fun pendulumPeriod(lengthMeters: Double, gravity: Double): Double {
        finite(lengthMeters, gravity)
        require(lengthMeters > 0.0 && gravity > 0.0)
        return finiteResult(2.0 * PI * sqrt(lengthMeters / gravity))
    }

    fun escapeVelocity(massKg: Double, radiusMeters: Double): Double {
        finite(massKg, radiusMeters)
        require(massKg >= 0.0 && radiusMeters > 0.0)
        return finiteResult(sqrt(2.0 * GRAVITATIONAL_CONSTANT * massKg / radiusMeters))
    }

    /** Newtonian gravitational acceleration at distance r from a spherical mass. */
    fun gravitationalAcceleration(massKg: Double, distanceMeters: Double): Double {
        finite(massKg, distanceMeters)
        require(massKg >= 0.0 && distanceMeters > 0.0)
        return finiteResult(GRAVITATIONAL_CONSTANT * massKg / (distanceMeters * distanceMeters))
    }

    /** Circular-orbit speed in the Newtonian two-body approximation. */
    fun circularOrbitSpeed(centralMassKg: Double, orbitalRadiusMeters: Double): Double {
        finite(centralMassKg, orbitalRadiusMeters)
        require(centralMassKg > 0.0 && orbitalRadiusMeters > 0.0)
        return finiteResult(sqrt(GRAVITATIONAL_CONSTANT * centralMassKg / orbitalRadiusMeters))
    }

    /** Period of a circular orbit; radius is measured from the central body's center. */
    fun circularOrbitPeriod(centralMassKg: Double, orbitalRadiusMeters: Double): Double {
        finite(centralMassKg, orbitalRadiusMeters)
        require(centralMassKg > 0.0 && orbitalRadiusMeters > 0.0)
        return finiteResult(2.0 * PI * sqrt(
            orbitalRadiusMeters * orbitalRadiusMeters * orbitalRadiusMeters /
                (GRAVITATIONAL_CONSTANT * centralMassKg)
        ))
    }

    fun schwarzschildRadius(massKg: Double): Double {
        finite(massKg)
        require(massKg >= 0.0)
        return finiteResult(2.0 * GRAVITATIONAL_CONSTANT * massKg / (SPEED_OF_LIGHT * SPEED_OF_LIGHT))
    }

    fun projectileAt(timeSeconds: Double, initialVx: Double, initialVy: Double, gravity: Double = STANDARD_GRAVITY): ProjectileState {
        finite(timeSeconds, initialVx, initialVy, gravity)
        require(timeSeconds >= 0.0 && gravity >= 0.0)
        return ProjectileState(
            x = finiteResult(initialVx * timeSeconds),
            y = finiteResult(initialVy * timeSeconds - 0.5 * gravity * timeSeconds * timeSeconds),
            vx = initialVx,
            vy = finiteResult(initialVy - gravity * timeSeconds)
        )
    }

    /** Same launch and landing height, with no drag and constant downward gravity. */
    fun projectileSummary(initialSpeed: Double, launchAngleRadians: Double, gravity: Double = STANDARD_GRAVITY): ProjectileSummary {
        finite(initialSpeed, launchAngleRadians, gravity)
        require(initialSpeed >= 0.0 && gravity > 0.0)
        require(launchAngleRadians in 0.0..PI)
        val vx = initialSpeed * kotlin.math.cos(launchAngleRadians)
        val vy = initialSpeed * kotlin.math.sin(launchAngleRadians)
        val flightTime = finiteResult(2.0 * vy / gravity)
        return ProjectileSummary(
            flightTime = flightTime,
            range = finiteResult(vx * flightTime),
            maxHeight = finiteResult(vy * vy / (2.0 * gravity))
        )
    }

    /**
     * Normalized Fraunhofer intensity for two identical slits of finite width.
     * y is the screen offset from the optical axis; all lengths are in metres.
     */
    fun doubleSlitIntensity(
        screenOffsetMeters: Double, wavelengthMeters: Double, slitSeparationMeters: Double,
        slitWidthMeters: Double, screenDistanceMeters: Double
    ): Double {
        finite(screenOffsetMeters, wavelengthMeters, slitSeparationMeters, slitWidthMeters, screenDistanceMeters)
        require(wavelengthMeters > 0.0 && slitSeparationMeters > 0.0 && slitWidthMeters > 0.0 && screenDistanceMeters > 0.0)
        val sinTheta = screenOffsetMeters / kotlin.math.hypot(screenDistanceMeters, screenOffsetMeters)
        val beta = PI * slitWidthMeters * sinTheta / wavelengthMeters
        val alpha = PI * slitSeparationMeters * sinTheta / wavelengthMeters
        val sinc = if (kotlin.math.abs(beta) < 1e-10) 1.0 else sin(beta) / beta
        return finiteResult((sinc * sinc) * (cos(alpha) * cos(alpha))).coerceIn(0.0, 1.0)
    }

    /** Toy branching tree only; not a physical prediction of actual universes. */
    fun branchingUniverseCount(branchesPerNode: Int, generations: Int): Long {
        require(branchesPerNode >= 1 && generations >= 0)
        var count = 1L
        repeat(generations) { count = Math.multiplyExact(count, branchesPerNode.toLong()) }
        return count
    }
}
