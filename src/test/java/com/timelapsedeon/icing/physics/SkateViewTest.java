package com.timelapsedeon.icing.physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.timelapsedeon.icing.physics.SkateView.*;

class SkateViewTest {
    @Test void rangeNarrowsWithSpeed() {
        assertEquals(180, halfAngle(0.15), 1e-8);
        assertTrue(halfAngle(0.55) > halfAngle(0.72));
        assertTrue(halfAngle(0.72) > halfAngle(0.90));
        assertEquals(50, halfAngle(0.90), 1e-8);
    }
    @Test void repeatedOutwardMouseNeverReversesOrOvershoots() {
        for (int sign : new int[]{-1, 1}) {
            Controller c = new Controller();
            double yaw = 0;
            for (int i = 0; i < 300; i++) {
                double d = c.step(yaw, sign * 2, 0, 0.90, false, 1.0 / 144);
                assertTrue(d * sign >= -1e-9);
                yaw += d;
                assertTrue(Math.abs(yaw) <= 50 + 1e-8);
            }
            assertTrue(Math.abs(yaw) > 49);
            assertEquals(-sign * 5, c.step(yaw, -sign * 5, 0, 0.90, false, 1.0 / 144), 1e-8);
        }
    }
    @Test void inputResponseIndependentOfSubdivision() {
        double a = resist(0, 90, 50), b = 0;
        for (int i = 0; i < 90; i++) b += resist(b, 1, 50);
        assertEquals(a, b, 1e-8);
    }
    @Test void shrinkingConeRecentersGraduallyWithoutSnap() {
        Controller c = new Controller();
        double yaw = 130;
        c.step(yaw, 0, 0, 0.90, false, 0);
        for (int i = 0; i < 240; i++) {
            double d = c.step(yaw, 0, 0, 0.90, false, 1.0 / 120);
            assertTrue(d <= 0 && d >= -0.500001);
            yaw += d;
        }
        assertTrue(yaw > 49 && yaw < 51);
    }
    @Test void headingChangesAreFilteredAndFrameRateIndependent() {
        for (int fps : new int[]{30, 60, 144, 240}) {
            Controller c = new Controller();
            double yaw = 0;
            c.step(yaw, 0, 0, 0.90, true, 0);
            for (int i = 0; i < fps; i++) {
                double d = c.step(yaw, 0, 20, 0.90, true, 1.0 / fps);
                assertTrue(d >= 0 && d < 20);
                yaw += d;
            }
            assertEquals(20 * (1 - Math.exp(-12)), yaw, 1e-7);
        }
    }
    @Test void headingWrapAndReset() {
        assertEquals(0, heading(0, 1), 1e-8);
        assertEquals(-90, heading(1, 0), 1e-8);
        Controller c = new Controller();
        c.step(179, 0, 179, 0.90, true, 0);
        double d = c.step(179, 0, -179, 0.90, true, 0.01);
        assertTrue(d > 0 && d < 2);
        c.reset();
        assertEquals(12, c.step(150, 12, 0, 0.15, false, 0.01), 1e-8);
    }
}
