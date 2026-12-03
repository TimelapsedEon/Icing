package com.timelapsedeon.icing.physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.timelapsedeon.icing.physics.SkateView.*;

class SkateViewTest {
    @Test void rangeNarrowsWithAbsoluteSpeed() {
        assertEquals(180, halfAngle(0), 1e-8);
        assertEquals(180, halfAngle(0.15), 1e-8);
        assertTrue(halfAngle(0.55) > halfAngle(0.72));
        assertTrue(halfAngle(0.72) > halfAngle(0.90));
        assertEquals(35, halfAngle(0.90), 1e-8);
        assertEquals(35, halfAngle(1.1), 1e-8);
    }
    @Test void freeLookAndSymmetricLimits() {
        assertEquals(130, clampYaw(130, 0, 0.15), 1e-8);
        assertEquals(20, clampYaw(20, 0, 0.90), 1e-8);
        assertEquals(35, clampYaw(100, 0, 0.90), 1e-8);
        assertEquals(-35, clampYaw(-100, 0, 0.90), 1e-8);
    }
    @Test void yawWrapping() {
        assertEquals(190, clampYaw(190, 179, 0.90), 1e-8);
        assertEquals(214, clampYaw(240, 179, 0.90), 1e-8);
        assertEquals(0, heading(0, 1), 1e-8);
        assertEquals(-90, heading(1, 0), 1e-8);
    }
    @Test void cameraFollowsCarvingWithoutLosingLookOffset() {
        assertEquals(23, followTurn(20, 0, 3, 0.90), 1e-8);
        assertEquals(23, clampYaw(23, 3, 0.90), 1e-8);
        assertEquals(20, followTurn(20, 0, 3, 0.15), 1e-8);
        assertEquals(22, followTurn(20, 179, -179, 0.90), 1e-8);
        assertEquals(20, followTurn(20, 0, 90, 0.90), 1e-8);
    }
}
