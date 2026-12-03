package com.timelapsedeon.icing.mixin;

import com.timelapsedeon.icing.physics.SkateInput;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;

/** Read key intent before vanilla sneak-speed scaling. No camera writes in tick hooks. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin implements SkateInput {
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
