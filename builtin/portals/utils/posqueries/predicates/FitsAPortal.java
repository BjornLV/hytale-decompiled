/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.portals.utils.posqueries.predicates;

import com.hypixel.hytale.builtin.portals.utils.posqueries.PositionPredicate;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.BlockMaterial;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.modules.collision.WorldUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.ChunkColumn;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import javax.annotation.Nonnull;

public class FitsAPortal
implements PositionPredicate {
    @Nonnull
    private static final int[] THREES = new int[]{-1, 0, 1};

    @Override
    public boolean test(@Nonnull World world, @Nonnull Vector3d point) {
        return FitsAPortal.check(world, point);
    }

    public static boolean check(@Nonnull World world, @Nonnull Vector3d point) {
        ChunkStore chunkStore = world.getChunkStore();
        for (int x : THREES) {
            for (int z : THREES) {
                for (int y = -1; y <= 3; ++y) {
                    BlockMaterial wanted;
                    Vector3i rel = point.toVector3i().add(x, y, z);
                    long chunkIndex = ChunkUtil.indexChunkFromBlock((int)rel.x, (int)rel.z);
                    WorldChunk chunk = world.getChunk(chunkIndex);
                    if (chunk == null) {
                        return false;
                    }
                    Ref chunkRef = chunk.getReference();
                    if (chunkRef == null || !chunkRef.isValid()) {
                        return false;
                    }
                    Store chunkStoreAccessor = chunkStore.getStore();
                    ChunkColumn chunkColumnComponent = (ChunkColumn)chunkStoreAccessor.getComponent(chunkRef, ChunkColumn.getComponentType());
                    if (chunkColumnComponent == null) {
                        return false;
                    }
                    BlockChunk blockChunkComponent = (BlockChunk)chunkStoreAccessor.getComponent(chunkRef, BlockChunk.getComponentType());
                    if (blockChunkComponent == null) {
                        return false;
                    }
                    int fluidId = WorldUtil.getFluidIdAtPosition((ComponentAccessor)chunkStoreAccessor, (ChunkColumn)chunkColumnComponent, (int)rel.x, (int)rel.y, (int)rel.z);
                    if (fluidId != 0) {
                        return false;
                    }
                    BlockSection blockSectionComponent = blockChunkComponent.getSectionAtBlockY(rel.y);
                    int blockId = blockSectionComponent.get(rel.x, rel.y, rel.z);
                    BlockType blockType = (BlockType)BlockType.getAssetMap().getAsset(blockId);
                    if (blockType == null) {
                        return false;
                    }
                    BlockMaterial blockMaterial = wanted = y < 0 ? BlockMaterial.Solid : BlockMaterial.Empty;
                    if (blockType.getMaterial() == wanted) continue;
                    return false;
                }
            }
        }
        return true;
    }
}

