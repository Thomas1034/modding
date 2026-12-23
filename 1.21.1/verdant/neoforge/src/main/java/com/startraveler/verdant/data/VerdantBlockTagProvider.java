package com.startraveler.verdant.data;

import com.startraveler.rootbound.data.RootboundBlockTagProvider;
import com.startraveler.rootbound.woodset.WoodSet;
import com.startraveler.verdant.Constants;
import com.startraveler.verdant.registry.BlockRegistry;
import com.startraveler.verdant.registry.WoodSets;
import com.startraveler.verdant.util.CommonTags;
import com.startraveler.verdant.util.VerdantTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class VerdantBlockTagProvider extends RootboundBlockTagProvider {
    public VerdantBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, Set<WoodSet> woodSets) {
        super(output, lookupProvider, woodSets, Constants.MOD_ID);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        super.addTags(provider);

        // Mineables
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(
                BlockRegistry.LEAFY_STRANGLER_VINE.get(),
                BlockRegistry.STRANGLER_VINE.get(),
                BlockRegistry.WOODEN_SPIKES.get(),
                BlockRegistry.WOODEN_TRAP.get(),
                BlockRegistry.FISH_TRAP.get(),
                BlockRegistry.VERDANT_CONDUIT.get(),
                BlockRegistry.ROPE_LADDER.get(),
                BlockRegistry.OOZING_HEART.get(),
                BlockRegistry.IMBUED_HEARTWOOD_LOG.get()
        );
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(
                BlockRegistry.VERDANT_GRASS_DIRT.get(),
                BlockRegistry.VERDANT_ROOTED_DIRT.get(),
                BlockRegistry.VERDANT_ROOTED_MUD.get(),
                BlockRegistry.VERDANT_GRASS_MUD.get(),
                BlockRegistry.VERDANT_ROOTED_CLAY.get(),
                BlockRegistry.VERDANT_GRASS_CLAY.get(),
                BlockRegistry.VERDANT_ROOTED_GRUS.get(),
                BlockRegistry.VERDANT_GRASS_GRUS.get(),
                BlockRegistry.TOXIC_DIRT.get(),
                BlockRegistry.TOXIC_GRUS.get(),
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get(),
                BlockRegistry.DIRT_COAL_ORE.get(),
                BlockRegistry.DIRT_COPPER_ORE.get(),
                BlockRegistry.DIRT_DIAMOND_ORE.get(),
                BlockRegistry.DIRT_EMERALD_ORE.get(),
                BlockRegistry.DIRT_GOLD_ORE.get(),
                BlockRegistry.DIRT_IRON_ORE.get(),
                BlockRegistry.DIRT_LAPIS_ORE.get(),
                BlockRegistry.DIRT_REDSTONE_ORE.get(),
                BlockRegistry.EARTH_BRICKS.get(),
                BlockRegistry.CHISELED_EARTH_BRICKS.get(),
                BlockRegistry.EARTH_BRICK_STAIRS.get(),
                BlockRegistry.EARTH_BRICK_WALL.get(),
                BlockRegistry.EARTH_BRICK_SLAB.get(),
                BlockRegistry.CASSAVA_ROOTED_DIRT.get(),
                BlockRegistry.BITTER_CASSAVA_ROOTED_DIRT.get()
        );
        this.tag(BlockTags.MINEABLE_WITH_HOE).addTag(VerdantTags.Blocks.STRANGLER_LEAVES);
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(
                BlockRegistry.DEAD_MOSS_BLOCK.get(),
                BlockRegistry.DEAD_MOSS_CARPET.get(),
                BlockRegistry.POISON_IVY_BLOCK.get(),
                BlockRegistry.THORN_BUSH.get(),
                BlockRegistry.BUSH.get(),
                BlockRegistry.TALL_BUSH.get(),
                BlockRegistry.TALL_THORN_BUSH.get(),
                BlockRegistry.STRANGLER_TENDRIL.get(),
                BlockRegistry.STRANGLER_TENDRIL_PLANT.get(),
                BlockRegistry.POISON_IVY.get(),
                BlockRegistry.POISON_IVY_PLANT.get(),
                BlockRegistry.MANGO_LEAVES.get(),
                BlockRegistry.SNAPLEAF.get(),
                BlockRegistry.LARGE_ALOE.get(),
                BlockRegistry.SMALL_ALOE.get()
                // TODO
                // BlockRegistry.HUGE_ALOE.get()
        );

        this.tag(BlockTags.SWORD_EFFICIENT).addTag(VerdantTags.Blocks.STRANGLER_LEAVES);
        this.tag(BlockTags.SWORD_EFFICIENT).addTag(VerdantTags.Blocks.STRANGLER_VINES);
        this.tag(BlockTags.SWORD_EFFICIENT).add(
                BlockRegistry.BUSH.get(),
                BlockRegistry.TALL_BUSH.get(),
                BlockRegistry.THORN_BUSH.get(),
                BlockRegistry.TALL_THORN_BUSH.get(),
                BlockRegistry.STRANGLER_LEAVES.get(),
                BlockRegistry.THORNY_STRANGLER_LEAVES.get(),
                BlockRegistry.POISON_STRANGLER_LEAVES.get(),
                BlockRegistry.STRANGLER_TENDRIL.get(),
                BlockRegistry.STRANGLER_TENDRIL_PLANT.get(),
                BlockRegistry.POISON_IVY.get(),
                BlockRegistry.POISON_IVY_PLANT.get(),
                BlockRegistry.THORN_BUSH.get(),
                BlockRegistry.BUSH.get()
        );

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                BlockRegistry.COPPER_SPIKES.get(),
                BlockRegistry.IRON_SPIKES.get(),
                BlockRegistry.GOLDEN_SPIKES.get(),
                BlockRegistry.COPPER_TRAP.get(),
                BlockRegistry.IRON_TRAP.get(),
                BlockRegistry.GOLDEN_TRAP.get(),
                BlockRegistry.FUSED_GRAVEL.get(),
                BlockRegistry.FUSED_SCREE.get(),
                BlockRegistry.TERRACOTTA_BOMB_PILE.get(),
                BlockRegistry.METAL_BOMB_PILE.get()
        );

        this.tag(VerdantTags.Blocks.MINEABLE_WITH_MACHETE).addTag(BlockTags.MINEABLE_WITH_HOE);
        this.tag(VerdantTags.Blocks.MINEABLE_WITH_MACHETE).addTag(BlockTags.SWORD_INSTANTLY_MINES);
        this.tag(VerdantTags.Blocks.MINEABLE_WITH_MACHETE).addTag(BlockTags.SWORD_EFFICIENT);

        this.tag(VerdantTags.Blocks.CHARS).addTag(VerdantTags.Blocks.CHARS_CHARRED_LEAVES);
        this.tag(VerdantTags.Blocks.CHARS).addTag(VerdantTags.Blocks.CHARS_CHARRED_LOGS);
        this.tag(VerdantTags.Blocks.CHARS).addTag(VerdantTags.Blocks.CHARS_CHARRED_FRAME);
        this.tag(VerdantTags.Blocks.CHARS).addTag(VerdantTags.Blocks.CHARS_TOXIC_ASH);
        this.tag(VerdantTags.Blocks.CHARS).addTag(VerdantTags.Blocks.STRANGLER_VINES);
        this.tag(VerdantTags.Blocks.CHARS_CHARRED_LOGS)
                .addTags(WoodSets.STRANGLER.getLogs(), WoodSets.HEARTWOOD.getLogs());
        this.tag(VerdantTags.Blocks.CHARS_CHARRED_LEAVES).addTag(VerdantTags.Blocks.STRANGLER_LEAVES);
        this.tag(VerdantTags.Blocks.CHARS_CHARRED_FRAME)
                .add(BlockRegistry.FRAME_BLOCK.get(), BlockRegistry.PAPER_FRAME.get());
        this.tag(VerdantTags.Blocks.CHARS_TOXIC_ASH)
                .add(BlockRegistry.POISON_IVY_BLOCK.get(), BlockRegistry.PUTRID_FERTILIZER.get());

        this.tag(BlockTags.LEAVES).addTag(VerdantTags.Blocks.STRANGLER_LEAVES);

        // Mechanical.
        this.tag(BlockTags.CROPS).add(
                BlockRegistry.CASSAVA_CROP.get(),
                BlockRegistry.BITTER_CASSAVA_CROP.get(),
                BlockRegistry.COFFEE_CROP.get()
        );
        this.tag(BlockTags.DIRT).addTag(VerdantTags.Blocks.VERDANT_GROUND);
        this.tag(BlockTags.DIRT).add(
                BlockRegistry.CASSAVA_ROOTED_DIRT.get(),
                BlockRegistry.BITTER_CASSAVA_ROOTED_DIRT.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get(),
                BlockRegistry.DEAD_MOSS_BLOCK.get()
        );
        this.tag(BlockTags.AZALEA_ROOT_REPLACEABLE).add(
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.ANCIENT_CITY_REPLACEABLE).add(
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.BASE_STONE_OVERWORLD).add(
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.DEEPSLATE_ORE_REPLACEABLES).add(
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.OVERWORLD_CARVER_REPLACEABLES).add(
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.SCULK_REPLACEABLE).add(
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.SCULK_REPLACEABLE_WORLD_GEN).add(
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.STONE_ORE_REPLACEABLES).add(BlockRegistry.PACKED_GRAVEL.get());
        this.tag(BlockTags.MOSS_REPLACEABLE).add(
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.LUSH_GROUND_REPLACEABLE).add(
                BlockRegistry.PACKED_GRAVEL.get(),
                BlockRegistry.SCREE.get(),
                BlockRegistry.PACKED_SCREE.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(Tags.Blocks.GRAVELS).add(BlockRegistry.SCREE.get());
        this.tag(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT).add(
                BlockRegistry.VERDANT_ROOTED_DIRT.get(),
                BlockRegistry.VERDANT_GRASS_DIRT.get(),
                BlockRegistry.VERDANT_GRASS_MUD.get(),
                BlockRegistry.VERDANT_ROOTED_MUD.get(),
                BlockRegistry.VERDANT_GRASS_CLAY.get(),
                BlockRegistry.VERDANT_ROOTED_CLAY.get(),
                BlockRegistry.VERDANT_GRASS_GRUS.get(),
                BlockRegistry.VERDANT_ROOTED_GRUS.get(),
                BlockRegistry.TOXIC_DIRT.get(),
                BlockRegistry.TOXIC_GRUS.get(),
                BlockRegistry.STONY_GRUS.get(),
                BlockRegistry.GRUS.get()
        );
        this.tag(BlockTags.SUPPORTS_DRY_VEGETATION)
                .add(
                        BlockRegistry.TOXIC_DIRT.get(),
                        BlockRegistry.TOXIC_GRUS.get(),
                        BlockRegistry.DEAD_MOSS_BLOCK.get()
                );
        this.tag(BlockTags.SUPPORTS_DRY_VEGETATION).addTag(VerdantTags.Blocks.VERDANT_GROUND);

        this.tag(BlockTags.CLIMBABLE).add(
                BlockRegistry.STRANGLER_VINE.get(),
                BlockRegistry.STRANGLER_TENDRIL_PLANT.get(),
                BlockRegistry.STRANGLER_TENDRIL.get(),
                BlockRegistry.POISON_IVY.get(),
                BlockRegistry.POISON_IVY_PLANT.get(),
                BlockRegistry.ROPE.get(),
                BlockRegistry.TWISTED_ROPE.get(),
                BlockRegistry.ROPE_HOOK.get(),
                BlockRegistry.TWISTED_ROPE_HOOK.get(),
                BlockRegistry.ROPE_LADDER.get(),
                BlockRegistry.SAP_BLOCK.get()
        );

        this.tag(BlockTags.REPLACEABLE).add(BlockRegistry.POISON_IVY.get(), BlockRegistry.POISON_IVY_PLANT.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(
                BlockRegistry.WILD_CASSAVA.get(),
                BlockRegistry.WILD_UBE.get(),
                BlockRegistry.WILD_COFFEE.get(),
                BlockRegistry.POISON_IVY_PLANT.get(),
                BlockRegistry.STRANGLER_TENDRIL_PLANT.get(),
                BlockRegistry.STRANGLER_TENDRIL.get()
        );

        this.tag(VerdantTags.Blocks.REPLACEABLE_BY_BRAMBLE).addTags(
                BlockTags.REPLACEABLE,
                BlockTags.REPLACEABLE_BY_TREES,
                BlockTags.REPLACEABLE_BY_MUSHROOMS,
                BlockTags.MOSS_REPLACEABLE,
                BlockTags.LUSH_GROUND_REPLACEABLE,
                BlockTags.AZALEA_ROOT_REPLACEABLE,
                BlockTags.SCULK_REPLACEABLE
        );

        this.tag(BlockTags.SUPPORTS_BIG_DRIPLEAF).add(
                BlockRegistry.VERDANT_ROOTED_MUD.get(),
                BlockRegistry.VERDANT_GRASS_MUD.get(),
                BlockRegistry.VERDANT_ROOTED_CLAY.get(),
                BlockRegistry.VERDANT_GRASS_CLAY.get()
        );
        this.tag(BlockTags.SUPPORTS_SMALL_DRIPLEAF).add(
                BlockRegistry.VERDANT_ROOTED_MUD.get(),
                BlockRegistry.VERDANT_GRASS_MUD.get(),
                BlockRegistry.VERDANT_ROOTED_CLAY.get(),
                BlockRegistry.VERDANT_GRASS_CLAY.get()
        );

        this.tag(VerdantTags.Blocks.ROPES).add(BlockRegistry.ROPE.get(), BlockRegistry.TWISTED_ROPE.get());

        this.tag(VerdantTags.Blocks.ROPE_HOOKS)
                .add(Blocks.TRIPWIRE_HOOK, BlockRegistry.ROPE_HOOK.get(), BlockRegistry.TWISTED_ROPE_HOOK.get());
        this.tag(VerdantTags.Blocks.ROPES_EXTEND).addTag(VerdantTags.Blocks.ROPE_HOOKS);
        this.tag(VerdantTags.Blocks.ROPES_EXTEND).addTag(VerdantTags.Blocks.ROPES);

        this.tag(BlockTags.LOGS_THAT_BURN).add(BlockRegistry.ROTTEN_WOOD.get());


        this.tag(BlockTags.CANDLE_CAKES).add(
                BlockRegistry.CANDLE_UBE_CAKE.get(),
                BlockRegistry.WHITE_CANDLE_UBE_CAKE.get(),
                BlockRegistry.ORANGE_CANDLE_UBE_CAKE.get(),
                BlockRegistry.MAGENTA_CANDLE_UBE_CAKE.get(),
                BlockRegistry.LIGHT_BLUE_CANDLE_UBE_CAKE.get(),
                BlockRegistry.YELLOW_CANDLE_UBE_CAKE.get(),
                BlockRegistry.LIME_CANDLE_UBE_CAKE.get(),
                BlockRegistry.PINK_CANDLE_UBE_CAKE.get(),
                BlockRegistry.GRAY_CANDLE_UBE_CAKE.get(),
                BlockRegistry.LIGHT_GRAY_CANDLE_UBE_CAKE.get(),
                BlockRegistry.CYAN_CANDLE_UBE_CAKE.get(),
                BlockRegistry.PURPLE_CANDLE_UBE_CAKE.get(),
                BlockRegistry.BLUE_CANDLE_UBE_CAKE.get(),
                BlockRegistry.BROWN_CANDLE_UBE_CAKE.get(),
                BlockRegistry.GREEN_CANDLE_UBE_CAKE.get(),
                BlockRegistry.RED_CANDLE_UBE_CAKE.get(),
                BlockRegistry.BLACK_CANDLE_UBE_CAKE.get()
        );

        // All vine replacable blocks.
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(VerdantTags.Blocks.TENDRILS);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.REPLACEABLE);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.LEAVES);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.REPLACEABLE_BY_TREES);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.FLOWERS);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.SNOW);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.SIGNS);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.WOOL_CARPETS);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.STONE_BUTTONS);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.WOODEN_BUTTONS);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.STONE_PRESSURE_PLATES);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).addTag(BlockTags.WOODEN_PRESSURE_PLATES);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).add(Blocks.VINE);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).add(Blocks.CAVE_VINES);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).add(Blocks.CAVE_VINES_PLANT);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).add(Blocks.AIR);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).add(Blocks.CAVE_AIR);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).add(Blocks.VOID_AIR);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).add(Blocks.WATER);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES)
                .add(BlockRegistry.THORN_BUSH.get(), BlockRegistry.BUSH.get());
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).remove(BlockTags.FIRE);
        this.tag(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES).remove(VerdantTags.Blocks.STRANGLER_VINE_REPLACEABLES);

        this.tag(VerdantTags.Blocks.SUPPORTS_STRANGLER_VINES).addTag(BlockTags.LOGS);

        this.tag(VerdantTags.Blocks.SUPPORTS_SNAPLEAVES)
                .addTag(BlockTags.LOGS)
                .addTag(BlockTags.DIRT)
                .addTag(BlockTags.SUPPORTS_SMALL_DRIPLEAF)
                .addTag(BlockTags.AZALEA_GROWS_ON);

        // Leafy blocks
        this.tag(VerdantTags.Blocks.STRANGLER_LEAVES).add(
                BlockRegistry.WILTED_STRANGLER_LEAVES.get(),
                BlockRegistry.STRANGLER_LEAVES.get(),
                BlockRegistry.THORNY_STRANGLER_LEAVES.get(),
                BlockRegistry.POISON_STRANGLER_LEAVES.get(),
                BlockRegistry.LEAFY_STRANGLER_VINE.get()
        );
        this.tag(BlockTags.LEAVES).addTag(VerdantTags.Blocks.STRANGLER_LEAVES);
        this.tag(BlockTags.LEAVES).add(BlockRegistry.MANGO_LEAVES.get());

        // Vines
        this.tag(VerdantTags.Blocks.STRANGLER_VINES)
                .add(BlockRegistry.STRANGLER_VINE.get(), BlockRegistry.LEAFY_STRANGLER_VINE.get());


        // Rotten wood
        this.tag(VerdantTags.Blocks.ROTTEN_WOOD).add(BlockRegistry.ROTTEN_WOOD.get());

        // Natural heartwood logs
        this.tag(VerdantTags.Blocks.NATURAL_HEARTWOOD_LOGS).add(BlockRegistry.IMBUED_HEARTWOOD_LOG.get());
        this.tag(VerdantTags.Blocks.NATURAL_HEARTWOOD_LOGS).addTag(WoodSets.HEARTWOOD.getLogs());

        // Terrain altering features
        this.tag(VerdantTags.Blocks.TERRAIN_ALTERING_FEATURES_AFFECT).addTag(BlockTags.BASE_STONE_OVERWORLD);
        this.tag(VerdantTags.Blocks.TERRAIN_ALTERING_FEATURES_AFFECT).addTag(BlockTags.REPLACEABLE_BY_TREES);
        this.tag(VerdantTags.Blocks.TERRAIN_ALTERING_FEATURES_AFFECT).addTag(BlockTags.MOSS_REPLACEABLE);
        this.tag(VerdantTags.Blocks.TERRAIN_ALTERING_FEATURES_AFFECT).addTag(BlockTags.AIR);
        this.tag(VerdantTags.Blocks.TERRAIN_ALTERING_FEATURES_AFFECT).addTag(BlockTags.LOGS_THAT_BURN);
        this.tag(VerdantTags.Blocks.TERRAIN_ALTERING_FEATURES_AFFECT).addTag(BlockTags.REPLACEABLE);
        this.tag(VerdantTags.Blocks.TERRAIN_ALTERING_FEATURES_AFFECT).addTag(BlockTags.DIRT);
        this.tag(VerdantTags.Blocks.TERRAIN_ALTERING_FEATURES_AFFECT).addTag(VerdantTags.Blocks.VERDANT_GROUND);

        // Tendril-like blocks
        this.tag(VerdantTags.Blocks.TENDRILS).add(
                BlockRegistry.STRANGLER_TENDRIL.get(),
                BlockRegistry.STRANGLER_TENDRIL_PLANT.get(),
                BlockRegistry.POISON_IVY.get(),
                BlockRegistry.POISON_IVY_PLANT.get(),
                Blocks.VINE,
                Blocks.CAVE_VINES,
                Blocks.CAVE_VINES_PLANT
        );

        // Verdant ground
        this.tag(VerdantTags.Blocks.VERDANT_GROUND).add(
                BlockRegistry.VERDANT_GRASS_DIRT.get(),
                BlockRegistry.VERDANT_ROOTED_DIRT.get(),
                BlockRegistry.VERDANT_ROOTED_MUD.get(),
                BlockRegistry.VERDANT_GRASS_MUD.get(),
                BlockRegistry.VERDANT_ROOTED_CLAY.get(),
                BlockRegistry.VERDANT_GRASS_CLAY.get(),
                BlockRegistry.VERDANT_ROOTED_GRUS.get(),
                BlockRegistry.VERDANT_GRASS_GRUS.get()
        );


        // Verdant logs
        this.tag(VerdantTags.Blocks.SUSTAINS_STRANGLER_LEAVES).addTag(BlockTags.LOGS_THAT_BURN);
        this.tag(VerdantTags.Blocks.SUSTAINS_STRANGLER_LEAVES).addTag(VerdantTags.Blocks.STRANGLER_VINES);

        // Flowers
        this.tag(BlockTags.SMALL_FLOWERS).add(
                BlockRegistry.BLEEDING_HEART.get(),
                BlockRegistry.BLUEWEED.get(),
                BlockRegistry.RUE.get(),
                BlockRegistry.WILD_COFFEE.get(),
                BlockRegistry.TIGER_LILY.get(),
                BlockRegistry.WILD_CASSAVA.get()
        );

        this.tag(BlockTags.SAPLINGS).add(BlockRegistry.MANGO_SAPLING.get());

        this.tag(BlockTags.BEE_ATTRACTIVE).add(
                BlockRegistry.BLEEDING_HEART.get(),
                BlockRegistry.BLUEWEED.get(),
                BlockRegistry.RUE.get(),
                BlockRegistry.WILD_COFFEE.get(),
                BlockRegistry.TIGER_LILY.get(),
                BlockRegistry.WILD_CASSAVA.get()
        );
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_BLEEDING_HEART.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_BLUEWEED.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_WILD_COFFEE.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_COFFEE_CROP.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_THORN_BUSH.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_BUSH.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_TIGER_LILY.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_RUE.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_WILD_CASSAVA.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_WILD_UBE.get());
        this.tag(BlockTags.FLOWER_POTS).add(BlockRegistry.POTTED_MANGO_SAPLING.get());


        // REMOVE vines from tree replaceables.
        this.tag(BlockTags.REPLACEABLE_BY_TREES).remove(VerdantTags.Blocks.STRANGLER_VINES);
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.STINKING_BLOSSOM.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.BLASTING_BLOSSOM.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.TALL_BUSH.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.TALL_THORN_BUSH.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.BUSH.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.THORN_BUSH.get());

        // Intangibility
        this.tag(VerdantTags.Blocks.BLOCKS_INTANGIBLE)
                .add(Blocks.BEDROCK, Blocks.NETHER_PORTAL, Blocks.BARRIER, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN);

        this.tag(BlockTags.LOGS).add(BlockRegistry.IMBUED_HEARTWOOD_LOG.get());
        this.tag(BlockTags.LOGS_THAT_BURN).add(BlockRegistry.IMBUED_HEARTWOOD_LOG.get());

        this.tag(BlockTags.CROPS).add(
                BlockRegistry.SMALL_ALOE.get(),
                BlockRegistry.LARGE_ALOE.get(),
                // TODO
                // BlockRegistry.HUGE_ALOE.get(),
                BlockRegistry.UBE_CROP.get(),
                BlockRegistry.CASSAVA_CROP.get(),
                BlockRegistry.BITTER_CASSAVA_CROP.get(),
                BlockRegistry.BLASTING_BLOSSOM.get(),
                BlockRegistry.COFFEE_CROP.get()
        );
        this.tag(BlockTags.BEE_GROWABLES).add(
                BlockRegistry.SMALL_ALOE.get(),
                BlockRegistry.LARGE_ALOE.get(),
                // TODO
                // BlockRegistry.HUGE_ALOE.get(),
                BlockRegistry.UBE_CROP.get(),
                BlockRegistry.CASSAVA_CROP.get(),
                BlockRegistry.BITTER_CASSAVA_CROP.get(),
                BlockRegistry.COFFEE_CROP.get()
        );


        this.tag(VerdantTags.Blocks.BLOCKS_ASH_SPREAD).add(
                Blocks.BEDROCK,
                Blocks.NETHER_PORTAL,
                Blocks.BARRIER,
                Blocks.OBSIDIAN,
                Blocks.CRYING_OBSIDIAN,
                Blocks.SPONGE,
                Blocks.WET_SPONGE,
                Blocks.AMETHYST_BLOCK,
                Blocks.BUDDING_AMETHYST
        );

        this.tag(VerdantTags.Blocks.ALLOWS_ASH_SPREAD).add(
                Blocks.WATER,
                BlockRegistry.DEAD_MOSS_CARPET.get(),
                BlockRegistry.DEAD_MOSS_BLOCK.get(),
                BlockRegistry.TOXIC_DIRT.get(),
                BlockRegistry.TOXIC_GRUS.get(),
                BlockRegistry.TOXIC_ASH_BLOCK.get()
        );
        this.tag(VerdantTags.Blocks.ALLOWS_ASH_SPREAD).addTags(WoodSets.DEAD.getLogs(), WoodSets.CHARRED.getLogs());
        this.tag(VerdantTags.Blocks.ALLOWS_ASH_SPREAD).addTag(BlockTags.MOSS_REPLACEABLE);
        this.tag(VerdantTags.Blocks.ALLOWS_ASH_SPREAD).addTag(BlockTags.LUSH_GROUND_REPLACEABLE);
        this.tag(VerdantTags.Blocks.ALLOWS_ASH_SPREAD).addTag(BlockTags.SUPPORTS_BAMBOO);

        // Logs that don't support strangler vines
        this.tag(VerdantTags.Blocks.DOES_NOT_SUPPORT_STRANGLER_VINES)
                .addTags(WoodSets.DEAD.getLogs(), WoodSets.CHARRED.getLogs());
        this.tag(VerdantTags.Blocks.DOES_NOT_SUPPORT_STRANGLER_VINES).addTag(WoodSets.MANGO.getLogs());
        this.tag(VerdantTags.Blocks.DOES_NOT_SUPPORT_STRANGLER_VINES).addTag(WoodSets.HEARTWOOD.getLogs());


        this.tag(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)
                .add(BlockRegistry.DEAD_MOSS_CARPET.get(), BlockRegistry.VERDANT_RESIN_CLUMP.get());
        //
        this.tag(BlockTags.WALLS)
                .add(BlockRegistry.EARTH_BRICK_WALL.get(), BlockRegistry.VERDANT_RESIN_BRICK_WALL.get());
        this.tag(BlockTags.STAIRS)
                .add(BlockRegistry.EARTH_BRICK_STAIRS.get(), BlockRegistry.VERDANT_RESIN_BRICK_STAIRS.get());
        this.tag(BlockTags.SLABS)
                .add(BlockRegistry.EARTH_BRICK_SLAB.get(), BlockRegistry.VERDANT_RESIN_BRICK_SLAB.get());
        this.tag(BlockTags.SUPPORTS_DRY_VEGETATION).add(
                BlockRegistry.EARTH_BRICK_WALL.get(),
                BlockRegistry.EARTH_BRICK_SLAB.get(),
                BlockRegistry.EARTH_BRICK_STAIRS.get(),
                BlockRegistry.EARTH_BRICKS.get(),
                BlockRegistry.CHISELED_EARTH_BRICKS.get()
        );

        // Resins
        this.tag(VerdantTags.Blocks.VERDANT_RESIN_BLOCKS).add(
                BlockRegistry.VERDANT_RESIN_BRICK_WALL.get(),
                BlockRegistry.VERDANT_RESIN_BRICK_STAIRS.get(),
                BlockRegistry.VERDANT_RESIN_BRICK_SLAB.get(),
                BlockRegistry.VERDANT_RESIN_BRICKS.get(),
                BlockRegistry.CHISELED_VERDANT_RESIN_BRICKS.get(),
                BlockRegistry.VERDANT_RESIN_BLOCK.get(),
                BlockRegistry.BALSAM_BLOCK.get()
        );


        this.tag(VerdantTags.Blocks.SAP_FIRE_BASE_BLOCKS).addTag(VerdantTags.Blocks.VERDANT_RESIN_BLOCKS);
        this.tag(BlockTags.INFINIBURN_OVERWORLD).addTag(VerdantTags.Blocks.VERDANT_RESIN_BLOCKS);
        this.tag(BlockTags.INFINIBURN_NETHER).addTag(VerdantTags.Blocks.VERDANT_RESIN_BLOCKS);
        this.tag(BlockTags.INFINIBURN_END).addTag(VerdantTags.Blocks.VERDANT_RESIN_BLOCKS);

        this.tag(BlockTags.INCORRECT_FOR_STONE_TOOL)
                .add(BlockRegistry.SNAPLEAF.get(), BlockRegistry.LARGE_ALOE.get(), BlockRegistry.SMALL_ALOE.get());//,
        // TODO
        // BlockRegistry.HUGE_ALOE.get();

        this.tag(VerdantTags.Blocks.SUSTAINS_OOZE_FISSURE).addTag(WoodSets.HEARTWOOD.getLogs());

        this.tag(VerdantTags.Blocks.CAN_SPAWN_BUGS_WHEN_BROKEN)
                .addTags(BlockTags.EDIBLE_FOR_SHEEP)
                .add(
                        BlockRegistry.BUSH.get(),
                        BlockRegistry.TALL_BUSH.get(),
                        BlockRegistry.THORN_BUSH.get(),
                        BlockRegistry.TALL_THORN_BUSH.get()
                );
        this.tag(VerdantTags.Blocks.BUGS_CAN_SPAWN_ABOVE).addTags(VerdantTags.Blocks.VERDANT_GROUND);
        this.tag(VerdantTags.Blocks.RESTRAINS_FOR_SPIDERS).add(Blocks.SOUL_SAND, Blocks.COBWEB);
        addDirtOres();
        addGrusOres();
        setupToolTiers();
    }

    private void addDirtOres() {
        this.tag(Tags.Blocks.ORES).addOptionalTag(CommonTags.Blocks.ORES_IN_GROUND_DIRT);
        this.tag(CommonTags.Blocks.ORES_IN_GROUND_DIRT).add(
                BlockRegistry.DIRT_COAL_ORE.get(),
                BlockRegistry.DIRT_COPPER_ORE.get(),
                BlockRegistry.DIRT_DIAMOND_ORE.get(),
                BlockRegistry.DIRT_EMERALD_ORE.get(),
                BlockRegistry.DIRT_GOLD_ORE.get(),
                BlockRegistry.DIRT_IRON_ORE.get(),
                BlockRegistry.DIRT_LAPIS_ORE.get(),
                BlockRegistry.DIRT_REDSTONE_ORE.get()
        );
        this.tag(Tags.Blocks.ORES_COAL).add(BlockRegistry.DIRT_COAL_ORE.get());
        this.tag(Tags.Blocks.ORES_COPPER).add(BlockRegistry.DIRT_COPPER_ORE.get());
        this.tag(Tags.Blocks.ORES_DIAMOND).add(BlockRegistry.DIRT_DIAMOND_ORE.get());
        this.tag(Tags.Blocks.ORES_EMERALD).add(BlockRegistry.DIRT_EMERALD_ORE.get());
        this.tag(Tags.Blocks.ORES_GOLD).add(BlockRegistry.DIRT_GOLD_ORE.get());
        this.tag(Tags.Blocks.ORES_IRON).add(BlockRegistry.DIRT_IRON_ORE.get());
        this.tag(Tags.Blocks.ORES_LAPIS).add(BlockRegistry.DIRT_LAPIS_ORE.get());
        this.tag(Tags.Blocks.ORES_REDSTONE).add(BlockRegistry.DIRT_REDSTONE_ORE.get());
        this.tag(CommonTags.Blocks.ORE_BEARING_GROUND_DIRT).add(Blocks.DIRT);
    }

    private void addGrusOres() {

        this.tag(Tags.Blocks.ORES).addOptionalTag(CommonTags.Blocks.ORES_IN_GROUND_GRUS);
        this.tag(CommonTags.Blocks.ORES_IN_GROUND_GRUS).add(
                BlockRegistry.GRUS_COAL_ORE.get(),
                BlockRegistry.GRUS_COPPER_ORE.get(),
                BlockRegistry.GRUS_DIAMOND_ORE.get(),
                BlockRegistry.GRUS_EMERALD_ORE.get(),
                BlockRegistry.GRUS_GOLD_ORE.get(),
                BlockRegistry.GRUS_IRON_ORE.get(),
                BlockRegistry.GRUS_LAPIS_ORE.get(),
                BlockRegistry.GRUS_REDSTONE_ORE.get()
        );
        this.tag(Tags.Blocks.ORES_COAL).add(BlockRegistry.GRUS_COAL_ORE.get());
        this.tag(Tags.Blocks.ORES_COPPER).add(BlockRegistry.GRUS_COPPER_ORE.get());
        this.tag(Tags.Blocks.ORES_DIAMOND).add(BlockRegistry.GRUS_DIAMOND_ORE.get());
        this.tag(Tags.Blocks.ORES_EMERALD).add(BlockRegistry.GRUS_EMERALD_ORE.get());
        this.tag(Tags.Blocks.ORES_GOLD).add(BlockRegistry.GRUS_GOLD_ORE.get());
        this.tag(Tags.Blocks.ORES_IRON).add(BlockRegistry.GRUS_IRON_ORE.get());
        this.tag(Tags.Blocks.ORES_LAPIS).add(BlockRegistry.GRUS_LAPIS_ORE.get());
        this.tag(Tags.Blocks.ORES_REDSTONE).add(BlockRegistry.GRUS_REDSTONE_ORE.get());
        this.tag(CommonTags.Blocks.ORE_BEARING_GROUND_GRUS).add(BlockRegistry.GRUS.get());
    }

    private void setupToolTiers() {
        this.tag(VerdantTags.Blocks.INCORRECT_FOR_HEARTWOOD_TOOL)
                .addTag(VerdantTags.Blocks.INCORRECT_FOR_THORNY_HEARTWOOD_TOOL);
        this.tag(VerdantTags.Blocks.INCORRECT_FOR_HEARTWOOD_TOOL)
                .addTag(VerdantTags.Blocks.INCORRECT_FOR_IMBUED_HEARTWOOD_TOOL);
        this.tag(VerdantTags.Blocks.INCORRECT_FOR_IMBUED_HEARTWOOD_TOOL).addTag(BlockTags.INCORRECT_FOR_IRON_TOOL);
        this.tag(VerdantTags.Blocks.INCORRECT_FOR_THORNY_HEARTWOOD_TOOL).addTag(BlockTags.INCORRECT_FOR_IRON_TOOL);
    }

}
