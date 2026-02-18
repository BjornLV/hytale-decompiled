/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.cosmetics;

import com.hypixel.hytale.server.core.cosmetics.PlayerSkinPartTexture;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import javax.annotation.Nonnull;
import org.bson.BsonDocument;
import org.bson.BsonValue;

public class PlayerSkinGradientSet {
    private final String id;
    private final Map<String, PlayerSkinPartTexture> gradients;

    protected PlayerSkinGradientSet(@Nonnull BsonDocument doc) {
        this.id = doc.getString((Object)"Id").getValue();
        BsonDocument gradients = doc.getDocument((Object)"Gradients");
        this.gradients = new Object2ObjectOpenHashMap();
        for (Map.Entry gradient : gradients.entrySet()) {
            this.gradients.put((String)gradient.getKey(), new PlayerSkinPartTexture(((BsonValue)gradient.getValue()).asDocument()));
        }
    }

    public String getId() {
        return this.id;
    }

    public Map<String, PlayerSkinPartTexture> getGradients() {
        return this.gradients;
    }
}

