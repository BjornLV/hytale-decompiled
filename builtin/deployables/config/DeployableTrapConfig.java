/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.deployables.config;

import com.hypixel.hytale.builtin.deployables.component.DeployableComponent;
import com.hypixel.hytale.builtin.deployables.config.DeployableAoeConfig;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.modules.entity.DespawnComponent;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.time.TimeResource;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nonnull;

public class DeployableTrapConfig
extends DeployableAoeConfig {
    @Nonnull
    public static final BuilderCodec<DeployableTrapConfig> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(DeployableTrapConfig.class, DeployableTrapConfig::new, DeployableAoeConfig.CODEC).appendInherited(new KeyedCodec("FuzeDuration", (Codec)Codec.FLOAT), (o, i) -> {
        o.fuzeDuration = i.floatValue();
    }, o -> Float.valueOf(o.fuzeDuration), (o, p) -> {
        o.fuzeDuration = p.fuzeDuration;
    }).documentation("The time it will take for the trap to become active").add()).appendInherited(new KeyedCodec("ActiveDuration", (Codec)Codec.FLOAT), (o, i) -> {
        o.activeDuration = i.floatValue();
    }, o -> Float.valueOf(o.activeDuration), (o, p) -> {
        o.activeDuration = p.activeDuration;
    }).documentation("The time the trap will stay alive after getting triggered").add()).appendInherited(new KeyedCodec("DestroyOnTriggered", (Codec)Codec.BOOLEAN), (o, i) -> {
        o.destroyOnTriggered = i;
    }, o -> o.destroyOnTriggered, (o, p) -> {
        o.destroyOnTriggered = p.destroyOnTriggered;
    }).documentation("Whether the trap will disappear when it's triggered by a players").add()).build();
    protected float fuzeDuration = 0.0f;
    protected float activeDuration = 1.0f;
    protected boolean destroyOnTriggered = false;

    protected DeployableTrapConfig() {
    }

    @Override
    public void tick(@Nonnull DeployableComponent deployableComponent, float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        TransformComponent transformComponent = (TransformComponent)archetypeChunk.getComponent(index, TransformComponent.getComponentType());
        if (transformComponent == null) {
            return;
        }
        Vector3d pos = transformComponent.getPosition();
        World world = ((EntityStore)store.getExternalData()).getWorld();
        Ref entityRef = archetypeChunk.getReferenceTo(index);
        if (!deployableComponent.getOwner().isValid()) {
            world.execute(() -> {
                if (entityRef.isValid()) {
                    DespawnComponent despawn = (DespawnComponent)store.ensureAndGetComponent(entityRef, DespawnComponent.getComponentType());
                    WorldTimeResource timeManager = (WorldTimeResource)commandBuffer.getResource(WorldTimeResource.getResourceType());
                    despawn.setDespawn(timeManager.getGameTime());
                }
            });
            return;
        }
        float radius = this.getRadius(store, deployableComponent.getSpawnInstant());
        this.handleDebugGraphics(world, deployableComponent.getDebugColor(), pos, radius * 2.0f);
        switch (deployableComponent.getFlag(DeployableComponent.DeployableFlag.STATE)) {
            case 0: {
                deployableComponent.setFlag(DeployableComponent.DeployableFlag.STATE, 1);
                break;
            }
            case 1: {
                deployableComponent.setFlag(DeployableComponent.DeployableFlag.STATE, 2);
                DeployableTrapConfig.playAnimation(store, (Ref<EntityStore>)entityRef, this, "Grow");
                break;
            }
            case 2: {
                if (!(radius >= this.endRadius)) break;
                deployableComponent.setFlag(DeployableComponent.DeployableFlag.STATE, 3);
                DeployableTrapConfig.playAnimation(store, (Ref<EntityStore>)entityRef, this, "Looping");
            }
        }
        Ref trapRef = archetypeChunk.getReferenceTo(index);
        deployableComponent.setTimeSinceLastAttack(deployableComponent.getTimeSinceLastAttack() + dt);
        if (deployableComponent.getTimeSinceLastAttack() > this.damageInterval && this.isLive(store, deployableComponent)) {
            deployableComponent.setTimeSinceLastAttack(0.0f);
            this.handleDetection(store, commandBuffer, (Ref<EntityStore>)trapRef, deployableComponent, pos, radius, DamageCause.PHYSICAL);
        }
    }

    @Override
    protected void handleDetection(final @Nonnull Store<EntityStore> store, final @Nonnull CommandBuffer<EntityStore> commandBuffer, final @Nonnull Ref<EntityStore> deployableRef, final @Nonnull DeployableComponent deployableComponent, @Nonnull Vector3d position, float radius, final @Nonnull DamageCause damageCause) {
        World world = ((EntityStore)store.getExternalData()).getWorld();
        var consumer = new Consumer<Ref<EntityStore>>(){
            final /* synthetic */ DeployableTrapConfig this$0;
            {
                this.this$0 = this$0;
            }

            @Override
            public void accept(@Nonnull Ref<EntityStore> ref) {
                if (ref == deployableRef) {
                    return;
                }
                if (store.getComponent(ref, DeployableComponent.getComponentType()) != null) {
                    return;
                }
                this.this$0.attackTarget(ref, (Ref<EntityStore>)deployableRef, damageCause, (CommandBuffer<EntityStore>)commandBuffer);
                if (this.this$0.destroyOnTriggered && deployableComponent.getFlag(DeployableComponent.DeployableFlag.TRIGGERED) == 0) {
                    this.this$0.onTriggered((Store<EntityStore>)store, (Ref<EntityStore>)deployableRef);
                    deployableComponent.setFlag(DeployableComponent.DeployableFlag.TRIGGERED, 1);
                }
                this.this$0.applyEffectToTarget((Store<EntityStore>)store, ref);
            }
        };
        switch (this.shape) {
            case Sphere: {
                List targetRefs = TargetUtil.getAllEntitiesInSphere((Vector3d)position, (double)radius, store);
                for (Ref targetRef : targetRefs) {
                    consumer.accept((Ref<EntityStore>)targetRef);
                }
                break;
            }
            case Cylinder: {
                List targetRefs = TargetUtil.getAllEntitiesInCylinder((Vector3d)position, (double)radius, (double)this.height, store);
                for (Ref targetRef : targetRefs) {
                    consumer.accept((Ref<EntityStore>)targetRef);
                }
                break;
            }
        }
    }

    protected boolean isLive(@Nonnull Store<EntityStore> store, @Nonnull DeployableComponent comp) {
        if (comp.getFlag(DeployableComponent.DeployableFlag.LIVE) == 1) {
            return true;
        }
        if (this.fuzeDuration == 0.0f) {
            comp.setFlag(DeployableComponent.DeployableFlag.LIVE, 1);
            return true;
        }
        Instant now = ((TimeResource)store.getResource(TimeResource.getResourceType())).getNow();
        Instant spawnTime = comp.getSpawnInstant();
        float timeDiff = (float)Duration.between(spawnTime, now).toMillis() / 1000.0f;
        if (timeDiff >= this.fuzeDuration) {
            comp.setFlag(DeployableComponent.DeployableFlag.LIVE, 1);
            return true;
        }
        return false;
    }

    protected void onTriggered(@Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref) {
        Instant now = ((TimeResource)store.getResource(TimeResource.getResourceType())).getNow();
        DespawnComponent despawnComponent = (DespawnComponent)store.getComponent(ref, DespawnComponent.getComponentType());
        despawnComponent.setDespawn(now.plus((long)this.activeDuration, ChronoUnit.SECONDS));
    }

    @Override
    public String toString() {
        return "DeployableTrapConfig{}" + super.toString();
    }
}

