/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.interactions;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import javax.annotation.Nonnull;

public class PickupItemInteraction
extends SimpleInstantInteraction {
    public static final BuilderCodec<PickupItemInteraction> CODEC = ((BuilderCodec.Builder)BuilderCodec.builder(PickupItemInteraction.class, PickupItemInteraction::new, (BuilderCodec)SimpleInstantInteraction.CODEC).documentation("Picks up an item entity and adds it to the player's inventory.")).build();
    public static final String DEFAULT_ID = "*PickupItem";
    public static final RootInteraction DEFAULT_ROOT = new RootInteraction("*PickupItem", new String[]{"*PickupItem"});

    public PickupItemInteraction(String id) {
        super(id);
    }

    protected PickupItemInteraction() {
    }

    protected final void firstRun(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nonnull CooldownHandler cooldownHandler) {
        Ref ref = context.getEntity();
        CommandBuffer commandBuffer = context.getCommandBuffer();
        Player playerComponent = (Player)commandBuffer.getComponent(ref, Player.getComponentType());
        if (playerComponent == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        Ref targetRef = context.getTargetEntity();
        if (targetRef == null || !targetRef.isValid()) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        ItemComponent itemComponent = (ItemComponent)commandBuffer.getComponent(targetRef, ItemComponent.getComponentType());
        if (itemComponent == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        TransformComponent transformComponent = (TransformComponent)commandBuffer.getComponent(targetRef, TransformComponent.getComponentType());
        if (transformComponent == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        ItemStack itemStack = itemComponent.getItemStack();
        if (ItemStack.isEmpty((ItemStack)itemStack)) {
            return;
        }
        Vector3d itemEntityPosition = transformComponent.getPosition();
        ItemStackTransaction transaction = playerComponent.giveItem(itemStack, ref, (ComponentAccessor)commandBuffer);
        ItemStack remainder = transaction.getRemainder();
        if (ItemStack.isEmpty((ItemStack)remainder)) {
            itemComponent.setRemovedByPlayerPickup(true);
            commandBuffer.removeEntity(targetRef, RemoveReason.REMOVE);
            playerComponent.notifyPickupItem(ref, itemStack, itemEntityPosition, (ComponentAccessor)commandBuffer);
            Holder pickupItemHolder = ItemComponent.generatePickedUpItem((Ref)targetRef, (ComponentAccessor)commandBuffer, (Ref)ref, (Vector3d)itemEntityPosition);
            if (pickupItemHolder != null) {
                commandBuffer.addEntity(pickupItemHolder, AddReason.SPAWN);
            }
        } else if (!remainder.equals((Object)itemStack)) {
            int quantity = itemStack.getQuantity() - remainder.getQuantity();
            itemComponent.setItemStack(remainder);
            Holder pickupItemHolder = ItemComponent.generatePickedUpItem((Ref)targetRef, (ComponentAccessor)commandBuffer, (Ref)ref, (Vector3d)itemEntityPosition);
            if (pickupItemHolder != null) {
                commandBuffer.addEntity(pickupItemHolder, AddReason.SPAWN);
            }
            if (quantity > 0) {
                playerComponent.notifyPickupItem(ref, itemStack.withQuantity(quantity), itemEntityPosition, (ComponentAccessor)commandBuffer);
            }
        }
    }

    @Nonnull
    public String toString() {
        return "PickupItemInteraction{} " + super.toString();
    }
}

