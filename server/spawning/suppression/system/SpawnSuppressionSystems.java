/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.spawning.suppression.system;

import com.hypixel.fastutil.longs.Long2ObjectConcurrentHashMap;
import com.hypixel.hytale.assetstore.event.LoadedAssetsEvent;
import com.hypixel.hytale.assetstore.event.RemovedAssetsEvent;
import com.hypixel.hytale.assetstore.map.IndexedAssetMap;
import com.hypixel.hytale.builtin.tagset.TagSetPlugin;
import com.hypixel.hytale.builtin.tagset.config.NPCGroup;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.component.system.HolderSystem;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.component.system.StoreSystem;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.event.IEventRegistry;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.FromPrefab;
import com.hypixel.hytale.server.core.modules.entity.component.FromWorldGen;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.tracker.NetworkId;
import com.hypixel.hytale.server.core.prefab.PrefabCopyableComponent;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.spawning.SpawningPlugin;
import com.hypixel.hytale.server.spawning.assets.spawnsuppression.SpawnSuppression;
import com.hypixel.hytale.server.spawning.spawnmarkers.SpawnMarkerEntity;
import com.hypixel.hytale.server.spawning.suppression.SpawnSuppressorEntry;
import com.hypixel.hytale.server.spawning.suppression.component.ChunkSuppressionEntry;
import com.hypixel.hytale.server.spawning.suppression.component.ChunkSuppressionQueue;
import com.hypixel.hytale.server.spawning.suppression.component.SpawnSuppressionComponent;
import com.hypixel.hytale.server.spawning.suppression.component.SpawnSuppressionController;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SpawnSuppressionSystems {
    private static void suppressSpawns(@Nonnull ResourceType<ChunkStore, ChunkSuppressionQueue> chunkSuppressionQueueResourceType, @Nonnull ComponentType<EntityStore, SpawnMarkerEntity> spawnMarkerEntityComponentType, UUID uuid, @Nonnull SpawnSuppressorEntry entry, @Nonnull SpawnSuppressionController suppressionController, @Nonnull Store<EntityStore> store, @Nonnull ChunkStore chunkComponentStore) {
        IntOpenHashSet suppressedRoles;
        String suppressionId = entry.getSuppressionId();
        SpawningPlugin.get().getLogger().at(Level.FINEST).log("Suppressing spawns with id '%s' from suppressor %s", (Object)suppressionId, (Object)uuid);
        SpawnSuppression suppression = (SpawnSuppression)SpawnSuppression.getAssetMap().getAsset((Object)suppressionId);
        if (suppression == null) {
            SpawningPlugin.get().getLogger().at(Level.WARNING).log("Spawn suppression config '%s' does not exist", (Object)suppressionId);
            return;
        }
        int[] suppressedGroups = suppression.getSuppressedGroupIds();
        if (suppressedGroups != null && suppressedGroups.length > 0) {
            suppressedRoles = new IntOpenHashSet();
            for (int suppressedGroup : suppressedGroups) {
                IntSet set = TagSetPlugin.get(NPCGroup.class).getSet(suppressedGroup);
                if (set == null) continue;
                suppressedRoles.addAll((IntCollection)set);
            }
        } else {
            suppressedRoles = null;
        }
        double radius = suppression.getRadius();
        Vector3d position = entry.getPosition();
        int minChunkX = MathUtil.floor((double)(position.x - radius)) >> 5;
        int minChunkZ = MathUtil.floor((double)(position.z - radius)) >> 5;
        int maxChunkX = MathUtil.floor((double)(position.x + radius)) >> 5;
        int maxChunkZ = MathUtil.floor((double)(position.z + radius)) >> 5;
        int minY = MathUtil.floor((double)(position.y - radius));
        int maxY = MathUtil.floor((double)(position.y + radius));
        Long2ObjectConcurrentHashMap<ChunkSuppressionEntry> chunkSuppressionMap = suppressionController.getChunkSuppressionMap();
        for (int chunkX = minChunkX; chunkX <= maxChunkX; ++chunkX) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; ++chunkZ) {
                long chunkIndex = ChunkUtil.indexChunk((int)chunkX, (int)chunkZ);
                SpawningPlugin.get().getLogger().at(Level.FINEST).log("Suppressing chunk index %s with id '%s'", chunkIndex, (Object)suppressionId);
                ChunkSuppressionEntry oldEntry = (ChunkSuppressionEntry)chunkSuppressionMap.get(chunkIndex);
                ObjectArrayList suppressionSpanList = oldEntry != null ? new ObjectArrayList(oldEntry.getSuppressionSpans()) : new ObjectArrayList();
                suppressionSpanList.add(new ChunkSuppressionEntry.SuppressionSpan(uuid, minY, maxY, (IntSet)suppressedRoles));
                suppressionSpanList.sort(Comparator.comparingInt(ChunkSuppressionEntry.SuppressionSpan::getMinY));
                ChunkSuppressionEntry chunkEntry = new ChunkSuppressionEntry((List<ChunkSuppressionEntry.SuppressionSpan>)suppressionSpanList);
                chunkSuppressionMap.put(chunkIndex, (Object)chunkEntry);
                Ref chunkReference = chunkComponentStore.getChunkReference(chunkIndex);
                if (chunkReference == null) continue;
                ChunkSuppressionQueue chunkSuppressionQueue = (ChunkSuppressionQueue)chunkComponentStore.getStore().getResource(chunkSuppressionQueueResourceType);
                chunkSuppressionQueue.queueForAdd((Ref<ChunkStore>)chunkReference, chunkEntry);
                SpawningPlugin.get().getLogger().at(Level.FINEST).log("Queueing annotation of chunk index %s with id '%s'", chunkIndex, (Object)suppressionId);
            }
        }
        if (!suppression.isSuppressSpawnMarkers()) {
            return;
        }
        ObjectList results = SpatialResource.getThreadLocalReferenceList();
        SpatialResource spatialResource = (SpatialResource)store.getResource(SpawningPlugin.get().getSpawnMarkerSpatialResource());
        spatialResource.getSpatialStructure().collect(position, radius, (List)results);
        for (int i = 0; i < results.size(); ++i) {
            Ref markerRef = (Ref)results.get(i);
            SpawnMarkerEntity marker = (SpawnMarkerEntity)store.getComponent(markerRef, spawnMarkerEntityComponentType);
            marker.suppress(uuid);
            HytaleLogger.Api context = SpawningPlugin.get().getLogger().at(Level.FINEST);
            if (!context.isEnabled()) continue;
            context.log("Suppressing spawn marker %s", (Object)((UUIDComponent)store.getComponent(markerRef, UUIDComponent.getComponentType())).getUuid());
        }
    }

    public static class EnsureNetworkSendable
    extends HolderSystem<EntityStore> {
        private final Query<EntityStore> query = Query.and((Query[])new Query[]{SpawnSuppressionComponent.getComponentType(), Query.not((Query)NetworkId.getComponentType())});

        public void onEntityAdd(@Nonnull Holder<EntityStore> holder, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store) {
            holder.addComponent(NetworkId.getComponentType(), (Component)new NetworkId(((EntityStore)store.getExternalData()).takeNextNetworkId()));
        }

        public void onEntityRemoved(@Nonnull Holder<EntityStore> holder, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store) {
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }
    }

    public static class Suppressor
    extends RefSystem<EntityStore> {
        private final ComponentType<EntityStore, SpawnSuppressionComponent> spawnSuppressorComponentType;
        private final ResourceType<EntityStore, SpawnSuppressionController> spawnSuppressionControllerResourceType;
        private final ComponentType<EntityStore, SpawnMarkerEntity> spawnMarkerEntityComponentType;
        private final ResourceType<ChunkStore, ChunkSuppressionQueue> chunkSuppressionQueueResourceType;
        private final ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> spawnMarkerSpatialResourceType;
        private final ComponentType<EntityStore, TransformComponent> transformComponentType = TransformComponent.getComponentType();
        private final ComponentType<EntityStore, UUIDComponent> uuidComponentType = UUIDComponent.getComponentType();
        @Nonnull
        private final Query<EntityStore> query;

        public Suppressor(ComponentType<EntityStore, SpawnSuppressionComponent> spawnSuppressorComponentType, ResourceType<EntityStore, SpawnSuppressionController> spawnSuppressionControllerResourceType, ComponentType<EntityStore, SpawnMarkerEntity> spawnMarkerEntityComponentType, ResourceType<ChunkStore, ChunkSuppressionQueue> chunkSuppressionQueueResourceType, ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> spawnMarkerSpatialResourceType) {
            this.spawnSuppressorComponentType = spawnSuppressorComponentType;
            this.spawnSuppressionControllerResourceType = spawnSuppressionControllerResourceType;
            this.spawnMarkerEntityComponentType = spawnMarkerEntityComponentType;
            this.chunkSuppressionQueueResourceType = chunkSuppressionQueueResourceType;
            this.spawnMarkerSpatialResourceType = spawnMarkerSpatialResourceType;
            this.query = Query.and((Query[])new Query[]{spawnSuppressorComponentType, this.transformComponentType, this.uuidComponentType});
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        @Nullable
        public SystemGroup<EntityStore> getGroup() {
            return EntityModule.get().getPreClearMarkersGroup();
        }

        public void onEntityAdded(@Nonnull Ref<EntityStore> reference, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            boolean fromExternal;
            Archetype archetype = store.getArchetype(reference);
            SpawnSuppressionComponent suppressor = (SpawnSuppressionComponent)store.getComponent(reference, this.spawnSuppressorComponentType);
            TransformComponent transform = (TransformComponent)commandBuffer.getComponent(reference, this.transformComponentType);
            UUIDComponent uuidComponent = (UUIDComponent)commandBuffer.getComponent(reference, this.uuidComponentType);
            boolean bl = fromExternal = archetype.contains(FromPrefab.getComponentType()) || archetype.contains(FromWorldGen.getComponentType());
            if (reason != AddReason.SPAWN && !fromExternal) {
                return;
            }
            SpawnSuppressionController suppressionController = (SpawnSuppressionController)store.getResource(this.spawnSuppressionControllerResourceType);
            SpawnSuppressorEntry entry = new SpawnSuppressorEntry(suppressor.getSpawnSuppression(), transform.getPosition().clone());
            UUID uuid = uuidComponent.getUuid();
            SpawnSuppressorEntry prev = suppressionController.getSpawnSuppressorMap().put(uuid, entry);
            if (prev != null) {
                throw new IllegalStateException(String.format("A spawn suppressor with the ID %s is already registered.", uuid));
            }
            SpawnSuppressionSystems.suppressSpawns(this.chunkSuppressionQueueResourceType, this.spawnMarkerEntityComponentType, uuid, entry, suppressionController, store, ((EntityStore)store.getExternalData()).getWorld().getChunkStore());
            commandBuffer.ensureComponent(reference, PrefabCopyableComponent.getComponentType());
        }

        public void onEntityRemove(@Nonnull Ref<EntityStore> reference, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            if (reason != RemoveReason.REMOVE) {
                return;
            }
            SpawnSuppressionController suppressionController = (SpawnSuppressionController)store.getResource(this.spawnSuppressionControllerResourceType);
            UUIDComponent uuidComponent = (UUIDComponent)commandBuffer.getComponent(reference, this.uuidComponentType);
            Map<UUID, SpawnSuppressorEntry> spawnSuppressorMap = suppressionController.getSpawnSuppressorMap();
            UUID uuid = uuidComponent.getUuid();
            SpawnSuppressorEntry entry = spawnSuppressorMap.remove(uuid);
            String suppressionId = entry.getSuppressionId();
            SpawnSuppression suppression = (SpawnSuppression)SpawnSuppression.getAssetMap().getAsset((Object)suppressionId);
            if (suppression == null) {
                SpawningPlugin.get().getLogger().at(Level.WARNING).log("Spawn suppression config '%s' does not exist", (Object)suppressionId);
                return;
            }
            double radius = suppression.getRadius();
            Vector3d position = entry.getPosition();
            int minChunkX = MathUtil.floor((double)(position.x - radius)) >> 5;
            int minChunkZ = MathUtil.floor((double)(position.z - radius)) >> 5;
            int maxChunkX = MathUtil.floor((double)(position.x + radius)) >> 5;
            int maxChunkZ = MathUtil.floor((double)(position.z + radius)) >> 5;
            ChunkStore chunkComponentStore = ((EntityStore)store.getExternalData()).getWorld().getChunkStore();
            Store chunkStore = chunkComponentStore.getStore();
            Long2ObjectConcurrentHashMap<ChunkSuppressionEntry> chunkSuppressionMap = suppressionController.getChunkSuppressionMap();
            for (int chunkX = minChunkX; chunkX <= maxChunkX; ++chunkX) {
                for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; ++chunkZ) {
                    long chunkIndex = ChunkUtil.indexChunk((int)chunkX, (int)chunkZ);
                    ChunkSuppressionEntry chunkEntry = null;
                    ChunkSuppressionEntry oldEntry = (ChunkSuppressionEntry)chunkSuppressionMap.get(chunkIndex);
                    if (oldEntry.containsOnly(uuid)) {
                        chunkSuppressionMap.remove(chunkIndex);
                    } else {
                        List<ChunkSuppressionEntry.SuppressionSpan> oldSpans = oldEntry.getSuppressionSpans();
                        ObjectArrayList suppressedSpans = new ObjectArrayList();
                        for (ChunkSuppressionEntry.SuppressionSpan span : oldSpans) {
                            if (span.getSuppressorId().equals(uuid)) continue;
                            suppressedSpans.add((Object)span);
                        }
                        chunkEntry = new ChunkSuppressionEntry((List<ChunkSuppressionEntry.SuppressionSpan>)suppressedSpans);
                        chunkSuppressionMap.put(chunkIndex, (Object)chunkEntry);
                    }
                    Ref chunkReference = chunkComponentStore.getChunkReference(chunkIndex);
                    if (chunkReference == null) continue;
                    ChunkSuppressionQueue chunkSuppressionQueue = (ChunkSuppressionQueue)chunkStore.getResource(this.chunkSuppressionQueueResourceType);
                    if (chunkEntry == null) {
                        chunkSuppressionQueue.queueForRemove((Ref<ChunkStore>)chunkReference);
                    } else {
                        chunkSuppressionQueue.queueForAdd((Ref<ChunkStore>)chunkReference, chunkEntry);
                    }
                    SpawningPlugin.get().getLogger().at(Level.FINEST).log("Queuing removal of suppression from chunk index %s, %s", chunkIndex, (Object)suppressionId);
                }
            }
            if (!suppression.isSuppressSpawnMarkers()) {
                return;
            }
            ObjectList results = SpatialResource.getThreadLocalReferenceList();
            SpatialResource spatialResource = (SpatialResource)store.getResource(this.spawnMarkerSpatialResourceType);
            spatialResource.getSpatialStructure().collect(position, radius, (List)results);
            for (int i = 0; i < results.size(); ++i) {
                Ref markerRef = (Ref)results.get(i);
                SpawnMarkerEntity marker = (SpawnMarkerEntity)commandBuffer.getComponent(markerRef, this.spawnMarkerEntityComponentType);
                marker.releaseSuppression(uuid);
                HytaleLogger.Api context = SpawningPlugin.get().getLogger().at(Level.FINEST);
                if (!context.isEnabled()) continue;
                context.log("Releasing suppression of spawn marker %s", (Object)((UUIDComponent)commandBuffer.getComponent(markerRef, this.uuidComponentType)).getUuid());
            }
        }
    }

    public static class Load
    extends StoreSystem<EntityStore> {
        private final ResourceType<EntityStore, SpawnSuppressionController> spawnSuppressionControllerResourceType;
        private final ComponentType<EntityStore, SpawnMarkerEntity> spawnMarkerEntityComponentType;
        private final ResourceType<ChunkStore, ChunkSuppressionQueue> chunkSuppressionQueueResourceType;
        private final ComponentType<ChunkStore, ChunkSuppressionEntry> chunkSuppressionEntryComponentType;
        @Nonnull
        private final EventRegistry eventRegistry;

        public Load(ResourceType<EntityStore, SpawnSuppressionController> spawnSuppressionControllerResourceType, ComponentType<EntityStore, SpawnMarkerEntity> spawnMarkerEntityComponentType, ResourceType<ChunkStore, ChunkSuppressionQueue> chunkSuppressionQueueResourceType, ComponentType<ChunkStore, ChunkSuppressionEntry> chunkSuppressionEntryComponentType) {
            this.spawnSuppressionControllerResourceType = spawnSuppressionControllerResourceType;
            this.spawnMarkerEntityComponentType = spawnMarkerEntityComponentType;
            this.chunkSuppressionQueueResourceType = chunkSuppressionQueueResourceType;
            this.chunkSuppressionEntryComponentType = chunkSuppressionEntryComponentType;
            this.eventRegistry = new EventRegistry(new CopyOnWriteArrayList(), () -> true, null, (IEventRegistry)SpawningPlugin.get().getEventRegistry());
            this.eventRegistry.register(LoadedAssetsEvent.class, SpawnSuppression.class, this::onSpawnSuppressionsLoaded);
            this.eventRegistry.register(RemovedAssetsEvent.class, SpawnSuppression.class, this::onSpawnSuppressionsRemoved);
        }

        public void onSystemAddedToStore(@Nonnull Store<EntityStore> store) {
            SpawnSuppressionController resource = (SpawnSuppressionController)store.getResource(this.spawnSuppressionControllerResourceType);
            Map<UUID, SpawnSuppressorEntry> spawnSuppressorMap = resource.getSpawnSuppressorMap();
            spawnSuppressorMap.forEach((id, entry) -> SpawnSuppressionSystems.suppressSpawns(this.chunkSuppressionQueueResourceType, this.spawnMarkerEntityComponentType, id, entry, resource, store, ((EntityStore)store.getExternalData()).getWorld().getChunkStore()));
        }

        public void onSystemRemovedFromStore(@Nonnull Store<EntityStore> store) {
        }

        public void onSystemUnregistered() {
            this.eventRegistry.shutdownAndCleanup(true);
        }

        private void onSpawnSuppressionsLoaded(@Nonnull LoadedAssetsEvent<String, SpawnSuppression, IndexedAssetMap<String, SpawnSuppression>> event) {
            Map loadedAssets = event.getLoadedAssets();
            Universe.get().getWorlds().forEach((name, world) -> world.execute(() -> {
                boolean hasChanges = false;
                Store store = world.getEntityStore().getStore();
                SpawnSuppressionController suppressionController = (SpawnSuppressionController)store.getResource(this.spawnSuppressionControllerResourceType);
                Map<UUID, SpawnSuppressorEntry> spawnSuppressorMap = suppressionController.getSpawnSuppressorMap();
                for (SpawnSuppressorEntry entry : spawnSuppressorMap.values()) {
                    if (!loadedAssets.containsKey(entry.getSuppressionId())) continue;
                    hasChanges = true;
                    break;
                }
                if (!hasChanges) {
                    return;
                }
                this.rebuildSuppressionMap((World)world, (Store<EntityStore>)store, suppressionController);
            }));
        }

        private void onSpawnSuppressionsRemoved(@Nonnull RemovedAssetsEvent<String, SpawnSuppression, IndexedAssetMap<String, SpawnSuppression>> event) {
            Set removedAssets = event.getRemovedAssets();
            Universe.get().getWorlds().forEach((name, world) -> world.execute(() -> {
                boolean hasChanges = false;
                Store store = world.getEntityStore().getStore();
                SpawnSuppressionController suppressionController = (SpawnSuppressionController)store.getResource(this.spawnSuppressionControllerResourceType);
                Map<UUID, SpawnSuppressorEntry> spawnSuppressorMap = suppressionController.getSpawnSuppressorMap();
                for (SpawnSuppressorEntry entry : spawnSuppressorMap.values()) {
                    if (!removedAssets.contains(entry.getSuppressionId())) continue;
                    hasChanges = true;
                    break;
                }
                if (!hasChanges) {
                    return;
                }
                this.rebuildSuppressionMap((World)world, (Store<EntityStore>)store, suppressionController);
            }));
        }

        private void rebuildSuppressionMap(@Nonnull World world, @Nonnull Store<EntityStore> store, @Nonnull SpawnSuppressionController suppressionController) {
            SpawningPlugin.get().getLogger().at(Level.INFO).log("Rebuilding spawn suppression map for world %s", (Object)world.getName());
            ChunkStore chunkComponentStore = world.getChunkStore();
            Store chunkStore = chunkComponentStore.getStore();
            Long2ObjectConcurrentHashMap<ChunkSuppressionEntry> chunkSuppressionMap = suppressionController.getChunkSuppressionMap();
            LongIterator longIterator = chunkSuppressionMap.keySet().iterator();
            while (longIterator.hasNext()) {
                long key = (Long)longIterator.next();
                Ref chunkReference = chunkComponentStore.getChunkReference(key);
                if (chunkReference == null) continue;
                chunkStore.tryRemoveComponent(chunkReference, this.chunkSuppressionEntryComponentType);
            }
            chunkSuppressionMap.clear();
            store.forEachEntityParallel(SpawnMarkerEntity.getComponentType(), (index, archetypeChunk, commandBuffer) -> ((SpawnMarkerEntity)archetypeChunk.getComponent(index, SpawnMarkerEntity.getComponentType())).clearAllSuppressions());
            Map<UUID, SpawnSuppressorEntry> spawnSuppressorMap = suppressionController.getSpawnSuppressorMap();
            spawnSuppressorMap.forEach((id, entry) -> SpawnSuppressionSystems.suppressSpawns(this.chunkSuppressionQueueResourceType, this.spawnMarkerEntityComponentType, id, entry, suppressionController, store, ((EntityStore)store.getExternalData()).getWorld().getChunkStore()));
        }
    }
}

