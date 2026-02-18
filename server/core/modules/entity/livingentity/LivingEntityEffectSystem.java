/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.entity.livingentity;

import com.hypixel.hytale.assetstore.map.IndexedLookupTableAssetMap;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.DisableProcessingAssert;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.math.shape.Box;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.entity.Entity;
import com.hypixel.hytale.server.core.entity.EntityUtils;
import com.hypixel.hytale.server.core.entity.LivingEntity;
import com.hypixel.hytale.server.core.entity.effect.ActiveEntityEffect;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.modules.entity.component.BoundingBox;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageModule;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.accessor.LocalCachedChunkAccessor;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class LivingEntityEffectSystem
extends EntityTickingSystem<EntityStore>
implements DisableProcessingAssert {
    @Nonnull
    private static final Query<EntityStore> QUERY = Query.and((Query[])new Query[]{EffectControllerComponent.getComponentType(), TransformComponent.getComponentType(), BoundingBox.getComponentType()});
    @Nonnull
    private static final String EFFECT_NAME_BURN = "Burn";
    @Nonnull
    private static final String BLOCK_TYPE_FLUID_WATER = "Fluid_Water";

    @Nonnull
    public Query<EntityStore> getQuery() {
        return QUERY;
    }

    public boolean isParallel(int archetypeChunkSize, int taskCount) {
        return false;
    }

    public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        EffectControllerComponent effectControllerComponent = (EffectControllerComponent)archetypeChunk.getComponent(index, EffectControllerComponent.getComponentType());
        assert (effectControllerComponent != null);
        Int2ObjectMap<ActiveEntityEffect> activeEffects = effectControllerComponent.getActiveEffects();
        if (activeEffects.isEmpty()) {
            return;
        }
        IndexedLookupTableAssetMap<String, EntityEffect> entityEffectAssetMap = EntityEffect.getAssetMap();
        Ref entityRef = archetypeChunk.getReferenceTo(index);
        ObjectIterator iterator = activeEffects.values().iterator();
        EntityStatMap entityStatMapComponent = (EntityStatMap)commandBuffer.getComponent(entityRef, EntityStatMap.getComponentType());
        if (entityStatMapComponent == null) {
            return;
        }
        boolean invalidated = false;
        boolean invulnerable = false;
        while (iterator.hasNext()) {
            ActiveEntityEffect activeEntityEffect = (ActiveEntityEffect)iterator.next();
            int entityEffectIndex = activeEntityEffect.getEntityEffectIndex();
            EntityEffect entityEffect = (EntityEffect)entityEffectAssetMap.getAsset(entityEffectIndex);
            if (entityEffect == null) {
                iterator.remove();
                invalidated = true;
                continue;
            }
            if (!LivingEntityEffectSystem.canApplyEffect((Ref<EntityStore>)entityRef, entityEffect, commandBuffer)) {
                iterator.remove();
                invalidated = true;
                continue;
            }
            float tickDelta = Math.min(activeEntityEffect.getRemainingDuration(), dt);
            activeEntityEffect.tick(commandBuffer, (Ref<EntityStore>)entityRef, entityEffect, entityStatMapComponent, tickDelta);
            if (activeEffects.isEmpty()) {
                return;
            }
            if (!activeEntityEffect.isInfinite() && activeEntityEffect.getRemainingDuration() <= 0.0f) {
                iterator.remove();
                effectControllerComponent.tryResetModelChange((Ref<EntityStore>)entityRef, activeEntityEffect.getEntityEffectIndex(), (ComponentAccessor<EntityStore>)commandBuffer);
                invalidated = true;
            }
            if (!activeEntityEffect.isInvulnerable()) continue;
            invulnerable = true;
        }
        effectControllerComponent.setInvulnerable(invulnerable);
        if (invalidated) {
            effectControllerComponent.invalidateCache();
            Entity entity = EntityUtils.getEntity(index, archetypeChunk);
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)entity;
                livingEntity.getStatModifiersManager().setRecalculate(true);
            }
        }
    }

    @Nullable
    public SystemGroup<EntityStore> getGroup() {
        return DamageModule.get().getGatherDamageGroup();
    }

    public static boolean canApplyEffect(@Nonnull Ref<EntityStore> ownerRef, @Nonnull EntityEffect entityEffect, @Nonnull ComponentAccessor<EntityStore> componentAccessor) {
        if (EFFECT_NAME_BURN.equals(entityEffect.getId())) {
            TransformComponent transformComponent = (TransformComponent)componentAccessor.getComponent(ownerRef, TransformComponent.getComponentType());
            assert (transformComponent != null);
            Ref<ChunkStore> chunkRef = transformComponent.getChunkRef();
            if (chunkRef == null || !chunkRef.isValid()) {
                return false;
            }
            World world = ((EntityStore)componentAccessor.getExternalData()).getWorld();
            Store<ChunkStore> chunkComponentStore = world.getChunkStore().getStore();
            WorldChunk worldChunkComponent = (WorldChunk)chunkComponentStore.getComponent(chunkRef, WorldChunk.getComponentType());
            assert (worldChunkComponent != null);
            BoundingBox boundingBoxComponent = (BoundingBox)componentAccessor.getComponent(ownerRef, BoundingBox.getComponentType());
            assert (boundingBoxComponent != null);
            Vector3d position = transformComponent.getPosition();
            Box boundingBox = boundingBoxComponent.getBoundingBox();
            LocalCachedChunkAccessor chunkAccessor = LocalCachedChunkAccessor.atChunkCoords(world, worldChunkComponent.getX(), worldChunkComponent.getZ(), 1);
            return boundingBox.forEachBlock(position, chunkAccessor, (x, y, z, _chunkAccessor) -> {
                WorldChunk localChunk = _chunkAccessor.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(x, z));
                if (localChunk == null) {
                    return true;
                }
                BlockType blockType = localChunk.getBlockType(x, y, z);
                if (blockType == null) {
                    return true;
                }
                return !blockType.getId().contains(BLOCK_TYPE_FLUID_WATER);
            });
        }
        return true;
    }
}

