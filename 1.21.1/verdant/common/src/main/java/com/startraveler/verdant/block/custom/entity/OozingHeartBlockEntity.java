package com.startraveler.verdant.block.custom.entity;

import com.startraveler.verdant.block.custom.OozingHeartBlock;
import com.startraveler.verdant.registry.BlockEntityTypeRegistry;
import com.startraveler.verdant.registry.BlockRegistry;
import com.startraveler.verdant.registry.EntityTypeRegistry;
import com.startraveler.verdant.util.VerdantTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Optional;


public class OozingHeartBlockEntity extends BlockEntity implements Spawner {
    protected static final int OOZE_FISSURE_MIN_SPAWN_DELAY = 20;
    protected static final int OOZE_FISSURE_MAX_SPAWN_DELAY = 60;
    protected static final int OOZE_FISSURE_SPAWN_COUNT = 2;
    protected static final int OOZE_FISSURE_MAX_NEARBY_ENTITIES = 6;
    protected static final int OOZE_FISSURE_REQUIRED_PLAYER_RANGE = 8;
    protected static final int OOZE_FISSURE_SPAWN_RANGE = 8;
    protected static final int TIME_TO_REGAIN_CHARGE = 300;
    protected static final int TIME_TO_REGAIN_CHARGE_IF_NOT_NATURAL = 600;
    private static final float BALSAM_CHANCE = 1f / 8f;
    protected final StatusReturningSpawner spawner;
    protected long lastChangedCharge = 0;
    private int outputSignal = 0;

