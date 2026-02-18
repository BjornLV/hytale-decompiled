/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.flock;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.math.shape.Box;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.group.EntityGroup;
import com.hypixel.hytale.server.core.event.events.ecs.ChangeGameModeEvent;
import com.hypixel.hytale.server.core.modules.debug.DebugUtils;
import com.hypixel.hytale.server.core.modules.entity.component.BoundingBox;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.flock.Flock;
import com.hypixel.hytale.server.flock.FlockMembership;
import com.hypixel.hytale.server.flock.FlockPlugin;
import java.util.UUID;
import java.util.logging.Level;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class FlockSystems {

    public static class FlockDebugSystem
    extends EntityTickingSystem<EntityStore> {
        private static final float DEBUG_SHAPE_TIME = 0.1f;
        private static final float FLOCK_VIS_RING_OUTER_RADIUS_OFFSET = 0.3f;
        private static final float FLOCK_VIS_RING_THICKNESS = 0.08f;
        private static final float FLOCK_VIS_LINE_THICKNESS = 0.04f;
        private static final int FLOCK_VIS_RING_SEGMENTS = 8;
        private static final float FLOCK_VIS_LEADER_EXTRA_RING_OFFSET = 0.15f;
        private final ComponentType<EntityStore, Flock> flockComponentType;
        private final ComponentType<EntityStore, EntityGroup> entityGroupComponentType;
        private final ComponentType<EntityStore, UUIDComponent> uuidComponentType;
        private final ComponentType<EntityStore, TransformComponent> transformComponentType;
        private final ComponentType<EntityStore, BoundingBox> boundingBoxComponentType;
        @Nonnull
        private final Query<EntityStore> query;

        public FlockDebugSystem(@Nonnull ComponentType<EntityStore, Flock> flockComponentType) {
            this.flockComponentType = flockComponentType;
            this.entityGroupComponentType = EntityGroup.getComponentType();
            this.uuidComponentType = UUIDComponent.getComponentType();
            this.transformComponentType = TransformComponent.getComponentType();
            this.boundingBoxComponentType = BoundingBox.getComponentType();
            this.query = Query.and((Query[])new Query[]{flockComponentType, this.entityGroupComponentType, this.uuidComponentType});
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public boolean isParallel(int archetypeChunkSize, int taskCount) {
            return EntityTickingSystem.maybeUseParallel((int)archetypeChunkSize, (int)taskCount);
        }

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            Flock flock = (Flock)archetypeChunk.getComponent(index, this.flockComponentType);
            assert (flock != null);
            if (!flock.hasVisFlockMember()) {
                return;
            }
            EntityGroup entityGroup = (EntityGroup)archetypeChunk.getComponent(index, this.entityGroupComponentType);
            assert (entityGroup != null);
            if (entityGroup.isDissolved() || entityGroup.size() < 2) {
                return;
            }
            UUIDComponent uuidComponent = (UUIDComponent)archetypeChunk.getComponent(index, this.uuidComponentType);
            assert (uuidComponent != null);
            World world = ((EntityStore)store.getExternalData()).getWorld();
            int colorIndex = Math.abs(uuidComponent.getUuid().hashCode()) % DebugUtils.INDEXED_COLORS.length;
            Vector3f color = DebugUtils.INDEXED_COLORS[colorIndex];
            Ref leaderRef = entityGroup.getLeaderRef();
            if (leaderRef == null || !leaderRef.isValid()) {
                return;
            }
            TransformComponent leaderTransform = (TransformComponent)store.getComponent(leaderRef, this.transformComponentType);
            BoundingBox leaderBoundingBox = (BoundingBox)store.getComponent(leaderRef, this.boundingBoxComponentType);
            if (leaderTransform == null || leaderBoundingBox == null) {
                return;
            }
            Vector3d leaderPos = leaderTransform.getPosition();
            Box leaderBox = leaderBoundingBox.getBoundingBox();
            double leaderMidY = leaderPos.y + leaderBox.max.y / 2.0;
            double leaderWidth = Math.max(leaderBox.max.x - leaderBox.min.x, leaderBox.max.z - leaderBox.min.z);
            double leaderRingOuterRadius = leaderWidth / 2.0 + (double)0.3f;
            double leaderRingInnerRadius = leaderRingOuterRadius - (double)0.08f;
            double leaderOuterRingRadius = leaderRingOuterRadius + (double)0.15f;
            double leaderOuterRingInnerRadius = leaderOuterRingRadius - (double)0.08f;
            DebugUtils.addDisc((World)world, (double)leaderPos.x, (double)leaderMidY, (double)leaderPos.z, (double)leaderRingOuterRadius, (double)leaderRingInnerRadius, (Vector3f)color, (float)0.8f, (int)8, (float)0.1f, (boolean)false);
            DebugUtils.addDisc((World)world, (double)leaderPos.x, (double)leaderMidY, (double)leaderPos.z, (double)leaderOuterRingRadius, (double)leaderOuterRingInnerRadius, (Vector3f)color, (float)0.8f, (int)8, (float)0.1f, (boolean)false);
            for (Ref memberRef : entityGroup.getMemberList()) {
                if (!memberRef.isValid() || memberRef.equals(leaderRef)) continue;
                TransformComponent memberTransform = (TransformComponent)store.getComponent(memberRef, this.transformComponentType);
                BoundingBox memberBoundingBox = (BoundingBox)store.getComponent(memberRef, this.boundingBoxComponentType);
                if (memberTransform == null || memberBoundingBox == null) continue;
                Vector3d memberPos = memberTransform.getPosition();
                Box memberBox = memberBoundingBox.getBoundingBox();
                double memberMidY = memberPos.y + memberBox.max.y / 2.0;
                double memberWidth = Math.max(memberBox.max.x - memberBox.min.x, memberBox.max.z - memberBox.min.z);
                double memberRingOuterRadius = memberWidth / 2.0 + (double)0.3f;
                double memberRingInnerRadius = memberRingOuterRadius - (double)0.08f;
                DebugUtils.addDisc((World)world, (double)memberPos.x, (double)memberMidY, (double)memberPos.z, (double)memberRingOuterRadius, (double)memberRingInnerRadius, (Vector3f)color, (float)0.8f, (int)8, (float)0.1f, (boolean)false);
                FlockDebugSystem.renderConnectingLine(world, memberPos.x, memberMidY, memberPos.z, memberRingOuterRadius, leaderPos.x, leaderMidY, leaderPos.z, leaderOuterRingRadius, color);
            }
        }

        private static void renderConnectingLine(@Nonnull World world, double memberX, double memberY, double memberZ, double memberRadius, double leaderX, double leaderY, double leaderZ, double leaderRadius, @Nonnull Vector3f color) {
            double dirX = leaderX - memberX;
            double dirZ = leaderZ - memberZ;
            double horizontalDist = Math.sqrt(dirX * dirX + dirZ * dirZ);
            if (horizontalDist < 0.001) {
                DebugUtils.addLine((World)world, (double)memberX, (double)memberY, (double)memberZ, (double)leaderX, (double)leaderY, (double)leaderZ, (Vector3f)color, (double)0.04f, (float)0.1f, (boolean)false);
                return;
            }
            double hDirX = dirX / horizontalDist;
            double hDirZ = dirZ / horizontalDist;
            double startX = memberX + hDirX * memberRadius;
            double startZ = memberZ + hDirZ * memberRadius;
            double endX = leaderX - hDirX * leaderRadius;
            double endZ = leaderZ - hDirZ * leaderRadius;
            DebugUtils.addLine((World)world, (double)startX, (double)memberY, (double)startZ, (double)endX, (double)leaderY, (double)endZ, (Vector3f)color, (double)0.04f, (float)0.1f, (boolean)false);
        }
    }

    public static class PlayerChangeGameModeEventSystem
    extends EntityEventSystem<EntityStore, ChangeGameModeEvent> {
        public PlayerChangeGameModeEventSystem() {
            super(ChangeGameModeEvent.class);
        }

        public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull ChangeGameModeEvent event) {
            if (event.getGameMode() == GameMode.Adventure) {
                return;
            }
            Ref ref = archetypeChunk.getReferenceTo(index);
            commandBuffer.tryRemoveComponent(ref, FlockMembership.getComponentType());
        }

        @Nullable
        public Query<EntityStore> getQuery() {
            return Archetype.empty();
        }
    }

    public static class Ticking
    extends EntityTickingSystem<EntityStore> {
        private final ComponentType<EntityStore, Flock> flockComponentType;

        public Ticking(ComponentType<EntityStore, Flock> flockComponentType) {
            this.flockComponentType = flockComponentType;
        }

        public Query<EntityStore> getQuery() {
            return this.flockComponentType;
        }

        public boolean isParallel(int archetypeChunkSize, int taskCount) {
            return EntityTickingSystem.maybeUseParallel((int)archetypeChunkSize, (int)taskCount);
        }

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            Flock flock = (Flock)archetypeChunk.getComponent(index, this.flockComponentType);
            flock.swapDamageDataBuffers();
        }
    }

    public static class EntityRemoved
    extends RefSystem<EntityStore> {
        private final ComponentType<EntityStore, UUIDComponent> flockIdComponentType = UUIDComponent.getComponentType();
        private final ComponentType<EntityStore, EntityGroup> entityGroupComponentType = EntityGroup.getComponentType();
        private final ComponentType<EntityStore, Flock> flockComponentType;
        private final Archetype<EntityStore> archetype;

        public EntityRemoved(ComponentType<EntityStore, Flock> flockComponentType) {
            this.flockComponentType = flockComponentType;
            this.archetype = Archetype.of((ComponentType[])new ComponentType[]{this.flockIdComponentType, this.entityGroupComponentType, flockComponentType});
        }

        public Query<EntityStore> getQuery() {
            return this.archetype;
        }

        public void onEntityAdded(@Nonnull Ref<EntityStore> ref, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }

        public void onEntityRemove(@Nonnull Ref<EntityStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            UUID flockId = ((UUIDComponent)store.getComponent(ref, this.flockIdComponentType)).getUuid();
            EntityGroup entityGroup = (EntityGroup)store.getComponent(ref, this.entityGroupComponentType);
            Flock flock = (Flock)store.getComponent(ref, this.flockComponentType);
            switch (reason) {
                case REMOVE: {
                    entityGroup.setDissolved(true);
                    for (Ref memberRef : entityGroup.getMemberList()) {
                        commandBuffer.removeComponent(memberRef, FlockMembership.getComponentType());
                        TransformComponent transformComponent = (TransformComponent)commandBuffer.getComponent(memberRef, TransformComponent.getComponentType());
                        assert (transformComponent != null);
                        transformComponent.markChunkDirty(commandBuffer);
                    }
                    flock.setRemovedStatus(Flock.FlockRemovedStatus.DISSOLVED);
                    entityGroup.clear();
                    if (!flock.isTrace()) break;
                    FlockPlugin.get().getLogger().at(Level.INFO).log("Flock %s: Dissolving", (Object)flockId);
                    break;
                }
                case UNLOAD: {
                    flock.setRemovedStatus(Flock.FlockRemovedStatus.UNLOADED);
                    entityGroup.clear();
                    if (!flock.isTrace()) break;
                    FlockPlugin.get().getLogger().at(Level.INFO).log("Flock %s: Flock unloaded, size=%s", (Object)flockId, entityGroup.size());
                }
            }
        }
    }
}

