/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.crafting.window;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hypixel.hytale.builtin.adventure.memories.MemoriesGameplayConfig;
import com.hypixel.hytale.builtin.crafting.CraftingPlugin;
import com.hypixel.hytale.builtin.crafting.component.CraftingManager;
import com.hypixel.hytale.builtin.crafting.state.BenchState;
import com.hypixel.hytale.builtin.crafting.window.BenchWindow;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.protocol.packets.window.CraftRecipeAction;
import com.hypixel.hytale.protocol.packets.window.WindowType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.bench.CraftingBench;
import com.hypixel.hytale.server.core.asset.type.gameplay.GameplayConfig;
import com.hypixel.hytale.server.core.asset.type.item.config.CraftingRecipe;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.Set;
import javax.annotation.Nonnull;

public abstract class CraftingWindow
extends BenchWindow {
    @Nonnull
    protected static final String CRAFT_COMPLETED = "CraftCompleted";
    @Nonnull
    protected static final String CRAFT_COMPLETED_INSTANT = "CraftCompletedInstant";

    public CraftingWindow(@Nonnull WindowType windowType, @Nonnull BenchState benchState) {
        super(windowType, benchState);
        JsonArray categories = new JsonArray();
        CraftingBench.BenchCategory[] benchCategoryArray = this.bench;
        if (benchCategoryArray instanceof CraftingBench) {
            CraftingBench craftingBench = (CraftingBench)benchCategoryArray;
            for (CraftingBench.BenchCategory benchCategory : craftingBench.getCategories()) {
                JsonObject category = new JsonObject();
                categories.add((JsonElement)category);
                category.addProperty("id", benchCategory.getId());
                category.addProperty("name", benchCategory.getName());
                category.addProperty("icon", benchCategory.getIcon());
                Set<String> recipes = CraftingPlugin.getAvailableRecipesForCategory(this.bench.getId(), benchCategory.getId());
                if (recipes != null) {
                    JsonArray recipesArray = new JsonArray();
                    for (String recipeId : recipes) {
                        recipesArray.add(recipeId);
                    }
                    category.add("craftableRecipes", (JsonElement)recipesArray);
                }
                if (benchCategory.getItemCategories() == null) continue;
                JsonArray itemCategories = new JsonArray();
                for (CraftingBench.BenchItemCategory benchItemCategory : benchCategory.getItemCategories()) {
                    JsonObject itemCategory = new JsonObject();
                    itemCategory.addProperty("id", benchItemCategory.getId());
                    itemCategory.addProperty("icon", benchItemCategory.getIcon());
                    itemCategory.addProperty("diagram", benchItemCategory.getDiagram());
                    itemCategory.addProperty("slots", (Number)benchItemCategory.getSlots());
                    itemCategory.addProperty("specialSlot", Boolean.valueOf(benchItemCategory.isSpecialSlot()));
                    itemCategories.add((JsonElement)itemCategory);
                }
                category.add("itemCategories", (JsonElement)itemCategories);
            }
            this.windowData.add("categories", (JsonElement)categories);
        }
    }

    @Override
    protected boolean onOpen0(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store) {
        int[] memoriesAmountPerLevel;
        super.onOpen0(ref, store);
        GameplayConfig gameplayConfig = ((EntityStore)store.getExternalData()).getWorld().getGameplayConfig();
        MemoriesGameplayConfig memoriesConfig = MemoriesGameplayConfig.get(gameplayConfig);
        if (memoriesConfig != null && (memoriesAmountPerLevel = memoriesConfig.getMemoriesAmountPerLevel()) != null && memoriesAmountPerLevel.length > 1) {
            JsonArray memoriesPerLevel = new JsonArray();
            for (int i = 0; i < memoriesAmountPerLevel.length; ++i) {
                memoriesPerLevel.add((Number)memoriesAmountPerLevel[i]);
            }
            this.windowData.add("memoriesPerLevel", (JsonElement)memoriesPerLevel);
        }
        if (this.bench.getLocalOpenSoundEventIndex() != 0) {
            SoundUtil.playSoundEvent2d(ref, (int)this.bench.getLocalOpenSoundEventIndex(), (SoundCategory)SoundCategory.UI, store);
        }
        return true;
    }

    @Override
    public void onClose0(@Nonnull Ref<EntityStore> ref, @Nonnull ComponentAccessor<EntityStore> componentAccessor) {
        super.onClose0(ref, componentAccessor);
        if (this.bench.getLocalCloseSoundEventIndex() != 0) {
            SoundUtil.playSoundEvent2d(ref, (int)this.bench.getLocalCloseSoundEventIndex(), (SoundCategory)SoundCategory.UI, componentAccessor);
        }
    }

    public static boolean craftSimpleItem(@Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull CraftingManager craftingManager, @Nonnull CraftRecipeAction action) {
        String recipeId = action.recipeId;
        int quantity = action.quantity;
        if (recipeId == null) {
            return false;
        }
        CraftingRecipe recipe = (CraftingRecipe)CraftingRecipe.getAssetMap().getAsset((Object)recipeId);
        if (recipe == null) {
            PlayerRef playerRef = (PlayerRef)store.getComponent(ref, PlayerRef.getComponentType());
            assert (playerRef != null);
            playerRef.getPacketHandler().disconnect("Attempted to craft unknown recipe!");
            return false;
        }
        Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
        assert (playerComponent != null);
        craftingManager.craftItem(ref, (ComponentAccessor<EntityStore>)store, recipe, quantity, (ItemContainer)playerComponent.getInventory().getCombinedBackpackStorageHotbar());
        return true;
    }
}