    public OozingHeartBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityTypeRegistry.OOZING_HEART_BLOCK_ENTITY.get(), pos, blockState);
        this.spawner = makeSpawner(blockState.getBlock());
        this.spawner.minSpawnDelay = OOZE_FISSURE_MIN_SPAWN_DELAY;
        this.spawner.maxSpawnDelay = OOZE_FISSURE_MAX_SPAWN_DELAY;
        this.spawner.spawnCount = OOZE_FISSURE_SPAWN_COUNT;
        this.spawner.maxNearbyEntities = OOZE_FISSURE_MAX_NEARBY_ENTITIES;
        this.spawner.requiredPlayerRange = OOZE_FISSURE_REQUIRED_PLAYER_RANGE;
        this.spawner.spawnRange = OOZE_FISSURE_SPAWN_RANGE;
    }

    protected static StatusReturningSpawner makeSpawner(Block block) {
        return new StatusReturningSpawner(List.of(
                ParticleTypes.HAPPY_VILLAGER,
                ParticleTypes.SMOKE
        )) {
            @Override
            public void setNextSpawnData(@Nullable Level level, @NotNull BlockPos pos, @NotNull SpawnData spawnData) {
                super.setNextSpawnData(level, pos, spawnData);
                if (level != null) {
                    BlockState blockstate = level.getBlockState(pos);
                    level.sendBlockUpdated(pos, blockstate, blockstate, 260);
                }
            }

            @Override
            public void broadcastEvent(@NonNull Level level, @NotNull BlockPos pos, int event) {
                level.blockEvent(pos, block, event, 0);
            }
        };
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, OozingHeartBlockEntity blockEntity) {
        if (state.getValue(OozingHeartBlock.ATTACHED)) {
            blockEntity.spawner.clientTick(level, pos);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OozingHeartBlockEntity blockEntity) {
        if (level instanceof ServerLevel serverLevel) {


            // Get all the stuff that won't be changing, so we don't have to look it up.
            // Update the oozing heart's state.
            state = OozingHeartBlockEntity.updateBlockState(level, state, pos);
            int charge = state.getValue(OozingHeartBlock.CHARGE);
            boolean isNatural = state.getValue(OozingHeartBlock.NATURAL);
            boolean isAttached = state.getValue(OozingHeartBlock.ATTACHED);
            long currentTime = serverLevel.getGameTime();


            // If the oozing heart isn't natural, it charges more slowly.
            int rechargeDelay;
            if (!isNatural) {
                rechargeDelay = TIME_TO_REGAIN_CHARGE_IF_NOT_NATURAL;
            } else {
                rechargeDelay = TIME_TO_REGAIN_CHARGE;
            }

            if (isAttached) {
                if (charge > 0) {
                    boolean spawned = blockEntity.spawner.serverTickAndReturn(serverLevel, pos);
                    if (spawned) {
                        state = state.setValue(OozingHeartBlock.CHARGE, charge - 1);
                        blockEntity.lastChangedCharge = currentTime;
                    }
                }

                if (currentTime - blockEntity.lastChangedCharge > rechargeDelay) {
                    blockEntity.lastChangedCharge = currentTime;
                    if (charge < OozingHeartBlock.MAX_CHARGE) {
                        state = state.setValue(OozingHeartBlock.CHARGE, charge + 1);
                    } else {
                        BlockState finalStateForLambda = state;
                        Block resinToPlace = serverLevel.getRandom()
                                .nextFloat() < BALSAM_CHANCE ? BlockRegistry.BALSAM_CLUMP.get() : BlockRegistry.VERDANT_RESIN_CLUMP.get();
                        blockEntity.spreadMultiface(serverLevel, resinToPlace).ifPresent((blockPos) -> {
                            serverLevel.playSound(
                                    null,
                                    blockPos,
                                    SoundEvents.RESIN_PLACE,
                                    SoundSource.BLOCKS,
                                    1.0F,
                                    1.0F
                            );
                            serverLevel.gameEvent(
                                    GameEvent.BLOCK_PLACE,
                                    blockPos,
                                    GameEvent.Context.of(finalStateForLambda)
                            );
                        });
                    }
                }
            }

            if (blockEntity.spawner.getOrCreateDisplayEntity(level, pos) == null) {
                blockEntity.setEntityId(EntityTypeRegistry.OOZE.get(), serverLevel.getRandom());
            }


            int outputSignal = blockEntity.computeAnalogOutputSignal();

            // Update output signal.
            if (blockEntity.outputSignal != outputSignal) {
                blockEntity.outputSignal = outputSignal;
                level.updateNeighbourForOutputSignal(pos, BlockRegistry.OOZING_HEART.get());
            }

            level.setBlockAndUpdate(pos, state);
        }

    }

    public static BlockState updateBlockState(Level level, BlockState state, BlockPos pos) {
        if (!(state.getBlock() instanceof OozingHeartBlock oozingHeartBlock)) {
            return state;
        }
        return state.setValue(OozingHeartBlock.ATTACHED, oozingHeartBlock.hasRequiredLogs(state, level, pos));
    }

    private Optional<BlockPos> spreadMultiface(ServerLevel level, Block multiface) {
        RandomSource random = level.getRandom();
        Mutable<BlockPos> placedResin = new MutableObject<>(null);
        BlockPos.breadthFirstTraversal(
                this.worldPosition, 2, 64, (pos, acceptor) -> {
                    for (Direction dir : Util.shuffledCopy(Direction.values(), random)) {
                        BlockPos neighborPos = pos.relative(dir);
                        if (level.getBlockState(neighborPos).is(VerdantTags.Blocks.NATURAL_HEARTWOOD_LOGS)) {
                            acceptor.accept(neighborPos);
                        }
                    }

                }, (pos) -> {
                    if (level.getBlockState(pos).is(VerdantTags.Blocks.NATURAL_HEARTWOOD_LOGS)) {
                        for (Direction dir : Util.shuffledCopy(Direction.values(), random)) {
                            BlockPos neighborPos = pos.relative(dir);
                            BlockState neighborState = level.getBlockState(neighborPos);
                            Direction opposite = dir.getOpposite();
                            if (neighborState.isAir()) {
                                neighborState = multiface.defaultBlockState();
                            } else if (neighborState.is(Blocks.WATER) && neighborState.getFluidState().isSource()) {
                                neighborState = multiface.defaultBlockState()
                                        .setValue(MultifaceBlock.WATERLOGGED, true);
                            }

                            if (neighborState.is(multiface) && !MultifaceBlock.hasFace(neighborState, opposite)) {
                                level.setBlock(
                                        neighborPos,
                                        neighborState.setValue(MultifaceBlock.getFaceProperty(opposite), true),
                                        3
                                );
                                placedResin.setValue(neighborPos);
                                return BlockPos.TraversalNodeStatus.STOP;
                            }
                        }

                    }
                    return BlockPos.TraversalNodeStatus.ACCEPT;
                }
        );
        return Optional.ofNullable(placedResin.get());
    }

    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        this.spawner.load(this.level, this.worldPosition, input);
        this.lastChangedCharge = input.getLongOr("last_changed_charges", 0);
    }

    protected void saveAdditional(@NotNull ValueOutput valueOutput) {
        super.saveAdditional(valueOutput);
        this.spawner.save(valueOutput);
        valueOutput.putLong("last_changed_charges", this.lastChangedCharge);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        CompoundTag compoundtag = this.saveCustomOnly(registries);
        compoundtag.remove("SpawnPotentials");
        return compoundtag;
    }

    public boolean triggerEvent(int id, int type) {
        if (this.level != null) {
            return this.spawner.onEventTriggered(this.level, id) || super.triggerEvent(id, type);
        }
        return super.triggerEvent(id, type);
    }

    protected int computeAnalogOutputSignal() {
        return this.getBlockState().getValue(OozingHeartBlock.CHARGE);
    }

    public void setEntityId(@NotNull EntityType<?> type, @NotNull RandomSource random) {
        this.spawner.setEntityId(type, this.level, random, this.worldPosition);
        this.setChanged();
    }

    public int getAnalogOutputSignal() {
        return this.outputSignal;
    }

}
