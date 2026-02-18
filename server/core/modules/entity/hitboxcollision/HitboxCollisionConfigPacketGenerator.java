/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.entity.hitboxcollision;

import com.hypixel.hytale.assetstore.AssetUpdateQuery;
import com.hypixel.hytale.assetstore.map.IndexedLookupTableAssetMap;
import com.hypixel.hytale.protocol.ToClientPacket;
import com.hypixel.hytale.protocol.UpdateType;
import com.hypixel.hytale.protocol.packets.assets.UpdateHitboxCollisionConfig;
import com.hypixel.hytale.server.core.asset.packet.AssetPacketGenerator;
import com.hypixel.hytale.server.core.modules.entity.hitboxcollision.HitboxCollisionConfig;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;

public class HitboxCollisionConfigPacketGenerator
extends AssetPacketGenerator<String, HitboxCollisionConfig, IndexedLookupTableAssetMap<String, HitboxCollisionConfig>> {
    @Override
    @Nonnull
    public ToClientPacket generateInitPacket(@Nonnull IndexedLookupTableAssetMap<String, HitboxCollisionConfig> assetMap, @Nonnull Map<String, HitboxCollisionConfig> assets) {
        Int2ObjectOpenHashMap hitboxCollisionConfigs = new Int2ObjectOpenHashMap();
        for (Map.Entry<String, HitboxCollisionConfig> entry : assets.entrySet()) {
            hitboxCollisionConfigs.put(assetMap.getIndex((Object)entry.getKey()), (Object)entry.getValue().toPacket());
        }
        return new UpdateHitboxCollisionConfig(UpdateType.Init, assetMap.getNextIndex(), (Map<Integer, com.hypixel.hytale.protocol.HitboxCollisionConfig>)hitboxCollisionConfigs);
    }

    @Override
    @Nonnull
    public ToClientPacket generateUpdatePacket(@Nonnull IndexedLookupTableAssetMap<String, HitboxCollisionConfig> assetMap, @Nonnull Map<String, HitboxCollisionConfig> loadedAssets, @Nonnull AssetUpdateQuery query) {
        Int2ObjectOpenHashMap hitboxCollisionConfigs = new Int2ObjectOpenHashMap();
        for (Map.Entry<String, HitboxCollisionConfig> entry : loadedAssets.entrySet()) {
            hitboxCollisionConfigs.put(assetMap.getIndex((Object)entry.getKey()), (Object)entry.getValue().toPacket());
        }
        return new UpdateHitboxCollisionConfig(UpdateType.AddOrUpdate, assetMap.getNextIndex(), (Map<Integer, com.hypixel.hytale.protocol.HitboxCollisionConfig>)hitboxCollisionConfigs);
    }

    @Override
    @Nonnull
    public ToClientPacket generateRemovePacket(@Nonnull IndexedLookupTableAssetMap<String, HitboxCollisionConfig> assetMap, @Nonnull Set<String> removed, @Nonnull AssetUpdateQuery query) {
        Int2ObjectOpenHashMap hitboxCollisionConfigs = new Int2ObjectOpenHashMap();
        for (String entry : removed) {
            hitboxCollisionConfigs.put(assetMap.getIndex((Object)entry), (Object)new com.hypixel.hytale.protocol.HitboxCollisionConfig());
        }
        return new UpdateHitboxCollisionConfig(UpdateType.Remove, assetMap.getNextIndex(), (Map<Integer, com.hypixel.hytale.protocol.HitboxCollisionConfig>)hitboxCollisionConfigs);
    }
}

