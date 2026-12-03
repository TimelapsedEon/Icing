package com.timelapsedeon.icing.physics;

/** Camera yaw in degrees; speed in blocks per tick. No Minecraft dependencies. */
public final class SkateView {
    private SkateView() {}
    public static final double FREE_SPEED = 0.15;
    public static final double MAX_SPEED = 0.90;
    public static double wrap(double angle) {
        angle %= 360;
        if (angle >= 180) angle -= 360;
        if (angle < -180) angle += 360;
        return angle;
    }
    public static double heading(double x, double z) {
        return Math.toDegrees(Math.atan2(-x, z));
    }
    public static double halfAngle(double speed) {
        double t = Math.max(0, Math.min(1, (speed - FREE_SPEED) / (MAX_SPEED - FREE_SPEED)));
        return 35 + 145 * (1 - t) * (1 - t);
    }
    public static double clampYaw(double yaw, double heading, double speed) {
        double limit = halfAngle(speed);
        if (limit >= 180) return yaw;
        double offset = wrap(yaw - heading);
        double constrained = Math.max(-limit, Math.min(limit, offset));
        return yaw + constrained - offset;
    }
    public static double followTurn(double yaw, double oldHeading, double newHeading, double speed) {
        double weight = Math.max(0, Math.min(1, (speed - FREE_SPEED) / 0.25));
        double delta = wrap(newHeading - oldHeading);
        // Ignore discontinuities due to collisions or external teleports/velocity changes.
        if (Math.abs(delta) > 25) return yaw;
        return yaw + delta * weight;
    }
}
