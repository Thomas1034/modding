package com.startraveler.verdant.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.startraveler.verdant.registry.BlockRegistry;
import com.startraveler.verdant.registry.WoodSets;
import com.startraveler.verdant.util.VerdantTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireBlock.class)
public class FireBlockMixin {

    @Unique
    private static boolean verdant$replaceWhenBurned(Level instance, BlockPos pos, BlockState oldState) {

        if (oldState.is(VerdantTags.Blocks.CHARS)) {
            BlockState newState;
            if (oldState.is(VerdantTags.Blocks.CHARS_CHARRED_LOGS)) {
                newState = WoodSets.CHARRED.getLog().get().withPropertiesOf(oldState);
            } else if (oldState.is(VerdantTags.Blocks.CHARS_CHARRED_LEAVES)) {
                newState = BlockRegistry.CHARRED_LEAVES.get()
                        .withPropertiesOf(oldState);
            } else if (oldState.is(VerdantTags.Blocks.CHARS_CHARRED_FRAME)) {
                newState = BlockRegistry.CHARRED_FRAME_BLOCK.get()
                        .withPropertiesOf(oldState);
            } else if (oldState.is(VerdantTags.Blocks.CHARS_TOXIC_ASH)) {
                newState = BlockRegistry.TOXIC_ASH_BLOCK.get()
                        .withPropertiesOf(oldState);
            } else {
                BlockState result = BlockRegistry.CHARRED_CLUMP.get().defaultBlockState();
                for (Direction direction : Direction.values()) {
                    final BlockPos relativePos = pos.relative(direction);
                    result = result.trySetValue(
                            MultifaceBlock.getFaceProperty(direction),
                            instance.getBlockState(relativePos)
                                    .isFaceSturdy(instance, relativePos, direction.getOpposite())
                    );
                }
                newState = result;
            }
            return instance.setBlockAndUpdate(pos, newState);
        }

        return false;
    }

    @WrapOperation(method = "checkBurnOut", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    public boolean replaceWhenReplacedWithFire(Level instance, BlockPos pos, BlockState blockState, int updateFlags, Operation<Boolean> original, @Local(name = "oldState") BlockState oldState) {
        return FireBlockMixin.verdant$replaceWhenBurned(instance, pos, oldState) || original.call(
                instance,
                pos,
                blockState,
                updateFlags
        );
    }

    @WrapOperation(method = "checkBurnOut", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    public boolean replaceWhenDestroyedAndBurnedOut(Level instance, BlockPos pos, boolean movedByPiston, Operation<Boolean> original, @Local(name = "oldState") BlockState oldState) {
        return FireBlockMixin.verdant$replaceWhenBurned(instance, pos, oldState) || original.call(
                instance,
                pos,
                movedByPiston
        );
    }


}
