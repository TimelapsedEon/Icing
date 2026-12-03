package com.timelapsedeon.icing.mixin;

import com.timelapsedeon.icing.physics.SkateInput;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.timelapsedeon.icing.client.SkateCamera;
import com.timelapsedeon.icing.physics.SkateView;

/** Read key intent before vanilla sneak-speed scaling. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin implements SkateInput {
    @Unique private boolean icing$viewWasActive;
    @Unique private double icing$headingBefore;

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void icing$beforeTravel(CallbackInfo ci) {
        LocalPlayer p = (LocalPlayer)(Object)this;
        icing$viewWasActive = SkateCamera.active(p);
        if (icing$viewWasActive) icing$headingBefore = SkateCamera.heading(p);
    }

    @Inject(method = "aiStep", at = @At("RETURN"))
    private void icing$afterTravel(CallbackInfo ci) {
        LocalPlayer p = (LocalPlayer)(Object)this;
        if (!SkateCamera.active(p)) return;
        double yaw = p.getYRot();
        // Follow actual carving, but not W-only steering (which would feed back into itself).
        if (icing$viewWasActive && Math.abs(icing$strafe()) > 0.05 && !p.horizontalCollision) {
            yaw = SkateView.followTurn(yaw, icing$headingBefore, SkateCamera.heading(p),
                p.getDeltaMovement().horizontalDistance());
        }
        p.setYRot(SkateCamera.constrain(p, yaw));
    }

    @Override public double icing$strafe() {
        var input = ((LocalPlayer)(Object)this).input;
        return (input.left ? 1 : 0) - (input.right ? 1 : 0);
    }
    @Override public double icing$forward() {
        var input = ((LocalPlayer)(Object)this).input;
        return (input.up ? 1 : 0) - (input.down ? 1 : 0);
    }
    @Override public boolean icing$brake() {
        return ((LocalPlayer)(Object)this).input.shiftKeyDown;
    }
}
