/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.portals.systems.voidevent;

import com.hypixel.hytale.builtin.portals.components.voidevent.VoidEvent;
import com.hypixel.hytale.builtin.portals.components.voidevent.config.VoidEventConfig;
import com.hypixel.hytale.builtin.portals.resources.PortalWorld;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.system.DelayedSystem;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class StartVoidEventInFragmentSystem
extends DelayedSystem<EntityStore> {
    public StartVoidEventInFragmentSystem() {
        super(1.0f);
    }

    public void delayedTick(float dt, int systemIndex, @Nonnull Store<EntityStore> store) {
        boolean shouldExist;
        PortalWorld portalWorldResource = (PortalWorld)store.getResource(PortalWorld.getResourceType());
        if (!portalWorldResource.exists()) {
            return;
        }
        if (!portalWorldResource.getPortalType().isVoidInvasionEnabled()) {
            return;
        }
        World world = ((EntityStore)store.getExternalData()).getWorld();
        VoidEventConfig voidEventConfig = portalWorldResource.getVoidEventConfig();
        int timeLimitSeconds = portalWorldResource.getTimeLimitSeconds();
        int shouldStartAfter = voidEventConfig.getShouldStartAfterSeconds(timeLimitSeconds);
        int elapsedSeconds = (int)Math.ceil(portalWorldResource.getElapsedSeconds(world));
        Ref<EntityStore> voidEventRef = portalWorldResource.getVoidEventRef();
        boolean exists = voidEventRef != null && voidEventRef.isValid();
        boolean bl = shouldExist = elapsedSeconds >= shouldStartAfter;
        if (exists && !shouldExist) {
            store.removeEntity(voidEventRef, RemoveReason.REMOVE);
        }
        if (shouldExist && !exists) {
            Holder holder = EntityStore.REGISTRY.newHolder();
            holder.addComponent(VoidEvent.getComponentType(), (Component)new VoidEvent());
            Ref spawnedEventRef = store.addEntity(holder, AddReason.SPAWN);
            portalWorldResource.setVoidEventRef((Ref<EntityStore>)spawnedEventRef);
        }
    }
}

