package com.startraveler.verdant.client.sprites;


import com.mojang.blaze3d.platform.NativeImage;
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
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.*;
import java.util.stream.IntStream;

// Original inspiration:
// https://gist.github.com/XFactHD/a71db37362b78f4f8af0fad0672e2cbb
// Event-based compositing; interpolation between composite frames is approximate.
public record MultiStackingSource(List<Identifier> layers, Identifier sprite) implements SpriteSource {
    public static final MapCodec<MultiStackingSource> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Identifier.CODEC.listOf()
                    .fieldOf("layers")
                    .forGetter(MultiStackingSource::layers),
            Identifier.CODEC.fieldOf("sprite").forGetter(MultiStackingSource::sprite)
    ).apply(inst, MultiStackingSource::new));
    private static final int MAX_GENERATED_FRAMES = 4096;
    private static final long MAX_ANIMATION_TICKS = 100_000;
    private static final long MAX_IMAGE_PIXELS = 16_777_216;

    @Override
    public void run(@NonNull ResourceManager resourceManager, SpriteSource.@NonNull Output output) {
        this.run(resourceManager, output, Set.of());
    }

    @Override
    public @NonNull MapCodec<MultiStackingSource> codec() {
        return CODEC;
    }

    public void run(ResourceManager resourceManager, SpriteSource.Output output, Set<MetadataSectionType<?>> additionalMetadata) {
        List<StackingLoaderLayer> layerResources = new ArrayList<>();
        // Resolve every resource before allocating any lazy image handles.
        List<Resource> resources = new ArrayList<>();
        for (Identifier layer : this.layers) {
            Identifier id = TEXTURE_ID_CONVERTER.idToFile(layer);
            Optional<Resource> resource = resourceManager.getResource(id);
            if (resource.isEmpty()) {
                Constants.LOG.error("Missing layer texture {} for stacked texture {}", id, this.sprite);
                return;
            }
            resources.add(resource.get());
        }
        if (resources.isEmpty()) {
            Constants.LOG.error("No layers for stacked texture {}", this.sprite);
            return;
        }
        for (int i = 0; i < resources.size(); i++) {
            Identifier id = TEXTURE_ID_CONVERTER.idToFile(this.layers.get(i));
            Resource resource = resources.get(i);
            layerResources.add(new StackingLoaderLayer(resource, new LazyLoadedImage(id, resource, 1)));
        }
        output.add(this.sprite, new StackingLoader(layerResources, this.sprite, additionalMetadata));
    }

    private record StackingLoaderLayer(Resource resource, LazyLoadedImage image) {
    }

    private record AnimationState(int duration, int[] frameIndices, int[] nextFrameIndices, float[] progress) {
    }

    private record LayerSample(NativeImage image, int x, int y, int nextX, int nextY, float progress) {
        int pixel(int px, int py) {
            int color = image.getPixel(x + px, y + py);
            return progress == 0.0F ? color : ARGB.linearLerp(progress, color, image.getPixel(nextX + px, nextY + py));
        }
    }

    public record ResolvedAnimationFrame(int index, int time) {
    }

    public record StackingLoader(List<StackingLoaderLayer> layers,
            Identifier sprite,
            Set<MetadataSectionType<?>> additionalMetadata) implements DiscardableLoader {

        @SuppressWarnings("resource")
        private static AnimationSettings checkAnimationCompatibility(List<LoadedLayer> layers) {
            Set<FrameSize> sizes = new HashSet<>();
            Set<Boolean> interpolations = new HashSet<>();
            for (LoadedLayer layer : layers) {
                NativeImage image = layer.image();
                sizes.add(layer.animation()
                        .map(animation -> animation.calculateFrameSize(image.getWidth(), image.getHeight()))
                        .orElseGet(() -> new FrameSize(image.getWidth(), image.getHeight())));
                layer.animation().ifPresent(animation -> interpolations.add(animation.interpolatedFrames()));
            }
            if (sizes.isEmpty()) {
                throw new IllegalArgumentException("At least one frame must be present.");
            }
            if (sizes.size() > 1) {
                throw new IllegalArgumentException("All frames must have identical size.");
            }
            if (interpolations.size() > 1) {
                throw new IllegalArgumentException("All frames must be either interpolated or not.");
            }
            return new AnimationSettings(sizes.iterator().next(), interpolations.contains(true));
        }

        @SuppressWarnings("resource")
        private static ResolvedAnimationFrame[][] resolveAnimationFrames(List<LoadedLayer> layers, FrameSize size) {
            ResolvedAnimationFrame[][] result = new ResolvedAnimationFrame[layers.size()][];
            for (int i = 0; i < layers.size(); i++) {
                LoadedLayer layer = layers.get(i);
                NativeImage image = layer.image();
                if (size.width() <= 0 || size.height() <= 0 || image.getWidth() % size.width() != 0 || image.getHeight() % size.height() != 0) {
                    throw new IllegalArgumentException("Invalid image/frame dimensions for layer " + i);
                }
                int available = Math.multiplyExact(image.getWidth() / size.width(), image.getHeight() / size.height());
                result[i] = StackingLoader.resolveLayerFrames(layer.animation(), available);
                StackingLoader.validateFrames(result[i], available, i);
            }
            return result;
        }

        @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
        private static ResolvedAnimationFrame[] resolveLayerFrames(Optional<AnimationMetadataSection> metadata, int available) {
            if (metadata.isEmpty()) {
                return new ResolvedAnimationFrame[]{new ResolvedAnimationFrame(0, 1)};
            }
            AnimationMetadataSection animation = metadata.get();
            return animation.frames()
                    .map(frames -> frames.stream()
                            .map(frame -> new ResolvedAnimationFrame(
                                    frame.index(),
                                    frame.timeOr(animation.defaultFrameTime())
                            ))
                            .toArray(ResolvedAnimationFrame[]::new))
                    .orElseGet(() -> IntStream.range(0, available)
                            .mapToObj(index -> new ResolvedAnimationFrame(index, animation.defaultFrameTime()))
                            .toArray(ResolvedAnimationFrame[]::new));
        }

        private static void validateFrames(ResolvedAnimationFrame[] frames, int available, int layer) {
            if (frames.length == 0) {
                throw new IllegalArgumentException("Empty animation for layer " + layer);
            }
            for (ResolvedAnimationFrame frame : frames) {
                if (frame.index() < 0 || frame.index() >= available || frame.time() <= 0) {
                    throw new IllegalArgumentException("Invalid frame in layer " + layer + ": " + frame);
                }
            }
        }

        private static AnimationState[] resolveConcurrentAnimationsIntoStates(ResolvedAnimationFrame[][] frames) {
            AnimationCursor[] cursors = Arrays.stream(frames).map(AnimationCursor::new).toArray(AnimationCursor[]::new);
            List<AnimationState> states = new ArrayList<>();
            long time = 0;
            do {
                if (states.size() >= MAX_GENERATED_FRAMES || time == MAX_ANIMATION_TICKS) {
                    throw new IllegalArgumentException("Combined animation exceeds limit");
                }
                AnimationState state = StackingLoader.sampleAnimationState(cursors, time);
                states.add(state);
                time += state.duration();
                if (time > MAX_ANIMATION_TICKS) {
                    throw new IllegalArgumentException("Combined animation exceeds tick limit");
                }
                for (AnimationCursor cursor : cursors) {
                    cursor.advance(time);
                }
            } while (!StackingLoader.atLoopStart(cursors, time));
            return states.toArray(AnimationState[]::new);
        }

        private static boolean atLoopStart(AnimationCursor[] cursors, long time) {
            for (AnimationCursor cursor : cursors) {
                if (cursor.frames.length > 1 && (cursor.index != 0 || cursor.start != time)) {
                    return false;
                }
            }
            return true;
        }

        private static AnimationState sampleAnimationState(AnimationCursor[] cursors, long time) {
            int[] current = new int[cursors.length];
            int[] next = new int[cursors.length];
            float[] progress = new float[cursors.length];
            long nextTime = Long.MAX_VALUE;
            for (int i = 0; i < cursors.length; i++) {
                AnimationCursor cursor = cursors[i];
                current[i] = cursor.currentFrame();
                next[i] = cursor.nextFrame();
                progress[i] = cursor.progress(time);
                nextTime = Math.min(nextTime, cursor.end);
            }
            int duration = nextTime == Long.MAX_VALUE ? 1 : Math.toIntExact(nextTime - time);
            return new AnimationState(duration, current, next, progress);
        }

        private static NativeImage allocateImage(FrameSize size, int frameCount) {
            int height = Math.multiplyExact(size.height(), frameCount);
            if ((long) size.width() * height > MAX_IMAGE_PIXELS) {
                throw new IllegalArgumentException("Stacked image exceeds pixel budget");
            }
            return new NativeImage(size.width(), height, false);
        }

        private static void compositeFrames(NativeImage output, List<LoadedLayer> layers, AnimationSettings settings, AnimationState[] states) {
            FrameSize size = settings.frameSize();
            LayerSample[] samples = new LayerSample[layers.size()];
            for (int i = 0; i < states.length; i++) {
                AnimationState state = states[i];
                for (int z = 0; z < samples.length; z++) {
                    NativeImage image = layers.get(z).image();
                    int columns = image.getWidth() / size.width();
                    int current = state.frameIndices()[z];
                    int next = state.nextFrameIndices()[z];
                    samples[z] = new LayerSample(
                            image,
                            (current % columns) * size.width(),
                            (current / columns) * size.height(),
                            (next % columns) * size.width(),
                            (next / columns) * size.height(),
                            settings.interpolate() ? state.progress()[z] : 0.0F
                    );
                }
                StackingLoader.compositeFrame(output, size, i, samples);
            }
        }

        private static void compositeFrame(NativeImage output, FrameSize size, int frameIndex, LayerSample[] samples) {
            int offsetY = frameIndex * size.height();
            for (int y = 0; y < size.height(); y++) {
                for (int x = 0; x < size.width(); x++) {
                    int color = 0;
                    for (LayerSample sample : samples) {
                        color = ARGB.alphaBlend(color, sample.pixel(x, y));
                    }
                    output.setPixel(x, offsetY + y, color);
                }
            }
        }

        private static Optional<AnimationMetadataSection> createAnimationMetadata(AnimationSettings settings, AnimationState[] states) {
            if (states.length == 1) {
                return Optional.empty();
            }
            List<AnimationFrame> frames = new ArrayList<>(states.length);
            for (int i = 0; i < states.length; i++) {
                frames.add(new AnimationFrame(i, Optional.of(states[i].duration())));
            }
            return Optional.of(new AnimationMetadataSection(
                    Optional.of(frames),
                    Optional.of(settings.frameSize().width()),
                    Optional.of(settings.frameSize().height()),
                    1,
                    settings.interpolate()
            ));
        }

        @Override
        public @Nullable SpriteContents get(@NonNull SpriteResourceLoader loader) {
            try {
                List<LoadedLayer> loaded = this.loadLayers();
                AnimationSettings settings = StackingLoader.checkAnimationCompatibility(loaded);
                ResolvedAnimationFrame[][] frames = StackingLoader.resolveAnimationFrames(loaded, settings.frameSize());
                AnimationState[] states = StackingLoader.resolveConcurrentAnimationsIntoStates(frames);
                return this.createSprite(loaded, settings, states);
            } catch (Exception e) {
                Constants.LOG.error("Failed to create stacked texture '{}'", this.sprite, e);
                return null;
            } finally {
                this.discard();
            }
        }

        private List<LoadedLayer> loadLayers() throws IOException {
            List<LoadedLayer> loaded = new ArrayList<>(this.layers.size());
            for (StackingLoaderLayer layer : this.layers) {
                ResourceMetadata metadata = layer.resource().metadata();
                loaded.add(new LoadedLayer(
                        layer.image().get(),
                        metadata,
                        metadata.getSection(AnimationMetadataSection.TYPE)
                ));
            }
            return loaded;
        }

        private SpriteContents createSprite(List<LoadedLayer> layers, AnimationSettings settings, AnimationState[] states) {
            ResourceMetadata baseMetadata = layers.getFirst().metadata();
            Optional<AnimationMetadataSection> animation = StackingLoader.createAnimationMetadata(settings, states);
            Optional<TextureMetadataSection> textureInfo = baseMetadata.getSection(TextureMetadataSection.TYPE);
            List<MetadataSectionType.WithValue<?>> metaSections = baseMetadata.getTypedSections(this.additionalMetadata);
            NativeImage image = StackingLoader.allocateImage(settings.frameSize(), states.length);
            boolean transferred = false;
            try {
                StackingLoader.compositeFrames(image, layers, settings, states);
                SpriteContents spriteContents = new SpriteContents(
                        this.sprite,
                        settings.frameSize(),
                        image,
                        animation,
                        metaSections,
                        textureInfo
                );
                transferred = true;
                return spriteContents;
            } finally {
                // Only SpriteContents owns the image after successful construction.
                if (!transferred) {
                    image.close();
                }
            }
        }

        @Override
        public void discard() {
            this.layers.forEach(layer -> layer.image().release());
        }

        private record LoadedLayer(NativeImage image,
                ResourceMetadata metadata,
                Optional<AnimationMetadataSection> animation) {
        }

        private record AnimationSettings(FrameSize frameSize, boolean interpolate) {
        }

        // Owns the mutable scheduling state of one layer, not its image.
        private static final class AnimationCursor {
            private final ResolvedAnimationFrame[] frames;
            private int index;
            private long start;
            private long end;

            private AnimationCursor(ResolvedAnimationFrame[] frames) {
                this.frames = frames;
                this.end = frames.length == 1 ? Long.MAX_VALUE : frames[0].time();
            }

            private void advance(long time) {
                if (time == end) {
                    index = (index + 1) % frames.length;
                    start = time;
                    end = time + frames[index].time();
                }
            }

            private int currentFrame() {
                return frames[index].index();
            }

            private int nextFrame() {
                return frames[(index + 1) % frames.length].index();
            }

            private float progress(long time) {
                return currentFrame() == nextFrame() ? 0.0F : (float) (time - start) / (end - start);
            }
        }
    }
}
