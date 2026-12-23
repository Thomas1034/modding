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

import com.startraveler.verdant.registry.BlockRegistry;
import com.startraveler.verdant.registry.WoodSets;
import com.startraveler.verdant.util.OptionalDirection;
import com.startraveler.verdant.util.VerdantTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.function.Predicate;

public class StranglerLeavesBlock extends GradientLeavesBlock {
    private static final double VINE_MIN_RADIUS = 2.5;
    private static final double VINE_MIN_RADIUS_SQUARED = VINE_MIN_RADIUS * VINE_MIN_RADIUS;
    private static final double GROWING_RADIUS = 5;
    private static final double GROWING_RADIUS_SQUARED = GROWING_RADIUS * GROWING_RADIUS;
    private static final VoxelShape SUPPORT_SHAPE = Shapes.block();
    public static int MIN_AGE = 0;
    public static int MAX_AGE = 2;
    public static IntegerProperty AGE = IntegerProperty.create("age", MIN_AGE, MAX_AGE);
    private final Function<RandomSource, StranglerLeavesBlock> leaves = (random) -> {
        float chance = random.nextFloat();
        if (chance < 0.1) {
            return (StranglerLeavesBlock) BlockRegistry.THORNY_STRANGLER_LEAVES.get();
        } else if (chance < 0.2) {
            return (StranglerLeavesBlock) BlockRegistry.POISON_STRANGLER_LEAVES.get();
        } else {
            return (StranglerLeavesBlock) BlockRegistry.STRANGLER_LEAVES.get();
        }
    };

