/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.npc.interactions;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.blackboard.Blackboard;
import com.hypixel.hytale.server.npc.blackboard.view.interaction.InteractionView;
import com.hypixel.hytale.server.npc.blackboard.view.interaction.ReservationStatus;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import java.util.logging.Level;
import javax.annotation.Nonnull;

public class UseNPCInteraction
extends SimpleInstantInteraction {
    public static final BuilderCodec<UseNPCInteraction> CODEC = ((BuilderCodec.Builder)BuilderCodec.builder(UseNPCInteraction.class, UseNPCInteraction::new, (BuilderCodec)SimpleInstantInteraction.CODEC).documentation("Interacts with a target NPC.")).build();
    public static final String DEFAULT_ID = "*UseNPC";
    public static final RootInteraction DEFAULT_ROOT = new RootInteraction("*UseNPC", new String[]{"*UseNPC"});

    public UseNPCInteraction(String id) {
        super(id);
    }

    protected UseNPCInteraction() {
    }

    protected final void firstRun(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nonnull CooldownHandler cooldownHandler) {
        Ref ref = context.getEntity();
        CommandBuffer commandBuffer = context.getCommandBuffer();
        Player playerComponent = (Player)commandBuffer.getComponent(ref, Player.getComponentType());
        if (playerComponent == null) {
            HytaleLogger.getLogger().at(Level.INFO).log("UseNPCInteraction requires a Player but was used for: %s", (Object)ref);
            context.getState().state = InteractionState.Failed;
            return;
        }
        Ref targetRef = context.getTargetEntity();
        if (targetRef == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        NPCEntity npcComponent = (NPCEntity)commandBuffer.getComponent(targetRef, NPCEntity.getComponentType());
        if (npcComponent == null) {
            HytaleLogger.getLogger().at(Level.INFO).log("UseNPCInteraction requires a target NPCEntity but was used for: %s", (Object)targetRef);
            context.getState().state = InteractionState.Failed;
            return;
        }
        if (!npcComponent.getRole().getStateSupport().willInteractWith((Ref<EntityStore>)ref)) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        InteractionView interactionView = ((Blackboard)commandBuffer.getResource(Blackboard.getResourceType())).getView(InteractionView.class, 0L);
        if (interactionView.getReservationStatus((Ref<EntityStore>)targetRef, (Ref<EntityStore>)ref, (ComponentAccessor<EntityStore>)commandBuffer) == ReservationStatus.RESERVED_OTHER) {
            playerComponent.sendMessage(Message.translation((String)"server.npc.npc.isBusy").param("roleName", npcComponent.getRoleName()));
            context.getState().state = InteractionState.Failed;
            return;
        }
        npcComponent.getRole().getStateSupport().addInteraction(playerComponent);
    }

    @Nonnull
    public String toString() {
        return "UseNPCInteraction{} " + super.toString();
    }
}

