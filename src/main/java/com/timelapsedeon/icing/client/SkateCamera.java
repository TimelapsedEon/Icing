package com.timelapsedeon.icing.client;

import com.timelapsedeon.icing.ModItems;
import com.timelapsedeon.icing.physics.SkateView;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;

public final class SkateCamera {
    private SkateCamera() {}
    public static boolean active(LocalPlayer p) {
        if (!p.onGround() || !p.isAlive() || p.isSpectator() || p.getAbilities().flying
            || p.isPassenger() || p.isFallFlying() || p.isInWater() || p.isInLava()
            || p.onClimbable() || !p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.SKATES.get())
            || p.getDeltaMovement().horizontalDistance() <= SkateView.FREE_SPEED) return false;
        var state = p.level().getBlockState(p.getBlockPosBelowThatAffectsMyMovement());
        return state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE)
            || state.is(Blocks.BLUE_ICE) || state.is(Blocks.FROSTED_ICE);
    }
    public static double heading(LocalPlayer p) {
        var v = p.getDeltaMovement();
        return SkateView.heading(v.x, v.z);
    }
    public static float constrain(LocalPlayer p, double yaw) {
        if (!active(p)) return (float)yaw;
        return (float)SkateView.clampYaw(yaw, heading(p), p.getDeltaMovement().horizontalDistance());
    }
}
