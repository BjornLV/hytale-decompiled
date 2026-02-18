/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.entity.player;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.OrderPriority;
import com.hypixel.hytale.component.dependency.SystemDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.component.spatial.SpatialStructure;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.entity.InteractionChain;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.InteractionManager;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.modules.entity.DespawnComponent;
import com.hypixel.hytale.server.core.modules.entity.component.Interactable;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.modules.entity.item.PickupItemComponent;
import com.hypixel.hytale.server.core.modules.entity.item.PreventPickup;
import com.hypixel.hytale.server.core.modules.entity.system.PlayerSpatialSystem;
import com.hypixel.hytale.server.core.modules.interaction.InteractionModule;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.modules.time.TimeResource;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;

public class PlayerItemEntityPickupSystem
extends EntityTickingSystem<EntityStore> {
    @Nonnull
    private final ComponentType<EntityStore, ItemComponent> itemComponentType;
    @Nonnull
    private final ComponentType<EntityStore, Player> playerComponentType;
    @Nonnull
    private final ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> playerSpatialComponent;
    @Nonnull
    private final ComponentType<EntityStore, InteractionManager> interactionManagerType;
    @Nonnull
    private final Set<Dependency<EntityStore>> dependencies;
    @Nonnull
    private final Query<EntityStore> query;

    public PlayerItemEntityPickupSystem(@Nonnull ComponentType<EntityStore, ItemComponent> itemComponentType, @Nonnull ComponentType<EntityStore, Player> playerComponentType, @Nonnull ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> playerSpatialComponent) {
        this.itemComponentType = itemComponentType;
        this.playerComponentType = playerComponentType;
        this.interactionManagerType = InteractionModule.get().getInteractionManagerComponent();
        this.playerSpatialComponent = playerSpatialComponent;
        this.dependencies = Set.of(new SystemDependency(Order.AFTER, PlayerSpatialSystem.class, OrderPriority.CLOSEST));
        this.query = Query.and((Query[])new Query[]{itemComponentType, TransformComponent.getComponentType(), Query.not(Interactable.getComponentType()), Query.not(PickupItemComponent.getComponentType()), Query.not(PreventPickup.getComponentType())});
    }

    @Nonnull
    public Set<Dependency<EntityStore>> getDependencies() {
        return this.dependencies;
    }

    @Nonnull
    public Query<EntityStore> getQuery() {
        return this.query;
    }

    public boolean isParallel(int archetypeChunkSize, int taskCount) {
        return false;
    }

    public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        Ref itemRef = archetypeChunk.getReferenceTo(index);
        ItemComponent itemComponent = (ItemComponent)archetypeChunk.getComponent(index, this.itemComponentType);
        assert (itemComponent != null);
        if (!itemComponent.pollPickupDelay(dt)) {
            return;
        }
        if (!itemComponent.pollPickupThrottle(dt)) {
            return;
        }
        TimeResource timeResource = (TimeResource)commandBuffer.getResource(TimeResource.getResourceType());
        SpatialResource playerSpatialResource = (SpatialResource)store.getResource(this.playerSpatialComponent);
        SpatialStructure spatialStructure = playerSpatialResource.getSpatialStructure();
        TransformComponent transformComponent = (TransformComponent)archetypeChunk.getComponent(index, TransformComponent.getComponentType());
        assert (transformComponent != null);
        Vector3d itemEntityPosition = transformComponent.getPosition();
        DespawnComponent despawnComponent = (DespawnComponent)archetypeChunk.getComponent(index, DespawnComponent.getComponentType());
        float pickupRadius = itemComponent.getPickupRadius((ComponentAccessor<EntityStore>)commandBuffer);
        ItemStack itemStack = itemComponent.getItemStack();
        Item item = itemStack.getItem();
        String interactions = item.getInteractions().get((Object)InteractionType.Pickup);
        if (interactions != null) {
            Ref targetRef = (Ref)spatialStructure.closest(itemEntityPosition);
            if (targetRef == null) {
                return;
            }
            TransformComponent targetTransformComponent = (TransformComponent)store.getComponent(targetRef, TransformComponent.getComponentType());
            assert (targetTransformComponent != null);
            InteractionManager targetInteractionManagerComponent = (InteractionManager)store.getComponent(targetRef, this.interactionManagerType);
            assert (targetInteractionManagerComponent != null);
            Vector3d targetPosition = targetTransformComponent.getPosition();
            double distance = targetPosition.distanceTo(itemEntityPosition);
            if (distance > (double)pickupRadius) {
                return;
            }
            Ref reference = archetypeChunk.getReferenceTo(index);
            commandBuffer.run(_store -> {
                InteractionContext context = InteractionContext.forInteraction(targetInteractionManagerComponent, (Ref<EntityStore>)targetRef, InteractionType.Pickup, (ComponentAccessor<EntityStore>)commandBuffer);
                InteractionChain chain = targetInteractionManagerComponent.initChain(InteractionType.Pickup, context, RootInteraction.getRootInteractionOrUnknown(interactions), false);
                context.getMetaStore().putMetaObject(Interaction.TARGET_ENTITY, reference);
                targetInteractionManagerComponent.executeChain((Ref<EntityStore>)reference, commandBuffer, chain);
                _store.removeEntity(reference, RemoveReason.REMOVE);
            });
            return;
        }
        ObjectList targetPlayerRefs = SpatialResource.getThreadLocalReferenceList();
        spatialStructure.ordered(itemEntityPosition, (double)pickupRadius, (List)targetPlayerRefs);
        for (Ref targetPlayerRef : targetPlayerRefs) {
            if (store.getArchetype(targetPlayerRef).contains(DeathComponent.getComponentType())) continue;
            Player playerComponent = (Player)store.getComponent(targetPlayerRef, this.playerComponentType);
            assert (playerComponent != null);
            ItemStackTransaction transaction = playerComponent.giveItem(itemStack, (Ref<EntityStore>)targetPlayerRef, (ComponentAccessor<EntityStore>)commandBuffer);
            ItemStack remainder = transaction.getRemainder();
            if (ItemStack.isEmpty(remainder)) {
                itemComponent.setRemovedByPlayerPickup(true);
                commandBuffer.removeEntity(itemRef, RemoveReason.REMOVE);
                playerComponent.notifyPickupItem((Ref<EntityStore>)targetPlayerRef, itemStack, itemEntityPosition, (ComponentAccessor<EntityStore>)commandBuffer);
                Holder<EntityStore> pickupItemHolder = ItemComponent.generatePickedUpItem((Ref<EntityStore>)itemRef, commandBuffer, (Ref<EntityStore>)targetPlayerRef, itemEntityPosition);
                if (pickupItemHolder == null) break;
                commandBuffer.addEntity(pickupItemHolder, AddReason.SPAWN);
                break;
            }
            if (remainder.equals(itemStack)) continue;
            int quantity = itemStack.getQuantity() - remainder.getQuantity();
            itemStack = remainder;
            itemComponent.setItemStack(remainder);
            float newLifetime = itemComponent.computeLifetimeSeconds((ComponentAccessor<EntityStore>)commandBuffer);
            DespawnComponent.trySetDespawn(commandBuffer, timeResource, (Ref<EntityStore>)itemRef, despawnComponent, Float.valueOf(newLifetime));
            Holder<EntityStore> pickupItemHolder = ItemComponent.generatePickedUpItem((Ref<EntityStore>)itemRef, commandBuffer, (Ref<EntityStore>)targetPlayerRef, itemEntityPosition);
            if (pickupItemHolder != null) {
                commandBuffer.addEntity(pickupItemHolder, AddReason.SPAWN);
            }
            if (quantity <= 0) continue;
            playerComponent.notifyPickupItem((Ref<EntityStore>)targetPlayerRef, itemStack.withQuantity(quantity), itemEntityPosition, (ComponentAccessor<EntityStore>)commandBuffer);
        }
    }
}

