package com.nata.reallife

import kotlin.math.PI
import kotlin.math.sqrt

/**
 * Deterministic, unit-aware educational models.
 * These are idealized models; callers must label assumptions in the UI.
 */
object PhysicsEngine {
    const val STANDARD_GRAVITY = 9.80665
    const val GRAVITATIONAL_CONSTANT = 6.67430e-11
    const val SPEED_OF_LIGHT = 299_792_458.0

    data class ProjectileState(val x: Double, val y: Double, val vx: Double, val vy: Double)

    fun weight(massKg: Double, gravity: Double): Double {
        require(massKg >= 0.0 && gravity >= 0.0)
        return massKg * gravity
    }

    fun freeFallDistance(timeSeconds: Double, gravity: Double, initialVelocity: Double = 0.0): Double {
        require(timeSeconds >= 0.0 && gravity >= 0.0)
        return initialVelocity * timeSeconds + 0.5 * gravity * timeSeconds * timeSeconds
    }

    fun pendulumPeriod(lengthMeters: Double, gravity: Double): Double {
        require(lengthMeters > 0.0 && gravity > 0.0)
        return 2.0 * PI * sqrt(lengthMeters / gravity)
    }

    fun escapeVelocity(massKg: Double, radiusMeters: Double): Double {
        require(massKg >= 0.0 && radiusMeters > 0.0)
        return sqrt(2.0 * GRAVITATIONAL_CONSTANT * massKg / radiusMeters)
    }

    fun schwarzschildRadius(massKg: Double): Double {
        require(massKg >= 0.0)
        return 2.0 * GRAVITATIONAL_CONSTANT * massKg / (SPEED_OF_LIGHT * SPEED_OF_LIGHT)
    }

    fun projectileAt(
        timeSeconds: Double,
        initialVx: Double,
        initialVy: Double,
        gravity: Double = STANDARD_GRAVITY
    ): ProjectileState {
        require(timeSeconds >= 0.0 && gravity >= 0.0)
        return ProjectileState(
            x = initialVx * timeSeconds,
            y = initialVy * timeSeconds - 0.5 * gravity * timeSeconds * timeSeconds,
            vx = initialVx,
            vy = initialVy - gravity * timeSeconds
        )
    }

    /** Toy branching tree only; not a physical prediction of actual universes. */
    fun branchingUniverseCount(branchesPerNode: Int, generations: Int): Long {
        require(branchesPerNode >= 1 && generations >= 0)
        var count = 1L
        repeat(generations) {
            count = Math.multiplyExact(count, branchesPerNode.toLong())
        }
        return count
    }
}
