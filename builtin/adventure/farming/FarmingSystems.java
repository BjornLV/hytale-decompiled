/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.farming;

import com.hypixel.hytale.builtin.adventure.farming.FarmingPlugin;
import com.hypixel.hytale.builtin.adventure.farming.FarmingUtil;
import com.hypixel.hytale.builtin.adventure.farming.component.CoopResidentComponent;
import com.hypixel.hytale.builtin.adventure.farming.config.FarmingCoopAsset;
import com.hypixel.hytale.builtin.adventure.farming.config.stages.BlockStateFarmingStageData;
import com.hypixel.hytale.builtin.adventure.farming.config.stages.BlockTypeFarmingStageData;
import com.hypixel.hytale.builtin.adventure.farming.states.CoopBlock;
import com.hypixel.hytale.builtin.adventure.farming.states.FarmingBlock;
import com.hypixel.hytale.builtin.adventure.farming.states.FarmingBlockState;
import com.hypixel.hytale.builtin.adventure.farming.states.TilledSoilBlock;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.Rangef;
import com.hypixel.hytale.server.core.asset.type.blocktick.BlockTickStrategy;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.farming.FarmingData;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.farming.FarmingStageData;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockComponentChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.ChunkColumn;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.chunk.section.ChunkSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import java.lang.runtime.SwitchBootstraps;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class FarmingSystems {
    private static boolean hasCropAbove(@Nonnull BlockChunk blockChunk, int x, int y, int z) {
        if (y + 1 >= 320) {
            return false;
        }
        BlockSection aboveBlockSection = blockChunk.getSectionAtBlockY(y + 1);
        if (aboveBlockSection == null) {
            return false;
        }
        BlockType aboveBlockType = (BlockType)BlockType.getAssetMap().getAsset(aboveBlockSection.get(x, y + 1, z));
        if (aboveBlockType == null) {
            return false;
        }
        FarmingData farmingConfig = aboveBlockType.getFarming();
        return farmingConfig != null && farmingConfig.getStages() != null;
    }

    private static boolean updateSoilDecayTime(@Nonnull CommandBuffer<ChunkStore> commandBuffer, @Nonnull TilledSoilBlock soilBlock, @Nullable BlockType blockType) {
        if (blockType == null) {
            return false;
        }
        FarmingData farming = blockType.getFarming();
        if (farming == null || farming.getSoilConfig() == null) {
            return false;
        }
        FarmingData.SoilConfig soilConfig = farming.getSoilConfig();
        Rangef range = soilConfig.getLifetime();
        if (range == null) {
            return false;
        }
        double baseDuration = (double)range.min + (double)(range.max - range.min) * ThreadLocalRandom.current().nextDouble();
        Instant currentTime = ((WorldTimeResource)((ChunkStore)commandBuffer.getExternalData()).getWorld().getEntityStore().getStore().getResource(WorldTimeResource.getResourceType())).getGameTime();
        Instant endTime = currentTime.plus(Math.round(baseDuration), ChronoUnit.SECONDS);
        soilBlock.setDecayTime(endTime);
        return true;
    }

    @Deprecated(forRemoval=true)
    public static class MigrateFarming
    extends BlockModule.MigrationSystem {
        public void onEntityAdd(@Nonnull Holder<ChunkStore> holder, @Nonnull AddReason reason, @Nonnull Store<ChunkStore> store) {
            FarmingBlockState oldState = (FarmingBlockState)holder.getComponent(FarmingPlugin.get().getFarmingBlockStateComponentType());
            FarmingBlock farming = new FarmingBlock();
            farming.setGrowthProgress(oldState.getCurrentFarmingStageIndex());
            farming.setCurrentStageSet(oldState.getCurrentFarmingStageSetName());
            farming.setSpreadRate(oldState.getSpreadRate());
            holder.putComponent(FarmingBlock.getComponentType(), (Component)farming);
            holder.removeComponent(FarmingPlugin.get().getFarmingBlockStateComponentType());
        }

        public void onEntityRemoved(@Nonnull Holder<ChunkStore> holder, @Nonnull RemoveReason reason, @Nonnull Store<ChunkStore> store) {
        }

        @Nullable
        public Query<ChunkStore> getQuery() {
            return FarmingPlugin.get().getFarmingBlockStateComponentType();
        }
    }

    public static class CoopResidentTicking
    extends EntityTickingSystem<EntityStore> {
        @Nonnull
        private final ComponentType<EntityStore, CoopResidentComponent> coopResidentComponentType;

        public CoopResidentTicking(@Nonnull ComponentType<EntityStore, CoopResidentComponent> coopResidentComponentType) {
            this.coopResidentComponentType = coopResidentComponentType;
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.coopResidentComponentType;
        }

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            CoopResidentComponent coopResidentComponent = (CoopResidentComponent)archetypeChunk.getComponent(index, this.coopResidentComponentType);
            assert (coopResidentComponent != null);
            if (coopResidentComponent.getMarkedForDespawn()) {
                commandBuffer.removeEntity(archetypeChunk.getReferenceTo(index), RemoveReason.REMOVE);
            }
        }
    }

    public static class CoopResidentEntitySystem
    extends RefSystem<EntityStore> {
        @Nonnull
        private final ComponentType<EntityStore, CoopResidentComponent> coopResidentComponentType;
        @Nonnull
        private final ComponentType<EntityStore, UUIDComponent> uuidComponentType;

        public CoopResidentEntitySystem(@Nonnull ComponentType<EntityStore, CoopResidentComponent> coopResidentComponentType, @Nonnull ComponentType<EntityStore, UUIDComponent> uuidComponentType) {
            this.coopResidentComponentType = coopResidentComponentType;
            this.uuidComponentType = uuidComponentType;
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.coopResidentComponentType;
        }

        public void onEntityAdded(@Nonnull Ref<EntityStore> ref, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }

        public void onEntityRemove(@Nonnull Ref<EntityStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            long chunkIndex;
            if (reason == RemoveReason.UNLOAD) {
                return;
            }
            UUIDComponent uuidComponent = (UUIDComponent)commandBuffer.getComponent(ref, this.uuidComponentType);
            if (uuidComponent == null) {
                return;
            }
            UUID uuid = uuidComponent.getUuid();
            CoopResidentComponent coopResidentComponent = (CoopResidentComponent)commandBuffer.getComponent(ref, this.coopResidentComponentType);
            if (coopResidentComponent == null) {
                return;
            }
            Vector3i coopPosition = coopResidentComponent.getCoopLocation();
            World world = ((EntityStore)commandBuffer.getExternalData()).getWorld();
            WorldChunk worldChunkComponent = world.getChunkIfLoaded(chunkIndex = ChunkUtil.indexChunkFromBlock((int)coopPosition.x, (int)coopPosition.z));
            if (worldChunkComponent == null) {
                return;
            }
            Ref chunkRef = world.getChunkStore().getChunkReference(chunkIndex);
            if (chunkRef == null || !chunkRef.isValid()) {
                return;
            }
            Store chunkStore = world.getChunkStore().getStore();
            ChunkColumn chunkColumnComponent = (ChunkColumn)chunkStore.getComponent(chunkRef, ChunkColumn.getComponentType());
            if (chunkColumnComponent == null) {
                return;
            }
            BlockChunk blockChunkComponent = (BlockChunk)chunkStore.getComponent(chunkRef, BlockChunk.getComponentType());
            if (blockChunkComponent == null) {
                return;
            }
            Ref sectionRef = chunkColumnComponent.getSection(ChunkUtil.chunkCoordinate((int)coopPosition.y));
            if (sectionRef == null || !sectionRef.isValid()) {
                return;
            }
            BlockComponentChunk blockComponentChunk = (BlockComponentChunk)chunkStore.getComponent(chunkRef, BlockComponentChunk.getComponentType());
            if (blockComponentChunk == null) {
                return;
            }
            int blockIndexColumn = ChunkUtil.indexBlockInColumn((int)coopPosition.x, (int)coopPosition.y, (int)coopPosition.z);
            Ref coopEntityReference = blockComponentChunk.getEntityReference(blockIndexColumn);
            if (coopEntityReference == null) {
                return;
            }
            CoopBlock coop = (CoopBlock)chunkStore.getComponent(coopEntityReference, CoopBlock.getComponentType());
            if (coop == null) {
                return;
            }
            coop.handleResidentDespawn(uuid);
        }
    }

    public static class OnCoopAdded
    extends RefSystem<ChunkStore> {
        @Nonnull
        private final ComponentType<ChunkStore, BlockModule.BlockStateInfo> blockStateInfoComponentType;
        @Nonnull
        private final ComponentType<ChunkStore, CoopBlock> coopBlockComponentType;
        @Nonnull
        private final Query<ChunkStore> query;

        public OnCoopAdded(@Nonnull ComponentType<ChunkStore, BlockModule.BlockStateInfo> blockStateInfoComponentType, @Nonnull ComponentType<ChunkStore, CoopBlock> coopBlockComponentType) {
            this.blockStateInfoComponentType = blockStateInfoComponentType;
            this.coopBlockComponentType = coopBlockComponentType;
            this.query = Query.and((Query[])new Query[]{blockStateInfoComponentType, coopBlockComponentType});
        }

        public void onEntityAdded(@Nonnull Ref<ChunkStore> ref, @Nonnull AddReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
            CoopBlock coopBlockComponent = (CoopBlock)commandBuffer.getComponent(ref, this.coopBlockComponentType);
            assert (coopBlockComponent != null);
            BlockModule.BlockStateInfo blockStateInfoComponent = (BlockModule.BlockStateInfo)commandBuffer.getComponent(ref, this.blockStateInfoComponentType);
            assert (blockStateInfoComponent != null);
            World world = ((ChunkStore)commandBuffer.getExternalData()).getWorld();
            Store entityStore = world.getEntityStore().getStore();
            WorldTimeResource worldTimeResource = (WorldTimeResource)entityStore.getResource(WorldTimeResource.getResourceType());
            int x = ChunkUtil.xFromBlockInColumn((int)blockStateInfoComponent.getIndex());
            int y = ChunkUtil.yFromBlockInColumn((int)blockStateInfoComponent.getIndex());
            int z = ChunkUtil.zFromBlockInColumn((int)blockStateInfoComponent.getIndex());
            Ref chunkRef = blockStateInfoComponent.getChunkRef();
            if (!chunkRef.isValid()) {
                return;
            }
            BlockChunk blockChunkComponent = (BlockChunk)commandBuffer.getComponent(chunkRef, BlockChunk.getComponentType());
            if (blockChunkComponent == null) {
                return;
            }
            BlockSection blockSection = blockChunkComponent.getSectionAtBlockY(y);
            blockSection.scheduleTick(ChunkUtil.indexBlock((int)x, (int)y, (int)z), coopBlockComponent.getNextScheduledTick(worldTimeResource));
        }

        public void onEntityRemove(@Nonnull Ref<ChunkStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
            if (reason == RemoveReason.UNLOAD) {
                return;
            }
            CoopBlock coopBlockComponent = (CoopBlock)commandBuffer.getComponent(ref, this.coopBlockComponentType);
            assert (coopBlockComponent != null);
            BlockModule.BlockStateInfo blockStateInfoComponent = (BlockModule.BlockStateInfo)commandBuffer.getComponent(ref, this.blockStateInfoComponentType);
            assert (blockStateInfoComponent != null);
            int index = blockStateInfoComponent.getIndex();
            int x = ChunkUtil.xFromBlockInColumn((int)index);
            int y = ChunkUtil.yFromBlockInColumn((int)index);
            int z = ChunkUtil.zFromBlockInColumn((int)index);
            BlockChunk blockChunkComponent = (BlockChunk)commandBuffer.getComponent(blockStateInfoComponent.getChunkRef(), BlockChunk.getComponentType());
            assert (blockChunkComponent != null);
            ChunkColumn chunkColumnComponent = (ChunkColumn)commandBuffer.getComponent(blockStateInfoComponent.getChunkRef(), ChunkColumn.getComponentType());
            assert (chunkColumnComponent != null);
            Ref sectionRef = chunkColumnComponent.getSection(ChunkUtil.chunkCoordinate((int)y));
            assert (sectionRef != null);
            BlockSection blockSectionComponent = (BlockSection)commandBuffer.getComponent(sectionRef, BlockSection.getComponentType());
            assert (blockSectionComponent != null);
            ChunkSection chunkSectionComponent = (ChunkSection)commandBuffer.getComponent(sectionRef, ChunkSection.getComponentType());
            assert (chunkSectionComponent != null);
            int worldX = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getX(), (int)x);
            int worldY = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getY(), (int)y);
            int worldZ = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getZ(), (int)z);
            World world = ((ChunkStore)commandBuffer.getExternalData()).getWorld();
            Store entityStore = world.getEntityStore().getStore();
            WorldTimeResource worldTimeResource = (WorldTimeResource)entityStore.getResource(WorldTimeResource.getResourceType());
            coopBlockComponent.handleBlockBroken(world, worldTimeResource, (Store<EntityStore>)entityStore, worldX, worldY, worldZ);
        }

        @Nonnull
        public Query<ChunkStore> getQuery() {
            return this.query;
        }
    }

    public static class Ticking
    extends EntityTickingSystem<ChunkStore> {
        @Nonnull
        private final ComponentType<ChunkStore, BlockSection> blockSectionComponentType;
        @Nonnull
        private final ComponentType<ChunkStore, ChunkSection> chunkSectionComponentType;
        @Nonnull
        private final ComponentType<ChunkStore, FarmingBlock> farmingBlockComponentType;
        @Nonnull
        private final ComponentType<ChunkStore, TilledSoilBlock> tilledSoilBlockComponentType;
        @Nonnull
        private final ComponentType<ChunkStore, CoopBlock> coopBlockComponentType;
        @Nonnull
        private final Query<ChunkStore> query;

        public Ticking(@Nonnull ComponentType<ChunkStore, BlockSection> blockSectionComponentType, @Nonnull ComponentType<ChunkStore, ChunkSection> chunkSectionComponentType, @Nonnull ComponentType<ChunkStore, FarmingBlock> farmingBlockComponentType, @Nonnull ComponentType<ChunkStore, TilledSoilBlock> tilledSoilBlockComponentType, @Nonnull ComponentType<ChunkStore, CoopBlock> coopBlockComponentType) {
            this.blockSectionComponentType = blockSectionComponentType;
            this.chunkSectionComponentType = chunkSectionComponentType;
            this.farmingBlockComponentType = farmingBlockComponentType;
            this.tilledSoilBlockComponentType = tilledSoilBlockComponentType;
            this.coopBlockComponentType = coopBlockComponentType;
            this.query = Query.and((Query[])new Query[]{blockSectionComponentType, chunkSectionComponentType});
        }

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<ChunkStore> archetypeChunk, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
            BlockSection blockSectionComponent = (BlockSection)archetypeChunk.getComponent(index, this.blockSectionComponentType);
            assert (blockSectionComponent != null);
            if (blockSectionComponent.getTickingBlocksCountCopy() == 0) {
                return;
            }
            ChunkSection chunkSectionComponent = (ChunkSection)archetypeChunk.getComponent(index, this.chunkSectionComponentType);
            assert (chunkSectionComponent != null);
            Ref chunkColumnRef = chunkSectionComponent.getChunkColumnReference();
            if (chunkColumnRef == null || !chunkColumnRef.isValid()) {
                return;
            }
            BlockComponentChunk blockComponentChunk = (BlockComponentChunk)commandBuffer.getComponent(chunkColumnRef, BlockComponentChunk.getComponentType());
            assert (blockComponentChunk != null);
            Ref ref = archetypeChunk.getReferenceTo(index);
            BlockChunk blockChunk = (BlockChunk)commandBuffer.getComponent(chunkColumnRef, BlockChunk.getComponentType());
            assert (blockChunk != null);
            blockSectionComponent.forEachTicking((Object)blockComponentChunk, commandBuffer, chunkSectionComponent.getY(), (blockComponentChunk1, commandBuffer1, localX, localY, localZ, blockId) -> {
                Ref blockRef = blockComponentChunk1.getEntityReference(ChunkUtil.indexBlockInColumn((int)localX, (int)localY, (int)localZ));
                if (blockRef == null) {
                    return BlockTickStrategy.IGNORED;
                }
                FarmingBlock farmingBlockComp = (FarmingBlock)commandBuffer1.getComponent(blockRef, this.farmingBlockComponentType);
                if (farmingBlockComp != null) {
                    FarmingUtil.tickFarming((CommandBuffer<ChunkStore>)commandBuffer1, blockChunk, blockSectionComponent, (Ref<ChunkStore>)ref, (Ref<ChunkStore>)blockRef, farmingBlockComp, localX, localY, localZ, false);
                    return BlockTickStrategy.SLEEP;
                }
                TilledSoilBlock tilledSoilBlockComp = (TilledSoilBlock)commandBuffer1.getComponent(blockRef, this.tilledSoilBlockComponentType);
                if (tilledSoilBlockComp != null) {
                    Ticking.tickSoil((CommandBuffer<ChunkStore>)commandBuffer1, (Ref<ChunkStore>)blockRef, tilledSoilBlockComp);
                    return BlockTickStrategy.SLEEP;
                }
                CoopBlock coopBlockComp = (CoopBlock)commandBuffer1.getComponent(blockRef, this.coopBlockComponentType);
                if (coopBlockComp != null) {
                    Ticking.tickCoop((CommandBuffer<ChunkStore>)commandBuffer1, (Ref<ChunkStore>)blockRef, coopBlockComp);
                    return BlockTickStrategy.SLEEP;
                }
                return BlockTickStrategy.IGNORED;
            });
        }

        private static void tickSoil(@Nonnull CommandBuffer<ChunkStore> commandBuffer, @Nonnull Ref<ChunkStore> blockRef, @Nonnull TilledSoilBlock soilBlock) {
            String targetBlock;
            BlockModule.BlockStateInfo blockStateInfoComponent = (BlockModule.BlockStateInfo)commandBuffer.getComponent(blockRef, BlockModule.BlockStateInfo.getComponentType());
            assert (blockStateInfoComponent != null);
            int index = blockStateInfoComponent.getIndex();
            int x = ChunkUtil.xFromBlockInColumn((int)index);
            int y = ChunkUtil.yFromBlockInColumn((int)index);
            int z = ChunkUtil.zFromBlockInColumn((int)index);
            if (y >= 320) {
                return;
            }
            Ref chunkRef = blockStateInfoComponent.getChunkRef();
            if (!chunkRef.isValid()) {
                return;
            }
            BlockChunk blockChunkComponent = (BlockChunk)commandBuffer.getComponent(chunkRef, BlockChunk.getComponentType());
            if (blockChunkComponent == null) {
                return;
            }
            BlockSection blockSection = blockChunkComponent.getSectionAtBlockY(y);
            boolean hasCrop = FarmingSystems.hasCropAbove(blockChunkComponent, x, y, z);
            int blockId = blockSection.get(x, y, z);
            BlockType blockTypeAsset = (BlockType)BlockType.getAssetMap().getAsset(blockId);
            if (blockTypeAsset == null) {
                return;
            }
            Instant currentTime = ((WorldTimeResource)((ChunkStore)commandBuffer.getExternalData()).getWorld().getEntityStore().getStore().getResource(WorldTimeResource.getResourceType())).getGameTime();
            Instant decayTime = soilBlock.getDecayTime();
            if (soilBlock.isPlanted() && !hasCrop) {
                if (!FarmingSystems.updateSoilDecayTime(commandBuffer, soilBlock, blockTypeAsset)) {
                    return;
                }
                if (decayTime != null) {
                    blockSection.scheduleTick(ChunkUtil.indexBlock((int)x, (int)y, (int)z), decayTime);
                }
            } else if (!soilBlock.isPlanted() && !hasCrop) {
                if (decayTime == null || !decayTime.isAfter(currentTime)) {
                    if (blockTypeAsset.getFarming() == null || blockTypeAsset.getFarming().getSoilConfig() == null) {
                        return;
                    }
                    FarmingData.SoilConfig soilConfig = blockTypeAsset.getFarming().getSoilConfig();
                    String targetBlock2 = soilConfig.getTargetBlock();
                    if (targetBlock2 == null) {
                        return;
                    }
                    int targetBlockId = BlockType.getAssetMap().getIndex((Object)targetBlock2);
                    if (targetBlockId == Integer.MIN_VALUE) {
                        return;
                    }
                    BlockType targetBlockType = (BlockType)BlockType.getAssetMap().getAsset(targetBlockId);
                    int rotationIndex = blockSection.getRotationIndex(x, y, z);
                    WorldChunk worldChunkComponent = (WorldChunk)commandBuffer.getComponent(chunkRef, WorldChunk.getComponentType());
                    assert (worldChunkComponent != null);
                    commandBuffer.run(_store -> worldChunkComponent.setBlock(x, y, z, targetBlockId, targetBlockType, rotationIndex, 0, 0));
                    return;
                }
            } else if (hasCrop) {
                soilBlock.setDecayTime(null);
            }
            if ((targetBlock = soilBlock.computeBlockType(currentTime, blockTypeAsset)) != null && !targetBlock.equals(blockTypeAsset.getId())) {
                WorldChunk worldChunkComponent = (WorldChunk)commandBuffer.getComponent(chunkRef, WorldChunk.getComponentType());
                assert (worldChunkComponent != null);
                int rotationIndex = blockSection.getRotationIndex(x, y, z);
                int targetBlockId = BlockType.getAssetMap().getIndex((Object)targetBlock);
                BlockType targetBlockType = (BlockType)BlockType.getAssetMap().getAsset(targetBlockId);
                commandBuffer.run(_store -> worldChunkComponent.setBlock(x, y, z, targetBlockId, targetBlockType, rotationIndex, 0, 2));
            }
            soilBlock.setPlanted(hasCrop);
        }

        private static void tickCoop(@Nonnull CommandBuffer<ChunkStore> commandBuffer, @Nonnull Ref<ChunkStore> blockRef, @Nonnull CoopBlock coopBlock) {
            BlockModule.BlockStateInfo blockStateInfoComponent = (BlockModule.BlockStateInfo)commandBuffer.getComponent(blockRef, BlockModule.BlockStateInfo.getComponentType());
            assert (blockStateInfoComponent != null);
            Store store = ((ChunkStore)commandBuffer.getExternalData()).getWorld().getEntityStore().getStore();
            WorldTimeResource worldTimeResource = (WorldTimeResource)store.getResource(WorldTimeResource.getResourceType());
            FarmingCoopAsset coopAsset = coopBlock.getCoopAsset();
            if (coopAsset == null) {
                return;
            }
            int index = blockStateInfoComponent.getIndex();
            int x = ChunkUtil.xFromBlockInColumn((int)index);
            int y = ChunkUtil.yFromBlockInColumn((int)index);
            int z = ChunkUtil.zFromBlockInColumn((int)index);
            BlockChunk blockChunkComponent = (BlockChunk)commandBuffer.getComponent(blockStateInfoComponent.getChunkRef(), BlockChunk.getComponentType());
            assert (blockChunkComponent != null);
            ChunkColumn chunkColumnComponent = (ChunkColumn)commandBuffer.getComponent(blockStateInfoComponent.getChunkRef(), ChunkColumn.getComponentType());
            assert (chunkColumnComponent != null);
            Ref sectionRef = chunkColumnComponent.getSection(ChunkUtil.chunkCoordinate((int)y));
            assert (sectionRef != null);
            BlockSection blockSectionComponent = (BlockSection)commandBuffer.getComponent(sectionRef, BlockSection.getComponentType());
            assert (blockSectionComponent != null);
            ChunkSection chunkSectionComponent = (ChunkSection)commandBuffer.getComponent(sectionRef, ChunkSection.getComponentType());
            assert (chunkSectionComponent != null);
            int worldX = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getX(), (int)x);
            int worldY = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getY(), (int)y);
            int worldZ = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getZ(), (int)z);
            World world = ((ChunkStore)commandBuffer.getExternalData()).getWorld();
            long chunkIndex = ChunkUtil.indexChunkFromBlock((int)worldX, (int)worldZ);
            WorldChunk chunk = world.getChunkIfInMemory(chunkIndex);
            double blockRotation = chunk.getRotation(worldX, worldY, worldZ).yaw().getRadians();
            Vector3d spawnOffset = new Vector3d().assign(coopAsset.getResidentSpawnOffset()).rotateY((float)blockRotation);
            Vector3i coopLocation = new Vector3i(worldX, worldY, worldZ);
            boolean tryCapture = coopAsset.getCaptureWildNPCsInRange();
            float captureRange = coopAsset.getWildCaptureRadius();
            if (tryCapture && captureRange >= 0.0f) {
                world.execute(() -> {
                    List entities = TargetUtil.getAllEntitiesInSphere((Vector3d)coopLocation.toVector3d(), (double)captureRange, (ComponentAccessor)store);
                    for (Ref entity : entities) {
                        coopBlock.tryPutWildResidentFromWild((Store<EntityStore>)store, (Ref<EntityStore>)entity, worldTimeResource, coopLocation);
                    }
                });
            }
            if (coopBlock.shouldResidentsBeInCoop(worldTimeResource)) {
                world.execute(() -> coopBlock.ensureNoResidentsInWorld((Store<EntityStore>)store));
            } else {
                world.execute(() -> {
                    coopBlock.ensureSpawnResidentsInWorld(world, (Store<EntityStore>)store, coopLocation.toVector3d(), spawnOffset);
                    coopBlock.generateProduceToInventory(worldTimeResource);
                    Vector3i blockPos = new Vector3i(worldX, worldY, worldZ);
                    BlockType currentBlockType = world.getBlockType(blockPos);
                    assert (currentBlockType != null);
                    chunk.setBlockInteractionState(blockPos, currentBlockType, coopBlock.hasProduce() ? "Produce_Ready" : "default");
                });
            }
            Instant nextTickInstant = coopBlock.getNextScheduledTick(worldTimeResource);
            if (nextTickInstant != null) {
                blockSectionComponent.scheduleTick(ChunkUtil.indexBlock((int)x, (int)y, (int)z), nextTickInstant);
            }
        }

        @Nonnull
        public Query<ChunkStore> getQuery() {
            return this.query;
        }
    }

    public static class OnFarmBlockAdded
    extends RefSystem<ChunkStore> {
        @Nonnull
        private final ComponentType<ChunkStore, BlockModule.BlockStateInfo> blockStateInfoComponentType;
        @Nonnull
        private final ComponentType<ChunkStore, FarmingBlock> farmingBlockComponentType;
        @Nonnull
        private final Query<ChunkStore> query;

        public OnFarmBlockAdded(@Nonnull ComponentType<ChunkStore, BlockModule.BlockStateInfo> blockStateInfoComponentType, @Nonnull ComponentType<ChunkStore, FarmingBlock> farmingBlockComponentType) {
            this.blockStateInfoComponentType = blockStateInfoComponentType;
            this.farmingBlockComponentType = farmingBlockComponentType;
            this.query = Query.and((Query[])new Query[]{blockStateInfoComponentType, farmingBlockComponentType});
        }

        public void onEntityAdded(@Nonnull Ref<ChunkStore> ref, @Nonnull AddReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
            int index;
            FarmingBlock farmingBlockComponent = (FarmingBlock)commandBuffer.getComponent(ref, this.farmingBlockComponentType);
            assert (farmingBlockComponent != null);
            BlockModule.BlockStateInfo blockStateInfoComponent = (BlockModule.BlockStateInfo)commandBuffer.getComponent(ref, this.blockStateInfoComponentType);
            assert (blockStateInfoComponent != null);
            Ref chunkRef = blockStateInfoComponent.getChunkRef();
            if (!chunkRef.isValid()) {
                return;
            }
            BlockChunk blockChunkComponent = (BlockChunk)commandBuffer.getComponent(chunkRef, BlockChunk.getComponentType());
            assert (blockChunkComponent != null);
            World world = ((ChunkStore)store.getExternalData()).getWorld();
            Store entityStore = world.getEntityStore().getStore();
            WorldTimeResource worldTimeResource = (WorldTimeResource)entityStore.getResource(WorldTimeResource.getResourceType());
            if (farmingBlockComponent.getLastTickGameTime() == null) {
                FarmingStageData[] stages;
                index = blockStateInfoComponent.getIndex();
                int blockId = blockChunkComponent.getBlock(ChunkUtil.xFromBlockInColumn((int)index), ChunkUtil.yFromBlockInColumn((int)index), ChunkUtil.zFromBlockInColumn((int)index));
                BlockType blockType = (BlockType)BlockType.getAssetMap().getAsset(blockId);
                if (blockType == null) {
                    return;
                }
                FarmingData blockTypeFarming = blockType.getFarming();
                if (blockTypeFarming == null) {
                    return;
                }
                String startingStageSet = blockTypeFarming.getStartingStageSet();
                farmingBlockComponent.setCurrentStageSet(startingStageSet);
                farmingBlockComponent.setLastTickGameTime(worldTimeResource.getGameTime());
                blockChunkComponent.markNeedsSaving();
                Map farmingStages = blockTypeFarming.getStages();
                if (farmingStages != null && (stages = (FarmingStageData[])farmingStages.get(startingStageSet)) != null && stages.length > 0) {
                    boolean found = false;
                    block4: for (int i = 0; i < stages.length; ++i) {
                        FarmingStageData farmingStageData;
                        FarmingStageData stage = stages[i];
                        Objects.requireNonNull(stage);
                        int n = 0;
                        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{BlockTypeFarmingStageData.class, BlockStateFarmingStageData.class}, (Object)farmingStageData, n)) {
                            case 0: {
                                BlockTypeFarmingStageData data = (BlockTypeFarmingStageData)farmingStageData;
                                if (!data.getBlock().equals(blockType.getId())) continue block4;
                                farmingBlockComponent.setGrowthProgress(i);
                                found = true;
                                continue block4;
                            }
                            case 1: {
                                BlockStateFarmingStageData data = (BlockStateFarmingStageData)farmingStageData;
                                BlockType stateBlockType = blockType.getBlockForState(data.getState());
                                if (stateBlockType == null || !stateBlockType.getId().equals(blockType.getId())) continue block4;
                                farmingBlockComponent.setGrowthProgress(i);
                                found = true;
                                continue block4;
                            }
                        }
                    }
                    if (!found) {
                        ChunkColumn chunkColumnComponent = (ChunkColumn)commandBuffer.getComponent(chunkRef, ChunkColumn.getComponentType());
                        assert (chunkColumnComponent != null);
                        int chunkCoordinate = ChunkUtil.chunkCoordinate((int)ChunkUtil.yFromBlockInColumn((int)index));
                        Ref sectionRef = chunkColumnComponent.getSection(chunkCoordinate);
                        if (sectionRef != null && sectionRef.isValid()) {
                            stages[0].apply(commandBuffer, sectionRef, ref, ChunkUtil.xFromBlockInColumn((int)index), ChunkUtil.yFromBlockInColumn((int)index), ChunkUtil.zFromBlockInColumn((int)index), null);
                        }
                    }
                }
            }
            if (farmingBlockComponent.getLastTickGameTime() == null) {
                farmingBlockComponent.setLastTickGameTime(worldTimeResource.getGameTime());
                blockChunkComponent.markNeedsSaving();
            }
            index = blockStateInfoComponent.getIndex();
            int x = ChunkUtil.xFromBlockInColumn((int)index);
            int y = ChunkUtil.yFromBlockInColumn((int)index);
            int z = ChunkUtil.zFromBlockInColumn((int)index);
            BlockComponentChunk blockComponentChunk = (BlockComponentChunk)commandBuffer.getComponent(chunkRef, BlockComponentChunk.getComponentType());
            assert (blockComponentChunk != null);
            ChunkColumn chunkColumnComponent = (ChunkColumn)commandBuffer.getComponent(chunkRef, ChunkColumn.getComponentType());
            assert (chunkColumnComponent != null);
            Ref section = chunkColumnComponent.getSection(ChunkUtil.chunkCoordinate((int)y));
            if (section == null) {
                return;
            }
            BlockSection blockSectionComponent = (BlockSection)commandBuffer.getComponent(section, BlockSection.getComponentType());
            assert (blockSectionComponent != null);
            FarmingUtil.tickFarming(commandBuffer, blockChunkComponent, blockSectionComponent, (Ref<ChunkStore>)section, ref, farmingBlockComponent, x, y, z, true);
        }

        public void onEntityRemove(@Nonnull Ref<ChunkStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
        }

        @Nonnull
        public Query<ChunkStore> getQuery() {
            return this.query;
        }
    }

    public static class OnSoilAdded
    extends RefSystem<ChunkStore> {
        @Nonnull
        private final ComponentType<ChunkStore, BlockModule.BlockStateInfo> blockStateInfoComponentType;
        @Nonnull
        private final ComponentType<ChunkStore, TilledSoilBlock> tilledSoilBlockComponentType;
        @Nonnull
        private final Query<ChunkStore> query;

        public OnSoilAdded(@Nonnull ComponentType<ChunkStore, BlockModule.BlockStateInfo> blockStateInfoComponentType, @Nonnull ComponentType<ChunkStore, TilledSoilBlock> tilledSoilBlockComponentType) {
            this.blockStateInfoComponentType = blockStateInfoComponentType;
            this.tilledSoilBlockComponentType = tilledSoilBlockComponentType;
            this.query = Query.and((Query[])new Query[]{blockStateInfoComponentType, tilledSoilBlockComponentType});
        }

        public void onEntityAdded(@Nonnull Ref<ChunkStore> ref, @Nonnull AddReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
            TilledSoilBlock soilComponent = (TilledSoilBlock)commandBuffer.getComponent(ref, this.tilledSoilBlockComponentType);
            assert (soilComponent != null);
            BlockModule.BlockStateInfo blockStateInfoComponent = (BlockModule.BlockStateInfo)commandBuffer.getComponent(ref, this.blockStateInfoComponentType);
            assert (blockStateInfoComponent != null);
            Ref chunkRef = blockStateInfoComponent.getChunkRef();
            if (!chunkRef.isValid()) {
                return;
            }
            if (!soilComponent.isPlanted()) {
                int index = blockStateInfoComponent.getIndex();
                int x = ChunkUtil.xFromBlockInColumn((int)index);
                int y = ChunkUtil.yFromBlockInColumn((int)index);
                int z = ChunkUtil.zFromBlockInColumn((int)index);
                BlockChunk blockChunkComponent = (BlockChunk)commandBuffer.getComponent(chunkRef, BlockChunk.getComponentType());
                assert (blockChunkComponent != null);
                BlockSection blockSection = blockChunkComponent.getSectionAtBlockY(y);
                Instant decayTime = soilComponent.getDecayTime();
                if (decayTime == null) {
                    int blockId = blockSection.get(x, y, z);
                    BlockType blockType = (BlockType)BlockType.getAssetMap().getAsset(blockId);
                    FarmingSystems.updateSoilDecayTime(commandBuffer, soilComponent, blockType);
                }
                if (decayTime == null) {
                    return;
                }
                blockSection.scheduleTick(ChunkUtil.indexBlock((int)x, (int)y, (int)z), decayTime);
            }
        }

        public void onEntityRemove(@Nonnull Ref<ChunkStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
        }

        @Nonnull
        public Query<ChunkStore> getQuery() {
            return this.query;
        }
    }
}

