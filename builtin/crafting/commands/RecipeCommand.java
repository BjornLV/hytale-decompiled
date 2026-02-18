/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.crafting.commands;

import com.hypixel.hytale.builtin.crafting.CraftingPlugin;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.awt.Color;
import java.util.Set;
import javax.annotation.Nonnull;

public class RecipeCommand
extends AbstractCommandCollection {
    public RecipeCommand() {
        super("recipe", "server.commands.recipe.desc");
        this.addSubCommand((AbstractCommand)new Learn());
        this.addSubCommand((AbstractCommand)new Forget());
        this.addSubCommand((AbstractCommand)new List());
    }

    static class Learn
    extends AbstractPlayerCommand {
        @Nonnull
        private final RequiredArg<Item> itemArg = this.withRequiredArg("item", "server.commands.recipe.learn.item.desc", (ArgumentType)ArgTypes.ITEM_ASSET);

        Learn() {
            super("learn", "server.commands.recipe.learn.desc");
            this.addUsageVariant((AbstractCommand)new LearnOther());
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            Item item = (Item)this.itemArg.get(context);
            String itemId = item.getId();
            Message itemMessage = Message.translation((String)item.getTranslationKey());
            if (CraftingPlugin.learnRecipe(ref, itemId, store)) {
                context.sendMessage(Message.translation((String)"server.modules.learnrecipe.success").param("name", itemMessage).color(Color.GREEN));
            } else {
                context.sendMessage(Message.translation((String)"server.modules.learnrecipe.alreadyKnown").param("name", itemMessage).color(Color.RED));
            }
        }

        private static class LearnOther
        extends CommandBase {
            @Nonnull
            private final RequiredArg<Item> itemArg = this.withRequiredArg("item", "server.commands.recipe.learn.item.desc", (ArgumentType)ArgTypes.ITEM_ASSET);
            @Nonnull
            private final RequiredArg<PlayerRef> playerArg = this.withRequiredArg("player", "server.commands.argtype.player.desc", (ArgumentType)ArgTypes.PLAYER_REF);

            LearnOther() {
                super("server.commands.recipe.learn.other.desc");
            }

            protected void executeSync(@Nonnull CommandContext context) {
                PlayerRef targetPlayerRef = (PlayerRef)this.playerArg.get(context);
                Ref ref = targetPlayerRef.getReference();
                if (ref == null || !ref.isValid()) {
                    context.sendMessage(Message.translation((String)"server.commands.errors.playerNotInWorld"));
                    return;
                }
                Store store = ref.getStore();
                World world = ((EntityStore)store.getExternalData()).getWorld();
                world.execute(() -> {
                    Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
                    if (playerComponent == null) {
                        context.sendMessage(Message.translation((String)"server.commands.errors.playerNotInWorld"));
                        return;
                    }
                    Item item = (Item)this.itemArg.get(context);
                    String itemId = item.getId();
                    Message itemMessage = Message.translation((String)item.getTranslationKey());
                    if (CraftingPlugin.learnRecipe((Ref<EntityStore>)ref, itemId, (ComponentAccessor<EntityStore>)store)) {
                        context.sendMessage(Message.translation((String)"server.commands.recipe.learn.success.other").param("username", targetPlayerRef.getUsername()).param("name", itemMessage).color(Color.GREEN));
                    } else {
                        context.sendMessage(Message.translation((String)"server.commands.recipe.learn.alreadyKnown.other").param("username", targetPlayerRef.getUsername()).param("name", itemMessage).color(Color.RED));
                    }
                });
            }
        }
    }

    static class Forget
    extends AbstractPlayerCommand {
        @Nonnull
        private final RequiredArg<Item> itemArg = this.withRequiredArg("item", "server.commands.recipe.forget.item.desc", (ArgumentType)ArgTypes.ITEM_ASSET);

        Forget() {
            super("forget", "server.commands.recipe.forget.desc");
            this.addUsageVariant((AbstractCommand)new ForgetOther());
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            Item item = (Item)this.itemArg.get(context);
            String itemId = item.getId();
            if (CraftingPlugin.forgetRecipe(ref, itemId, store)) {
                context.sendMessage(Message.translation((String)"server.commands.recipe.forgotten").param("id", itemId).color(Color.GREEN));
            } else {
                context.sendMessage(Message.translation((String)"server.commands.recipe.alreadyNotKnown").param("id", itemId).color(Color.RED));
            }
        }

        private static class ForgetOther
        extends CommandBase {
            @Nonnull
            private final RequiredArg<Item> itemArg = this.withRequiredArg("item", "server.commands.recipe.forget.item.desc", (ArgumentType)ArgTypes.ITEM_ASSET);
            @Nonnull
            private final RequiredArg<PlayerRef> playerArg = this.withRequiredArg("player", "server.commands.argtype.player.desc", (ArgumentType)ArgTypes.PLAYER_REF);

            ForgetOther() {
                super("server.commands.recipe.forget.other.desc");
            }

            protected void executeSync(@Nonnull CommandContext context) {
                PlayerRef targetPlayerRef = (PlayerRef)this.playerArg.get(context);
                Ref ref = targetPlayerRef.getReference();
                if (ref == null || !ref.isValid()) {
                    context.sendMessage(Message.translation((String)"server.commands.errors.playerNotInWorld"));
                    return;
                }
                Store store = ref.getStore();
                World world = ((EntityStore)store.getExternalData()).getWorld();
                world.execute(() -> {
                    Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
                    if (playerComponent == null) {
                        context.sendMessage(Message.translation((String)"server.commands.errors.playerNotInWorld"));
                        return;
                    }
                    Item item = (Item)this.itemArg.get(context);
                    String itemId = item.getId();
                    if (CraftingPlugin.forgetRecipe((Ref<EntityStore>)ref, itemId, (ComponentAccessor<EntityStore>)store)) {
                        context.sendMessage(Message.translation((String)"server.commands.recipe.forgotten.other").param("username", targetPlayerRef.getUsername()).param("id", itemId).color(Color.GREEN));
                    } else {
                        context.sendMessage(Message.translation((String)"server.commands.recipe.alreadyNotKnown.other").param("username", targetPlayerRef.getUsername()).param("id", itemId).color(Color.RED));
                    }
                });
            }
        }
    }

    static class List
    extends AbstractPlayerCommand {
        List() {
            super("list", "server.commands.recipe.list.desc");
            this.addUsageVariant((AbstractCommand)new ListOther());
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
            assert (playerComponent != null);
            Set knownRecipes = playerComponent.getPlayerConfigData().getKnownRecipes();
            context.sendMessage(Message.translation((String)"server.commands.recipe.knownRecipes").param("list", knownRecipes.toString()));
        }

        private static class ListOther
        extends CommandBase {
            @Nonnull
            private final RequiredArg<PlayerRef> playerArg = this.withRequiredArg("player", "server.commands.argtype.player.desc", (ArgumentType)ArgTypes.PLAYER_REF);

            ListOther() {
                super("server.commands.recipe.list.other.desc");
            }

            protected void executeSync(@Nonnull CommandContext context) {
                PlayerRef targetPlayerRef = (PlayerRef)this.playerArg.get(context);
                Ref ref = targetPlayerRef.getReference();
                if (ref == null || !ref.isValid()) {
                    context.sendMessage(Message.translation((String)"server.commands.errors.playerNotInWorld"));
                    return;
                }
                Store store = ref.getStore();
                World world = ((EntityStore)store.getExternalData()).getWorld();
                world.execute(() -> {
                    Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
                    if (playerComponent == null) {
                        context.sendMessage(Message.translation((String)"server.commands.errors.playerNotInWorld"));
                        return;
                    }
                    Set knownRecipes = playerComponent.getPlayerConfigData().getKnownRecipes();
                    context.sendMessage(Message.translation((String)"server.commands.recipe.knownRecipes.other").param("username", targetPlayerRef.getUsername()).param("list", knownRecipes.toString()));
                });
            }
        }
    }
}

