/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.farming.config.stages;

import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.map.BlockTypeAssetMap;
import com.hypixel.hytale.builtin.adventure.farming.states.FarmingBlock;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.common.map.IWeightedElement;
import com.hypixel.hytale.common.map.IWeightedMap;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.FastRandom;
import com.hypixel.hytale.math.util.HashUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.BlockMaterial;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.Rotation;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RotationTuple;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.farming.FarmingStageData;
import com.hypixel.hytale.server.core.codec.WeightedMapCodec;
import com.hypixel.hytale.server.core.prefab.PrefabRotation;
import com.hypixel.hytale.server.core.prefab.PrefabStore;
import com.hypixel.hytale.server.core.prefab.selection.buffer.PrefabBufferCall;
import com.hypixel.hytale.server.core.prefab.selection.buffer.PrefabBufferUtil;
import com.hypixel.hytale.server.core.prefab.selection.buffer.impl.IPrefabBuffer;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.accessor.ChunkAccessor;
import com.hypixel.hytale.server.core.universe.world.accessor.LocalCachedChunkAccessor;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.chunk.section.ChunkSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.util.PrefabUtil;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PrefabFarmingStageData
extends FarmingStageData {
    @Nonnull
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    public static final float MIN_VOLUME_PREFAB = 125.0f;
    public static final float MAX_VOLUME_PREFAB = 1000.0f;
    public static final float MIN_BROKEN_PARTICLE_RATE = 0.25f;
    public static final float MAX_BROKEN_PARTICLE_RATE = 0.75f;
    @Nonnull
    private static final String[] EMPTY_REPLACE_MASK = new String[0];
    @Nonnull
    public static final BuilderCodec<PrefabFarmingStageData> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(PrefabFarmingStageData.class, PrefabFarmingStageData::new, (BuilderCodec)FarmingStageData.BASE_CODEC).append(new KeyedCodec("Prefabs", (Codec)new WeightedMapCodec(PrefabStage.CODEC, (IWeightedElement[])PrefabStage.EMPTY_ARRAY)), (stage, prefabStages) -> {
        stage.prefabStages = prefabStages;
    }, stage -> stage.prefabStages).add()).append(new KeyedCodec("ReplaceMaskTags", (Codec)new ArrayCodec((Codec)Codec.STRING, String[]::new)), (stage, replaceMask) -> {
        stage.replaceMaskTags = replaceMask;
    }, stage -> stage.replaceMaskTags).add()).afterDecode(PrefabFarmingStageData::processConfig)).build();
    protected IWeightedMap<PrefabStage> prefabStages;
    private String[] replaceMaskTags = EMPTY_REPLACE_MASK;
    private int[] replaceMaskTagIndices;

    private static double computeParticlesRate(@Nonnull IPrefabBuffer prefab) {
        double xLength = prefab.getMaxX() - prefab.getMinX();
        double yLength = prefab.getMaxY() - prefab.getMinY();
        double zLength = prefab.getMaxZ() - prefab.getMinZ();
        double volume = xLength * yLength * zLength;
        double ratio = -5.714285653084517E-4;
        double rate = (volume - 125.0) * -5.714285653084517E-4;
        return MathUtil.clamp((double)(rate + 0.75), (double)0.25, (double)0.75);
    }

    private static boolean isPrefabBlockIntact(@Nonnull LocalCachedChunkAccessor chunkAccessor, int worldX, int worldY, int worldZ, int blockX, int blockY, int blockZ, int blockId, int rotation, @Nonnull PrefabRotation prefabRotation) {
        int globalX = prefabRotation.getX(blockX, blockZ) + worldX;
        int globalY = blockY + worldY;
        int globalZ = prefabRotation.getZ(blockX, blockZ) + worldZ;
        BlockType blockType = (BlockType)BlockType.getAssetMap().getAsset(blockId);
        if (blockType == null || blockType.getMaterial() == BlockMaterial.Empty) {
            return true;
        }
        long chunkIndex = ChunkUtil.indexChunkFromBlock((int)globalX, (int)globalZ);
        WorldChunk worldChunkComponent = chunkAccessor.getNonTickingChunk(chunkIndex);
        if (worldChunkComponent == null) {
            return false;
        }
        int worldBlockId = worldChunkComponent.getBlock(globalX, globalY, globalZ);
        if (worldBlockId != blockId) {
            return false;
        }
        int expectedRotation = prefabRotation.getRotation(rotation);
        int worldRotation = worldChunkComponent.getRotationIndex(globalX, globalY, globalZ);
        return worldRotation == expectedRotation;
    }

    private static boolean isPrefabIntact(@Nonnull IPrefabBuffer prefabBuffer, @Nonnull LocalCachedChunkAccessor chunkAccessor, int worldX, int worldY, int worldZ, @Nonnull PrefabRotation prefabRotation, @Nonnull FastRandom random) {
        return prefabBuffer.forEachRaw(IPrefabBuffer.iterateAllColumns(), (blockX, blockY, blockZ, blockId, chance, holder, supportValue, rotation, filler, t) -> PrefabFarmingStageData.isPrefabBlockIntact(chunkAccessor, worldX, worldY, worldZ, blockX, blockY, blockZ, blockId, rotation, prefabRotation), (fluidX, fluidY, fluidZ, fluidId, level, o) -> true, null, (Object)new PrefabBufferCall((Random)random, prefabRotation));
    }

    public IWeightedMap<PrefabStage> getPrefabStages() {
        return this.prefabStages;
    }

    public void apply(@Nonnull ComponentAccessor<ChunkStore> commandBuffer, @Nonnull Ref<ChunkStore> sectionRef, @Nonnull Ref<ChunkStore> blockRef, int x, int y, int z, @Nullable FarmingStageData previousStage) {
        FarmingBlock farmingBlockComponent = (FarmingBlock)commandBuffer.getComponent(blockRef, FarmingBlock.getComponentType());
        if (farmingBlockComponent == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing farming block component when applying prefab farming stage at (%d, %d, %d)", (Object)x, (Object)y, (Object)z);
            return;
        }
        IPrefabBuffer prefabBuffer = this.getCachedPrefab(x, y, z, farmingBlockComponent.getGeneration());
        BlockSection blockSection = (BlockSection)commandBuffer.getComponent(sectionRef, BlockSection.getComponentType());
        int randomRotation = HashUtil.randomInt((long)x, (long)y, (long)z, (int)Rotation.VALUES.length);
        RotationTuple yaw = RotationTuple.of((Rotation)Rotation.VALUES[randomRotation], (Rotation)Rotation.None);
        ChunkSection chunkSectionComponent = (ChunkSection)commandBuffer.getComponent(sectionRef, ChunkSection.getComponentType());
        if (chunkSectionComponent == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing chunk section component when applying prefab farming stage at (%d, %d, %d)", (Object)x, (Object)y, (Object)z);
            return;
        }
        int worldX = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getX(), (int)x);
        int worldY = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getY(), (int)y);
        int worldZ = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getZ(), (int)z);
        if (farmingBlockComponent.getPreviousBlockType() == null) {
            farmingBlockComponent.setPreviousBlockType(((BlockType)BlockType.getAssetMap().getAsset(blockSection.get(x, y, z))).getId());
        }
        double xLength = prefabBuffer.getMaxX() - prefabBuffer.getMinX();
        double zLength = prefabBuffer.getMaxZ() - prefabBuffer.getMinZ();
        int prefabRadius = (int)MathUtil.fastFloor((double)(0.5 * Math.sqrt(xLength * xLength + zLength * zLength)));
        World world = ((ChunkStore)commandBuffer.getExternalData()).getWorld();
        LocalCachedChunkAccessor chunkAccessor = LocalCachedChunkAccessor.atWorldCoords((ChunkAccessor)world, (int)x, (int)z, (int)prefabRadius);
        FastRandom random = new FastRandom();
        PrefabRotation prefabRotation = PrefabRotation.fromRotation((Rotation)yaw.yaw());
        BlockTypeAssetMap blockTypeMap = BlockType.getAssetMap();
        if (previousStage instanceof PrefabFarmingStageData) {
            PrefabFarmingStageData oldPrefab = (PrefabFarmingStageData)previousStage;
            IPrefabBuffer oldPrefabBuffer = oldPrefab.getCachedPrefab(worldX, worldY, worldZ, farmingBlockComponent.getGeneration() - 1);
            double brokenParticlesRate = PrefabFarmingStageData.computeParticlesRate(prefabBuffer);
            world.execute(() -> {
                boolean isIntact = PrefabFarmingStageData.isPrefabIntact(oldPrefabBuffer, chunkAccessor, worldX, worldY, worldZ, prefabRotation, random);
                if (!isIntact) {
                    return;
                }
                boolean isUnobstructed = prefabBuffer.compare((px, py, pz, blockId, stateWrapper, chance, rotation, filler, secondBlockId, secondStateWrapper, secondChance, secondRotation, secondFiller, prefabBufferCall) -> {
                    int bx = worldX + px;
                    int by = worldY + py;
                    int bz = worldZ + pz;
                    if ((secondBlockId == 0 || secondBlockId == Integer.MIN_VALUE) && blockId != 0 && blockId != Integer.MIN_VALUE) {
                        long chunkIndex = ChunkUtil.indexChunkFromBlock((int)bx, (int)bz);
                        WorldChunk nonTickingChunk = chunkAccessor.getNonTickingChunk(chunkIndex);
                        if (nonTickingChunk == null) {
                            return false;
                        }
                        int worldBlock = nonTickingChunk.getBlock(bx, by, bz);
                        return !this.doesBlockObstruct(blockId, worldBlock);
                    }
                    return true;
                }, new PrefabBufferCall((Random)random, prefabRotation), oldPrefabBuffer);
                if (!isUnobstructed) {
                    return;
                }
                prefabBuffer.compare((px, py, pz, blockId, stateWrapper, chance, rotation, filler, secondBlockId, secondStateWrapper, secondChance, secondRotation, secondFiller, prefabBufferCall) -> {
                    int bx = worldX + px;
                    int by = worldY + py;
                    int bz = worldZ + pz;
                    long chunkIndex = ChunkUtil.indexChunkFromBlock((int)bx, (int)bz);
                    WorldChunk nonTickingChunk = chunkAccessor.getNonTickingChunk(chunkIndex);
                    if (nonTickingChunk == null) {
                        return true;
                    }
                    int updatedSetBlockSettings = 2;
                    if (random.nextDouble() > brokenParticlesRate) {
                        updatedSetBlockSettings |= 4;
                    }
                    if (blockId != 0 && blockId != Integer.MIN_VALUE) {
                        BlockType block = (BlockType)blockTypeMap.getAsset(blockId);
                        if (block == null) {
                            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Invalid block ID %d in prefab at (%d, %d, %d) for farming stage at (%d, %d, %d)", (Object)blockId, (Object)px, (Object)py, (Object)pz, (Object)worldX, (Object)worldY, (Object)worldZ);
                            return true;
                        }
                        if (filler != 0) {
                            return true;
                        }
                        int worldBlock = nonTickingChunk.getBlock(bx, by, bz);
                        if (!(secondBlockId != 0 && secondBlockId != Integer.MIN_VALUE || this.canReplace(worldBlock, (BlockTypeAssetMap<String, BlockType>)blockTypeMap))) {
                            return true;
                        }
                        nonTickingChunk.setBlock(bx, by, bz, blockId, block, rotation, filler, updatedSetBlockSettings);
                        if (stateWrapper != null) {
                            nonTickingChunk.setState(bx, by, bz, stateWrapper.clone());
                        }
                    } else if (secondBlockId != 0 && secondBlockId != Integer.MIN_VALUE) {
                        nonTickingChunk.breakBlock(bx, by, bz, updatedSetBlockSettings);
                    }
                    return true;
                }, new PrefabBufferCall((Random)random, prefabRotation), oldPrefabBuffer);
            });
            return;
        }
        super.apply(commandBuffer, sectionRef, blockRef, x, y, z, previousStage);
        world.execute(() -> {
            boolean isUnObstructed = prefabBuffer.forEachRaw(IPrefabBuffer.iterateAllColumns(), (blockX, blockY, blockZ, blockId, chance, holder, supportValue, rotation, filler, t) -> {
                int bx = worldX + prefabRotation.getX(blockX, blockZ);
                int by = worldY + blockY;
                int bz = worldZ + prefabRotation.getX(blockZ, blockX);
                if (blockId == 0 || blockId == Integer.MIN_VALUE) {
                    return true;
                }
                long chunkIndex = ChunkUtil.indexChunkFromBlock((int)bx, (int)bz);
                WorldChunk nonTickingWorldChunkComponent = chunkAccessor.getNonTickingChunk(chunkIndex);
                if (nonTickingWorldChunkComponent == null) {
                    return false;
                }
                int worldBlock = nonTickingWorldChunkComponent.getBlock(bx, by, bz);
                return !this.doesBlockObstruct(blockId, worldBlock);
            }, (fluidX, fluidY, fluidZ, fluidId, level, o) -> true, null, (Object)new PrefabBufferCall((Random)random, prefabRotation));
            if (!isUnObstructed) {
                return;
            }
            prefabBuffer.forEach(IPrefabBuffer.iterateAllColumns(), (blockX, blockY, blockZ, blockId, holder, supportValue, rotation, filler, t, fluidId, fluidLevel) -> {
                int bx = worldX + blockX;
                int by = worldY + blockY;
                int bz = worldZ + blockZ;
                long chunkIndex = ChunkUtil.indexChunkFromBlock((int)bx, (int)bz);
                WorldChunk nonTickingWorldChunkComponent = chunkAccessor.getNonTickingChunk(chunkIndex);
                if (nonTickingWorldChunkComponent == null) {
                    return;
                }
                if (blockId != 0 && blockId != Integer.MIN_VALUE) {
                    BlockType blockTypeAsset = (BlockType)blockTypeMap.getAsset(blockId);
                    if (blockTypeAsset == null) {
                        ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Invalid block ID %d in prefab at (%d, %d, %d) for farming stage at (%d, %d, %d)", (Object)blockId, (Object)blockX, (Object)blockY, (Object)blockZ, (Object)worldX, (Object)worldY, (Object)worldZ);
                        return;
                    }
                    if (filler != 0) {
                        return;
                    }
                    int worldBlock = nonTickingWorldChunkComponent.getBlock(bx, by, bz);
                    if (!this.canReplace(worldBlock, (BlockTypeAssetMap<String, BlockType>)blockTypeMap)) {
                        return;
                    }
                    nonTickingWorldChunkComponent.setBlock(bx, by, bz, blockId, blockTypeAsset, rotation, filler, 2);
                    if (holder != null) {
                        nonTickingWorldChunkComponent.setState(bx, by, bz, holder.clone());
                    }
                }
            }, null, null, new PrefabBufferCall((Random)random, prefabRotation));
        });
    }

    private boolean doesBlockObstruct(int blockId, int worldBlockId) {
        BlockTypeAssetMap assetMap = BlockType.getAssetMap();
        BlockType blockType = (BlockType)assetMap.getAsset(blockId);
        if (blockType == null || blockType.getMaterial() == BlockMaterial.Empty) {
            return false;
        }
        return !this.canReplace(worldBlockId, (BlockTypeAssetMap<String, BlockType>)assetMap);
    }

    private boolean canReplace(int worldBlockId, @Nonnull BlockTypeAssetMap<String, BlockType> assetMap) {
        BlockType worldBlockType = (BlockType)assetMap.getAsset(worldBlockId);
        if (worldBlockType == null || worldBlockType.getMaterial() == BlockMaterial.Empty) {
            return true;
        }
        for (int tagIndex : this.replaceMaskTagIndices) {
            if (!assetMap.getIndexesForTag(tagIndex).contains(worldBlockId)) continue;
            return true;
        }
        return false;
    }

    public void remove(@Nonnull ComponentAccessor<ChunkStore> commandBuffer, @Nonnull Ref<ChunkStore> sectionRef, @Nonnull Ref<ChunkStore> blockRef, int x, int y, int z) {
        super.remove(commandBuffer, sectionRef, blockRef, x, y, z);
        ChunkSection chunkSectionComponent = (ChunkSection)commandBuffer.getComponent(sectionRef, ChunkSection.getComponentType());
        if (chunkSectionComponent == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing chunk section component when removing prefab farming stage at (%d, %d, %d)", (Object)x, (Object)y, (Object)z);
            return;
        }
        int worldX = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getX(), (int)x);
        int worldY = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getY(), (int)y);
        int worldZ = ChunkUtil.worldCoordFromLocalCoord((int)chunkSectionComponent.getZ(), (int)z);
        FarmingBlock farmingBlockComponent = (FarmingBlock)commandBuffer.getComponent(blockRef, FarmingBlock.getComponentType());
        if (farmingBlockComponent == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing farming block component when removing prefab farming stage at (%d, %d, %d)", (Object)worldX, (Object)worldY, (Object)worldZ);
            return;
        }
        IPrefabBuffer prefab = this.getCachedPrefab(worldX, worldY, worldZ, farmingBlockComponent.getGeneration() - 1);
        BlockSection blockSectionComponent = (BlockSection)commandBuffer.getComponent(sectionRef, BlockSection.getComponentType());
        if (blockSectionComponent == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing block section component when removing prefab farming stage at (%d, %d, %d)", (Object)worldX, (Object)worldY, (Object)worldZ);
            return;
        }
        RotationTuple rotation = blockSectionComponent.getRotation(x, y, z);
        double rate = PrefabFarmingStageData.computeParticlesRate(prefab);
        World world = ((ChunkStore)commandBuffer.getExternalData()).getWorld();
        world.execute(() -> PrefabUtil.remove((IPrefabBuffer)prefab, (World)world, (Vector3i)new Vector3i(worldX, worldY, worldZ), (Rotation)rotation.yaw(), (boolean)true, (Random)new FastRandom(), (int)2, (double)rate));
    }

    @Nonnull
    private IPrefabBuffer getCachedPrefab(int x, int y, int z, int generation) {
        return PrefabBufferUtil.getCached((Path)((PrefabStage)this.prefabStages.get(HashUtil.random((long)x, (long)y, (long)z, (long)generation))).getResolvedPath());
    }

    private void processConfig() {
        this.replaceMaskTagIndices = new int[this.replaceMaskTags.length];
        for (int i = 0; i < this.replaceMaskTags.length; ++i) {
            this.replaceMaskTagIndices[i] = AssetRegistry.getOrCreateTagIndex((String)this.replaceMaskTags[i]);
        }
    }

    @Nonnull
    public String toString() {
        return "PrefabFarmingStageData{replaceMaskTags=" + Arrays.toString(this.replaceMaskTags) + ", prefabStages=" + String.valueOf(this.prefabStages) + "}";
    }

    public static class PrefabStage
    implements IWeightedElement {
        @Nonnull
        public static final PrefabStage[] EMPTY_ARRAY = new PrefabStage[0];
        @Nonnull
        public static final Codec<PrefabStage> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(PrefabStage.class, PrefabStage::new).append(new KeyedCodec("Weight", (Codec)Codec.INTEGER), (prefabStage, integer) -> {
            prefabStage.weight = integer;
        }, prefabStage -> prefabStage.weight).addValidator(Validators.greaterThanOrEqual((Comparable)Integer.valueOf(1))).add()).append(new KeyedCodec("Path", (Codec)Codec.STRING), (prefabStage, s) -> {
            prefabStage.path = s;
        }, prefabStage -> prefabStage.path).addValidator(Validators.nonNull()).add()).build();
        protected int weight = 1;
        protected String path;

        public double getWeight() {
            return this.weight;
        }

        @Nonnull
        public Path getResolvedPath() {
            Path assetPath = PrefabStore.get().findAssetPrefabPath(this.path);
            if (assetPath == null) {
                throw new IllegalStateException("Invalid prefab path: " + this.path);
            }
            return assetPath;
        }

        @Nonnull
        public String toString() {
            return "PrefabStage{weight=" + this.weight + ", path='" + this.path + "'}";
        }
    }
}

