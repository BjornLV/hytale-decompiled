/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.farming.interactions;

import com.hypixel.hytale.builtin.adventure.farming.states.FarmingBlock;
import com.hypixel.hytale.builtin.adventure.farming.states.TilledSoilBlock;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.WaitForDataFrom;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class UseWateringCanInteraction
extends SimpleBlockInteraction {
    @Nonnull
    public static final BuilderCodec<UseWateringCanInteraction> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(UseWateringCanInteraction.class, UseWateringCanInteraction::new, (BuilderCodec)SimpleBlockInteraction.CODEC).documentation("Waters the target farmable block.")).addField(new KeyedCodec("Duration", (Codec)Codec.LONG), (interaction, duration) -> {
        interaction.duration = duration;
    }, interaction -> interaction.duration)).addField(new KeyedCodec("RefreshModifiers", (Codec)Codec.STRING_ARRAY), (interaction, refreshModifiers) -> {
        interaction.refreshModifiers = refreshModifiers;
    }, interaction -> interaction.refreshModifiers)).build();
    protected long duration;
    protected String[] refreshModifiers;

    @Nonnull
    public WaitForDataFrom getWaitForDataFrom() {
        return WaitForDataFrom.Server;
    }

    protected void interactWithBlock(@Nonnull World world, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull InteractionType type, @Nonnull InteractionContext context, @Nullable ItemStack itemInHand, @Nonnull Vector3i targetBlock, @Nonnull CooldownHandler cooldownHandler) {
        int z;
        int x = targetBlock.getX();
        long chunkIndex = ChunkUtil.indexChunkFromBlock((int)x, (int)(z = targetBlock.getZ()));
        WorldChunk worldChunk = world.getChunk(chunkIndex);
        if (worldChunk == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        Ref blockRef = worldChunk.getBlockComponentEntity(x, targetBlock.getY(), z);
        if (blockRef == null) {
            blockRef = BlockModule.ensureBlockEntity((WorldChunk)worldChunk, (int)targetBlock.x, (int)targetBlock.y, (int)targetBlock.z);
        }
        if (blockRef == null || !blockRef.isValid()) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        Store chunkStore = world.getChunkStore().getStore();
        WorldTimeResource worldTimeResource = (WorldTimeResource)commandBuffer.getResource(WorldTimeResource.getResourceType());
        TilledSoilBlock tilledSoilBlockComponent = (TilledSoilBlock)chunkStore.getComponent(blockRef, TilledSoilBlock.getComponentType());
        if (tilledSoilBlockComponent != null) {
            Instant wateredUntil = worldTimeResource.getGameTime().plus(this.duration, ChronoUnit.SECONDS);
            tilledSoilBlockComponent.setWateredUntil(wateredUntil);
            worldChunk.setTicking(x, targetBlock.getY(), z, true);
            worldChunk.getBlockChunk().getSectionAtBlockY(targetBlock.y).scheduleTick(ChunkUtil.indexBlock((int)x, (int)targetBlock.y, (int)z), wateredUntil);
            worldChunk.setTicking(x, targetBlock.getY() + 1, z, true);
            return;
        }
        FarmingBlock farmingBlockComponent = (FarmingBlock)chunkStore.getComponent(blockRef, FarmingBlock.getComponentType());
        if (farmingBlockComponent == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        Ref soilBlockRef = worldChunk.getBlockComponentEntity(x, targetBlock.getY() - 1, z);
        if (soilBlockRef == null || !soilBlockRef.isValid()) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        tilledSoilBlockComponent = (TilledSoilBlock)chunkStore.getComponent(soilBlockRef, TilledSoilBlock.getComponentType());
        if (tilledSoilBlockComponent == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        Instant wateredUntil = worldTimeResource.getGameTime().plus(this.duration, ChronoUnit.SECONDS);
        tilledSoilBlockComponent.setWateredUntil(wateredUntil);
        worldChunk.getBlockChunk().getSectionAtBlockY(targetBlock.y - 1).scheduleTick(ChunkUtil.indexBlock((int)x, (int)(targetBlock.y - 1), (int)z), wateredUntil);
        worldChunk.setTicking(x, targetBlock.getY() - 1, z, true);
        worldChunk.setTicking(x, targetBlock.getY(), z, true);
    }

    protected void simulateInteractWithBlock(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nullable ItemStack itemInHand, @Nonnull World world, @Nonnull Vector3i targetBlock) {
    }
}

