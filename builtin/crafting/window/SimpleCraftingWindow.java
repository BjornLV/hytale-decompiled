/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.crafting.window;

import com.hypixel.hytale.builtin.crafting.component.CraftingManager;
import com.hypixel.hytale.builtin.crafting.state.BenchState;
import com.hypixel.hytale.builtin.crafting.window.CraftingWindow;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.protocol.packets.window.CraftRecipeAction;
import com.hypixel.hytale.protocol.packets.window.TierUpgradeAction;
import com.hypixel.hytale.protocol.packets.window.WindowAction;
import com.hypixel.hytale.protocol.packets.window.WindowType;
import com.hypixel.hytale.server.core.asset.type.item.config.CraftingRecipe;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.windows.MaterialContainerWindow;
import com.hypixel.hytale.server.core.entity.entities.player.windows.WindowManager;
import com.hypixel.hytale.server.core.inventory.container.CombinedItemContainer;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class SimpleCraftingWindow
extends CraftingWindow
implements MaterialContainerWindow {
    public SimpleCraftingWindow(@Nonnull BenchState benchState) {
        super(WindowType.BasicCrafting, benchState);
    }

    public void init(@Nonnull PlayerRef playerRef, @Nonnull WindowManager manager) {
        super.init(playerRef, manager);
    }

    public void handleAction(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull WindowAction action) {
        CraftingManager craftingManager = (CraftingManager)store.getComponent(ref, CraftingManager.getComponentType());
        if (craftingManager == null) {
            return;
        }
        World world = ((EntityStore)store.getExternalData()).getWorld();
        if (action instanceof CraftRecipeAction) {
            CraftRecipeAction craftAction = (CraftRecipeAction)action;
            String recipeId = craftAction.recipeId;
            int quantity = craftAction.quantity;
            CraftingRecipe craftRecipe = (CraftingRecipe)CraftingRecipe.getAssetMap().getAsset((Object)recipeId);
            if (craftRecipe == null) {
                PlayerRef playerRef = (PlayerRef)store.getComponent(ref, PlayerRef.getComponentType());
                if (playerRef != null) {
                    playerRef.getPacketHandler().disconnect("Attempted to craft unknown recipe!");
                }
                return;
            }
            Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
            if (playerComponent == null) {
                return;
            }
            CombinedItemContainer combined = playerComponent.getInventory().getCombinedBackpackStorageHotbar();
            CombinedItemContainer playerAndContainerInventory = new CombinedItemContainer(new ItemContainer[]{combined, this.getExtraResourcesSection().getItemContainer()});
            boolean accepted = craftRecipe.getTimeSeconds() > 0.0f ? craftingManager.queueCraft(ref, (ComponentAccessor<EntityStore>)store, this, 0, craftRecipe, quantity, (ItemContainer)playerAndContainerInventory, CraftingManager.InputRemovalType.NORMAL) : craftingManager.craftItem(ref, (ComponentAccessor<EntityStore>)store, craftRecipe, quantity, (ItemContainer)playerAndContainerInventory);
            this.invalidateExtraResources();
            if (accepted) {
                String completedState = craftRecipe.getTimeSeconds() > 0.0f ? "CraftCompleted" : "CraftCompletedInstant";
                this.setBlockInteractionState(completedState, world);
                if (this.bench.getCompletedSoundEventIndex() != 0) {
                    Vector3d pos = new Vector3d();
                    this.blockType.getBlockCenter(this.rotationIndex, pos);
                    pos.add((double)this.x, (double)this.y, (double)this.z);
                    SoundUtil.playSoundEvent3d((int)this.bench.getCompletedSoundEventIndex(), (SoundCategory)SoundCategory.SFX, (Vector3d)pos, store);
                }
            }
        } else if (action instanceof TierUpgradeAction && craftingManager.startTierUpgrade(ref, (ComponentAccessor<EntityStore>)store, this)) {
            this.setBlockInteractionState("BenchUpgrading", world);
            if (this.bench.getBenchUpgradeSoundEventIndex() != 0) {
                Vector3d pos = new Vector3d();
                this.blockType.getBlockCenter(this.rotationIndex, pos);
                pos.add((double)this.x, (double)this.y, (double)this.z);
                SoundUtil.playSoundEvent3d((int)this.bench.getBenchUpgradeSoundEventIndex(), (SoundCategory)SoundCategory.SFX, (Vector3d)pos, store);
            }
        }
    }
}

