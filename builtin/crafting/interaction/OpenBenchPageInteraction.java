/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.crafting.interaction;

import com.hypixel.hytale.builtin.crafting.component.CraftingManager;
import com.hypixel.hytale.builtin.crafting.state.BenchState;
import com.hypixel.hytale.builtin.crafting.window.CraftingWindow;
import com.hypixel.hytale.builtin.crafting.window.DiagramCraftingWindow;
import com.hypixel.hytale.builtin.crafting.window.SimpleCraftingWindow;
import com.hypixel.hytale.builtin.crafting.window.StructuralCraftingWindow;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.windows.Window;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class OpenBenchPageInteraction
extends SimpleBlockInteraction {
    @Nonnull
    public static final OpenBenchPageInteraction SIMPLE_CRAFTING = new OpenBenchPageInteraction("*Simple_Crafting_Default", PageType.SIMPLE_CRAFTING);
    @Nonnull
    public static final RootInteraction SIMPLE_CRAFTING_ROOT = new RootInteraction(SIMPLE_CRAFTING.getId(), new String[]{SIMPLE_CRAFTING.getId()});
    @Nonnull
    public static final OpenBenchPageInteraction DIAGRAM_CRAFTING = new OpenBenchPageInteraction("*Diagram_Crafting_Default", PageType.DIAGRAM_CRAFTING);
    @Nonnull
    public static final RootInteraction DIAGRAM_CRAFTING_ROOT = new RootInteraction(DIAGRAM_CRAFTING.getId(), new String[]{DIAGRAM_CRAFTING.getId()});
    @Nonnull
    public static final OpenBenchPageInteraction STRUCTURAL_CRAFTING = new OpenBenchPageInteraction("*Structural_Crafting_Default", PageType.STRUCTURAL_CRAFTING);
    @Nonnull
    public static final RootInteraction STRUCTURAL_CRAFTING_ROOT = new RootInteraction(STRUCTURAL_CRAFTING.getId(), new String[]{STRUCTURAL_CRAFTING.getId()});
    @Nonnull
    public static final BuilderCodec<OpenBenchPageInteraction> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(OpenBenchPageInteraction.class, OpenBenchPageInteraction::new, (BuilderCodec)SimpleBlockInteraction.CODEC).documentation("Opens the given crafting bench page.")).appendInherited(new KeyedCodec("Page", (Codec)new EnumCodec(PageType.class)), (o, v) -> {
        o.pageType = v;
    }, o -> o.pageType, (o, p) -> {
        o.pageType = p.pageType;
    }).addValidator(Validators.nonNull()).add()).build();
    @Nonnull
    private PageType pageType = PageType.SIMPLE_CRAFTING;

    public OpenBenchPageInteraction(@Nonnull String id, @Nonnull PageType pageType) {
        super(id);
        this.pageType = pageType;
    }

    protected OpenBenchPageInteraction() {
    }

    protected void interactWithBlock(@Nonnull World world, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull InteractionType type, @Nonnull InteractionContext context, @Nullable ItemStack itemInHand, @Nonnull Vector3i targetBlock, @Nonnull CooldownHandler cooldownHandler) {
        Ref ref = context.getEntity();
        Store store = ref.getStore();
        Player playerComponent = (Player)commandBuffer.getComponent(ref, Player.getComponentType());
        if (playerComponent == null) {
            return;
        }
        CraftingManager craftingManagerComponent = (CraftingManager)commandBuffer.getComponent(ref, CraftingManager.getComponentType());
        if (craftingManagerComponent == null || craftingManagerComponent.hasBenchSet()) {
            return;
        }
        BlockState blockState = world.getState(targetBlock.x, targetBlock.y, targetBlock.z, true);
        if (blockState instanceof BenchState) {
            BenchState benchState = (BenchState)blockState;
            CraftingWindow benchWindow = switch (this.pageType.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> new SimpleCraftingWindow(benchState);
                case 1 -> new DiagramCraftingWindow((Ref<EntityStore>)ref, (ComponentAccessor<EntityStore>)commandBuffer, benchState);
                case 2 -> new StructuralCraftingWindow(benchState);
            };
            UUIDComponent uuidComponent = (UUIDComponent)commandBuffer.getComponent(ref, UUIDComponent.getComponentType());
            if (uuidComponent == null) {
                return;
            }
            UUID uuid = uuidComponent.getUuid();
            if (benchState.getWindows().putIfAbsent(uuid, benchWindow) == null) {
                benchWindow.registerCloseEvent(event -> benchState.getWindows().remove(uuid, (Object)benchWindow));
            }
            playerComponent.getPageManager().setPageWithWindows(ref, store, Page.Bench, true, new Window[]{benchWindow});
        }
    }

    protected void simulateInteractWithBlock(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nullable ItemStack itemInHand, @Nonnull World world, @Nonnull Vector3i targetBlock) {
    }

    public static enum PageType {
        SIMPLE_CRAFTING,
        DIAGRAM_CRAFTING,
        STRUCTURAL_CRAFTING;

    }
}

