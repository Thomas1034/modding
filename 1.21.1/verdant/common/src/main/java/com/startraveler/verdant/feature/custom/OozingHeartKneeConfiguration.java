package com.startraveler.verdant.feature.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record OozingHeartKneeConfiguration(
        IntProvider maxHeight,
        IntProvider columnHeight,
        IntProvider maxDepth,
        IntProvider columnDepth,
        IntProvider balsamClumps,
        IntProvider width,
        IntProvider depth,
        IntProvider oozingHearts,
        IntProvider heartHeight,
        BlockState columnState,
        BlockState capState,
        BlockState heartState,
        BlockState clumpState,
        BlockPredicate canReplace
) implements FeatureConfiguration {
    public static final Codec<OozingHeartKneeConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            IntProviders.codec(2, Integer.MAX_VALUE).fieldOf("max_height").forGetter(OozingHeartKneeConfiguration::maxHeight),
            IntProviders.NON_NEGATIVE_CODEC.fieldOf("column_height").forGetter(OozingHeartKneeConfiguration::columnHeight),
            IntProviders.NON_NEGATIVE_CODEC.fieldOf("max_depth").forGetter(OozingHeartKneeConfiguration::maxDepth),
            IntProviders.NON_NEGATIVE_CODEC.fieldOf("column_depth").forGetter(OozingHeartKneeConfiguration::columnDepth),
            IntProviders.NON_NEGATIVE_CODEC.fieldOf("balsam_clumps").forGetter(OozingHeartKneeConfiguration::balsamClumps),
            IntProviders.POSITIVE_CODEC.fieldOf("width").forGetter(OozingHeartKneeConfiguration::width),
            IntProviders.POSITIVE_CODEC.fieldOf("depth").forGetter(OozingHeartKneeConfiguration::depth),
            IntProviders.POSITIVE_CODEC.fieldOf("oozing_hearts").forGetter(OozingHeartKneeConfiguration::oozingHearts),
            IntProviders.POSITIVE_CODEC.fieldOf("heart_height").forGetter(OozingHeartKneeConfiguration::heartHeight),
            BlockState.CODEC.fieldOf("column_state").forGetter(OozingHeartKneeConfiguration::columnState),
            BlockState.CODEC.fieldOf("cap_state").forGetter(OozingHeartKneeConfiguration::capState),
            BlockState.CODEC.fieldOf("heart_state").forGetter(OozingHeartKneeConfiguration::heartState),
            BlockState.CODEC.fieldOf("clump_state").forGetter(OozingHeartKneeConfiguration::clumpState),
            BlockPredicate.CODEC.fieldOf("can_replace").forGetter(OozingHeartKneeConfiguration::canReplace)
    ).apply(instance, OozingHeartKneeConfiguration::new));
}
