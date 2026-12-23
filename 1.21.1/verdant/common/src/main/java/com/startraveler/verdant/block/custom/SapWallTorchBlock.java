package com.startraveler.verdant.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import static com.startraveler.verdant.block.custom.SapTorchBlock.FIREFLY_CHANCE;

public class SapWallTorchBlock extends WallTorchBlock {
    public SapWallTorchBlock(SimpleParticleType particleType, Properties properties) {
        super(particleType, properties);
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        Direction facingDirection = state.getValue(FACING);
        double centerX = pos.getX() + 0.5F;
        double centerY = pos.getY() + 0.7;
        double centerZ = pos.getZ() + 0.5F;
        double verticalOffset = 0.22;
        double horizontalOffset = 0.27;
        Direction antifacingDirection = facingDirection.getOpposite();
        level.addParticle(
                ParticleTypes.SMOKE,
                centerX + horizontalOffset * antifacingDirection.getStepX(),
                centerY + verticalOffset,
                centerZ + horizontalOffset * antifacingDirection.getStepZ(),
                0.0F,
                0.0F,
                0.0F
        );

        if (random.nextDouble() <= FIREFLY_CHANCE) {
            double fireflyX = pos.getX() + random.nextDouble() * 10.0F - 5.0F;
            double fireflyY = pos.getY() + random.nextDouble() * 5.0F;
            double fireflyZ = pos.getZ() + random.nextDouble() * 10.0F - 5.0F;
            level.addParticle(this.flameParticle, fireflyX, fireflyY, fireflyZ, 0.0F, 0.0F, 0.0F);
        }
    }
}
