/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.blockset;

import com.hypixel.hytale.assetstore.map.BlockTypeAssetMap;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import javax.annotation.Nonnull;

public class BlockSetLookupTable {
    @Nonnull
    private final Object2ObjectMap<String, IntSet> blockNameIdMap;
    @Nonnull
    private final Object2ObjectMap<String, IntSet> groupNameIdMap;
    @Nonnull
    private final Object2ObjectMap<String, IntSet> hitboxNameIdMap;
    @Nonnull
    private final Object2ObjectMap<String, IntSet> categoryIdMap;

    public BlockSetLookupTable(@Nonnull Map<String, BlockType> blockTypeMap) {
        Object2ObjectOpenHashMap blockNameIdMap = new Object2ObjectOpenHashMap();
        Object2ObjectOpenHashMap groupNameIdMap = new Object2ObjectOpenHashMap();
        Object2ObjectOpenHashMap hitboxNameIdMap = new Object2ObjectOpenHashMap();
        Object2ObjectOpenHashMap categoryIdMap = new Object2ObjectOpenHashMap();
        BlockTypeAssetMap<String, BlockType> assetMap = BlockType.getAssetMap();
        blockTypeMap.keySet().forEach(arg_0 -> BlockSetLookupTable.lambda$new$0(assetMap, (Object2ObjectMap)blockNameIdMap, arg_0));
        blockTypeMap.forEach((arg_0, arg_1) -> BlockSetLookupTable.lambda$new$2(assetMap, (Object2ObjectMap)groupNameIdMap, (Object2ObjectMap)hitboxNameIdMap, (Object2ObjectMap)categoryIdMap, arg_0, arg_1));
        blockNameIdMap.replaceAll((s, tIntSet) -> {
            ((IntOpenHashSet)tIntSet).trim();
            return IntSets.unmodifiable((IntSet)tIntSet);
        });
        groupNameIdMap.replaceAll((s, tIntSet) -> {
            ((IntOpenHashSet)tIntSet).trim();
            return IntSets.unmodifiable((IntSet)tIntSet);
        });
        hitboxNameIdMap.replaceAll((s, tIntSet) -> {
            ((IntOpenHashSet)tIntSet).trim();
            return IntSets.unmodifiable((IntSet)tIntSet);
        });
        categoryIdMap.replaceAll((s, tIntSet) -> {
            ((IntOpenHashSet)tIntSet).trim();
            return IntSets.unmodifiable((IntSet)tIntSet);
        });
        this.blockNameIdMap = Object2ObjectMaps.unmodifiable((Object2ObjectMap)blockNameIdMap);
        this.groupNameIdMap = Object2ObjectMaps.unmodifiable((Object2ObjectMap)groupNameIdMap);
        this.hitboxNameIdMap = Object2ObjectMaps.unmodifiable((Object2ObjectMap)hitboxNameIdMap);
        this.categoryIdMap = Object2ObjectMaps.unmodifiable((Object2ObjectMap)categoryIdMap);
    }

    public void addAll(@Nonnull IntSet result) {
        this.blockNameIdMap.values().forEach(arg_0 -> ((IntSet)result).addAll(arg_0));
    }

    @Nonnull
    public Object2ObjectMap<String, IntSet> getBlockNameIdMap() {
        return this.blockNameIdMap;
    }

    @Nonnull
    public Object2ObjectMap<String, IntSet> getGroupNameIdMap() {
        return this.groupNameIdMap;
    }

    @Nonnull
    public Object2ObjectMap<String, IntSet> getHitboxNameIdMap() {
        return this.hitboxNameIdMap;
    }

    @Nonnull
    public Object2ObjectMap<String, IntSet> getCategoryIdMap() {
        return this.categoryIdMap;
    }

    public boolean isEmpty() {
        return this.blockNameIdMap.isEmpty() && this.groupNameIdMap.isEmpty() && this.hitboxNameIdMap.isEmpty() && this.categoryIdMap.isEmpty();
    }

    private static /* synthetic */ void lambda$new$2(BlockTypeAssetMap assetMap, Object2ObjectMap groupNameIdMap, Object2ObjectMap hitboxNameIdMap, Object2ObjectMap categoryIdMap, String blockTypeKey, BlockType blockType) {
        String[] categories;
        int index;
        String hitboxType;
        String group = blockType.getGroup();
        if (group != null && !group.isEmpty()) {
            int index2 = assetMap.getIndex((Object)blockTypeKey);
            if (index2 == Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Unknown key! " + blockTypeKey);
            }
            ((IntSet)groupNameIdMap.computeIfAbsent((Object)group, s -> new IntOpenHashSet())).add(index2);
        }
        if ((hitboxType = blockType.getHitboxType()) != null && !hitboxType.isEmpty() && (index = hitboxType.indexOf(124)) != 0) {
            int index1;
            if (index > 0) {
                hitboxType = hitboxType.substring(0, index);
            }
            if ((index1 = assetMap.getIndex((Object)blockTypeKey)) == Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Unknown key! " + blockTypeKey);
            }
            ((IntSet)hitboxNameIdMap.computeIfAbsent((Object)hitboxType, s -> new IntOpenHashSet())).add(index1);
        }
        String name = blockType.getId();
        Item item = (Item)Item.getAssetMap().getAsset((Object)name);
        if (item != null && (categories = item.getCategories()) != null) {
            for (String category : categories) {
                int index3 = assetMap.getIndex((Object)blockTypeKey);
                if (index3 == Integer.MIN_VALUE) {
                    throw new IllegalArgumentException("Unknown key! " + blockTypeKey);
                }
                ((IntSet)categoryIdMap.computeIfAbsent((Object)category, s -> new IntOpenHashSet())).add(index3);
            }
        }
    }

    private static /* synthetic */ void lambda$new$0(BlockTypeAssetMap assetMap, Object2ObjectMap blockNameIdMap, String blockName) {
        int index = assetMap.getIndex((Object)blockName);
        if (index == Integer.MIN_VALUE) {
            throw new IllegalArgumentException("Unknown key! " + blockName);
        }
        ((IntSet)blockNameIdMap.computeIfAbsent((Object)blockName, s -> new IntOpenHashSet())).add(index);
    }
}

