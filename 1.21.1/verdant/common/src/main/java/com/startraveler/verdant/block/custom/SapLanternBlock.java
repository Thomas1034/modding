package com.startraveler.verdant.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import static com.startraveler.verdant.block.custom.SapTorchBlock.FIREFLY_CHANCE;

public class SapLanternBlock extends LanternBlock {
    public final SimpleParticleType flameParticle;

    public SapLanternBlock(SimpleParticleType particleType, Properties properties) {
        super(properties);
        this.flameParticle = particleType;
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        double x = pos.getX() + 0.5F;
        double y = pos.getY() + 0.7;
        double z = pos.getZ() + 0.5F;
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0F, 0.0F, 0.0F);

        if (random.nextDouble() <= FIREFLY_CHANCE) {
            double fireflyX = pos.getX() + random.nextDouble() * 10.0F - 5.0F;
            double fireflyY = pos.getY() + random.nextDouble() * 5.0F;
            double fireflyZ = pos.getZ() + random.nextDouble() * 10.0F - 5.0F;
            level.addParticle(this.flameParticle, fireflyX, fireflyY, fireflyZ, 0.0F, 0.0F, 0.0F);
        }
    }
}
