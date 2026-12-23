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
import com.startraveler.verdant.util.VerdantTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class StranglerVineBlock extends Block implements SimpleWaterloggedBlock, BonemealableBlock {

    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 3;
    public static final IntegerProperty EAST = IntegerProperty.create("east", MIN_AGE, MAX_AGE);
    public static final IntegerProperty WEST = IntegerProperty.create("west", MIN_AGE, MAX_AGE);
    public static final IntegerProperty UP = IntegerProperty.create("up", MIN_AGE, MAX_AGE);
    public static final IntegerProperty DOWN = IntegerProperty.create("down", MIN_AGE, MAX_AGE);
    public static final IntegerProperty SOUTH = IntegerProperty.create("south", MIN_AGE, MAX_AGE);
    public static final IntegerProperty NORTH = IntegerProperty.create("north", MIN_AGE, MAX_AGE);
    public static final IntegerProperty[] FACES = new IntegerProperty[]{EAST, WEST, UP, DOWN, SOUTH, NORTH};
    public static final Map<Direction, IntegerProperty> PROPERTY_FOR_FACE = Map.of(
            Direction.EAST,
            EAST,
            Direction.WEST,
            WEST,
            Direction.UP,
            UP,
            Direction.DOWN,
            DOWN,
            Direction.SOUTH,
            SOUTH,
            Direction.NORTH,
            NORTH
    );
    public static final List<VoxelShape> UP_SHAPE = List.of(
            Shapes.empty(),
            Block.box(0.0f, 15.0f, 0.0f, 16.0f, 16.0f, 16.0f),
            Block.box(0.0f, 12.0f, 0.0f, 16.0f, 16.0f, 16.0f),
            Block.box(0.0f, 8.0f, 0.0f, 16.0f, 16.0f, 16.0f)
    );
    public static final List<VoxelShape> DOWN_SHAPE = List.of(
            Shapes.empty(),
            Block.box(0.0f, 0.0f, 0.0f, 16.0f, 1.0f, 16.0f),
            Block.box(0.0f, 0.0f, 0.0f, 16.0f, 4.0f, 16.0f),
            Block.box(0.0f, 0.0f, 0.0f, 16.0f, 8.0f, 16.0f)
    );
    public static final List<VoxelShape> NORTH_SHAPE = List.of(
            Shapes.empty(),
            Block.box(0.0f, 0.0f, 0.0f, 16.0f, 16.0f, 1.0f),
            Block.box(0.0f, 0.0f, 0.0f, 16.0f, 16.0f, 4.0f),
            Block.box(0.0f, 0.0f, 0.0f, 16.0f, 16.0f, 8.0f)
    );
    public static final List<VoxelShape> SOUTH_SHAPE = List.of(
            Shapes.empty(),
            Block.box(0.0f, 0.0f, 15.0f, 16.0f, 16.0f, 16.0f),
            Block.box(0.0f, 0.0f, 12.0f, 16.0f, 16.0f, 16.0f),
            Block.box(0.0f, 0.0f, 8.0f, 16.0f, 16.0f, 16.0f)
    );
    public static final List<VoxelShape> WEST_SHAPE = List.of(
            Shapes.empty(),
            Block.box(0.0f, 0.0f, 0.0f, 1.0f, 16.0f, 16.0f),
            Block.box(0.0f, 0.0f, 0.0f, 4.0f, 16.0f, 16.0f),
            Block.box(0.0f, 0.0f, 0.0f, 8.0f, 16.0f, 16.0f)
    );
    public static final List<VoxelShape> EAST_SHAPE = List.of(
            Shapes.empty(),
            Block.box(15.0f, 0.0f, 0.0f, 16.0f, 16.0f, 16.0f),
            Block.box(12.0f, 0.0f, 0.0f, 16.0f, 16.0f, 16.0f),
            Block.box(8.0f, 0.0f, 0.0f, 16.0f, 16.0f, 16.0f)
    );
    public static final int IMBUED_HEARTWOOD_CHANCE = 128;
    private static final Map<BlockState, VoxelShape> CACHED_SHAPES = new HashMap<>();
    protected final double leafGrowthRadius = 2.9;
    protected final boolean[][][] leafPattern;
    private final Function<RandomSource, Block> log = (_) -> WoodSets.STRANGLER.getLog().get();

    private final Function<RandomSource, Block> rottenWood = (_) -> BlockRegistry.ROTTEN_WOOD.get();

    private final Function<RandomSource, Block> heartwood = (rand) -> rand.nextInt(IMBUED_HEARTWOOD_CHANCE) == 0 ? BlockRegistry.IMBUED_HEARTWOOD_LOG.get() : WoodSets.HEARTWOOD.getLog()
            .get();

    private final Function<RandomSource, Block> leaves = (random) -> {
        float chance = random.nextFloat();
        if (chance < 0.1) {
            return BlockRegistry.THORNY_STRANGLER_LEAVES.get();
        } else if (chance < 0.2) {
            return BlockRegistry.POISON_STRANGLER_LEAVES.get();
        } else {
            return BlockRegistry.STRANGLER_LEAVES.get();
        }
    };

    public StranglerVineBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(BlockStateProperties.WATERLOGGED, false));

        int center = (int) (Math.ceil(this.leafGrowthRadius));
        int arraySize = (2 * center) + 1;
        this.leafPattern = new boolean[arraySize][arraySize][arraySize];

        for (int i = 0; i < arraySize; i++) {
            for (int j = 0; j < arraySize; j++) {
                for (int k = 0; k < arraySize; k++) {
                    int distanceSquared = (i - center) * (i - center) + 3 * (j - center) * (j - center) + (k - center) * (k - center);
                    if (j >= (center) && distanceSquared < (this.leafGrowthRadius * this.leafGrowthRadius)) {
                        this.leafPattern[i][j][k] = true;
                    }
                }
            }
        }
    }

    public static boolean canGrowToFace(LevelReader level, BlockPos pos, Direction direction) {
        BlockPos supportPos = pos.relative(direction);
        BlockState state = level.getBlockState(supportPos);
        if (!canSupportStranglerVine(state)) {
            return false;
        }
        return state.isFaceSturdy(level, supportPos, direction.getOpposite());
    }

    protected static boolean canSupportStranglerVine(BlockState state) {
        return (!state.is(VerdantTags.Blocks.DOES_NOT_SUPPORT_STRANGLER_VINES)) && (state.is(VerdantTags.Blocks.SUPPORTS_STRANGLER_VINES));
    }

    // Spreads the vine to every supported site in the nearby cube.
    public void spread(Level level, BlockPos pos) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (int k = -1; k <= 1; k++) {
                    // Get the proper position to check.
                    BlockPos here = pos.offset(i, j, k);
                    // Get the block state at that position.
                    BlockState hereBlockState = level.getBlockState(here);
                    // Check if it is replaceable.
                    if (!hereBlockState.is(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES) || hereBlockState.is(VerdantTags.Blocks.TENDRILS)) {
                        continue;
                    }
                    // Ensure it is not already a vine.
                    if (hereBlockState.is(VerdantTags.Blocks.STRANGLER_VINES)) {
                        continue;
                    }
                    // Get the fluid state at that position.
                    FluidState hereFluidState = hereBlockState.getFluidState();
                    if (!hereFluidState.is(Fluids.WATER) && !hereFluidState.isEmpty()) {
                        continue;
                    }

                    BlockState vineState = hereBlockState.is(VerdantTags.Blocks.STRANGLER_LEAVES)
                            ? BlockRegistry.LEAFY_STRANGLER_VINE.get().defaultBlockState()
                            : BlockRegistry.STRANGLER_VINE.get().defaultBlockState();
                    boolean hasSupport = false;
                    for (Direction d : Direction.values()) {
                        if (canGrowToFace(level, here, d)) {
                            vineState = vineState.setValue(PROPERTY_FOR_FACE.get(d), MIN_AGE + 1);
                            hasSupport = true;
                        }
                    }
                    if (hasSupport) {
                        level.setBlockAndUpdate(
                                here,
                                vineState.setValue(BlockStateProperties.WATERLOGGED, hereFluidState.is(Fluids.WATER))
                        );
                    }
                }
            }
        }
    }

    // Updates the block whenever there is a change next to it.
    @Override
    protected @NotNull BlockState updateShape(BlockState state, @NotNull LevelReader level, @NotNull ScheduledTickAccess tickAccess, @NotNull BlockPos currentPos, @NotNull Direction facing, @NotNull BlockPos facingPos, @NotNull BlockState facingState, @NotNull RandomSource random) {

        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            tickAccess.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        IntegerProperty propertyForDirection = PROPERTY_FOR_FACE.get(facing);

        int ageForDirection = state.getValue(propertyForDirection);
        if (ageForDirection > MIN_AGE) {
            for (Direction direction : Direction.values()) {
                BlockPos leafPos = currentPos.relative(direction);
                BlockState leafState = level.getBlockState(leafPos);
                if (leafState.getBlock() instanceof GradientLeavesBlock) {
                    tickAccess.scheduleTick(leafPos, leafState.getBlock(), 1);
                }
            }
        }
        if (ageForDirection > MIN_AGE && ageForDirection < MAX_AGE &&
                (!canSupportStranglerVine(facingState) || !facingState.isFaceSturdy(
                        level,
                        facingPos,
                        facing.getOpposite()
                ))) {
            state = state.setValue(propertyForDirection, MIN_AGE);
        }

        boolean hasAnyFace = false;
        for (IntegerProperty face : FACES) {
            if (state.getValue(face) > MIN_AGE) {
                hasAnyFace = true;
                break;
            }
        }
        if (!hasAnyFace) {
            state = state.getValue(BlockStateProperties.WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }

        return state;
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        // Try to get the cached shape.
        VoxelShape shape = CACHED_SHAPES.get(state);
        if (shape == null) {
            // Empty shape.
            shape = Shapes.empty();
            // Merge in the shapes based on the state.
            shape = Shapes.or(shape, UP_SHAPE.get(state.getValue(UP)));
            shape = Shapes.or(shape, DOWN_SHAPE.get(state.getValue(DOWN)));
            shape = Shapes.or(shape, NORTH_SHAPE.get(state.getValue(NORTH)));
            shape = Shapes.or(shape, SOUTH_SHAPE.get(state.getValue(SOUTH)));
            shape = Shapes.or(shape, WEST_SHAPE.get(state.getValue(WEST)));
            shape = Shapes.or(shape, EAST_SHAPE.get(state.getValue(EAST)));
            // shape = shape.optimize();
            CACHED_SHAPES.put(state, shape);
        }
        return shape;
    }

    @Override
    public void randomTick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource rand) {
        this.grow(state, level, pos);
    }

    // Returns true if a block has mature verdant log neighbors.
    private boolean hasMatureVerdantLogNeighbors(Level level, BlockPos pos) {

        // If it has neighbors both above and below, then return false. It can still
        // grow to connect the two.
        BlockState above = level.getBlockState(pos.above());
        BlockState below = level.getBlockState(pos.below());
        if (above.is(WoodSets.HEARTWOOD.getLogs()) && below.is(WoodSets.HEARTWOOD.getLogs())) {
            // System.out.println("There was heartwood both above and below the block.");
            return false;
        }

        for (Direction d : Direction.values()) {
            // System.out.println("Checking the " + d + " side for verdant heartwood.");
            BlockPos neighborPos = pos.relative(d);
            BlockState neighbor = level.getBlockState(neighborPos);

            if (neighbor.is(WoodSets.HEARTWOOD.getLogs())) {
                // System.out.println("Found verdant heartwood on the " + d + " side.");
                return true;
            }
        }
        // System.out.println("Did not find verdant heartwood.");
        return false;
    }

    // Returns true if a block has any log neighbors.
    private boolean hasLogOrVineNeighbors(Level level, BlockPos pos) {

        for (Direction d : Direction.values()) {
            int dValue = d.getAxis().getNegative().get3DDataValue();
            BlockState state = level.getBlockState(pos.relative(d));
            if (canSupportStranglerVine(state) || (state.is(VerdantTags.Blocks.STRANGLER_VINES) && (state.getValue(
                    PROPERTY_FOR_FACE.get(Direction.from3DDataValue(dValue + 2))) > MIN_AGE || state.getValue(
                    PROPERTY_FOR_FACE.get(Direction.from3DDataValue(dValue + 3))) > MIN_AGE || state.getValue(
                    PROPERTY_FOR_FACE.get(Direction.from3DDataValue(dValue + 4))) > MIN_AGE || state.getValue(
                    PROPERTY_FOR_FACE.get(Direction.from3DDataValue(dValue + 5))) > MIN_AGE)) || state.is(VerdantTags.Blocks.ROTTEN_WOOD)) {
                return true;
            }
        }
        // System.out.println("Did not find any logs.");
        return false;
    }

    // Tries to consume the neighboring log.
    private void tryConsumeLog(Level level, BlockPos pos) {


        BlockState host = level.getBlockState(pos);

        // First, check if the host is a log.
        if (!canSupportStranglerVine(host)) {
            return;
        }

        // Then, check if this log is a mature verdant log.
        if (host.is(WoodSets.HEARTWOOD.getLogs())) {
            return;
        }

        // Then, check if this log is a verdant log and has a mature neighbor.
        // If so, return early.
        if (host.is(WoodSets.STRANGLER.getLogs()) && this.hasMatureVerdantLogNeighbors(level, pos)) {
            return;
        }

        // Check if this log has neighboring logs or decayed wood.
        if (!host.is(WoodSets.STRANGLER.getLogs()) && !this.hasLogOrVineNeighbors(level, pos)) {
            level.destroyBlock(pos, false);
            return;
        }

        boolean canConsume = true;
        int allowedOccupiedDistantNeighbors = 2;
        // Check each of the sides. Keep track of the ones that need to be grown.
        ArrayList<BlockPos> positionsToGrow = new ArrayList<>();
        for (Direction d : Direction.values()) {

            BlockPos neighborPos = pos.relative(d);
            BlockState neighbor = level.getBlockState(neighborPos);
            BlockState distantNeighbor = neighbor.is(VerdantTags.Blocks.STRANGLER_VINES)
                    ? level.getBlockState(neighborPos.relative(d)) : null;
            // If the side is a fully grown vine, it's good to proceed after growing it to a
            // log.
            if (distantNeighbor != null && !distantNeighbor.is(VerdantTags.Blocks.STRANGLER_VINES)) {

                // If the vines are mature, keep checking.
                if (neighbor.getValue(PROPERTY_FOR_FACE.get(d.getOpposite())) == MAX_AGE) {
                    if (!(distantNeighbor.is(BlockTags.REPLACEABLE_BY_TREES) || d.getAxis() == Direction.Axis.Y)) {
                        allowedOccupiedDistantNeighbors--;
                    }
                    if (allowedOccupiedDistantNeighbors <= 0) {
                        canConsume = false;
                        break;
                    }
                    positionsToGrow.add(neighborPos);
                }
                // If not, do not proceed.
                else {
                    canConsume = false;
                    break;
                }
            } else if (neighbor.is(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES)) {
                canConsume = false;
                break;
            }
        }
        // If it can consume the log, does so.
        if (canConsume) {
            Direction.Axis hostAxis = host.getOptionalValue(RotatedPillarBlock.AXIS).orElse(Direction.Axis.Y);

            for (BlockPos toGrow : positionsToGrow) {
                level.setBlockAndUpdate(
                        toGrow, this.log.apply(level.getRandom()).defaultBlockState()
                                .trySetValue(RotatedPillarBlock.AXIS, hostAxis)
                );
            }

            // Add particle and sound effect.
            level.addDestroyBlockEffect(pos, host);
            // Save the host state.
            // If the host is verdant, mature it.
            if (host.is(WoodSets.STRANGLER.getLogs())) {
                level.setBlockAndUpdate(
                        pos, this.heartwood.apply(level.getRandom()).defaultBlockState()
                                .trySetValue(RotatedPillarBlock.AXIS, hostAxis)
                );
            }
            // Otherwise rot it.
            else {
                level.setBlockAndUpdate(pos, this.rottenWood.apply(level.getRandom()).defaultBlockState());
            }
        }

    }

    public void grow(BlockState state, Level level, BlockPos pos) {

        // Spread to nearby blocks.
        spread(level, pos);

        // Attempt to grow.
        boolean isMature = this.growInPlace(level, pos);

        // If it is mature, try to consume the log.
        if (isMature) {
            if (!(state.getBlock() instanceof StranglerVineBlock)) {
                return;
            }
            // Consume the log in every adjacent direction.
            for (Direction d : Direction.values()) {
                if (state.getValue(PROPERTY_FOR_FACE.get(d)) == MAX_AGE) {
                    this.tryConsumeLog(level, pos.relative(d));
                }
            }
        }
    }

    // Grows the current block if possible.
    // Returns true if it has grown to the maximum for the current environment.
    private boolean growInPlace(Level level, BlockPos pos) {

        BlockState state = level.getBlockState(pos);
        // Check if the state is indeed a vine.
        if (!(state.getBlock() instanceof StranglerVineBlock)) {
            return false;
        }

        Direction.Axis logAxis = null;
        for (Direction direction : Direction.allShuffled(level.getRandom())) {
            Direction.Axis axis = direction.getAxis();
            Direction negative = axis.getNegative();
            if (state.getValue(PROPERTY_FOR_FACE.get(negative)) == MAX_AGE &&
                    state.getValue(PROPERTY_FOR_FACE.get(negative.getOpposite())) == MAX_AGE) {
                logAxis = axis;
                break;
            }
        }
        if (logAxis != null) {
            level.setBlockAndUpdate(pos, this.log.apply(level.getRandom()).defaultBlockState()
                    .trySetValue(RotatedPillarBlock.AXIS, logAxis));
            return false;
        }

        boolean isMature = true;
        boolean stateChanged = false;
        for (Direction d : Direction.values()) {
            // Save the growth level in this direction.
            int maturity = state.getValue(PROPERTY_FOR_FACE.get(d));
            // Check if it can grow
            if (maturity == MIN_AGE && canGrowToFace(level, pos, d)) {
                isMature = false;
                stateChanged = true;
                state = state.setValue(PROPERTY_FOR_FACE.get(d), MIN_AGE + 1);
            } else if (maturity > MIN_AGE && maturity < MAX_AGE) {
                if (maturity + 1 < MAX_AGE) {
                    isMature = false;
                }
                stateChanged = true;
                state = state.setValue(PROPERTY_FOR_FACE.get(d), maturity + 1);

            }
        }
        if (stateChanged) {
            level.setBlockAndUpdate(pos, state);
        } else if (state.getValue(DOWN) == MAX_AGE) {
            boolean clearAbove = true;
            for (int i = 1; i < 4; i++) {
                // Previously, was not checking how far above; no parameter i.
                BlockState above = level.getBlockState(pos.above(i));
                if (!above.isAir()) {
                    clearAbove = false;
                    break;
                }
            }
            if (clearAbove) {
                BlockState leafyVine = BlockRegistry.LEAFY_STRANGLER_VINE.get().withPropertiesOf(state);
                if (leafyVine != state) {
                    level.setBlockAndUpdate(pos, leafyVine);
                }
                this.growLeafCluster(level, pos);
            }
        }

        return isMature;
    }

    private void growLeafCluster(Level level, BlockPos pos) {

        // Iterate over the leaf pattern and place them.
        int center = (int) (Math.ceil(this.leafGrowthRadius));
        int arraySize = (2 * center) + 1;

        for (int i = 0; i < arraySize; i++) {
            for (int j = 0; j < arraySize; j++) {
                for (int k = 0; k < arraySize; k++) {
                    if (this.leafPattern[i][j][k]) {

                        BlockPos localPos = pos.offset(i - center, j - center, k - center);

                        BlockState localState = level.getBlockState(localPos);

                        if (localState.is(VerdantTags.Blocks.TENDRILS) || localState.is(VerdantTags.Blocks.STRANGLER_LEAVES)) {
                            continue;
                        }

                        if ((localState.is(BlockTags.REPLACEABLE) || localState.is(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES)) && !localState.is(
                                VerdantTags.Blocks.STRANGLER_VINES)) {
                            Block leaves = this.leaves.apply(level.getRandom());
                            level.setBlockAndUpdate(
                                    localPos, leaves.defaultBlockState().setValue(
                                            BlockStateProperties.WATERLOGGED,
                                            localState.getFluidState().is(Fluids.WATER)
                                    )
                            );
                            level.scheduleTick(localPos, leaves, 1);
                        }
                    }
                }
            }
        }
    }

    // Places a Verdant Vine at that block.
    public BlockState getStateForPlacement(Level level, BlockPos pos) {
        // Store the previous block there.
        BlockState replaced = level.getBlockState(pos);
        // Place the vine block there. Leafy if it is replacing strangler leaves.
        BlockState placed = replaced.is(VerdantTags.Blocks.STRANGLER_LEAVES)
                ? BlockRegistry.LEAFY_STRANGLER_VINE.get().defaultBlockState()
                : this.defaultBlockState();

        // Find every direction it can grow there.
        boolean canGrowToAnyFace = false;
        for (Direction d : Direction.values()) {
            // Place it there.
            if (canGrowToFace(level, pos, d)) {
                placed = placed.setValue(PROPERTY_FOR_FACE.get(d), 1);
                canGrowToAnyFace = true;
            }
        }
        // Water-log if possible
        placed = placed.setValue(BlockStateProperties.WATERLOGGED, replaced.getFluidState().is(Fluids.WATER));

        // Update the block.
        return canGrowToAnyFace ? placed : null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.getStateForPlacement(context.getLevel(), context.getClickedPos());
    }

    // Very important!
    // Defines the properties for the block.
    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, @NotNull BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(EAST, WEST, UP, DOWN, SOUTH, NORTH, BlockStateProperties.WATERLOGGED);
    }

    @Override
    public boolean isValidBonemealTarget(@NotNull LevelReader levelReader, @NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(@NotNull Level level, @NotNull RandomSource randomSource, @NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return true;
    }

    @Override
    public void performBonemeal(@NotNull ServerLevel level, @NotNull RandomSource random, @NotNull BlockPos pos, @NotNull BlockState state) {
        this.grow(state, level, pos);
    }

}

