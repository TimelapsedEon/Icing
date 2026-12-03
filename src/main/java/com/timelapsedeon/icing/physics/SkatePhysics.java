package com.timelapsedeon.icing.physics;

/** Deterministic horizontal skating model, in blocks and game ticks. */
public final class SkatePhysics {
    private SkatePhysics() {}
    public enum Surface {
        ICE(0.55, 0.048, 0.95), PACKED(0.72, 0.055, 0.96), BLUE(0.90, 0.062, 0.97);
        public final double cap, acceleration, retention;
        Surface(double cap, double acceleration, double retention) {
            this.cap = cap; this.acceleration = acceleration; this.retention = retention;
        }
    }
    public record Horizontal(double x, double z) {
        public double speed() { return Math.hypot(x, z); }
        public Horizontal scale(double scale) { return new Horizontal(x * scale, z * scale); }
    }
    public static final double JUMP_THRESHOLD = 0.23;
    public static final double AIR_RETENTION = 0.989;
    public static Horizontal step(Horizontal velocity, double strafe, double forward,
                                  double yawDegrees, boolean hardBrake, Surface surface) {
        double speed = velocity.speed();
        boolean backwardBrake = forward < -0.05;
        boolean brake = hardBrake || backwardBrake;
        double steer = Math.max(-1, Math.min(1, strafe));
        boolean turning = Math.abs(steer) > 0.05;
        double drive = Math.max(0, Math.min(1, forward));
        // Steering never supplies propulsion. Preserve straight-line brakes.
        double retention = hardBrake ? (turning ? surface.retention * 0.98 : 0.86)
                         : backwardBrake ? 0.90 : surface.retention;
        double next = speed * retention;
        if (!brake) next += surface.acceleration * drive;
        if (speed > surface.cap && !brake) next = Math.min(next, Math.max(surface.cap, speed * 0.94));
        else next = Math.min(next, surface.cap);
        if (next < 0.012) return new Horizontal(0, 0);
        // Minecraft yaw 0 faces +Z; positive strafe means left.
        double facing = Math.toRadians(yawDegrees) + Math.PI / 2;
        double angle = speed < 0.012 ? facing : Math.atan2(velocity.z, velocity.x);
        double ratio = Math.min(1, speed / surface.cap);
        if (turning) {
            // Continuously carve actual travel heading independently of camera yaw.
            double turnRate = brake ? 10 + 5 * (1 - ratio) : 3 + 4 * (1 - ratio);
            angle -= Math.toRadians(turnRate) * steer;
        } else if (!brake && drive > 0.05) {
            // Accelerate along momentum and gently follow the camera, even on flicks.
            double delta = Math.atan2(Math.sin(facing - angle), Math.cos(facing - angle));
            double limit = Math.toRadians(2.5 + 4 * (1 - ratio));
            double correction = delta * 0.18;
            angle += Math.max(-limit, Math.min(limit, correction));
        }
        return new Horizontal(Math.cos(angle) * next, Math.sin(angle) * next);
    }

    public static double jumpBonus(double speed) {
        return 0.22 * Math.max(0, Math.min(1, (speed - JUMP_THRESHOLD) / (Surface.BLUE.cap - JUMP_THRESHOLD)));
    }
}
