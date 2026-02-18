/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.cosmetics;

import com.hypixel.hytale.server.core.cosmetics.PlayerSkinPartTexture;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Map;
import javax.annotation.Nonnull;
import org.bson.BsonArray;
import org.bson.BsonDocument;
import org.bson.BsonValue;

public class PlayerSkinPart {
    private final String id;
    private final String name;
    private String model;
    private String greyscaleTexture;
    private String gradientSet;
    private Map<String, PlayerSkinPartTexture> textures;
    private Map<String, Variant> variants;
    private boolean isDefaultAsset;
    private String[] tags;
    private HaircutType hairType;
    private boolean requiresGenericHaircut;
    @Nonnull
    private HeadAccessoryType headAccessoryType = HeadAccessoryType.Simple;

    protected PlayerSkinPart(@Nonnull BsonDocument doc) {
        this.id = doc.getString((Object)"Id").getValue();
        this.name = doc.getString((Object)"Name").getValue();
        if (doc.containsKey((Object)"Model")) {
            this.model = doc.getString((Object)"Model").getValue();
        }
        if (doc.containsKey((Object)"GradientSet")) {
            this.gradientSet = doc.getString((Object)"GradientSet").getValue();
        }
        if (doc.containsKey((Object)"GreyscaleTexture")) {
            this.greyscaleTexture = doc.getString((Object)"GreyscaleTexture").getValue();
        }
        if (doc.containsKey((Object)"Variants")) {
            mapping = doc.getDocument((Object)"Variants");
            this.variants = new Object2ObjectOpenHashMap();
            for (Map.Entry set : mapping.entrySet()) {
                this.variants.put((String)set.getKey(), new Variant(((BsonValue)set.getValue()).asDocument()));
            }
        } else if (doc.containsKey((Object)"Textures")) {
            mapping = doc.getDocument((Object)"Textures");
            this.textures = new Object2ObjectOpenHashMap();
            for (Map.Entry set : mapping.entrySet()) {
                this.textures.put((String)set.getKey(), new PlayerSkinPartTexture(((BsonValue)set.getValue()).asDocument()));
            }
        }
        if (doc.containsKey((Object)"IsDefaultAsset")) {
            this.isDefaultAsset = doc.getBoolean((Object)"IsDefaultAsset").getValue();
        }
        if (doc.containsKey((Object)"Tags")) {
            BsonArray bsonArray = doc.getArray((Object)"Tags");
            this.tags = new String[bsonArray.size()];
            for (int i = 0; i < bsonArray.size(); ++i) {
                this.tags[i] = bsonArray.get(i).asString().getValue();
            }
        }
        if (doc.containsKey((Object)"HairType")) {
            this.hairType = HaircutType.valueOf(doc.getString((Object)"HairType").getValue());
        }
        if (doc.containsKey((Object)"RequiresGenericHaircut")) {
            this.requiresGenericHaircut = doc.getBoolean((Object)"RequiresGenericHaircut").getValue();
        }
        if (doc.containsKey((Object)"HeadAccessoryType")) {
            this.headAccessoryType = HeadAccessoryType.valueOf(doc.getString((Object)"HeadAccessoryType").getValue());
        }
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getModel() {
        return this.model;
    }

    public Map<String, PlayerSkinPartTexture> getTextures() {
        return this.textures;
    }

    public Map<String, Variant> getVariants() {
        return this.variants;
    }

    public boolean isDefaultAsset() {
        return this.isDefaultAsset;
    }

    public String[] getTags() {
        return this.tags;
    }

    public HaircutType getHairType() {
        return this.hairType;
    }

    public boolean doesRequireGenericHaircut() {
        return this.requiresGenericHaircut;
    }

    @Nonnull
    public HeadAccessoryType getHeadAccessoryType() {
        return this.headAccessoryType;
    }

    public String getGreyscaleTexture() {
        return this.greyscaleTexture;
    }

    public String getGradientSet() {
        return this.gradientSet;
    }

    @Nonnull
    public String toString() {
        return "PlayerSkinPart{id='" + this.id + "', name='" + this.name + "', model='" + this.model + "', greyscaleTexture='" + this.greyscaleTexture + "', gradientSet='" + this.gradientSet + "', textures=" + String.valueOf(this.textures) + ", variants=" + String.valueOf(this.variants) + ", isDefaultAsset=" + this.isDefaultAsset + ", tags=" + Arrays.toString(this.tags) + ", hairType=" + String.valueOf((Object)this.hairType) + ", requiresGenericHaircut=" + this.requiresGenericHaircut + ", headAccessoryType=" + String.valueOf((Object)this.headAccessoryType) + "}";
    }

    public static enum HeadAccessoryType {
        Simple,
        HalfCovering,
        FullyCovering;

    }

    public static class Variant {
        private final String model;
        private String greyscaleTexture;
        private Map<String, PlayerSkinPartTexture> textures;

        protected Variant(@Nonnull BsonDocument doc) {
            this.model = doc.getString((Object)"Model").getValue();
            if (doc.containsKey((Object)"GreyscaleTexture")) {
                this.greyscaleTexture = doc.getString((Object)"GreyscaleTexture").getValue();
            }
            if (doc.containsKey((Object)"Textures")) {
                BsonDocument texturesDoc = doc.getDocument((Object)"Textures");
                this.textures = new Object2ObjectOpenHashMap();
                for (Map.Entry set : texturesDoc.entrySet()) {
                    this.textures.put((String)set.getKey(), new PlayerSkinPartTexture(((BsonValue)set.getValue()).asDocument()));
                }
            }
        }

        public String getModel() {
            return this.model;
        }

        public String getGreyscaleTexture() {
            return this.greyscaleTexture;
        }

        public Map<String, PlayerSkinPartTexture> getTextures() {
            return this.textures;
        }

        @Nonnull
        public String toString() {
            return "CharacterPartVariant{model='" + this.model + "'greyscaleTexture='" + this.greyscaleTexture + "', textures=" + String.valueOf(this.textures) + "}";
        }
    }

    public static enum HaircutType {
        Short,
        Medium,
        Long;

    }
}

