package com.startraveler.verdant.data;

import com.startraveler.verdant.Constants;
import com.startraveler.verdant.client.sprites.MultiStackingSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VerdantSpriteSourceProvider extends SpriteSourceProvider {
    public VerdantSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Constants.MOD_ID);
    }


    @Override
    protected void gather() {
        // Add textures to the vanilla blocks atlas (e.g., for custom/unreferenced sprites)
        atlas(AtlasIds.BLOCKS).addSource(new MultiStackingSource(
                List.of(
                        Constants.id("block/boom_box/bg"),
                        Constants.id("block/boom_box/0"),
                        Constants.id("block/boom_box/1"),
                        Constants.id("block/boom_box/2")
                ), Constants.id("block/boom_box_front")
        ));
    }
}
