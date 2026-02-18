/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.spawning.blockstates;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.StateData;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.nameplate.Nameplate;
import com.hypixel.hytale.server.core.entity.reference.PersistentRef;
import com.hypixel.hytale.server.core.modules.entity.component.FromPrefab;
import com.hypixel.hytale.server.core.modules.entity.component.FromWorldGen;
import com.hypixel.hytale.server.core.modules.entity.component.HiddenFromAdventurePlayers;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.component.PersistentModel;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.spawning.assets.spawnmarker.config.SpawnMarker;
import com.hypixel.hytale.server.spawning.blockstates.SpawnMarkerBlockReference;
import com.hypixel.hytale.server.spawning.blockstates.SpawnMarkerBlockState;
import com.hypixel.hytale.server.spawning.spawnmarkers.SpawnMarkerEntity;
import java.util.logging.Level;
import javax.annotation.Nonnull;

public class SpawnMarkerBlockStateSystems {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private static void createMarker(@Nonnull Ref<ChunkStore> ref, @Nonnull SpawnMarkerBlockState state, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
        StateData data = state.getBlockType().getState();
        if (!(data instanceof SpawnMarkerBlockState.Data)) {
            return;
        }
        SpawnMarkerBlockState.Data stateData = (SpawnMarkerBlockState.Data)data;
        SpawnMarker marker = (SpawnMarker)SpawnMarker.getAssetMap().getAsset((Object)stateData.getSpawnMarker());
        if (marker == null) {
            LOGGER.at(Level.SEVERE).log(String.format("Marker %s does not exist!", stateData.getSpawnMarker()));
            commandBuffer.removeEntity(ref, RemoveReason.REMOVE);
            return;
        }
        Vector3i pos = state.getBlockPosition();
        Vector3i offset = stateData.getMarkerOffset();
        if (offset != null) {
            pos.add(offset);
        }
        SpawnMarkerEntity spawnMarker = new SpawnMarkerEntity();
        spawnMarker.setSpawnMarker(marker);
        Holder holder = EntityStore.REGISTRY.newHolder();
        holder.addComponent(SpawnMarkerEntity.getComponentType(), (Component)spawnMarker);
        holder.addComponent(SpawnMarkerBlockReference.getComponentType(), (Component)new SpawnMarkerBlockReference(state.getBlockPosition()));
        Vector3d markerPos = pos.toVector3d();
        markerPos.add(0.5, 0.0, 0.5);
        holder.addComponent(Nameplate.getComponentType(), (Component)new Nameplate(marker.getId()));
        holder.addComponent(TransformComponent.getComponentType(), (Component)new TransformComponent(markerPos, Vector3f.ZERO));
        UUIDComponent uuidComponent = (UUIDComponent)holder.ensureAndGetComponent(UUIDComponent.getComponentType());
        Model model = SpawnMarkerEntity.getModel(marker);
        holder.addComponent(ModelComponent.getComponentType(), (Component)new ModelComponent(model));
        holder.addComponent(PersistentModel.getComponentType(), (Component)new PersistentModel(model.toReference()));
        holder.ensureComponent(HiddenFromAdventurePlayers.getComponentType());
        Ref markerRef = store.addEntity(holder, AddReason.SPAWN);
        PersistentRef persistentRef = new PersistentRef();
        persistentRef.setEntity(markerRef, uuidComponent.getUuid());
        state.setSpawnMarkerReference(persistentRef);
    }

