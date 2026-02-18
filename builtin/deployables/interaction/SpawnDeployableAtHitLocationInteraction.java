/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.deployables.interaction;

import com.hypixel.hytale.builtin.deployables.DeployablesUtils;
import com.hypixel.hytale.builtin.deployables.config.DeployableConfig;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.protocol.InteractionChainData;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.Vector3f;
import com.hypixel.hytale.server.core.entity.InteractionChain;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class SpawnDeployableAtHitLocationInteraction
extends SimpleInstantInteraction {
    @Nonnull
    public static final BuilderCodec<SpawnDeployableAtHitLocationInteraction> CODEC = ((BuilderCodec.Builder)BuilderCodec.builder(SpawnDeployableAtHitLocationInteraction.class, SpawnDeployableAtHitLocationInteraction::new, (BuilderCodec)SimpleInstantInteraction.CODEC).append(new KeyedCodec("Config", DeployableConfig.CODEC), (i, s) -> {
        i.config = s;
    }, i -> i.config).addValidator(Validators.nonNull()).add()).build();
    private DeployableConfig config;

    public boolean needsRemoteSync() {
        return false;
    }

    protected void firstRun(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nonnull CooldownHandler cooldownHandler) {
        InteractionChain contextChain = context.getChain();
        assert (contextChain != null);
        InteractionChainData chainData = contextChain.getChainData();
        Vector3f hitLocation = chainData.hitLocation;
        if (hitLocation == null) {
            return;
        }
        CommandBuffer commandBuffer = context.getCommandBuffer();
        assert (commandBuffer != null);
        Store store = commandBuffer.getStore();
        Vector3f hitNormal = chainData.hitNormal;
        com.hypixel.hytale.math.vector.Vector3f hitNormalVec = new com.hypixel.hytale.math.vector.Vector3f(hitNormal.x, hitNormal.y, hitNormal.z);
        DeployablesUtils.spawnDeployable((CommandBuffer<EntityStore>)commandBuffer, (Store<EntityStore>)store, this.config, (Ref<EntityStore>)context.getEntity(), new com.hypixel.hytale.math.vector.Vector3f(hitLocation.x, hitLocation.y, hitLocation.z), MathUtil.getRotationForHitNormal((com.hypixel.hytale.math.vector.Vector3f)hitNormalVec), MathUtil.getNameForHitNormal((com.hypixel.hytale.math.vector.Vector3f)hitNormalVec));
    }
}

