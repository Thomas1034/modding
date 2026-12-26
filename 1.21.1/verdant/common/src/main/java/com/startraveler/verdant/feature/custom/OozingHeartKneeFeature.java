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
package com.startraveler.verdant.feature.custom;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OozingHeartKneeFeature extends Feature<@NotNull OozingHeartKneeConfiguration> {

    public OozingHeartKneeFeature(Codec<OozingHeartKneeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<@NotNull OozingHeartKneeConfiguration> context) {
        OozingHeartKneeConfiguration config = context.config();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin().below();
        Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction side = front.getClockWise();

        BlockState columnState = config.columnState();
        BlockState capState = config.capState();
        BlockState clumpState = config.clumpState();

        int width = config.width().sample(random);
        int depth = config.depth().sample(random);
        int maxHeight = config.maxHeight().sample(random);
        int maxDepth = config.maxDepth().sample(random);
        int heartCount = config.oozingHearts().sample(random);
        int clumpCount = config.balsamClumps().sample(random);

        List<Column> columns = new ArrayList<>();
        List<Column> heartCandidates = new ArrayList<>();
        for (int forward = 0; forward < depth; forward++) {
            for (int across = 0; across < width; across++) {
                BlockPos base = origin.relative(front, forward).relative(side, across);
                int height = Math.min(config.columnHeight().sample(random), maxHeight);
                int below = Math.min(config.columnDepth().sample(random), maxDepth);
                Column column = new Column(base, height, below);
                columns.add(column);
                if (height >= 2) {
                    heartCandidates.add(column);
                }
            }
        }

        Set<BlockPos> occupied = new HashSet<>();
        for (Column column : columns) {
            for (int y = -column.below(); y <= column.height(); y++) {
                occupied.add(column.base().above(y));
            }
        }

        List<BlockPos> heartPositions = new ArrayList<>();
        Set<BlockPos> heartViews = new HashSet<>();
        while (heartPositions.size() < heartCount && !heartCandidates.isEmpty()) {
            Column column = heartCandidates.remove(random.nextInt(heartCandidates.size()));
            int heartHeight = Math.min(config.heartHeight().sample(random), column.height() - 1);
            BlockPos heartPos = column.base().above(heartHeight);
            Direction openSide = findOpenSide(level, heartPos, occupied, random);
            if (openSide != null) {
                heartPositions.add(heartPos);
                heartViews.add(heartPos.relative(openSide));
            }
        }
        if (heartPositions.size() != heartCount || !canPlaceColumns(level, columns, config.canReplace())) {
            return false;
        }

        Set<BlockPos> hearts = new HashSet<>(heartPositions);
        List<WoodPlacement> wood = new ArrayList<>();
        for (Column column : columns) {
            for (int y = -column.below(); y <= column.height(); y++) {
                BlockPos pos = column.base().above(y);
                if (!hearts.contains(pos)) {
                    wood.add(new WoodPlacement(pos, y == column.height() ? capState : columnState));
                }
            }
        }

        List<ClumpSite> clumpSites = findClumpSites(level, random, wood, occupied, heartViews, clumpState);
        if (clumpSites.size() < clumpCount) {
            return false;
        }

        for (WoodPlacement placement : wood) {
            level.setBlock(placement.pos(), placement.state(), Block.UPDATE_ALL);
        }
        for (BlockPos heartPos : heartPositions) {
            level.setBlock(heartPos, config.heartState(), Block.UPDATE_ALL);
        }
        for (Direction direction : Direction.values()) {
            if (clumpState.hasProperty(MultifaceBlock.getFaceProperty(direction))) {
                clumpState = clumpState.setValue(MultifaceBlock.getFaceProperty(direction), false);
            }
        }
        for (int i = 0; i < clumpCount; i++) {
            ClumpSite site = clumpSites.remove(random.nextInt(clumpSites.size()));
            BlockState clump = clumpState.setValue(MultifaceBlock.getFaceProperty(site.attachedFace()), true);
            level.setBlock(site.pos(), clump, Block.UPDATE_ALL);
        }
        return true;
    }

    private static Direction findOpenSide(WorldGenLevel level, BlockPos heartPos, Set<BlockPos> occupied, RandomSource random) {
        for (Direction direction : Direction.allShuffled(random)) {
            if (direction.getAxis() != Direction.Axis.Y
                    && !occupied.contains(heartPos.relative(direction))
                    && level.getBlockState(heartPos.relative(direction)).isAir()) {
                return direction;
            }
        }
        return null;
    }

    private static boolean canPlaceColumns(WorldGenLevel level, List<Column> columns, BlockPredicate canReplace) {
        for (Column column : columns) {
            BlockPos bottom = column.base().below(column.below());
            BlockPos support = bottom.below();
            if (!level.getBlockState(support).isFaceSturdy(level, support, Direction.UP)) {
                return false;
            }
            for (int y = -column.below(); y <= column.height(); y++) {
                if (!canReplace.test(level, column.base().above(y))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static List<ClumpSite> findClumpSites(WorldGenLevel level, RandomSource random, List<WoodPlacement> wood, Set<BlockPos> occupied, Set<BlockPos> heartViews, BlockState clumpState) {
        List<ClumpSite> sites = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        for (WoodPlacement placement : wood) {
            for (Direction direction : Direction.allShuffled(random)) {
                if (direction == Direction.DOWN) {
                    continue;
                }
                if (!clumpState.hasProperty(MultifaceBlock.getFaceProperty(direction.getOpposite()))) {
                    continue;
                }
                BlockPos clumpPos = placement.pos().relative(direction);
                if (!occupied.contains(clumpPos) && !heartViews.contains(clumpPos)
                        && level.getBlockState(clumpPos).isAir() && seen.add(clumpPos)) {
                    sites.add(new ClumpSite(clumpPos, direction.getOpposite()));
                }
            }
        }
        return sites;
    }

    private record Column(BlockPos base, int height, int below) {
    }

    private record WoodPlacement(BlockPos pos, BlockState state) {
    }

    private record ClumpSite(BlockPos pos, Direction attachedFace) {
    }
}
