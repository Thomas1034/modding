package com.startraveler.verdant.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.startraveler.verdant.registry.MobEffectRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Witch.class)
public abstract class NeoForgeWitchMixin extends Raider {
    public NeoForgeWitchMixin(EntityType<? extends Raider> type, Level level) {
        super(type, level);
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityFluidInteraction;isEyeInFluidMatching(Lnet/minecraft/world/entity/Entity;Lnet/neoforged/neoforge/fluids/InFluidPredicate;)Z", ordinal = 0))
    private boolean verdant$waterBreathingIfChoking(boolean original) {
        return original || this.hasEffect(MobEffectRegistry.ASPHYXIATING.asHolder());
    }
}