    public static class SpawnMarkerTickHeartbeat
    extends EntityTickingSystem<EntityStore> {
        private final ComponentType<EntityStore, SpawnMarkerBlockReference> componentType;

        public SpawnMarkerTickHeartbeat(ComponentType<EntityStore, SpawnMarkerBlockReference> componentType) {
            this.componentType = componentType;
        }

        public boolean isParallel(int archetypeChunkSize, int taskCount) {
            return false;
        }

        public Query<EntityStore> getQuery() {
            return this.componentType;
        }

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            SpawnMarkerBlockReference marker = (SpawnMarkerBlockReference)archetypeChunk.getComponent(index, this.componentType);
            Vector3i pos = marker.getBlockPosition();
            WorldChunk chunk = ((EntityStore)store.getExternalData()).getWorld().getChunkIfInMemory(ChunkUtil.indexChunkFromBlock((int)pos.x, (int)pos.z));
            if (chunk != null) {
                BlockState state = chunk.getState(pos.x, pos.y, pos.z);
                if (!(state instanceof SpawnMarkerBlockState)) {
                    Ref ref = archetypeChunk.getReferenceTo(index);
                    commandBuffer.removeEntity(ref, RemoveReason.REMOVE);
                    LOGGER.at(Level.SEVERE).log("Removing block spawn marker due to blockstate mismatch: %s", (Object)ref);
                } else {
                    marker.refreshOriginLostTimeout();
                }
            } else if (marker.tickOriginLostTimeout(dt)) {
                Ref ref = archetypeChunk.getReferenceTo(index);
                commandBuffer.removeEntity(ref, RemoveReason.REMOVE);
                LOGGER.at(Level.SEVERE).log("Removing block spawn marker due to origin chunk being unloaded: %s", (Object)ref);
            }
        }
    }

    public static class SpawnMarkerAddedFromExternal
    extends RefSystem<EntityStore> {
        @Nonnull
        private final Query<EntityStore> query;

        public SpawnMarkerAddedFromExternal(ComponentType<EntityStore, SpawnMarkerBlockReference> componentType) {
            this.query = Query.and((Query[])new Query[]{componentType, Query.or((Query[])new Query[]{FromWorldGen.getComponentType(), FromPrefab.getComponentType()})});
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public void onEntityAdded(@Nonnull Ref<EntityStore> ref, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            commandBuffer.removeEntity(ref, RemoveReason.REMOVE);
        }

        public void onEntityRemove(@Nonnull Ref<EntityStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }
    }

    public static class TickHeartbeat
    extends EntityTickingSystem<ChunkStore> {
        private final ComponentType<ChunkStore, SpawnMarkerBlockState> componentType;

        public TickHeartbeat(ComponentType<ChunkStore, SpawnMarkerBlockState> componentType) {
            this.componentType = componentType;
        }

        public boolean isParallel(int archetypeChunkSize, int taskCount) {
            return false;
        }

        public Query<ChunkStore> getQuery() {
            return this.componentType;
        }

        public void tick(float dt, int index, @Nonnull ArchetypeChunk<ChunkStore> archetypeChunk, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
            Ref ref;
            SpawnMarkerBlockState state = (SpawnMarkerBlockState)archetypeChunk.getComponent(index, this.componentType);
            if (state.getSpawnMarkerReference() == null) {
                ref = archetypeChunk.getReferenceTo(index);
                SpawnMarkerBlockStateSystems.createMarker((Ref<ChunkStore>)ref, state, (Store<EntityStore>)((ChunkStore)store.getExternalData()).getWorld().getEntityStore().getStore(), commandBuffer);
            }
            if (state.getSpawnMarkerReference().getEntity((ComponentAccessor)((ChunkStore)store.getExternalData()).getWorld().getEntityStore().getStore()) != null) {
                state.refreshMarkerLostTimeout();
            } else if (state.tickMarkerLostTimeout(dt)) {
                ref = archetypeChunk.getReferenceTo(index);
                LOGGER.at(Level.SEVERE).log("Creating new spawn marker due to desync with entity: %s", (Object)ref);
                SpawnMarkerBlockStateSystems.createMarker((Ref<ChunkStore>)ref, state, (Store<EntityStore>)((ChunkStore)store.getExternalData()).getWorld().getEntityStore().getStore(), commandBuffer);
            }
        }
    }

    public static class AddOrRemove
    extends RefSystem<ChunkStore> {
        private final ComponentType<ChunkStore, SpawnMarkerBlockState> componentType;

        public AddOrRemove(ComponentType<ChunkStore, SpawnMarkerBlockState> componentType) {
            this.componentType = componentType;
        }

        public Query<ChunkStore> getQuery() {
            return this.componentType;
        }

        public void onEntityAdded(@Nonnull Ref<ChunkStore> ref, @Nonnull AddReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
        }

        public void onEntityRemove(@Nonnull Ref<ChunkStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<ChunkStore> store, @Nonnull CommandBuffer<ChunkStore> commandBuffer) {
            if (reason == RemoveReason.REMOVE) {
                SpawnMarkerBlockState state = (SpawnMarkerBlockState)store.getComponent(ref, this.componentType);
                PersistentRef markerReference = state.getSpawnMarkerReference();
                if (markerReference == null) {
                    return;
                }
                World world = ((ChunkStore)store.getExternalData()).getWorld();
                world.execute(() -> {
                    Store entityStore = world.getEntityStore().getStore();
                    Ref marker = markerReference.getEntity((ComponentAccessor)entityStore);
                    if (marker != null) {
                        entityStore.removeEntity(marker, RemoveReason.REMOVE);
                    }
                });
            }
        }
    }
}

