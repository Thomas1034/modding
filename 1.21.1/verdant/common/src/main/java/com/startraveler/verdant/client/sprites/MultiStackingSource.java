package com.startraveler.verdant.client.sprites;


import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.startraveler.verdant.Constants;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.sources.LazyLoadedImage;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.ARGB;
import org.apache.commons.lang3.function.Failable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

// Original inspiration:
// https://gist.github.com/XFactHD/a71db37362b78f4f8af0fad0672e2cbb
// Warning: rough draft. Be careful to avoid splinters.
public record MultiStackingSource(List<Identifier> layers, Identifier sprite) implements SpriteSource {
    public static final MapCodec<MultiStackingSource> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Identifier.CODEC.listOf()
                    .fieldOf("layers")
                    .forGetter(MultiStackingSource::layers),
            Identifier.CODEC.fieldOf("sprite").forGetter(MultiStackingSource::sprite)
    ).apply(inst, MultiStackingSource::new));

    @Override
    public void run(@NonNull ResourceManager resourceManager, SpriteSource.@NonNull Output output) {
        run(resourceManager, output, Set.of());
    }

    @Override
    public @NonNull MapCodec<MultiStackingSource> codec() {
        return CODEC;
    }

    public void run(ResourceManager resourceManager, SpriteSource.Output output, Set<MetadataSectionType<?>> additionalMetadata) {
        Stream<Identifier> layerFiles = this.layers.stream().map(TEXTURE_ID_CONVERTER::idToFile);
        List<StackingLoaderLayer> layerResources = layerFiles.mapMulti((Identifier id, Consumer<StackingLoaderLayer> out) -> {
            Optional<Resource> optional = resourceManager.getResource(id);
            if (optional.isPresent()) {
                Resource resource = optional.get();
                LazyLoadedImage image = new LazyLoadedImage(id, resource, 1);
                out.accept(new StackingLoaderLayer(resource, image));
            } else {
                Constants.LOG.error("Missing layer texture {} for stacked texture {}", this.sprite, id);
            }
        }).toList();

        output.add(this.sprite, new StackingLoader(layerResources, this.sprite, additionalMetadata));
    }

    private record StackingLoaderLayer(Resource resource, LazyLoadedImage image) {
    }

    private record AnimationState(int duration,
            int[] frameIndices,
            int time,
            int[] frameStartTimes,
            int[] frameEndTimes) {
    }

    public record ResolvedAnimationFrame(int index, int time) {
    }

    private record StackingLoader(List<StackingLoaderLayer> layers,
            Identifier sprite,
            Set<MetadataSectionType<?>> additionalMetadata) implements DiscardableLoader {

        public static AnimationState[] resolveConcurrentAnimationsIntoStates(@NonNull ResolvedAnimationFrame @NonNull [] @NonNull [] frames) {
            List<AnimationState> states = new ArrayList<>();
            int[] animationState = new int[frames.length];
            int[] frameIndices = new int[frames.length];
            Arrays.fill(frameIndices, -1);
            int[] frameStartTimes = new int[frames.length];
            Arrays.fill(frameStartTimes, -1);
            int[] frameEndTimes = new int[frames.length];
            Arrays.fill(frameEndTimes, -1);
            int[] frameTime = new int[frames.length];
            int t = 0;
            while (true) {
                boolean rolledOverAll = true;
                boolean updatedAny = false;
                int nextTime = Integer.MAX_VALUE;
                for (int i = 0; i < frames.length; i++) {
                    // Skip single-frame animations once they're initialized.
                    if (frames[i].length == 1 && frameIndices[i] == 0) {
                        continue;

                    }
                    if (t == frameTime[i]) {
                        frameIndices[i]++;
                        if (frameIndices[i] >= frames[i].length) {
                            frameIndices[i] = 0;
                        } else {
                            rolledOverAll = false;
                        }
                        ResolvedAnimationFrame frame = frames[i][frameIndices[i]];
                        updatedAny = true;
                        if (frames[i].length == 1) {
                            frameTime[i] = Integer.MAX_VALUE;
                        } else {
                            frameTime[i] += frame.time;
                        }
                        animationState[i] = frame.index;
                        frameStartTimes[i] = t;
                        frameEndTimes[i] = frameTime[i];
                    } else {
                        rolledOverAll = false;
                    }
                    nextTime = Math.min(nextTime, frameTime[i]);
                }
                if (rolledOverAll) {
                    break;
                }
                if (updatedAny) {
                    states.add(new AnimationState(
                            nextTime - t,
                            animationState.clone(),
                            t,
                            frameStartTimes.clone(),
                            frameEndTimes.clone()
                    ));
                }

                t = nextTime;
                // If they're all single-frame, we can just break now.
                if (t == Integer.MAX_VALUE) {
                    break;
                }

            }
            return states.toArray(AnimationState[]::new);
        }

        public static ResolvedAnimationFrame[][] resolveAnimationFrames(FrameSize frameSize, List<StackingLoaderLayer> layers, List<Optional<AnimationMetadataSection>> animationMetadata) throws
                IOException {
            int numLayers = animationMetadata.size();
            ResolvedAnimationFrame[][] framesByLayer = new ResolvedAnimationFrame[numLayers][];
            for (int layer = 0; layer < numLayers; layer++) {
                Optional<AnimationMetadataSection> optionalAnimation = animationMetadata.get(layer);
                if (optionalAnimation.isPresent()) {
                    AnimationMetadataSection animation = optionalAnimation.get();
                    Optional<List<AnimationFrame>> maybeFrames = animation.frames();
                    if (maybeFrames.isPresent()) {
                        framesByLayer[layer] = maybeFrames.get()
                                .stream()
                                .map(af -> new ResolvedAnimationFrame(
                                        af.index(),
                                        af.timeOr(animation.defaultFrameTime())
                                ))
                                .toList()
                                .toArray(ResolvedAnimationFrame[]::new);
                    } else {
                        NativeImage image =  layers.get(layer).image.get();
                        int columns = image.getWidth() / frameSize.width();
                        int rows = image.getHeight() / frameSize.height();
                        int numFrames = columns * rows;
                        framesByLayer[layer] = IntStream.range(0, numFrames)
                                .mapToObj(i -> new ResolvedAnimationFrame(i, animation.defaultFrameTime()))
                                .toArray(ResolvedAnimationFrame[]::new);
                    }
                } else {
                    framesByLayer[layer] = new ResolvedAnimationFrame[]{new ResolvedAnimationFrame(0, 1)};
                }
            }
            return framesByLayer;
        }

        public static Pair<@NonNull Boolean, FrameSize> checkAnimationCompatibility(List<StackingLoaderLayer> layers, List<Optional<AnimationMetadataSection>> animationMetadata) throws
                IOException {
            int numLayers = animationMetadata.size();

            // Validate the layers.
            Set<FrameSize> frameSizes = new HashSet<>();
            Set<Boolean> interpolations = new HashSet<>();
            for (int i = 0; i < numLayers; i++) {

                StackingLoaderLayer layer = layers.get(i);
                NativeImage image = layer.image().get();
                Optional<AnimationMetadataSection> optionalAnimationMetadataSection = animationMetadata.get(i);
                if (optionalAnimationMetadataSection.isPresent()) {
                    AnimationMetadataSection animationMetadataSection = optionalAnimationMetadataSection.get();

                    interpolations.add(animationMetadataSection.interpolatedFrames());
                    frameSizes.add(animationMetadataSection.calculateFrameSize(image.getWidth(), image.getHeight()));
                } else {
                    frameSizes.add(new FrameSize(image.getWidth(), image.getHeight()));
                }

                if (frameSizes.size() > 1) {
                    throw new IllegalArgumentException("All frames must have identical size.");
                }

                if (interpolations.size() > 1) {
                    throw new IllegalArgumentException("All frames must be either interpolated or not.");
                }
            }
            if (frameSizes.isEmpty()) {
                throw new IllegalArgumentException("At least one frame must be present.");
            }
            FrameSize frameSize = frameSizes.iterator().next();
            boolean interpolate = !interpolations.isEmpty() && interpolations.iterator().next();
            return Pair.of(interpolate, frameSize);
        }

        @Override
        public @Nullable SpriteContents get(@NonNull SpriteResourceLoader loader) {
            try {
                int numLayers = this.layers.size();
                List<Optional<AnimationMetadataSection>> optionalAnimationMetadata = this.layers.stream()
                        .map(StackingLoaderLayer::resource)
                        .map(Failable.asFunction(Resource::metadata))
                        .map(m -> m.getSection(AnimationMetadataSection.TYPE))
                        .toList();

                // Validate the layers.
                Pair<@NonNull Boolean, FrameSize> verifiedCompatibility = StackingLoader.checkAnimationCompatibility(this.layers,
                        optionalAnimationMetadata
                );
                FrameSize frameSize = verifiedCompatibility.getSecond();
                boolean interpolate = verifiedCompatibility.getFirst();

                ResolvedAnimationFrame[][] framesByLayer = StackingLoader.resolveAnimationFrames(
                        frameSize,
                        this.layers,
                        optionalAnimationMetadata
                );
                AnimationState[] newAnimationStates = StackingLoader.resolveConcurrentAnimationsIntoStates(framesByLayer);

                int numFrames = newAnimationStates.length;

                int frameWidth = frameSize.width();
                int frameHeight = frameSize.height();
                NativeImage resultImage = new NativeImage(frameWidth, frameHeight * numFrames, false);
                NativeImage[] layers = this.layers.stream()
                        .map(StackingLoaderLayer::image)
                        .map(Failable.asFunction(LazyLoadedImage::get))
                        .toArray(NativeImage[]::new);

                // Do the actual merging of images. Surprisingly simple?
                for (int finalImageIndex = 0; finalImageIndex < numFrames; finalImageIndex++) {
                    for (int y = 0; y < frameHeight; y++) {
                        for (int x = 0; x < frameWidth; x++) {
                            AnimationState state = newAnimationStates[finalImageIndex];
                            AnimationState nextState = newAnimationStates[(finalImageIndex + 1) % numFrames];
                            int stackedColor = 0;
                            for (int z = 0; z < numLayers; z++) {
                                int layerFrameIndex = state.frameIndices[z];
                                int layerNextFrameIndex = nextState.frameIndices[z];
                                float interpolationValue = interpolate ? ((float) (state.time - state.frameStartTimes[z])) / ((float) (state.frameEndTimes[z] - state.frameStartTimes[z])) : 0;
                                NativeImage layerImage = layers[z];
                                int columns = layerImage.getWidth() / frameSize.width();

                                int frameX = (layerFrameIndex % columns) * frameWidth;
                                int frameY = (layerFrameIndex / columns) * frameHeight;
                                int nextFrameX = (layerNextFrameIndex % columns) * frameWidth;
                                int nextFrameY = (layerNextFrameIndex / columns) * frameHeight;

                                stackedColor = ARGB.alphaBlend(
                                        stackedColor, ARGB.addRgb(
                                                ARGB.scaleRGB(
                                                        layerImage.getPixel(frameX + x, frameY + y),
                                                        1 - interpolationValue
                                                ), ARGB.scaleRGB(
                                                        layerImage.getPixel(nextFrameX + x, nextFrameY + y),
                                                        interpolationValue
                                                )
                                        )
                                );
                            }
                            resultImage.setPixel(x, y + finalImageIndex * frameHeight, stackedColor);
                        }
                    }
                }

                // Create the new animation metadata.
                List<AnimationFrame> animationFrames = new ArrayList<>();
                for (int i = 0; i < numFrames; i++) {
                    animationFrames.add(new AnimationFrame(i, Optional.of(newAnimationStates[i].duration)));
                }

                AnimationMetadataSection newAnimationMetadata = new AnimationMetadataSection(
                        Optional.of(animationFrames),
                        Optional.of(frameWidth),
                        Optional.of(frameHeight),
                        1,
                        interpolate
                );

                ResourceMetadata baseMetadata = this.layers.getFirst().resource.metadata();
                Optional<TextureMetadataSection> textureInfo = baseMetadata.getSection(TextureMetadataSection.TYPE);
                List<MetadataSectionType.WithValue<?>> metaSections = baseMetadata.getTypedSections(this.additionalMetadata);
                return new SpriteContents(
                        this.sprite,
                        frameSize,
                        resultImage,
                        Optional.of(newAnimationMetadata),
                        metaSections,
                        textureInfo
                );
            } catch (Throwable t) {
                Constants.LOG.error("Failed to create stacked texture '{}'", this.sprite, t);
                return null;
            } finally {
                this.discard();
            }
        }

        @Override
        public void discard() {
            this.layers.forEach(layer -> layer.image.release());
        }
    }
}
