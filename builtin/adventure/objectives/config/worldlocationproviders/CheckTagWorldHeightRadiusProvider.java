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
import com.hypixel.hytale.math.iterator.SpiralIterator;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import java.util.Arrays;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CheckTagWorldHeightRadiusProvider
extends WorldLocationProvider {
    @Nonnull
    public static final BuilderCodec<CheckTagWorldHeightRadiusProvider> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(CheckTagWorldHeightRadiusProvider.class, CheckTagWorldHeightRadiusProvider::new, (BuilderCodec)BASE_CODEC).append(new KeyedCodec("BlockTags", (Codec)Codec.STRING_ARRAY), (lookBlocksBelowCondition, strings) -> {
        lookBlocksBelowCondition.blockTags = strings;
    }, lookBlocksBelowCondition -> lookBlocksBelowCondition.blockTags).addValidator(Validators.nonEmptyArray()).addValidator(Validators.uniqueInArray()).add()).append(new KeyedCodec("Radius", (Codec)Codec.INTEGER), (checkTagWorldHeightRadiusCondition, integer) -> {
        checkTagWorldHeightRadiusCondition.radius = integer;
    }, checkTagWorldHeightRadiusCondition -> checkTagWorldHeightRadiusCondition.radius).addValidator(Validators.greaterThan((Comparable)Integer.valueOf(0))).add()).afterDecode(checkTagWorldHeightRadiusCondition -> {
        if (checkTagWorldHeightRadiusCondition.blockTags == null) {
            return;
        }
        checkTagWorldHeightRadiusCondition.blockTagsIndexes = new int[checkTagWorldHeightRadiusCondition.blockTags.length];
        for (int i = 0; i < checkTagWorldHeightRadiusCondition.blockTags.length; ++i) {
            String blockTag = checkTagWorldHeightRadiusCondition.blockTags[i];
            checkTagWorldHeightRadiusCondition.blockTagsIndexes[i] = AssetRegistry.getOrCreateTagIndex((String)blockTag);
        }
    })).build();
    protected String[] blockTags;
    protected int radius = 5;
    private int[] blockTagsIndexes;

    public CheckTagWorldHeightRadiusProvider(@Nonnull String[] blockTags, int radius) {
        this.blockTags = blockTags;
        this.radius = radius;
        this.blockTagsIndexes = new int[blockTags.length];
        for (int i = 0; i < blockTags.length; ++i) {
            String blockTag = blockTags[i];
            this.blockTagsIndexes[i] = AssetRegistry.getOrCreateTagIndex((String)blockTag);
        }
    }

    protected CheckTagWorldHeightRadiusProvider() {
    }

    @Override
    @Nullable
    public Vector3i runCondition(@Nonnull World world, @Nonnull Vector3i position) {
        SpiralIterator iterator = new SpiralIterator(position.x, position.z, this.radius);
        while (iterator.hasNext()) {
            int blockZ;
            long pos = iterator.next();
            int blockX = MathUtil.unpackLeft((long)pos);
            long chunkIndex = ChunkUtil.indexChunkFromBlock((int)blockX, (int)(blockZ = MathUtil.unpackRight((long)pos)));
            WorldChunk worldChunkComponent = world.getNonTickingChunk(chunkIndex);
            if (worldChunkComponent == null) continue;
            short blockY = worldChunkComponent.getHeight(blockX, blockZ);
            int blockId = worldChunkComponent.getBlock(blockX, (int)blockY, blockZ);
            for (int i = 0; i < this.blockTagsIndexes.length; ++i) {
                if (!BlockType.getAssetMap().getIndexesForTag(this.blockTagsIndexes[i]).contains(blockId)) continue;
                return new Vector3i(blockX, blockY + 1, blockZ);
            }
        }
        return null;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        CheckTagWorldHeightRadiusProvider that = (CheckTagWorldHeightRadiusProvider)o;
        if (this.radius != that.radius) {
            return false;
        }
        return Arrays.equals(this.blockTags, that.blockTags);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(this.blockTags);
        result = 31 * result + this.radius;
        return result;
    }

    @Override
    @Nonnull
    public String toString() {
        return "CheckTagWorldHeightRadiusProvider{blockTags=" + Arrays.toString(this.blockTags) + ", radius=" + this.radius + "} " + super.toString();
    }
}

