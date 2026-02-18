/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.time;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.system.StoreSystem;
import com.hypixel.hytale.component.system.tick.TickingSystem;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class WorldTimeSystems {

    public static class Ticking
    extends TickingSystem<EntityStore> {
        @Nonnull
        private final ResourceType<EntityStore, WorldTimeResource> worldTimeResourceType;

        public Ticking(@Nonnull ResourceType<EntityStore, WorldTimeResource> worldTimeResourceType) {
            this.worldTimeResourceType = worldTimeResourceType;
        }

        public void tick(float dt, int systemIndex, @Nonnull Store<EntityStore> store) {
            WorldTimeResource worldTimeResource = (WorldTimeResource)store.getResource(this.worldTimeResourceType);
            worldTimeResource.tick(dt, store);
        }
    }

    public static class Init
    extends StoreSystem<EntityStore> {
        @Nonnull
        private final ResourceType<EntityStore, WorldTimeResource> worldTimeResourceType;

        public Init(@Nonnull ResourceType<EntityStore, WorldTimeResource> worldTimeResourceType) {
            this.worldTimeResourceType = worldTimeResourceType;
        }

        public void onSystemAddedToStore(@Nonnull Store<EntityStore> store) {
            World world = ((EntityStore)store.getExternalData()).getWorld();
            WorldTimeResource worldTimeResource = (WorldTimeResource)store.getResource(this.worldTimeResourceType);
            worldTimeResource.setGameTime0(world.getWorldConfig().getGameTime());
            world.execute(() -> worldTimeResource.updateMoonPhase(world, (ComponentAccessor<EntityStore>)store));
        }

        public void onSystemRemovedFromStore(@Nonnull Store<EntityStore> store) {
            World world = ((EntityStore)store.getExternalData()).getWorld();
            WorldTimeResource worldTimeResource = (WorldTimeResource)store.getResource(this.worldTimeResourceType);
            WorldConfig worldConfig = world.getWorldConfig();
            worldConfig.setGameTime(worldTimeResource.getGameTime());
            worldConfig.markChanged();
        }
    }
}

