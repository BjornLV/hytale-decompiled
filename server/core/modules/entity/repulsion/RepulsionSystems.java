/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.entity.repulsion;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.OrderPriority;
import com.hypixel.hytale.component.dependency.SystemDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.component.system.HolderSystem;
import com.hypixel.hytale.component.system.RefChangeSystem;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.math.vector.Vector2d;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.protocol.ChangeVelocityType;
import com.hypixel.hytale.protocol.ComponentUpdateType;
import com.hypixel.hytale.protocol.RepulsionUpdate;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.repulsion.Repulsion;
import com.hypixel.hytale.server.core.modules.entity.repulsion.RepulsionConfig;
import com.hypixel.hytale.server.core.modules.entity.system.PlayerSpatialSystem;
import com.hypixel.hytale.server.core.modules.entity.tracker.EntityTrackerSystems;
import com.hypixel.hytale.server.core.modules.physics.component.Velocity;
import com.hypixel.hytale.server.core.modules.physics.systems.IVelocityModifyingSystem;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class RepulsionSystems {

    public static class RepulsionTicker
    extends EntityTickingSystem<EntityStore>
    implements IVelocityModifyingSystem {
        private final ComponentType<EntityStore, Repulsion> repulsionComponentType;
        private final ComponentType<EntityStore, TransformComponent> transformComponentComponentType;
        @Nonnull
        private final Query<EntityStore> query;
        @Nonnull
        private final Set<Dependency<EntityStore>> dependencies;
        private final ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> spatialComponent;

        public RepulsionTicker(ComponentType<EntityStore, Repulsion> repulsionComponentType, ComponentType<EntityStore, TransformComponent> transformComponentComponentType, ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> spatialComponent) {
            this.repulsionComponentType = repulsionComponentType;
            this.transformComponentComponentType = transformComponentComponentType;
            this.query = Query.and((Query[])new Query[]{repulsionComponentType, transformComponentComponentType});
            this.spatialComponent = spatialComponent;
            this.dependencies = Set.of(new SystemDependency(Order.AFTER, PlayerSpatialSystem.class, OrderPriority.CLOSEST));
        }

        @Nonnull
        public Set<Dependency<EntityStore>> getDependencies() {
            return this.dependencies;
        }

        @Nullable
        public SystemGroup<EntityStore> getGroup() {
            return EntityTrackerSystems.QUEUE_UPDATE_GROUP;
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            Repulsion repulsionComponent = (Repulsion)archetypeChunk.getComponent(index, this.repulsionComponentType);
            assert (repulsionComponent != null);
            int repulsionConfigIndex = repulsionComponent.getRepulsionConfigIndex();
            if (repulsionConfigIndex == -1) {
                return;
            }
            RepulsionConfig repulsion = (RepulsionConfig)RepulsionConfig.getAssetMap().getAsset(repulsionConfigIndex);
            float radius = repulsion.radius;
            TransformComponent transformComponent = (TransformComponent)archetypeChunk.getComponent(index, this.transformComponentComponentType);
            assert (transformComponent != null);
            Vector2d position = new Vector2d(transformComponent.getPosition().x, transformComponent.getPosition().z);
            SpatialResource spatialResource = (SpatialResource)store.getResource(this.spatialComponent);
            ObjectArrayList results = new ObjectArrayList();
            spatialResource.getSpatialStructure().ordered(transformComponent.getPosition(), (double)radius, (List)results);
            for (Ref entityRef : results) {
                double distance;
                Vector2d entityPosition;
                TransformComponent entityTransformComponent = (TransformComponent)commandBuffer.getComponent(entityRef, this.transformComponentComponentType);
                if (entityTransformComponent == null || (entityPosition = new Vector2d(entityTransformComponent.getPosition().x, entityTransformComponent.getPosition().z)).equals(position) || (distance = position.distanceTo(entityPosition)) < 0.1) continue;
                double fraction = ((double)radius - distance) / (double)radius;
                float maxForce = repulsion.maxForce;
                int flip = 1;
                if (maxForce < 0.0f) {
                    flip = -1;
                    maxForce *= (float)flip;
                }
                double force = Math.max((double)repulsion.minForce, (double)maxForce * fraction);
                Vector2d push = entityPosition.subtract(position);
                push.normalize();
                push.scale(force *= (double)flip);
                Velocity entityVelocityComponent = (Velocity)commandBuffer.getComponent(entityRef, Velocity.getComponentType());
                if (entityVelocityComponent == null) continue;
                Vector3d addedVelocity = new Vector3d((float)push.x, 0.0, (float)push.y);
                entityVelocityComponent.addInstruction(addedVelocity, null, ChangeVelocityType.Add);
            }
        }
    }

    public static class EntityTrackerRemove
    extends RefChangeSystem<EntityStore, Repulsion> {
        private final ComponentType<EntityStore, Repulsion> componentType;
        private final ComponentType<EntityStore, EntityTrackerSystems.Visible> visibleComponentType;
        @Nonnull
        private final Query<EntityStore> query;

        public EntityTrackerRemove(ComponentType<EntityStore, EntityTrackerSystems.Visible> visibleComponentType, ComponentType<EntityStore, Repulsion> componentType) {
            this.visibleComponentType = visibleComponentType;
            this.componentType = componentType;
            this.query = Query.and((Query[])new Query[]{visibleComponentType, componentType});
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        @Nonnull
        public ComponentType<EntityStore, Repulsion> componentType() {
            return this.componentType;
        }

        public void onComponentAdded(@Nonnull Ref<EntityStore> ref, @Nonnull Repulsion component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }

        public void onComponentSet(@Nonnull Ref<EntityStore> ref, Repulsion oldComponent, @Nonnull Repulsion newComponent, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }

        public void onComponentRemoved(@Nonnull Ref<EntityStore> ref, @Nonnull Repulsion component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            for (EntityTrackerSystems.EntityViewer viewer : ((EntityTrackerSystems.Visible)store.getComponent(ref, this.visibleComponentType)).visibleTo.values()) {
                viewer.queueRemove(ref, ComponentUpdateType.Repulsion);
            }
        }
    }

    public static class EntityTrackerUpdate
    extends EntityTickingSystem<EntityStore> {
        private final ComponentType<EntityStore, EntityTrackerSystems.Visible> visibleComponentType;
        private final ComponentType<EntityStore, Repulsion> componentType;
        @Nonnull
        private final Query<EntityStore> query;

        public EntityTrackerUpdate(ComponentType<EntityStore, EntityTrackerSystems.Visible> visibleComponentType, ComponentType<EntityStore, Repulsion> componentType) {
            this.visibleComponentType = visibleComponentType;
            this.componentType = componentType;
            this.query = Query.and((Query[])new Query[]{visibleComponentType, componentType});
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

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            EntityTrackerSystems.Visible visible = (EntityTrackerSystems.Visible)archetypeChunk.getComponent(index, this.visibleComponentType);
            Repulsion repulsion = (Repulsion)archetypeChunk.getComponent(index, this.componentType);
            if (repulsion.consumeNetworkOutdated()) {
                EntityTrackerUpdate.queueUpdatesFor((Ref<EntityStore>)archetypeChunk.getReferenceTo(index), repulsion, visible.visibleTo);
            } else if (!visible.newlyVisibleTo.isEmpty()) {
                EntityTrackerUpdate.queueUpdatesFor((Ref<EntityStore>)archetypeChunk.getReferenceTo(index), repulsion, visible.newlyVisibleTo);
            }
        }

        private static void queueUpdatesFor(Ref<EntityStore> ref, @Nonnull Repulsion repulsion, @Nonnull Map<Ref<EntityStore>, EntityTrackerSystems.EntityViewer> visibleTo) {
            RepulsionUpdate update = new RepulsionUpdate(repulsion.getRepulsionConfigIndex());
            for (EntityTrackerSystems.EntityViewer viewer : visibleTo.values()) {
                viewer.queueUpdate(ref, update);
            }
        }
    }

    public static class PlayerSetup
    extends HolderSystem<EntityStore> {
        private final ComponentType<EntityStore, Repulsion> componentType;
        @Nonnull
        private final Query<EntityStore> query;

        public PlayerSetup(ComponentType<EntityStore, Repulsion> componentType, ComponentType<EntityStore, Player> playerComponentType) {
            this.componentType = componentType;
            this.query = Query.and((Query[])new Query[]{playerComponentType, Query.not(componentType)});
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public void onEntityAdd(@Nonnull Holder<EntityStore> holder, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store) {
            World world = ((EntityStore)store.getExternalData()).getWorld();
            int repulsionConfigIndex = world.getGameplayConfig().getPlayerConfig().getRepulsionConfigIndex();
            if (repulsionConfigIndex == -1) {
                if (holder.getComponent(this.componentType) != null) {
                    holder.removeComponent(this.componentType);
                }
            } else {
                RepulsionConfig repulsion = (RepulsionConfig)RepulsionConfig.getAssetMap().getAsset(repulsionConfigIndex);
                if (holder.getComponent(this.componentType) != null) {
                    holder.removeComponent(this.componentType);
                }
                holder.addComponent(this.componentType, (Component)new Repulsion(repulsion));
            }
        }

        public void onEntityRemoved(@Nonnull Holder<EntityStore> holder, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store) {
        }
    }
}

