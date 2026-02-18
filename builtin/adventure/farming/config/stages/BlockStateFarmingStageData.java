/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.farming.config.stages;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.farming.FarmingStageData;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.ChunkSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockStateFarmingStageData
extends FarmingStageData {
    @Nonnull
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    @Nonnull
    public static final BuilderCodec<BlockStateFarmingStageData> CODEC = ((BuilderCodec.Builder)BuilderCodec.builder(BlockStateFarmingStageData.class, BlockStateFarmingStageData::new, (BuilderCodec)FarmingStageData.BASE_CODEC).append(new KeyedCodec("State", (Codec)Codec.STRING), (stage, block) -> {
        stage.state = block;
    }, stage -> stage.state).add()).build();
    protected String state;

    public String getState() {
        return this.state;
    }

    public void apply(@Nonnull ComponentAccessor<ChunkStore> commandBuffer, @Nonnull Ref<ChunkStore> sectionRef, @Nonnull Ref<ChunkStore> blockRef, int x, int y, int z, @Nullable FarmingStageData previousStage) {
        super.apply(commandBuffer, sectionRef, blockRef, x, y, z, previousStage);
        ChunkSection chunkSectionComponent = (ChunkSection)commandBuffer.getComponent(sectionRef, ChunkSection.getComponentType());
        if (chunkSectionComponent == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing chunk section component when applying state farming stage at (%d, %d, %d)", (Object)x, (Object)y, (Object)z);
            return;
        }
        WorldChunk worldChunkComponent = (WorldChunk)commandBuffer.getComponent(chunkSectionComponent.getChunkColumnReference(), WorldChunk.getComponentType());
        if (worldChunkComponent == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing world chunk component when applying state farming stage at (%d, %d, %d)", (Object)x, (Object)y, (Object)z);
            return;
        }
        int originBlockId = worldChunkComponent.getBlock(x, y, z);
        BlockType originBlockType = (BlockType)BlockType.getAssetMap().getAsset(originBlockId);
        if (originBlockType == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing origin block type for block ID '%s' when applying state farming stage at (%d, %d, %d)", (Object)String.valueOf(originBlockId), (Object)x, (Object)y, (Object)z);
            return;
        }
        BlockType blockType = originBlockType.getBlockForState(this.state);
        if (blockType == null) {
            ((HytaleLogger.Api)LOGGER.at(Level.WARNING).atMostEvery(1, TimeUnit.MINUTES)).log("Missing new block type '%s' when applying state farming stage at (%d, %d, %d)", (Object)this.state, (Object)x, (Object)y, (Object)z);
            return;
        }
        int newBlockId = BlockType.getAssetMap().getIndex((Object)blockType.getId());
        if (originBlockId == newBlockId) {
            return;
        }
        int rotationIndex = worldChunkComponent.getRotationIndex(x, y, z);
        ((ChunkStore)commandBuffer.getExternalData()).getWorld().execute(() -> worldChunkComponent.setBlock(x, y, z, newBlockId, blockType, rotationIndex, 0, 2));
    }

    @Nonnull
    public String toString() {
        return "BlockStateFarmingStageData{state='" + this.state + "'} " + super.toString();
    }
}

