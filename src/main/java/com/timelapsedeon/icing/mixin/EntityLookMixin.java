package com.timelapsedeon.icing.mixin;

import com.timelapsedeon.icing.client.SkateCamera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityLookMixin {
    // Mouse input occurs between ticks; constrain it here as well as after movement.
    @Inject(method = "turn", at = @At("RETURN"))
    private void icing$limitLook(double yawInput, double pitchInput, CallbackInfo ci) {
        if (!((Object)this instanceof LocalPlayer p) || !SkateCamera.active(p)) return;
        float before = p.getYRot();
        float after = SkateCamera.constrain(p, before);
        p.setYRot(after);
        p.yRotO += after - before;
    }
}
