package com.timelapsedeon.icing.physics;

/** Side-neutral bridge for unscaled local input; the implementation is client-only. */
public interface SkateInput {
    double icing$strafe();
    double icing$forward();
    boolean icing$brake();
}
