package com.timelapsedeon.icing.physics;

/** Frame-rate independent soft yaw constraint; speed in blocks per tick. */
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
        // Wider initial target than 0.1.3; ease in and out at the endpoints.
        return 180 - 130 * t * t * (3 - 2 * t);
    }
    /** Outward input approaches the edge monotonically; inward input is unrestricted. */
    public static double resist(double offset, double request, double limit) {
        if (request == 0 || limit >= 179.99) return request;
        double sign = Math.signum(request);
        double distance = limit - offset * sign;
        if (distance <= 0) return 0;
        double zone = Math.min(30, limit * 0.5);
        double free = Math.min(Math.abs(request), Math.max(0, distance - zone));
        double rest = Math.abs(request) - free;
        double remaining = distance - free;
        double softened = Math.min(remaining, -remaining * Math.expm1(-rest / zone));
        return sign * (free + softened);
    }
    public static final class Controller {
        private boolean initialized;
        private double center;
        private double filteredSpeed;
        public void reset() { initialized = false; }
        /** Return one yaw delta; no direct writes to current or previous entity rotation. */
        public double step(double yaw, double mouseDegrees, double heading, double speed,
                           boolean carving, double seconds) {
            double dt = Math.max(0, Math.min(0.05, seconds));
            if (!initialized) {
                center = heading;
                filteredSpeed = speed;
                initialized = true;
            }
            double alpha = -Math.expm1(-dt * 12);
            double centerChange = wrap(heading - center) * alpha;
            center += centerChange;
            filteredSpeed += (speed - filteredSpeed) * alpha;
            double weight = Math.max(0, Math.min(1, (filteredSpeed - FREE_SPEED) / 0.25));
            double follow = carving ? centerChange * weight : 0;
            double limit = halfAngle(filteredSpeed);
            double offset = wrap(yaw + follow - center);
            // Gradually return from outside a shrinking cone; never snap to its boundary.
            double excess = Math.max(0, Math.abs(offset) - limit);
            double recenter = -Math.signum(offset) * Math.min(60 * dt, excess * -Math.expm1(-dt * 6));
            double adjustedOffset = wrap(offset + recenter);
            return follow + recenter + resist(adjustedOffset, mouseDegrees, limit);
        }
    }
}
