package com.timelapsedeon.icing.mixin;

import com.timelapsedeon.icing.ModItems;
import com.timelapsedeon.icing.physics.SkatePhysics;
import com.timelapsedeon.icing.physics.SkateInput;
import com.timelapsedeon.icing.physics.SkatePhysics.Horizontal;
import com.timelapsedeon.icing.physics.SkatePhysics.Surface;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique private boolean icing$airborne;
    @Unique private boolean icing$launchPending;
    @Unique private Vec3 icing$beforeJump;
    @Unique private double icing$dragCorrection = 1;

    @Unique private Player icing$player() {
        if (!((Object)this instanceof Player p)) return null;
        if (!p.isControlledByLocalInstance() || !p.isAlive() || p.isSpectator()
            || p.getAbilities().flying || p.isPassenger() || p.isFallFlying()
            || p.isInWater() || p.isInLava() || p.onClimbable()
            || !p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.SKATES.get())) return null;
        return p;
    }
    @Unique private Surface icing$surface(Player p) {
        BlockState state = p.level().getBlockState(p.getBlockPosBelowThatAffectsMyMovement());
        if (state.is(Blocks.BLUE_ICE)) return Surface.BLUE;
        if (state.is(Blocks.PACKED_ICE)) return Surface.PACKED;
        if (state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE)) return Surface.ICE;
        return null;
    }
    @Inject(method = "jumpFromGround", at = @At("HEAD"))
    private void icing$captureJump(CallbackInfo ci) {
        icing$beforeJump = null;
        Player p = icing$player();
        if (p == null || !p.onGround() || p.isShiftKeyDown() || icing$surface(p) == null) return;
        Vec3 v = p.getDeltaMovement();
        if (v.horizontalDistance() > SkatePhysics.JUMP_THRESHOLD) icing$beforeJump = v;
    }
    @Inject(method = "jumpFromGround", at = @At("RETURN"))
    private void icing$launch(CallbackInfo ci) {
        Vec3 prior = icing$beforeJump;
        icing$beforeJump = null;
        if (prior == null) return;
        Player p = icing$player();
        if (p == null) return;
        Vec3 v = p.getDeltaMovement();
        if (v.y <= 0) return;
        p.setDeltaMovement(prior.x, v.y + SkatePhysics.jumpBonus(prior.horizontalDistance()), prior.z);
        icing$launchPending = true;
        icing$airborne = true;
    }
    @Inject(method = "travel", at = @At("HEAD"))
    private void icing$beginTravel(Vec3 input, CallbackInfo ci) {
        icing$dragCorrection = 1;
        Player p = icing$player();
        if (p == null) { icing$airborne = false; icing$launchPending = false; }
    }
    @ModifyVariable(method = "handleRelativeFrictionAndCalculateMovement", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Vec3 icing$steer(Vec3 input) {
        Player p = icing$player();
        if (p == null) return input;
        boolean grounded = p.onGround();
        BlockPos pos = p.getBlockPosBelowThatAffectsMyMovement();
        double vanillaDrag = grounded ? 0.91 * p.level().getBlockState(pos).getFriction(p.level(), pos, p) : 0.91;
        if (icing$launchPending || (icing$airborne && !grounded)) {
            icing$launchPending = false;
            icing$dragCorrection = SkatePhysics.AIR_RETENTION / Math.max(0.01, vanillaDrag);
            return new Vec3(0, input.y, 0);
        }
        icing$airborne = false;
        if (!grounded) return input;
        Surface surface = icing$surface(p);
        if (surface == null) return input;
        Vec3 v = p.getDeltaMovement();
        // Local keyboard intent avoids vanilla's sneak scaling and smoothed movement input.
        double strafe = input.x;
        double forward = input.z;
        boolean brake = p.isShiftKeyDown();
        if (p instanceof SkateInput raw) {
            strafe = raw.icing$strafe();
            forward = raw.icing$forward();
            brake = raw.icing$brake();
        }
        Horizontal next = SkatePhysics.step(new Horizontal(v.x, v.z), strafe, forward,
            p.getYRot(), brake, surface);
        p.setDeltaMovement(next.x(), v.y, next.z());
        icing$dragCorrection = 1.0 / Math.max(0.01, vanillaDrag);
        return new Vec3(0, input.y, 0);
    }
    @Inject(method = "travel", at = @At("RETURN"))
    private void icing$finishTravel(Vec3 input, CallbackInfo ci) {
        double correction = icing$dragCorrection;
        icing$dragCorrection = 1;
        if (correction == 1) return;
        Player p = icing$player();
        if (p == null || p.horizontalCollision) {
            icing$airborne = false;
            icing$launchPending = false;
            return;
        }
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(v.x * correction, v.y, v.z * correction);
    }
}

