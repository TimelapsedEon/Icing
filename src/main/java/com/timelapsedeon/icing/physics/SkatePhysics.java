package com.timelapsedeon.icing.physics;

/** Deterministic horizontal skating model, in blocks and game ticks. */
public final class SkatePhysics {
    private SkatePhysics() {}
    public enum Surface {
        ICE(0.55, 0.038, 0.982), PACKED(0.72, 0.044, 0.988), BLUE(0.90, 0.052, 0.993);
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
        double strength = Math.min(1, Math.hypot(strafe, forward));
        boolean backwardBrake = forward < -0.05;
        boolean brake = hardBrake || backwardBrake;
        double retention = hardBrake ? 0.64 : backwardBrake ? 0.80 : surface.retention;
        double next = speed * retention;
        if (!brake && strength > 0.01) next += surface.acceleration * strength;
        if (speed > surface.cap && !brake) next = Math.max(surface.cap, speed * 0.94);
        else next = Math.min(next, surface.cap);
        if (next < 0.012) return new Horizontal(0, 0);
        double yaw = Math.toRadians(yawDegrees);
        double desiredX = strafe * Math.cos(yaw) - forward * Math.sin(yaw);
        double desiredZ = forward * Math.cos(yaw) + strafe * Math.sin(yaw);
        if (backwardBrake) {
            desiredX = strafe * Math.cos(yaw);
            desiredZ = strafe * Math.sin(yaw);
        }
        if (Math.hypot(desiredX, desiredZ) < 0.01) {
            return speed < 1e-6 ? new Horizontal(0, 0) : velocity.scale(next / speed);
        }
        double target = Math.atan2(desiredZ, desiredX);
        if (speed < 0.025) return new Horizontal(Math.cos(target) * next, Math.sin(target) * next);
        double angle = Math.atan2(velocity.z, velocity.x);
        double delta = Math.atan2(Math.sin(target - angle), Math.cos(target - angle));
        double limit = Math.toRadians(brake ? 45 : 10 + 18 * (1 - Math.min(1, speed / surface.cap)));
        angle += Math.max(-limit, Math.min(limit, delta));
        return new Horizontal(Math.cos(angle) * next, Math.sin(angle) * next);
    }
    public static double jumpBonus(double speed) {
        return 0.22 * Math.max(0, Math.min(1, (speed - JUMP_THRESHOLD) / (Surface.BLUE.cap - JUMP_THRESHOLD)));
    }
}

