package com.nata.reallife

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class PhysicsEngineTest {
    @Test fun weightUsesMassTimesGravity() {
        assertEquals(49.03325, PhysicsEngine.weight(5.0, PhysicsEngine.STANDARD_GRAVITY), 1e-8)
    }

    @Test fun freeFallFromRestUsesHalfGtSquared() {
        assertEquals(19.6133, PhysicsEngine.freeFallDistance(2.0, PhysicsEngine.STANDARD_GRAVITY), 1e-4)
    }

    @Test fun pendulumPeriodForOneMeterIsAboutTwoSeconds() {
        assertEquals(2.006, PhysicsEngine.pendulumPeriod(1.0, PhysicsEngine.STANDARD_GRAVITY), 0.01)
    }

    @Test fun projectilePositionIsDeterministic() {
        val state = PhysicsEngine.projectileAt(2.0, 3.0, 10.0, 10.0)
        assertEquals(6.0, state.x, 1e-9)
        assertEquals(0.0, state.y, 1e-9)
        assertEquals(-10.0, state.vy, 1e-9)
    }

    @Test fun projectileSummaryHasExpectedSymmetryAtFortyFiveDegrees() {
        val result = PhysicsEngine.projectileSummary(20.0, PI / 4.0, 10.0)
        assertEquals(2.0 * kotlin.math.sqrt(2.0), result.flightTime, 1e-9)
        assertEquals(40.0, result.range, 1e-9)
        assertEquals(10.0, result.maxHeight, 1e-9)
    }

    @Test fun circularOrbitAtEarthSurfaceHasExpectedSpeedScale() {
        val speed = PhysicsEngine.circularOrbitSpeed(5.972e24, 6.371e6)
        assertEquals(7900.0, speed, 150.0)
    }

    @Test fun circularOrbitPeriodMatchesKeplerRelation() {
        val period = PhysicsEngine.circularOrbitPeriod(5.972e24, 6.371e6)
        assertEquals(5060.0, period, 100.0)
    }

    @Test fun gravitationalAccelerationDecreasesWithSquareOfDistance() {
        val near = PhysicsEngine.gravitationalAcceleration(5.972e24, 6.371e6)
        val far = PhysicsEngine.gravitationalAcceleration(5.972e24, 2.0 * 6.371e6)
        assertEquals(near / 4.0, far, 1e-10)
    }

    @Test fun branchingTreeCountsGenerations() {
        assertEquals(81L, PhysicsEngine.branchingUniverseCount(3, 4))
        assertEquals(1L, PhysicsEngine.branchingUniverseCount(3, 0))
    }

    @Test fun invalidAndNonFiniteInputsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) { PhysicsEngine.pendulumPeriod(0.0, 9.8) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsEngine.escapeVelocity(1.0, 0.0) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsEngine.weight(Double.NaN, 9.8) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsEngine.projectileAt(Double.POSITIVE_INFINITY, 1.0, 1.0) }
    }

    @Test fun overflowingDerivedResultsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            PhysicsEngine.weight(Double.MAX_VALUE, 2.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PhysicsEngine.freeFallDistance(Double.MAX_VALUE, 9.8)
        }
    }

    @Test fun schwarzschildRadiusScalesLinearlyWithMass() {
        val one = PhysicsEngine.schwarzschildRadius(1.0)
        val two = PhysicsEngine.schwarzschildRadius(2.0)
        assertEquals(one * 2.0, two, 1e-25)
    }

    @Test fun doubleSlitHasCentralMaximumAndBoundedIntensity() {
        val center = PhysicsEngine.doubleSlitIntensity(0.0, 500e-9, 10e-6, 2e-6, 2.0)
        val offAxis = PhysicsEngine.doubleSlitIntensity(0.0125, 500e-9, 10e-6, 2e-6, 2.0)
        assertEquals(1.0, center, 1e-12)
        assertTrue(offAxis in 0.0..1.0)
    }

    @Test fun doubleSlitRejectsInvalidGeometry() {
        assertThrows(IllegalArgumentException::class.java) {
            PhysicsEngine.doubleSlitIntensity(0.0, 0.0, 10e-6, 2e-6, 2.0)
        }
    }
}
