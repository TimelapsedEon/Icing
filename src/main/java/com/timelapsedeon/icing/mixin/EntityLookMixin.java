package com.timelapsedeon.icing.mixin;

import com.timelapsedeon.icing.client.SkateCamera;
import com.timelapsedeon.icing.physics.SkateView;
import com.timelapsedeon.icing.physics.SkateInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class EntityLookMixin {
    @Unique private SkateView.Controller icing$cameraController;
    @Unique private long icing$lastLookNanos;

    // Single camera control path: modify yaw input BEFORE vanilla turn applies it.
    // Vanilla owns both current and previous rotations, and pitch is not modified.
    @ModifyVariable(method = "turn(DD)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double icing$softLook(double yawInput) {
        if (!((Object)this instanceof LocalPlayer p)) return yawInput;
        if (!SkateCamera.active(p)) {
            if (icing$cameraController != null) icing$cameraController.reset();
            icing$lastLookNanos = 0;
            return yawInput;
        }
        long now = System.nanoTime();
        double dt = icing$lastLookNanos == 0 ? 0 : (now - icing$lastLookNanos) * 1e-9;
        icing$lastLookNanos = now;
        if (icing$cameraController == null) icing$cameraController = new SkateView.Controller();
        if (dt > 0.25) { icing$cameraController.reset(); dt = 0; }
        boolean carving = p instanceof SkateInput raw && Math.abs(raw.icing$strafe()) > 0.05
            && !p.horizontalCollision;
        // Entity.turn converts input units to degrees with 0.15F.
        double degrees = icing$cameraController.step(p.getYRot(), yawInput * 0.15F,
            SkateCamera.heading(p), p.getDeltaMovement().horizontalDistance(), carving, dt);
        return degrees / 0.15F;
    }
}
