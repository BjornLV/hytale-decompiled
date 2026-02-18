/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.interaction.interaction;

import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.ToClientPacket;
import com.hypixel.hytale.protocol.UpdateType;
import com.hypixel.hytale.protocol.packets.assets.UpdateUnarmedInteractions;
import com.hypixel.hytale.server.core.asset.packet.DefaultAssetPacketGenerator;
import com.hypixel.hytale.server.core.modules.interaction.interaction.UnarmedInteractions;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;

public class UnarmedInteractionsPacketGenerator
extends DefaultAssetPacketGenerator<String, UnarmedInteractions> {
    @Override
    @Nonnull
    public ToClientPacket generateInitPacket(@Nonnull DefaultAssetMap<String, UnarmedInteractions> assetMap, Map<String, UnarmedInteractions> assets) {
        UpdateUnarmedInteractions packet = new UpdateUnarmedInteractions();
        packet.type = UpdateType.Init;
        UnarmedInteractions unarmedInteraction = (UnarmedInteractions)assetMap.getAsset((Object)"Empty");
        Object2IntOpenHashMap intMap = new Object2IntOpenHashMap();
        for (Map.Entry<InteractionType, String> e : unarmedInteraction.getInteractions().entrySet()) {
            intMap.put((Object)e.getKey(), RootInteraction.getAssetMap().getIndex((Object)e.getValue()));
        }
        packet.interactions = intMap;
        return packet;
    }

    @Override
    @Nonnull
    public ToClientPacket generateUpdatePacket(@Nonnull Map<String, UnarmedInteractions> loadedAssets) {
        UpdateUnarmedInteractions packet = new UpdateUnarmedInteractions();
        packet.type = UpdateType.AddOrUpdate;
        UnarmedInteractions unarmedInteraction = loadedAssets.get("Empty");
        Object2IntOpenHashMap intMap = new Object2IntOpenHashMap();
        for (Map.Entry<InteractionType, String> e : unarmedInteraction.getInteractions().entrySet()) {
            intMap.put((Object)e.getKey(), RootInteraction.getAssetMap().getIndex((Object)e.getValue()));
        }
        packet.interactions = intMap;
        return packet;
    }

    @Override
    @Nonnull
    public ToClientPacket generateRemovePacket(Set<String> removed) {
        UpdateUnarmedInteractions packet = new UpdateUnarmedInteractions();
        packet.type = UpdateType.Remove;
        return packet;
    }
}

