package com.startraveler.verdant.client.sprites;


import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.startraveler.verdant.Constants;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Set;

// Original inspiration:
// https://gist.github.com/XFactHD/a71db37362b78f4f8af0fad0672e2cbb
// Warning: rough draft. Be careful to avoid splinters.
public record CartesianStackingSource(List<List<Identifier>> layers) implements SpriteSource {
    public static final MapCodec<CartesianStackingSource> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Identifier.CODEC.listOf().listOf().fieldOf("layers").forGetter(CartesianStackingSource::layers))
            .apply(inst, CartesianStackingSource::new));

    public static Identifier name(List<Identifier> layers) {
        Identifier identifier = Constants.id("cartesian");
        for (Identifier layer : layers) {
            identifier = identifier.withSuffix("_" + layer.toDebugFileName());
        }
        return identifier;
    }

    @Override
    public void run(@NonNull ResourceManager resourceManager, @NonNull Output output) {
        run(resourceManager, output, Set.of());
    }

    @Override
    public @NonNull MapCodec<CartesianStackingSource> codec() {
        return CODEC;
    }

    public void run(ResourceManager resourceManager, Output output, Set<MetadataSectionType<?>> additionalMetadata) {
        Lists.cartesianProduct(this.layers)
                .stream()
                .map(stack -> new MultiStackingSource(stack, name(stack)))
                .forEach(source -> source.run(resourceManager, output, additionalMetadata));
    }
}
