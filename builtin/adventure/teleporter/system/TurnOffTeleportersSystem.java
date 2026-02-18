/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.teleporter.system;

import com.hypixel.hytale.builtin.adventure.teleporter.component.Teleporter;
import com.hypixel.hytale.builtin.teleport.TeleportPlugin;
import com.hypixel.hytale.builtin.teleport.Warp;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.AndQuery;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import javax.annotation.Nonnull;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public class TurnOffTeleportersSystem
extends RefSystem<ChunkStore> {
    public static final Query<ChunkStore> QUERY = Query.and((Query[])new Query[]{Teleporter.getComponentType(), BlockModule.BlockStateInfo.getComponentType()});

    public void onEntityAdded(@Nonnull Ref<ChunkStore> ref, @Nonnull AddReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
        if (reason == AddReason.LOAD) {
            TurnOffTeleportersSystem.updatePortalBlocksInWorld(((ChunkStore)store.getExternalData()).getWorld());
        }
    }

    public void onEntityRemove(@Nonnull Ref<ChunkStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
        if (reason == RemoveReason.REMOVE) {
            TurnOffTeleportersSystem.updatePortalBlocksInWorld(((ChunkStore)store.getExternalData()).getWorld());
        }
    }

    public static void updatePortalBlocksInWorld(World world) {
        Store store = world.getChunkStore().getStore();
        AndQuery entityQuery = Query.and((Query[])new Query[]{Teleporter.getComponentType(), BlockModule.BlockStateInfo.getComponentType()});
        store.forEachChunk((Query)entityQuery, (archetypeChunk, commandBuffer) -> {
            for (int i = 0; i < archetypeChunk.size(); ++i) {
                Ref ref = archetypeChunk.getReferenceTo(i);
                TurnOffTeleportersSystem.updatePortalBlockInWorld((Ref<ChunkStore>)ref, (ComponentAccessor<ChunkStore>)commandBuffer);
            }
        });
    }

    private static void updatePortalBlockInWorld(Ref<ChunkStore> ref, ComponentAccessor<ChunkStore> store) {
        if (!ref.isValid()) {
            return;
        }
        Teleporter teleporter = (Teleporter)store.getComponent(ref, Teleporter.getComponentType());
        BlockModule.BlockStateInfo blockState = (BlockModule.BlockStateInfo)store.getComponent(ref, BlockModule.BlockStateInfo.getComponentType());
        TurnOffTeleportersSystem.updatePortalBlockInWorld(store, teleporter, blockState);
    }

    public static void updatePortalBlockInWorld(ComponentAccessor<ChunkStore> store, Teleporter teleporter, BlockModule.BlockStateInfo blockStateInfo) {
        String desiredState;
        int z;
        int y;
        Ref chunkRef = blockStateInfo.getChunkRef();
        if (!chunkRef.isValid()) {
            return;
        }
        WorldChunk worldChunkComponent = (WorldChunk)store.getComponent(chunkRef, WorldChunk.getComponentType());
        if (worldChunkComponent == null) {
            return;
        }
        int index = blockStateInfo.getIndex();
        int x = ChunkUtil.xFromBlockInColumn((int)index);
        BlockType blockType = worldChunkComponent.getBlockType(x, y = ChunkUtil.yFromBlockInColumn((int)index), z = ChunkUtil.zFromBlockInColumn((int)index));
        if (blockType == null) {
            return;
        }
        String warpId = teleporter.getWarp();
        Warp destinationWarp = warpId == null ? null : TeleportPlugin.get().getWarps().get(warpId);
        String currentState = blockType.getStateForBlock(blockType);
        String string = desiredState = destinationWarp == null ? "default" : "Active";
        if (!desiredState.equals(currentState)) {
            worldChunkComponent.setBlockInteractionState(x, y, z, blockType, desiredState, false);
            blockStateInfo.markNeedsSaving(store);
        }
        if (destinationWarp == null) {
            teleporter.setWarp(null);
            blockStateInfo.markNeedsSaving(store);
        }
    }

    @NullableDecl
    public Query<ChunkStore> getQuery() {
        return QUERY;
    }
}

