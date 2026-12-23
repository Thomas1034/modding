/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * If you modify this file, please include a notice stating the changes:
 * Example: "Modified by [Your Name] on [Date] - [Short Description of Changes]"
 */
package com.startraveler.verdant.block.custom;

import com.mojang.serialization.MapCodec;
import com.startraveler.verdant.util.OptionalDirection;
import com.startraveler.verdant.util.VerdantTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;

public class GradientLeavesBlock extends LeavesBlock {
    public static final MapCodec<GradientLeavesBlock> CODEC = simpleCodec(GradientLeavesBlock::new);

    public static final EnumProperty<@NotNull OptionalDirection> GRADIENT = EnumProperty.create(
            "gradient",
            OptionalDirection.class
    );
    public static final int GRADIENT_MIN_DISTANCE = 1;
    public static final int GRADIENT_MAX_DISTANCE = 10;
    public static final IntegerProperty GRADIENT_DISTANCE = IntegerProperty.create(
            "gradient_distance",
            GRADIENT_MIN_DISTANCE,
            GRADIENT_MAX_DISTANCE
    );


    public GradientLeavesBlock(Properties properties) {
        super(0.01f, properties);
    }

    @Override
    public @NotNull MapCodec<? extends GradientLeavesBlock> codec() {
        return CODEC;
    }

    protected void randomTick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        if (this.decaying(state)) {
            dropResources(state, level, pos);
            level.removeBlock(pos, false);
        }
    }

    protected boolean decaying(BlockState state) {
        return !state.getValue(BlockStateProperties.PERSISTENT) && state.getValue(GRADIENT_DISTANCE) == GRADIENT_MAX_DISTANCE;
    }

    protected void tick(@NotNull BlockState state, ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        level.setBlockAndUpdate(pos, this.updateDistance(state, level, pos));
    }

    // Updates the block whenever there is a change next to it.
    @Override
    @NotNull
    protected BlockState updateShape(BlockState state, @NotNull LevelReader level, @NotNull ScheduledTickAccess tickAccess, @NotNull BlockPos currentPos, @NotNull Direction facing, @NotNull BlockPos facingPos, @NotNull BlockState facingState, @NotNull RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            tickAccess.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        int i = getDistanceAt(facingState, level, facingPos) + 1;
        if (i != 1 || state.getValue(GRADIENT_DISTANCE) != i) {
            tickAccess.scheduleTick(currentPos, this, 1);
        }

        return state;
    }

    @Override
    protected void spawnFallingLeavesParticle(@NotNull Level level, @NotNull BlockPos blockPos, @NotNull RandomSource randomSource) {
        ColorParticleOption colorparticleoption = ColorParticleOption.create(
                ParticleTypes.TINTED_LEAVES,
                0xFF306830 /*level.getClientLeafTintColor(blockPos)*/
        );
        ParticleUtils.spawnParticleBelow(level, blockPos, randomSource, colorparticleoption);
    }

    // Very important!
    // Defines the properties for the block.
    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, @NotNull BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(GRADIENT, GRADIENT_DISTANCE);
    }

    @Override
    public @NotNull BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
        BlockState state = this.defaultBlockState()
                .setValue(BlockStateProperties.PERSISTENT, true)
                .setValue(BlockStateProperties.WATERLOGGED, fluidstate.is(FluidTags.WATER));
        return updateDistance(state, context.getLevel(), context.getClickedPos());
    }

    // Follow only descending paths that end at a real support block.
    public BlockPos gradientDescent(BlockPos pos, LevelAccessor level, BlockState state) {
        int maxIterations = GRADIENT_MAX_DISTANCE + 2;
        for (int i = 0; i < maxIterations; i++) {
            Direction gradient = state.getOptionalValue(GRADIENT).orElse(OptionalDirection.EMPTY).direction();
            if (gradient == null) {
                return getDistanceAt(state, level, pos) == 0 ? pos : null;
            }
            BlockPos nextPos = pos.relative(gradient);
            BlockState nextState = level.getBlockState(nextPos);
            if (getDistanceAt(nextState, level, nextPos) >= getDistanceAt(state, level, pos)) {
                return null;
            }
            pos = nextPos;
            state = nextState;
        }
        return null;
    }

    // A vine anchors leaves only while one of its faces still borders a supporting log.
    protected int getDistanceAt(BlockState state, LevelReader level, BlockPos pos) {
        if (state.is(VerdantTags.Blocks.SUSTAINS_STRANGLER_LEAVES)) {
            if (!state.is(VerdantTags.Blocks.STRANGLER_VINES)) {
                return 0;
            }
            for (Direction direction : Direction.values()) {
                if (state.getValueOrElse(StranglerVineBlock.PROPERTY_FOR_FACE.get(direction), 0) > StranglerVineBlock.MIN_AGE) {
                    BlockState neighbor = level.getBlockState(pos.relative(direction));
                    if (neighbor.is(VerdantTags.Blocks.SUSTAINS_STRANGLER_LEAVES) &&
                            !neighbor.is(VerdantTags.Blocks.STRANGLER_VINES)) {
                        return 0;
                    }
                }
            }
        }
        return state.getValueOrElse(GRADIENT_DISTANCE, GRADIENT_MAX_DISTANCE);
    }

    protected BlockState updateDistance(BlockState state, Level level, BlockPos pos) {
        int distance = GRADIENT_MAX_DISTANCE;
        OptionalDirection gradient = OptionalDirection.EMPTY;
        Direction previousDirection = state.getValue(GRADIENT).direction();

        BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.allShuffled(level.getRandom())) {
            blockpos$mutableblockpos.setWithOffset(pos, direction);
            int neighborDistance = getDistanceAt(level.getBlockState(blockpos$mutableblockpos), level, blockpos$mutableblockpos) + 1;
            if (neighborDistance < distance ||
                    (neighborDistance == distance && distance < GRADIENT_MAX_DISTANCE && direction == previousDirection)) {
                distance = neighborDistance;
                gradient = OptionalDirection.of(direction);
            }
        }

        return state.setValue(GRADIENT_DISTANCE, distance).setValue(GRADIENT, gradient);
    }

}

