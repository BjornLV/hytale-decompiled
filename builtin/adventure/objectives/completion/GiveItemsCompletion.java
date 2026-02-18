/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.objectives.completion;

import com.hypixel.hytale.builtin.adventure.objectives.Objective;
import com.hypixel.hytale.builtin.adventure.objectives.completion.ObjectiveCompletion;
import com.hypixel.hytale.builtin.adventure.objectives.config.completion.GiveItemsCompletionAsset;
import com.hypixel.hytale.builtin.adventure.objectives.historydata.ItemObjectiveRewardHistoryData;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.ItemWithAllMetadata;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.Entity;
import com.hypixel.hytale.server.core.entity.EntityUtils;
import com.hypixel.hytale.server.core.entity.LivingEntity;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.container.SimpleItemContainer;
import com.hypixel.hytale.server.core.io.PacketHandler;
import com.hypixel.hytale.server.core.modules.item.ItemModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.NotificationUtil;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;

public class GiveItemsCompletion
extends ObjectiveCompletion {
    public GiveItemsCompletion(@Nonnull GiveItemsCompletionAsset asset) {
        super(asset);
    }

    @Override
    @Nonnull
    public GiveItemsCompletionAsset getAsset() {
        return (GiveItemsCompletionAsset)super.getAsset();
    }

    @Override
    public void handle(@Nonnull Objective objective, @Nonnull ComponentAccessor<EntityStore> componentAccessor) {
        World world = Universe.get().getWorld(objective.getWorldUUID());
        if (world == null) {
            return;
        }
        Store store = world.getEntityStore().getStore();
        boolean showItemNotification = world.getGameplayConfig().getShowItemPickupNotifications();
        objective.forEachParticipant((participantReference, asset, objectiveHistoryData) -> {
            Entity entity = EntityUtils.getEntity((Ref)participantReference, (ComponentAccessor)componentAccessor);
            if (!(entity instanceof LivingEntity)) {
                return;
            }
            LivingEntity livingEntity = (LivingEntity)entity;
            Inventory inventory = livingEntity.getInventory();
            List itemStacks = ItemModule.get().getRandomItemDrops(asset.getDropListId());
            SimpleItemContainer.addOrDropItemStacks((ComponentAccessor)store, (Ref)participantReference, (ItemContainer)inventory.getCombinedHotbarFirst(), (List)itemStacks);
            Player playerComponent = (Player)componentAccessor.getComponent(participantReference, Player.getComponentType());
            if (playerComponent != null) {
                PlayerRef playerRefComponent = (PlayerRef)componentAccessor.getComponent(participantReference, PlayerRef.getComponentType());
                assert (playerRefComponent != null);
                UUIDComponent uuidComponent = (UUIDComponent)store.getComponent(participantReference, UUIDComponent.getComponentType());
                assert (uuidComponent != null);
                UUID uuid = uuidComponent.getUuid();
                for (ItemStack itemStack : itemStacks) {
                    objectiveHistoryData.addRewardForPlayerUUID(uuid, new ItemObjectiveRewardHistoryData(itemStack.getItemId(), itemStack.getQuantity()));
                    if (!showItemNotification) continue;
                    Message itemNameMessage = Message.translation((String)itemStack.getItem().getTranslationKey());
                    NotificationUtil.sendNotification((PacketHandler)playerRefComponent.getPacketHandler(), (Message)Message.translation((String)"server.objectives.itemObjectiveCompletion").param("item", itemNameMessage), null, (ItemWithAllMetadata)itemStack.toPacket());
                }
            }
        }, this.getAsset(), objective.getObjectiveHistoryData());
    }

    @Override
    @Nonnull
    public String toString() {
        return "GiveItemsCompletion{} " + super.toString();
    }
}

