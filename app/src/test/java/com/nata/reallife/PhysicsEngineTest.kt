package com.nata.reallife

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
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

    @Test fun branchingTreeCountsGenerations() {
        assertEquals(81L, PhysicsEngine.branchingUniverseCount(3, 4))
        assertEquals(1L, PhysicsEngine.branchingUniverseCount(3, 0))
    }

    @Test fun invalidPhysicalInputsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) { PhysicsEngine.pendulumPeriod(0.0, 9.8) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsEngine.escapeVelocity(1.0, 0.0) }
    }

    @Test fun blackHoleRadiusScalesLinearlyWithMass() {
        val one = PhysicsEngine.schwarzschildRadius(1.0)
        val two = PhysicsEngine.schwarzschildRadius(2.0)
        assertEquals(one * 2.0, two, 1e-25)
    }
}