    public StranglerLeavesBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition()
                .any()
                .setValue(BlockStateProperties.WATERLOGGED, false)
                .setValue(BlockStateProperties.PERSISTENT, false)
                .setValue(GradientLeavesBlock.GRADIENT, OptionalDirection.EMPTY)
                .setValue(GradientLeavesBlock.GRADIENT_DISTANCE, GradientLeavesBlock.GRADIENT_MAX_DISTANCE));
    }

    // Returns the number of blocks to move in that direction to find an air block.
    // Negative max values are ignored.
    public static int getDistanceTillAir(Level level, BlockPos initial, Direction direction, int max) {
        Predicate<BlockState> checker = ((state) -> state.isAir() || state.is(VerdantTags.Blocks.STRANGLER_VINES));
        return getDistanceTill(level, initial, direction, checker, max);
    }

    public static int getDistanceTill(Level level, BlockPos initial, Direction direction, Predicate<BlockState> checker, int max) {

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos().set(initial);
        int distance = 0;
        while (max < 0 || distance <= max) {
            if (checker.test(level.getBlockState(pos))) {
                return distance;
            }
            pos.move(direction);
            distance++;
        }
        return distance;
    }

    // Returns the number of blocks to move in that direction to find a non-air
    // block.
    // Negative max values are ignored.
    public static int getDistanceTillBlock(Level level, BlockPos initial, Direction direction, int max) {
        Predicate<BlockState> checker = (state) -> !state.isAir();
        return getDistanceTill(level, initial, direction, checker, max);
    }

    private static double weightedDistanceSquared(BlockPos pos, BlockPos support) {
        double dx = pos.getX() - support.getX();
        double dy = pos.getY() - support.getY();
        double dz = pos.getZ() - support.getZ();
        return dx * dx + 4 * dy * dy + dz * dz;
    }

    @Override
    public @NotNull VoxelShape getBlockSupportShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return SUPPORT_SHAPE;
    }

    @Override
    protected boolean isRandomlyTicking(@NotNull BlockState state) {
        return true;
    }

    protected void randomTick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        // If it's decaying, do nothing.
        super.randomTick(state, level, pos, random);
        if (!this.decaying(state)) {
            this.spreadLeaves(level, pos);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, @NotNull BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AGE);
    }

    public void spreadLeaves(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        // System.out.println("spreadLeaves is being called by " + state + " at " + pos
        // + ".");

        // Check if within support distance.
        int distance = state.hasProperty(GRADIENT_DISTANCE) ? state.getValue(GRADIENT_DISTANCE) : GRADIENT_MAX_DISTANCE;
        if (distance >= GRADIENT_MAX_DISTANCE - 1) {
            return;
        }
        BlockPos supportingLog = this.gradientDescent(pos, level, state);
        if (supportingLog == null) {
            return;
        }
        LeafyStranglerVineBlock leafyVine = BlockRegistry.LEAFY_STRANGLER_VINE.get();
        // Find every direction it can grow there.
        BlockState newVine = leafyVine.defaultBlockState();
        boolean canPlace = false;
        for (Direction d : Direction.allShuffled(level.getRandom())) {
            // Place it there.
            if (StranglerVineBlock.canGrowToFace(level, pos, d)) {
                canPlace = true;
                newVine = newVine.setValue(LeafyStranglerVineBlock.PROPERTY_FOR_FACE.get(d), 1);
            }
        }
        if (canPlace) {
            state = newVine.setValue(BlockStateProperties.WATERLOGGED, state.getFluidState().is(Fluids.WATER));
            level.setBlockAndUpdate(pos, state);
        }

        // Find the distance to that log.
        // Vertical scale is more important.
        double distanceSquaredToLog = weightedDistanceSquared(pos, supportingLog);

        // Ensure that this block is within the growing radius.
        boolean grewShelf = false;
        if (distanceSquaredToLog < GROWING_RADIUS_SQUARED) {
            grewShelf = tryToGrowShelf(level, pos, supportingLog, 2, 3);
        }
        if (!grewShelf) {

            int age = state.getValueOrElse(AGE, MIN_AGE);
            if (age == MAX_AGE) {
                if (distanceSquaredToLog > VINE_MIN_RADIUS_SQUARED) {
                    this.tryToGrowVine(level, pos.below());
                }
            } else if (state.hasProperty(AGE)) {
                state = state.setValue(AGE, age + 1);
                level.setBlockAndUpdate(pos, state);
            }
        }
    }

    private void tryToGrowVine(Level level, BlockPos below) {
        BlockState state = level.getBlockState(below);
        if (state.is(VerdantTags.Blocks.TENDRILS) || state.is(BlockTags.LEAVES) || !(state.is(BlockTags.REPLACEABLE) || state.is(BlockTags.REPLACEABLE_BY_TREES))) {
            return;
        }
        // Now set the block. There's a chance it places a tendril instead.
        float chance = level.getRandom().nextFloat();
        BlockState newState = Blocks.VINE.defaultBlockState().setValue(VineBlock.UP, true);
        if (chance < 0.1) {
            newState = BlockRegistry.STRANGLER_TENDRIL.get().defaultBlockState();
        } else if (chance < 0.2) {
            newState = BlockRegistry.POISON_IVY.get().defaultBlockState();
        }
        level.setBlockAndUpdate(below, newState);
    }

    @SuppressWarnings("SameParameterValue")
    private boolean tryToGrowShelf(Level level, BlockPos pos, BlockPos supportingLog, int maxShelfThickness, int minAirGap) {

        boolean hasOpenNeighbor = false;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            if (weightedDistanceSquared(neighbor, supportingLog) >= GROWING_RADIUS_SQUARED) {
                continue;
            }
            BlockState neighborState = level.getBlockState(neighbor);
            if (!neighborState.is(VerdantTags.Blocks.STRANGLER_LEAVES) && neighborState.is(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES)) {
                hasOpenNeighbor = true;
                break;
            }
        }
        if (!hasOpenNeighbor) {
            return false;
        }

        int numberOfBlocksAbove = getDistanceTillAir(level, pos, Direction.UP, maxShelfThickness + 2);
        // Check the number of blocks till there's air, to compare to the shelf
        // thickness.
        if (numberOfBlocksAbove > maxShelfThickness) {
            // System.out.println("That's too many.");
            return false;
        }

        int numberOfBlocksBelow = getDistanceTillAir(level, pos, Direction.DOWN, maxShelfThickness + 2);
        // Check the number of blocks till there's air, to compare to the shelf
        // thickness.
        if (numberOfBlocksBelow > maxShelfThickness) {
            // System.out.println("That's too many.");
            return false;
        }

        int numberOfAirBlocksAboveThat = getDistanceTillBlock(
                level,
                pos.above(numberOfBlocksAbove),
                Direction.UP,
                minAirGap + 2
        );
        // Check the number of blocks till there's air, to compare to the shelf
        // thickness.
        if (numberOfAirBlocksAboveThat < minAirGap) {
            // System.out.println("That's too few.");
            return false;
        }

        int numberOfAirBlocksBelowThat = getDistanceTillBlock(
                level,
                pos.below(numberOfBlocksBelow),
                Direction.DOWN,
                minAirGap + 2
        );
        // Check the number of blocks till there's air, to compare to the shelf
        // thickness.
        // System.out.println("There are " + numberOfAirBlocksBelowThat + " air blocks
        // above this block.");
        if (numberOfAirBlocksBelowThat < minAirGap) {
            // System.out.println("That's too few.");
            return false;
        }

        boolean grew = false;
        for (Direction d : Direction.values()) {
            BlockPos neighbor = pos.relative(d);
            if (weightedDistanceSquared(neighbor, supportingLog) < GROWING_RADIUS_SQUARED && trySpreadLeafBlock(
                    level,
                    neighbor
            )) {
                grew = true;
            }
        }
        return grew;
    }

    // Attempts to place a verdant leaf block there.
    // Returns true if it changed anything.
    public boolean trySpreadLeafBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);

        // If it's already leaves, return early.
        if (state.is(VerdantTags.Blocks.STRANGLER_LEAVES)) {
            return false;
        }

        if (!state.is(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES)) {
            return false;
        }

        // If it's too close to the ground or to a non-leaf block, return early.
        int distanceToCheck = 2;
        BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
        for (int i = -distanceToCheck; i <= distanceToCheck; i++) {
            for (int j = -distanceToCheck; j <= distanceToCheck; j++) {
                for (int k = -distanceToCheck; k <= distanceToCheck; k++) {

                    // Don't check if the position is on the edge of the checked cube.
                    int numberOfSidesThisPositionIsOn = 0;

                    if (i == -distanceToCheck || i == distanceToCheck) {
                        numberOfSidesThisPositionIsOn++;
                    }

                    if (j == -distanceToCheck || j == distanceToCheck) {
                        numberOfSidesThisPositionIsOn++;
                    }

                    if (k == -distanceToCheck || k == distanceToCheck) {
                        numberOfSidesThisPositionIsOn++;
                    }

                    if (numberOfSidesThisPositionIsOn >= 2) {
                        continue;
                    }

                    checkPos.set(pos.getX() + i, pos.getY() + j, pos.getZ() + k);
                    BlockState stateToCheck = level.getBlockState(checkPos);
                    if (!stateToCheck.isAir() && !stateToCheck.is(BlockTags.REPLACEABLE) && !stateToCheck.is(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES) && !stateToCheck.is(VerdantTags.Blocks.STRANGLER_VINES) && !stateToCheck.is(
                            WoodSets.STRANGLER.getLogs()) && !stateToCheck.is(WoodSets.HEARTWOOD.getLogs()) && !stateToCheck.is(
                            VerdantTags.Blocks.STRANGLER_LEAVES) && !stateToCheck.is(BlockTags.LEAVES) && !stateToCheck.is(
                            BlockTags.LOGS)) {
                        return false;
                    }
                }
            }
        }

        BlockState placed = this.updateDistance(
                this.leaves.apply(level.getRandom())
                        .defaultBlockState()
                        .setValue(BlockStateProperties.WATERLOGGED, state.getFluidState().is(Fluids.WATER)), level, pos
        );
        level.setBlockAndUpdate(pos, placed);
        return true;
    }
}

