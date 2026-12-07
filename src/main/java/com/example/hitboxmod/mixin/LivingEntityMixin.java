package com.example.hitboxmod.mixin;

import com.example.hitboxmod.HitboxData;
import com.example.hitboxmod.HitboxMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

/** Covers every mob AND players (PlayerEntity extends LivingEntity). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique private HitboxData hitboxmod$applied;

    @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
    private void hitboxmod$override(EntityPose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        HitboxData d = ((Entity) (Object) this).getAttached(HitboxMod.HITBOX);
        if (d != null) {
            EntityDimensions orig = cir.getReturnValue();
            cir.setReturnValue(EntityDimensions.changing(d.width(), d.height()).withEyeHeight(orig.eyeHeight()));
        }
    }

    // Recalculate when the data changes (this is how clients pick up synced changes).
    @Inject(method = "tick", at = @At("TAIL"))
    private void hitboxmod$refresh(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        HitboxData now = self.getAttached(HitboxMod.HITBOX);
        if (!Objects.equals(now, hitboxmod$applied)) {
            hitboxmod$applied = now;
            self.calculateDimensions();
        }
    }
}
