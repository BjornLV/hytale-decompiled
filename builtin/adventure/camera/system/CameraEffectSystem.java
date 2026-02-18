/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.camera.system;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.protocol.ToClientPacket;
import com.hypixel.hytale.server.core.asset.type.camera.CameraEffect;
import com.hypixel.hytale.server.core.asset.type.gameplay.CameraEffectsConfig;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageEventSystem;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageModule;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatValue;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CameraEffectSystem
extends DamageEventSystem {
    @Nonnull
    private final ComponentType<EntityStore, PlayerRef> playerRefComponentType;
    @Nonnull
    private final ComponentType<EntityStore, EntityStatMap> entityStatMapComponentType;
    @Nonnull
    private final Query<EntityStore> query;

    public CameraEffectSystem(@Nonnull ComponentType<EntityStore, PlayerRef> playerRefComponentType, @Nonnull ComponentType<EntityStore, EntityStatMap> entityStatMapComponentType) {
        this.playerRefComponentType = playerRefComponentType;
        this.entityStatMapComponentType = entityStatMapComponentType;
        this.query = Query.and((Query[])new Query[]{playerRefComponentType, entityStatMapComponentType});
    }

    @Nullable
    public SystemGroup<EntityStore> getGroup() {
        return DamageModule.get().getInspectDamageGroup();
    }

    @Nonnull
    public Query<EntityStore> getQuery() {
        return this.query;
    }

    public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull Damage damage) {
        int effectIndex;
        EntityStatMap entityStatMapComponent = (EntityStatMap)archetypeChunk.getComponent(index, this.entityStatMapComponentType);
        assert (entityStatMapComponent != null);
        EntityStatValue healthStat = entityStatMapComponent.get(DefaultEntityStatTypes.getHealth());
        if (healthStat == null) {
            return;
        }
        float health = healthStat.getMax() - healthStat.getMin();
        if (health <= 0.0f) {
            return;
        }
        PlayerRef playerRefComponent = (PlayerRef)archetypeChunk.getComponent(index, this.playerRefComponentType);
        assert (playerRefComponent != null);
        World world = ((EntityStore)commandBuffer.getExternalData()).getWorld();
        CameraEffectsConfig cameraEffectsConfig = world.getGameplayConfig().getCameraEffectsConfig();
        Damage.CameraEffect effect = (Damage.CameraEffect)damage.getIfPresentMetaObject(Damage.CAMERA_EFFECT);
        int n = effectIndex = effect != null ? effect.getEffectIndex() : cameraEffectsConfig.getCameraEffectIndex(damage.getDamageCauseIndex());
        if (effectIndex == Integer.MIN_VALUE) {
            return;
        }
        CameraEffect cameraEffect = (CameraEffect)CameraEffect.getAssetMap().getAsset(effectIndex);
        if (cameraEffect == null) {
            return;
        }
        float intensity = MathUtil.clamp((float)(damage.getAmount() / health), (float)0.0f, (float)1.0f);
        playerRefComponent.getPacketHandler().writeNoCache((ToClientPacket)cameraEffect.createCameraShakePacket(intensity));
    }
}

