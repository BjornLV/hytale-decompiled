/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.farming.config.modifiers;

import com.hypixel.hytale.builtin.adventure.farming.states.TilledSoilBlock;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.farming.GrowthModifierAsset;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockComponentChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.ChunkSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import javax.annotation.Nonnull;

public class FertilizerGrowthModifierAsset
extends GrowthModifierAsset {
    @Nonnull
    public static final BuilderCodec<FertilizerGrowthModifierAsset> CODEC = BuilderCodec.builder(FertilizerGrowthModifierAsset.class, FertilizerGrowthModifierAsset::new, (BuilderCodec)ABSTRACT_CODEC).build();

    public double getCurrentGrowthMultiplier(@Nonnull CommandBuffer<ChunkStore> commandBuffer, @Nonnull Ref<ChunkStore> sectionRef, @Nonnull Ref<ChunkStore> blockRef, int x, int y, int z, boolean initialTick) {
        ChunkSection chunkSectionComponent = (ChunkSection)commandBuffer.getComponent(sectionRef, ChunkSection.getComponentType());
        assert (chunkSectionComponent != null);
        Ref chunkRef = chunkSectionComponent.getChunkColumnReference();
        if (chunkRef == null || !chunkRef.isValid()) {
            return 1.0;
        }
        BlockComponentChunk blockComponentChunk = (BlockComponentChunk)commandBuffer.getComponent(chunkRef, BlockComponentChunk.getComponentType());
        if (blockComponentChunk == null) {
            return 1.0;
        }
        int chunkIndexBelow = ChunkUtil.indexBlockInColumn((int)x, (int)(y - 1), (int)z);
        Ref blockBelowRef = blockComponentChunk.getEntityReference(chunkIndexBelow);
        if (blockBelowRef == null || !blockBelowRef.isValid()) {
            return 1.0;
        }
        TilledSoilBlock belowTilledSoilComponent = (TilledSoilBlock)commandBuffer.getComponent(blockBelowRef, TilledSoilBlock.getComponentType());
        if (belowTilledSoilComponent != null && belowTilledSoilComponent.isFertilized()) {
            return super.getCurrentGrowthMultiplier(commandBuffer, sectionRef, blockRef, x, y, z, initialTick);
        }
        return 1.0;
    }
}

