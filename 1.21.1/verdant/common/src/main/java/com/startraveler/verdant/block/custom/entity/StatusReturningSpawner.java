package com.startraveler.verdant.block.custom.entity;

import com.startraveler.verdant.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public abstract class StatusReturningSpawner extends BaseSpawner {

    private final @NonNull List<ParticleOptions> particleTypes;

    protected StatusReturningSpawner(@NonNull List<ParticleOptions> particleTypes) {
        this.particleTypes = List.copyOf(particleTypes);
    }

    public void serverTick(@NonNull ServerLevel level, @NonNull BlockPos pos) {
        this.serverTickAndReturn(level, pos);
    }

    public boolean serverTickAndReturn(@NonNull ServerLevel level, @NonNull BlockPos pos) {
        if (this.isNearPlayer(level, pos) && level.isSpawnerBlockEnabled()) {
            if (this.spawnDelay == -1) {
                this.delay(level, pos);
            }

            if (this.spawnDelay <= 0) {
                boolean delay = false;
                boolean spawned = false;
                RandomSource random = level.getRandom();
                SpawnData nextSpawnData = this.getOrCreateNextSpawnData(level, random, pos);

                for (int c = 0; c < this.spawnCount; ++c) {
                    try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(
                            this::toString,
                            Constants.LOG
                    )) {
                        CompoundTag entityToSpawn = nextSpawnData.getEntityToSpawn();
                        ValueInput input = TagValueInput.create(reporter, level.registryAccess(), entityToSpawn);
                        Optional<EntityType<?>> maybeEntityType = EntityType.by(input);
                        if (maybeEntityType.isEmpty()) {
                            delay = true;
                            break;
                        }
                        EntityType<?> entityType = maybeEntityType.get();

                        Vec3 spawnPos = input.read("Pos", Vec3.CODEC).orElseGet(() -> new Vec3(
                                pos.getX() + (random.nextDouble() - random.nextDouble()) * this.spawnRange + 0.5F,
                                (pos.getY() + random.nextInt(3) - 1),
                                pos.getZ() + (random.nextDouble() - random.nextDouble()) * this.spawnRange + 0.5F
                        ));
                        if (level.noCollision(entityType.getSpawnAABB(spawnPos.x, spawnPos.y, spawnPos.z))) {
                            BlockPos spawnBlockPos = BlockPos.containing(spawnPos);
                            Optional<SpawnData.CustomSpawnRules> maybeCustomSpawnRules = nextSpawnData.getCustomSpawnRules();
                            if (maybeCustomSpawnRules.isPresent()) {
                                if (!entityType
                                        .getCategory()
                                        .isFriendly() && level.getDifficulty() == Difficulty.PEACEFUL) {
                                    continue;
                                }

                                SpawnData.CustomSpawnRules customSpawnRules = maybeCustomSpawnRules.get();
                                if (!customSpawnRules.isValidPosition(spawnBlockPos, level)) {
                                    continue;
                                }
                            } else if (!SpawnPlacements.checkSpawnRules(
                                    entityType,
                                    level,
                                    EntitySpawnReason.SPAWNER,
                                    spawnBlockPos,
                                    level.getRandom()
                            )) {
                                continue;
                            }

                            Entity entity = EntityType.loadEntityRecursive(
                                    input, level, EntitySpawnReason.SPAWNER, (e) -> {
                                        e.snapTo(spawnPos.x, spawnPos.y, spawnPos.z, e.getYRot(), e.getXRot());
                                        return e;
                                    }
                            );
                            if (entity == null) {
                                delay = true;
                                break;
                            }

                            int nearBy = level.getEntities(
                                    EntityTypeTest.forExactClass(entity.getClass()), (new AABB(
                                            pos.getX(),
                                            pos.getY(),
                                            pos.getZ(),
                                            pos.getX() + 1,
                                            pos.getY() + 1,
                                            pos.getZ() + 1
                                    )).inflate(this.spawnRange), EntitySelector.NO_SPECTATORS
                            ).size();
                            if (nearBy >= this.maxNearbyEntities) {
                                delay = true;
                                break;
                            }

                            entity.snapTo(
                                    entity.getX(),
                                    entity.getY(),
                                    entity.getZ(),
                                    random.nextFloat() * 360.0F,
                                    0.0F
                            );
                            if (entity instanceof Mob mob) {
                                if (maybeCustomSpawnRules.isEmpty() && !mob.checkSpawnRules(
                                        level,
                                        EntitySpawnReason.SPAWNER
                                ) || !mob.checkSpawnObstruction(level)) {
                                    continue;
                                }

                                boolean hasNoConfiguration = entityToSpawn.size() == 1 && entityToSpawn.getString("id")
                                        .isPresent();
                                if (hasNoConfiguration) {
                                    mob.finalizeSpawn(
                                            level,
                                            level.getCurrentDifficultyAt(entity.blockPosition()),
                                            EntitySpawnReason.SPAWNER,
                                            null
                                    );
                                }

                                Optional<EquipmentTable> maybeEquipment = nextSpawnData.getEquipment();
                                Objects.requireNonNull(mob);
                                maybeEquipment.ifPresent(mob::equip);
                            }

                            if (!level.tryAddFreshEntityWithPassengers(entity)) {
                                delay = true;
                                break;
                            }

                            this.spawnParticlesOnClient(level, pos);
                            level.gameEvent(entity, GameEvent.ENTITY_PLACE, spawnBlockPos);
                            spawned = true;
                            if (entity instanceof Mob) {
                                ((Mob) entity).spawnAnim();
                            }

                            delay = true;
                        }
                    }
                }

                if (delay) {
                    this.delay(level, pos);
                }

                return spawned;
            }

            --this.spawnDelay;
        }
        return false;
    }

    public void spawnParticlesOnClient(ServerLevel level, BlockPos pos) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < 20; i++) {
            double xx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            double yx = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            double zx = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            for (ParticleOptions type : this.particleTypes) {
                level.addParticle(type, xx, yx, zx, 0.0, 0.0, 0.0);
            }
        }
    }
}
