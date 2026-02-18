/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.entity.system;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Resource;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefChangeSystem;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.protocol.ComponentUpdateType;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.protocol.RespondToHitUpdate;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.RespondToHit;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerSettings;
import com.hypixel.hytale.server.core.modules.entity.tracker.EntityTrackerSystems;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class RespondToHitSystems {

    public static class OnPlayerSettingsChange
    extends RefChangeSystem<EntityStore, PlayerSettings> {
        @Nonnull
        public ComponentType<EntityStore, PlayerSettings> componentType() {
            return PlayerSettings.getComponentType();
        }

        public void onComponentAdded(@Nonnull Ref<EntityStore> ref, @Nonnull PlayerSettings component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            Player player = (Player)commandBuffer.getComponent(ref, Player.getComponentType());
            if (player.getGameMode() != GameMode.Creative) {
                return;
            }
            if (component.creativeSettings().respondToHit()) {
                commandBuffer.ensureComponent(ref, RespondToHit.getComponentType());
            } else {
                commandBuffer.tryRemoveComponent(ref, RespondToHit.getComponentType());
            }
        }

        public void onComponentSet(@Nonnull Ref<EntityStore> ref, @Nullable PlayerSettings oldComponent, @Nonnull PlayerSettings newComponent, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            Player player = (Player)commandBuffer.getComponent(ref, Player.getComponentType());
            if (player.getGameMode() != GameMode.Creative) {
                return;
            }
            if (newComponent.creativeSettings().respondToHit()) {
                commandBuffer.ensureComponent(ref, RespondToHit.getComponentType());
            } else {
                commandBuffer.tryRemoveComponent(ref, RespondToHit.getComponentType());
            }
        }

        public void onComponentRemoved(@Nonnull Ref<EntityStore> ref, @Nonnull PlayerSettings component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }

        @Nullable
        public Query<EntityStore> getQuery() {
            return Player.getComponentType();
        }
    }

    public static class EntityTrackerAddAndRemove
    extends RefChangeSystem<EntityStore, RespondToHit> {
        private final ComponentType<EntityStore, RespondToHit> respondToHitComponentType = RespondToHit.getComponentType();
        private final ComponentType<EntityStore, EntityTrackerSystems.Visible> visibleComponentType;
        @Nonnull
        private final Query<EntityStore> query;

        public EntityTrackerAddAndRemove(ComponentType<EntityStore, EntityTrackerSystems.Visible> visibleComponentType) {
            this.visibleComponentType = visibleComponentType;
            this.query = Query.and((Query[])new Query[]{visibleComponentType, this.respondToHitComponentType});
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        @Nonnull
        public ComponentType<EntityStore, RespondToHit> componentType() {
            return this.respondToHitComponentType;
        }

        public void onComponentAdded(@Nonnull Ref<EntityStore> ref, @Nonnull RespondToHit component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            ((QueueResource)commandBuffer.getResource(QueueResource.getResourceType())).queue.add(ref);
        }

        public void onComponentSet(@Nonnull Ref<EntityStore> ref, RespondToHit oldComponent, @Nonnull RespondToHit newComponent, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }

        public void onComponentRemoved(@Nonnull Ref<EntityStore> ref, @Nonnull RespondToHit component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            for (EntityTrackerSystems.EntityViewer viewer : ((EntityTrackerSystems.Visible)store.getComponent(ref, this.visibleComponentType)).visibleTo.values()) {
                viewer.queueRemove(ref, ComponentUpdateType.RespondToHit);
            }
        }
    }

    public static class EntityTrackerUpdate
    extends EntityTickingSystem<EntityStore> {
        private final ComponentType<EntityStore, EntityTrackerSystems.Visible> componentType;
        @Nonnull
        private final Query<EntityStore> query;

        public EntityTrackerUpdate(ComponentType<EntityStore, EntityTrackerSystems.Visible> componentType) {
            this.componentType = componentType;
            this.query = Query.and((Query[])new Query[]{componentType, RespondToHit.getComponentType()});
        }

        @Nullable
        public SystemGroup<EntityStore> getGroup() {
            return EntityTrackerSystems.QUEUE_UPDATE_GROUP;
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public boolean isParallel(int archetypeChunkSize, int taskCount) {
            return EntityTickingSystem.maybeUseParallel((int)archetypeChunkSize, (int)taskCount);
        }

        public void tick(float dt, int systemIndex, @Nonnull Store<EntityStore> store) {
            super.tick(dt, systemIndex, store);
            ((QueueResource)store.getResource(QueueResource.getResourceType())).queue.clear();
        }

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            EntityTrackerSystems.Visible visible = (EntityTrackerSystems.Visible)archetypeChunk.getComponent(index, this.componentType);
            Ref ref = archetypeChunk.getReferenceTo(index);
            if (((QueueResource)commandBuffer.getResource(QueueResource.getResourceType())).queue.remove(ref)) {
                EntityTrackerUpdate.queueUpdatesFor((Ref<EntityStore>)ref, visible.visibleTo);
            } else if (!visible.newlyVisibleTo.isEmpty()) {
                EntityTrackerUpdate.queueUpdatesFor((Ref<EntityStore>)ref, visible.newlyVisibleTo);
            }
        }

        private static void queueUpdatesFor(Ref<EntityStore> ref, @Nonnull Map<Ref<EntityStore>, EntityTrackerSystems.EntityViewer> visibleTo) {
            RespondToHitUpdate update = new RespondToHitUpdate();
            for (EntityTrackerSystems.EntityViewer viewer : visibleTo.values()) {
                viewer.queueUpdate(ref, update);
            }
        }
    }

    public static class QueueResource
    implements Resource<EntityStore> {
        private final Set<Ref<EntityStore>> queue = ConcurrentHashMap.newKeySet();

        public static ResourceType<EntityStore, QueueResource> getResourceType() {
            return EntityModule.get().getRespondToHitQueueResourceType();
        }

        @Nonnull
        public Resource<EntityStore> clone() {
            return new QueueResource();
        }
    }
}

