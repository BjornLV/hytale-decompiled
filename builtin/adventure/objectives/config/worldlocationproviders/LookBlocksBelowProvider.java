/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.objectives.config.worldlocationproviders;

import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.builtin.adventure.objectives.config.worldlocationproviders.WorldLocationProvider;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import java.util.Arrays;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class LookBlocksBelowProvider
extends WorldLocationProvider {
    @Nonnull
    public static final BuilderCodec<LookBlocksBelowProvider> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(LookBlocksBelowProvider.class, LookBlocksBelowProvider::new, (BuilderCodec)BASE_CODEC).append(new KeyedCodec("BlockTags", (Codec)Codec.STRING_ARRAY), (lookBlocksBelowCondition, strings) -> {
        lookBlocksBelowCondition.blockTags = strings;
    }, lookBlocksBelowCondition -> lookBlocksBelowCondition.blockTags).addValidator(Validators.nonEmptyArray()).addValidator(Validators.uniqueInArray()).add()).append(new KeyedCodec("Count", (Codec)Codec.INTEGER), (lookBlocksBelowCondition, integer) -> {
        lookBlocksBelowCondition.count = integer;
    }, lookBlocksBelowCondition -> lookBlocksBelowCondition.count).addValidator(Validators.greaterThan((Comparable)Integer.valueOf(0))).add()).append(new KeyedCodec("MinRange", (Codec)Codec.INTEGER), (lookBlocksBelowCondition, integer) -> {
        lookBlocksBelowCondition.minRange = integer;
    }, lookBlocksBelowCondition -> lookBlocksBelowCondition.minRange).addValidator(Validators.greaterThanOrEqual((Comparable)Integer.valueOf(0))).add()).append(new KeyedCodec("MaxRange", (Codec)Codec.INTEGER), (lookBlocksBelowCondition, integer) -> {
        lookBlocksBelowCondition.maxRange = integer;
    }, lookBlocksBelowCondition -> lookBlocksBelowCondition.maxRange).addValidator(Validators.greaterThanOrEqual((Comparable)Integer.valueOf(1))).add()).afterDecode(lookBlocksBelowCondition -> {
        if (lookBlocksBelowCondition.blockTags == null) {
            return;
        }
        lookBlocksBelowCondition.blockTagsIndexes = new int[lookBlocksBelowCondition.blockTags.length];
        for (int i = 0; i < lookBlocksBelowCondition.blockTags.length; ++i) {
            String blockTag = lookBlocksBelowCondition.blockTags[i];
            lookBlocksBelowCondition.blockTagsIndexes[i] = AssetRegistry.getOrCreateTagIndex((String)blockTag);
        }
        if (lookBlocksBelowCondition.minRange > lookBlocksBelowCondition.maxRange) {
            throw new IllegalArgumentException("LookBlocksBelowCondition.MinRange (" + lookBlocksBelowCondition.minRange + ") needs to be greater than LookBlocksBelowCondition.MaxRange (" + lookBlocksBelowCondition.maxRange + ")");
        }
    })).build();
    protected String[] blockTags;
    protected int count = 1;
    protected int minRange = 0;
    protected int maxRange = 10;
    private int[] blockTagsIndexes;

    public LookBlocksBelowProvider(@Nonnull String[] blockTags, int count, int minRange, int maxRange) {
        this.blockTags = blockTags;
        this.count = count;
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.blockTagsIndexes = new int[blockTags.length];
        for (int i = 0; i < blockTags.length; ++i) {
            String blockTag = blockTags[i];
            this.blockTagsIndexes[i] = AssetRegistry.getOrCreateTagIndex((String)blockTag);
        }
    }

    protected LookBlocksBelowProvider() {
    }

    @Override
    @Nullable
    public Vector3i runCondition(@Nonnull World world, @Nonnull Vector3i position) {
        Vector3i newPosition = position.clone();
        long chunkIndex = ChunkUtil.indexChunkFromBlock((int)newPosition.x, (int)newPosition.z);
        WorldChunk worldChunkComponent = world.getChunk(chunkIndex);
        if (worldChunkComponent == null) {
            return null;
        }
        int baseY = newPosition.y;
        int x = newPosition.x;
        int y = newPosition.y;
        int z = newPosition.z;
        int currentCount = 0;
        while (y >= this.minRange && baseY - y <= this.maxRange) {
            BlockType blockType = worldChunkComponent.getBlockType(x, y, z);
            if (blockType == null) {
                --y;
                currentCount = 0;
                continue;
            }
            String blockStateKey = blockType.getId();
            boolean found = false;
            for (int i = 0; i < this.blockTagsIndexes.length; ++i) {
                int blockTagId = this.blockTagsIndexes[i];
                if (!BlockType.getAssetMap().getKeysForTag(blockTagId).contains(blockStateKey)) continue;
                found = true;
                ++currentCount;
                break;
            }
            if (currentCount == this.count) break;
            --y;
            if (found) continue;
            currentCount = 0;
        }
        return currentCount == this.count ? new Vector3i(x, y, z) : null;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        LookBlocksBelowProvider that = (LookBlocksBelowProvider)o;
        if (this.count != that.count) {
            return false;
        }
        if (this.minRange != that.minRange) {
            return false;
        }
        if (this.maxRange != that.maxRange) {
            return false;
        }
        return Arrays.equals(this.blockTags, that.blockTags);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(this.blockTags);
        result = 31 * result + this.count;
        result = 31 * result + this.minRange;
        result = 31 * result + this.maxRange;
        return result;
    }

    @Override
    @Nonnull
    public String toString() {
        return "LookBlocksBelowProvider{blockTags=" + Arrays.toString(this.blockTags) + ", count=" + this.count + ", minRange=" + this.minRange + ", maxRange=" + this.maxRange + "} " + super.toString();
    }
}

