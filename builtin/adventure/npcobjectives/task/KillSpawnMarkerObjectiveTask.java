/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.npcobjectives.task;

import com.hypixel.hytale.builtin.adventure.npcobjectives.assets.KillSpawnMarkerObjectiveTaskAsset;
import com.hypixel.hytale.builtin.adventure.npcobjectives.resources.KillTrackerResource;
import com.hypixel.hytale.builtin.adventure.npcobjectives.task.KillObjectiveTask;
import com.hypixel.hytale.builtin.adventure.npcobjectives.transaction.KillTaskTransaction;
import com.hypixel.hytale.builtin.adventure.objectives.Objective;
import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.builtin.adventure.objectives.transaction.TransactionRecord;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.common.util.ArrayUtil;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.spawning.SpawningPlugin;
import com.hypixel.hytale.server.spawning.spawnmarkers.SpawnMarkerEntity;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.List;
import java.util.logging.Level;
import javax.annotation.Nonnull;

public class KillSpawnMarkerObjectiveTask
extends KillObjectiveTask {
    @Nonnull
    public static final BuilderCodec<KillSpawnMarkerObjectiveTask> CODEC = BuilderCodec.builder(KillSpawnMarkerObjectiveTask.class, KillSpawnMarkerObjectiveTask::new, KillObjectiveTask.CODEC).build();
    private static final ComponentType<EntityStore, SpawnMarkerEntity> SPAWN_MARKER_COMPONENT_TYPE = SpawnMarkerEntity.getComponentType();
    @Nonnull
    private static final ComponentType<EntityStore, TransformComponent> TRANSFORM_COMPONENT_TYPE = TransformComponent.getComponentType();

    public KillSpawnMarkerObjectiveTask(@Nonnull KillSpawnMarkerObjectiveTaskAsset asset, int taskSetIndex, int taskIndex) {
        super(asset, taskSetIndex, taskIndex);
    }

    protected KillSpawnMarkerObjectiveTask() {
    }

    @Override
    @Nonnull
    public KillSpawnMarkerObjectiveTaskAsset getAsset() {
        return (KillSpawnMarkerObjectiveTaskAsset)super.getAsset();
    }

    @Override
    @Nonnull
    protected TransactionRecord[] setup0(@Nonnull Objective objective, @Nonnull World world, @Nonnull Store<EntityStore> store) {
        Vector3d objectivePosition = objective.getPosition((ComponentAccessor<EntityStore>)store);
        if (objectivePosition != null) {
            KillSpawnMarkerObjectiveTaskAsset asset = this.getAsset();
            ObjectList results = SpatialResource.getThreadLocalReferenceList();
            SpatialResource spatialResource = (SpatialResource)store.getResource(SpawningPlugin.get().getSpawnMarkerSpatialResource());
            spatialResource.getSpatialStructure().collect(objectivePosition, (double)asset.getRadius(), (List)results);
            Object[] spawnMarkerIds = asset.getSpawnMarkerIds();
            HytaleLogger logger = ObjectivePlugin.get().getLogger();
            for (Ref ref : results) {
                String spawnMarkerId;
                SpawnMarkerEntity entitySpawnMarkerComponent = (SpawnMarkerEntity)store.getComponent(ref, SPAWN_MARKER_COMPONENT_TYPE);
                if (entitySpawnMarkerComponent == null || !ArrayUtil.contains((Object[])spawnMarkerIds, (Object)(spawnMarkerId = entitySpawnMarkerComponent.getSpawnMarkerId()))) continue;
                world.execute(() -> entitySpawnMarkerComponent.trigger((Ref<EntityStore>)ref, store));
                TransformComponent transformComponent = (TransformComponent)store.getComponent(ref, TRANSFORM_COMPONENT_TYPE);
                if (transformComponent == null) continue;
                logger.at(Level.INFO).log("Triggered SpawnMarker '" + spawnMarkerId + "' at position: " + String.valueOf(transformComponent.getPosition()));
            }
        }
        KillTaskTransaction transaction = new KillTaskTransaction(this, objective, (ComponentAccessor<EntityStore>)store);
        ((KillTrackerResource)store.getResource(KillTrackerResource.getResourceType())).watch(transaction);
        return new TransactionRecord[]{transaction};
    }

    @Override
    @Nonnull
    public String toString() {
        return "KillSpawnMarkerObjectiveTask{} " + super.toString();
    }
}

