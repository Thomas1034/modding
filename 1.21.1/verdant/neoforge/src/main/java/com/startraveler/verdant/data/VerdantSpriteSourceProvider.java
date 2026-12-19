package com.startraveler.verdant.data;

import com.startraveler.verdant.Constants;
import com.startraveler.verdant.client.sprites.CartesianStackingSource;
import com.startraveler.verdant.client.sprites.MultiStackingSource;
import com.startraveler.verdant.registry.BlockRegistry;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VerdantSpriteSourceProvider extends SpriteSourceProvider {
    public VerdantSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Constants.MOD_ID);
    }


    public static List<List<Identifier>> formCartesian(Block base, List<Identifier> layers) {
        List<List<Identifier>> layerOptions = new ArrayList<>();
        layerOptions.add(List.of(TextureMapping.getBlockTexture(base).sprite()));
        Collections.addAll(layerOptions, layers);
        return layerOptions;
    }


    @Override
    protected void gather() {
        // Add textures to the vanilla blocks atlas (e.g., for custom/unreferenced sprites)
        this.atlas(AtlasIds.BLOCKS)
                .addSource(new MultiStackingSource(
                        List.of(
                                Constants.id("block/boom_box/bg"),
                                Constants.id("block/boom_box/0"),
                                Constants.id("block/boom_box/1"),
                                Constants.id("block/boom_box/2")
                        ), Constants.id("block/boom_box_front")
                ))
                .addSource(new MultiStackingSource(
                        List.of(
                                Constants.id("block/test_clock/bg"),
                                Constants.id("block/test_clock/0"),
                                Constants.id("block/test_clock/1"),
                                Constants.id("block/test_clock/2")
                        ), Constants.id("block/test_clock_front")
                ))
                .addSource(new MultiStackingSource(
                        List.of(
                                Constants.id("block/test_clock/top"),
                                Constants.id("block/test_clock/screen1"),
                                Constants.id("block/test_clock/screen2"),
                                Constants.id("block/test_clock/screenpt"),
                                Constants.id("block/test_clock/screen3")
                        ), Constants.id("block/test_clock_top")
                ))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        VerdantModelProvider.VERDANT_GROUND_OVERLAYS
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.MUD,
                        VerdantModelProvider.VERDANT_GROUND_OVERLAYS
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.CLAY,
                        VerdantModelProvider.VERDANT_GROUND_OVERLAYS
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        VerdantModelProvider.VERDANT_GROUND_OVERLAYS
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        List.of(Constants.id("block/coal_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        List.of(Constants.id("block/copper_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        List.of(Constants.id("block/iron_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        List.of(Constants.id("block/gold_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        List.of(Constants.id("block/lapis_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        List.of(Constants.id("block/redstone_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        List.of(Constants.id("block/emerald_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        Blocks.DIRT,
                        List.of(Constants.id("block/diamond_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        List.of(Constants.id("block/coal_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        List.of(Constants.id("block/copper_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        List.of(Constants.id("block/iron_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        List.of(Constants.id("block/gold_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        List.of(Constants.id("block/lapis_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        List.of(Constants.id("block/redstone_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        List.of(Constants.id("block/emerald_ore_overlay"))
                )))
                .addSource(new CartesianStackingSource(formCartesian(
                        BlockRegistry.GRUS.get(),
                        List.of(Constants.id("block/diamond_ore_overlay"))
                )));
    }
}
