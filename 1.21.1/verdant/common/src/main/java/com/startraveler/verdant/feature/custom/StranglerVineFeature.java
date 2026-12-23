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
import com.startraveler.verdant.block.custom.StranglerVineBlock;
import com.startraveler.verdant.registry.BlockRegistry;
import com.startraveler.verdant.util.VerdantTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;

public class StranglerVineFeature extends Feature<NoneFeatureConfiguration> {

    public StranglerVineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public static boolean canGrowToFace(WorldGenLevel level, BlockPos pos, Direction direction) {
        return StranglerVineBlock.canGrowToFace(level, pos, direction);
    }

    @Override
    public boolean place(FeaturePlaceContext featurePlaceContext) {

        BlockPos origin = featurePlaceContext.origin();
        WorldGenLevel level = featurePlaceContext.level();
        BlockState originState = level.getBlockState(origin);
        boolean placedAny = false;
        if (originState.is(VerdantTags.Blocks.SUPPORTS_STRANGLER_VINES) && !originState.is(VerdantTags.Blocks.DOES_NOT_SUPPORT_STRANGLER_VINES)) {
            for (Direction offset : Direction.values()) {
                BlockPos neighbor = origin.relative(offset);
                BlockState neighborState = level.getBlockState(neighbor);
                if (neighborState.is(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES) && !neighborState.is(VerdantTags.Blocks.TENDRILS)) {
                    BlockState vineState = getStateForPlacement(level, neighbor);
                    if (vineState != null) {
                        placedAny |= level.setBlock(neighbor, vineState, Block.UPDATE_ALL);
                    }
                }
            }
        }


        return placedAny;
    }

    // Places a Verdant Vine at that block.
    public BlockState getStateForPlacement(WorldGenLevel level, BlockPos pos) {
        // Store the previous block there.
        BlockState replaced = level.getBlockState(pos);
        // Place the vine block there. Leafy if it is replacing leaves.
        BlockState placed = replaced.is(BlockTags.LEAVES)
                ? BlockRegistry.LEAFY_STRANGLER_VINE.get().defaultBlockState()
                : BlockRegistry.STRANGLER_VINE.get().defaultBlockState();

        // Find every direction it can grow there.
        boolean canGrowToAnyFace = false;
        for (Direction d : Direction.values()) {
            // Place it there.
            if (canGrowToFace(level, pos, d)) {
                placed = placed.setValue(StranglerVineBlock.PROPERTY_FOR_FACE.get(d), 1);
                canGrowToAnyFace = true;
            }
        }
        // Water-log if possible
        placed = placed.setValue(BlockStateProperties.WATERLOGGED, replaced.getFluidState().is(Fluids.WATER));

        // Update the block.
        return canGrowToAnyFace ? placed : null;
    }
}

