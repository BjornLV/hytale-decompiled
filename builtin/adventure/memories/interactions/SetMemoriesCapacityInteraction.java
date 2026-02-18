/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.memories.interactions;

import com.hypixel.hytale.builtin.adventure.memories.component.PlayerMemories;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.ToClientPacket;
import com.hypixel.hytale.protocol.WaitForDataFrom;
import com.hypixel.hytale.protocol.packets.player.UpdateMemoriesFeatureStatus;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.io.PacketHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.util.NotificationUtil;
import javax.annotation.Nonnull;

public class SetMemoriesCapacityInteraction
extends SimpleInstantInteraction {
    @Nonnull
    private static final String NOTIFICATION_ICON_MEMORIES = "NotificationIcons/MemoriesIcon.png";
    @Nonnull
    private static final Message MESSAGE_SERVER_MEMORIES_GENERAL_FEATURE_UNLOCKED_NOTIFICATION = Message.translation((String)"server.memories.general.featureUnlockedNotification");
    @Nonnull
    private static final Message MESSAGE_SERVER_MEMORIES_GENERAL_FEATURE_UNLOCKED_MESSAGE = Message.translation((String)"server.memories.general.featureUnlockedMessage");
    @Nonnull
    public static final BuilderCodec<SetMemoriesCapacityInteraction> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(SetMemoriesCapacityInteraction.class, SetMemoriesCapacityInteraction::new, (BuilderCodec)SimpleInstantInteraction.CODEC).documentation("Sets how many memories a player can store.")).appendInherited(new KeyedCodec("Capacity", (Codec)Codec.INTEGER), (i, s) -> {
        i.capacity = s;
    }, i -> i.capacity, (i, parent) -> {
        i.capacity = parent.capacity;
    }).documentation("Defines the amount of memories that a player can store.").add()).build();
    private int capacity;

    protected void firstRun(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nonnull CooldownHandler cooldownHandler) {
        PlayerRef playerRefComponent;
        Ref ref = context.getEntity();
        CommandBuffer commandBuffer = context.getCommandBuffer();
        assert (commandBuffer != null);
        PlayerMemories memoriesComponent = (PlayerMemories)commandBuffer.ensureAndGetComponent(ref, PlayerMemories.getComponentType());
        if (this.capacity <= memoriesComponent.getMemoriesCapacity()) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        int previousCapacity = memoriesComponent.getMemoriesCapacity();
        memoriesComponent.setMemoriesCapacity(this.capacity);
        if (previousCapacity <= 0 && (playerRefComponent = (PlayerRef)commandBuffer.getComponent(ref, PlayerRef.getComponentType())) != null) {
            PacketHandler playerConnection = playerRefComponent.getPacketHandler();
            playerConnection.writeNoCache((ToClientPacket)new UpdateMemoriesFeatureStatus(true));
            NotificationUtil.sendNotification((PacketHandler)playerConnection, (Message)MESSAGE_SERVER_MEMORIES_GENERAL_FEATURE_UNLOCKED_NOTIFICATION, null, (String)NOTIFICATION_ICON_MEMORIES);
            playerRefComponent.sendMessage(MESSAGE_SERVER_MEMORIES_GENERAL_FEATURE_UNLOCKED_MESSAGE);
        }
        context.getState().state = InteractionState.Finished;
    }

    @Nonnull
    public WaitForDataFrom getWaitForDataFrom() {
        return WaitForDataFrom.Server;
    }

    public String toString() {
        return super.toString();
    }
}

