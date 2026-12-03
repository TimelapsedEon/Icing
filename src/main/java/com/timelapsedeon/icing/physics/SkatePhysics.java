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
        boolean turning = Math.abs(strafe) > 0.05;
        // Steering alone does not continuously propel a moving skater.
        boolean push = !brake && (forward > 0.05 || (turning && speed < 0.10));
        double retention = hardBrake ? (turning ? 0.93 : 0.86)
                         : backwardBrake ? 0.90 : surface.retention;
        double next = speed * retention;
        if (push) next += surface.acceleration * Math.min(1, Math.hypot(strafe, forward));
        if (speed > surface.cap && !brake) next = Math.min(next, Math.max(surface.cap, speed * 0.94));
        else next = Math.min(next, surface.cap);
        if (next < 0.012) return new Horizontal(0, 0);
        double yaw = Math.toRadians(yawDegrees);
        // Backward input is a brake, not a direction reversal; strafe still steers.
        double drive = Math.max(0, forward);
        double desiredX = strafe * Math.cos(yaw) - drive * Math.sin(yaw);
        double desiredZ = drive * Math.cos(yaw) + strafe * Math.sin(yaw);
        // During a braking turn, use sideways input even if forward is held.
        if (hardBrake && turning) {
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
        double ratio = Math.min(1, speed / surface.cap);
        double limit = Math.toRadians(brake ? 14 + 10 * (1 - ratio) : 4 + 7 * (1 - ratio));
        angle += Math.max(-limit, Math.min(limit, delta));
        return new Horizontal(Math.cos(angle) * next, Math.sin(angle) * next);
    }
    public static double jumpBonus(double speed) {
        return 0.22 * Math.max(0, Math.min(1, (speed - JUMP_THRESHOLD) / (Surface.BLUE.cap - JUMP_THRESHOLD)));
    }
}
