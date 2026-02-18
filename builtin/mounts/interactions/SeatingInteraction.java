/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.mounts.interactions;

import com.hypixel.hytale.builtin.mounts.BlockMountAPI;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.BlockPosition;
import com.hypixel.hytale.protocol.BlockSoundEvent;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocksound.config.BlockSoundSet;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SeatingInteraction
extends SimpleBlockInteraction {
    @Nonnull
    public static final BuilderCodec<SeatingInteraction> CODEC = ((BuilderCodec.Builder)BuilderCodec.builder(SeatingInteraction.class, SeatingInteraction::new, (BuilderCodec)SimpleBlockInteraction.CODEC).documentation("Arranges perfect seating accommodations")).build();

    protected void interactWithBlock(@Nonnull World world, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull InteractionType type, @Nonnull InteractionContext context, @Nullable ItemStack itemInHand, @Nonnull Vector3i targetBlock, @Nonnull CooldownHandler cooldownHandler) {
        Ref ref = context.getEntity();
        Player player = (Player)commandBuffer.getComponent(ref, Player.getComponentType());
        if (player == null) {
            return;
        }
        BlockPosition rawTarget = (BlockPosition)context.getMetaStore().getMetaObject(TARGET_BLOCK_RAW);
        Vector3f whereWasHit = new Vector3f((float)rawTarget.x + 0.5f, (float)rawTarget.y + 0.5f, (float)rawTarget.z + 0.5f);
        BlockMountAPI.BlockMountResult result = BlockMountAPI.mountOnBlock((Ref<EntityStore>)ref, commandBuffer, targetBlock, whereWasHit);
        if (result == BlockMountAPI.DidNotMount.ALREADY_MOUNTED) {
            int soundEventIndex = SoundEvent.getAssetMap().getIndex((Object)"SFX_Creative_Play_Add_Mask");
            SoundUtil.playSoundEvent2d((Ref)ref, (int)soundEventIndex, (SoundCategory)SoundCategory.SFX, commandBuffer);
        } else if (result instanceof BlockMountAPI.Mounted) {
            String seatSoundId;
            BlockMountAPI.Mounted mounted = (BlockMountAPI.Mounted)result;
            BlockSoundSet soundSet = (BlockSoundSet)BlockSoundSet.getAssetMap().getAsset(mounted.blockType().getBlockSoundSetIndex());
            String string = seatSoundId = soundSet == null ? null : (String)soundSet.getSoundEventIds().getOrDefault(BlockSoundEvent.Walk, null);
            if (seatSoundId != null) {
                int soundEventIndex = SoundEvent.getAssetMap().getIndex((Object)seatSoundId);
                SoundUtil.playSoundEvent3dToPlayer((Ref)ref, (int)soundEventIndex, (SoundCategory)SoundCategory.SFX, (Vector3d)targetBlock.toVector3d(), commandBuffer);
            }
        } else {
            player.sendMessage(Message.translation((String)"server.interactions.didNotMount").param("state", result.toString()));
        }
    }

    protected void simulateInteractWithBlock(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nullable ItemStack itemInHand, @Nonnull World world, @Nonnull Vector3i targetBlock) {
    }
}

