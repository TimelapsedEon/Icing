package com.timelapsedeon.icing.physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.timelapsedeon.icing.physics.SkatePhysics.*;
import com.timelapsedeon.icing.physics.SkatePhysics.Surface;
import com.timelapsedeon.icing.physics.SkatePhysics.Horizontal;

class SkatePhysicsTest {
    private Horizontal accelerate(Surface surface) {
        Horizontal v = new Horizontal(0, 0);
        for (int i = 0; i < 200; i++) v = step(v, 0, 1, 0, false, surface);
        return v;
    }
    @Test void speedGradesAndCaps() {
        for (Surface s : Surface.values()) assertEquals(s.cap, accelerate(s).speed(), 1e-8);
        assertTrue(accelerate(Surface.BLUE).speed() > accelerate(Surface.PACKED).speed());
        assertTrue(accelerate(Surface.PACKED).speed() > accelerate(Surface.ICE).speed());
    }
    @Test void coastingAndBraking() {
        Horizontal v = accelerate(Surface.BLUE);
        Horizontal coast = step(v, 0, 0, 0, false, Surface.BLUE);
        Horizontal brake = step(v, 0, 0, 0, true, Surface.BLUE);
        Horizontal back = step(v, 0, -1, 0, false, Surface.BLUE);
        assertEquals(v.speed() * Surface.BLUE.retention, coast.speed(), 1e-8);
        assertTrue(brake.speed() < back.speed());
        assertTrue(back.speed() < coast.speed());
        assertTrue(back.z() > 0);
        for (int i = 0; i < 50; i++) brake = step(brake, 0, 0, 0, true, Surface.BLUE);
        assertEquals(0, brake.speed(), 1e-8);
    }
    @Test void brakeTurnsMoreTightly() {
        Horizontal v = accelerate(Surface.BLUE);
        Horizontal normal = step(v, 1, 0, 0, false, Surface.BLUE);
        Horizontal brake = step(v, 1, 0, 0, true, Surface.BLUE);
        assertTrue(Math.atan2(brake.x(), brake.z()) > Math.atan2(normal.x(), normal.z()));
        assertTrue(brake.speed() > v.speed() * 0.90);
        for (int i = 0; i < 5; i++) brake = step(brake, 1, 0, 0, true, Surface.BLUE);
        assertTrue(brake.speed() > v.speed() * 0.60);
        assertTrue(Math.atan2(brake.x(), brake.z()) > Math.toRadians(70));
    }
    @Test void finiteCoastAndSidewaysSteering() {
        for (Surface s : Surface.values()) {
            Horizontal v = accelerate(s);
            Horizontal coast = v;
            Horizontal lateral = v;
            for (int i = 0; i < 20; i++) {
                coast = step(coast, 0, 0, 0, false, s);
                lateral = step(lateral, 1, 0, 0, false, s);
            }
            assertEquals(v.speed() * Math.pow(s.retention, 20), coast.speed(), 1e-8);
            assertEquals(coast.speed(), lateral.speed(), 1e-8);
            assertTrue(coast.speed() < v.speed() * 0.55);
            for (int i = 0; i < 200; i++) coast = step(coast, 0, 0, 0, false, s);
            assertEquals(0, coast.speed(), 1e-8);
        }
    }
    @Test void brakingIsProgressive() {
        Horizontal v = accelerate(Surface.BLUE);
        Horizontal back = step(v, 0, -1, 0, false, Surface.BLUE);
        Horizontal hard = step(v, 0, 0, 0, true, Surface.BLUE);
        assertEquals(v.speed() * 0.90, back.speed(), 1e-8);
        assertEquals(v.speed() * 0.86, hard.speed(), 1e-8);
        assertTrue(hard.speed() > 0);
        assertTrue(back.z() > 0);
    }
    @Test void transitionAndJump() {
        Horizontal v = accelerate(Surface.BLUE);
        Horizontal slower = step(v, 0, 1, 0, false, Surface.ICE);
        assertTrue(slower.speed() > Surface.ICE.cap && slower.speed() < v.speed());
        assertEquals(0, jumpBonus(JUMP_THRESHOLD), 1e-8);
        assertTrue(jumpBonus(Surface.BLUE.cap) > jumpBonus(Surface.ICE.cap));
        assertEquals(0.22, jumpBonus(5), 1e-8);
    }
}

