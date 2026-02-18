/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.model.commands;

import com.hypixel.hytale.builtin.model.pages.ChangeModelPage;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelAsset;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.FlagArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.cosmetics.CosmeticsModule;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerSkinComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class ModelCommand
extends AbstractPlayerCommand {
    public ModelCommand() {
        super("model", "server.commands.model.desc");
        this.addUsageVariant((AbstractCommand)new ModelOtherCommand());
        this.addSubCommand((AbstractCommand)new ModelSetCommand());
        this.addSubCommand((AbstractCommand)new ModelResetCommand());
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
        assert (playerComponent != null);
        playerComponent.getPageManager().openCustomPage(ref, store, (CustomUIPage)new ChangeModelPage(playerRef));
    }

    private static class ModelOtherCommand
    extends CommandBase {
        @Nonnull
        private final RequiredArg<PlayerRef> playerArg = this.withRequiredArg("player", "server.commands.argtype.player.desc", (ArgumentType)ArgTypes.PLAYER_REF);

        ModelOtherCommand() {
            super("server.commands.model.other.desc");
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
                playerComponent.getPageManager().openCustomPage(ref, store, (CustomUIPage)new ChangeModelPage(targetPlayerRef));
            });
        }
    }

    static class ModelSetCommand
    extends AbstractPlayerCommand {
        @Nonnull
        private final RequiredArg<ModelAsset> modelAssetArg = this.withRequiredArg("model", "server.commands.model.set.model.desc", (ArgumentType)ArgTypes.MODEL_ASSET);
        @Nonnull
        private final OptionalArg<Float> scaleArg = this.withOptionalArg("scale", "server.commands.model.set.scale.desc", (ArgumentType)ArgTypes.FLOAT);
        @Nonnull
        private final FlagArg bypassScaleLimitsFlag = this.withFlagArg("bypassScaleLimits", "server.commands.model.set.bypassScaleLimits.desc");

        ModelSetCommand() {
            super("set", "server.commands.model.set.desc");
            this.addUsageVariant((AbstractCommand)new ModelSetOtherCommand());
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            float scale;
            ModelAsset modelAsset = (ModelAsset)this.modelAssetArg.get(context);
            float f = scale = this.scaleArg.provided(context) ? ((Float)this.scaleArg.get(context)).floatValue() : modelAsset.generateRandomScale();
            if (!this.bypassScaleLimitsFlag.provided(context)) {
                scale = MathUtil.clamp((float)scale, (float)modelAsset.getMinScale(), (float)modelAsset.getMaxScale());
            }
            Model model = Model.createScaledModel((ModelAsset)modelAsset, (float)scale);
            store.putComponent(ref, ModelComponent.getComponentType(), (Component)new ModelComponent(model));
            context.sendMessage(Message.translation((String)"server.commands.model.modelSetForPlayer").param("modelName", modelAsset.getId()));
        }

        private static class ModelSetOtherCommand
        extends CommandBase {
            @Nonnull
            private final RequiredArg<ModelAsset> modelAssetArg = this.withRequiredArg("model", "server.commands.model.set.model.desc", (ArgumentType)ArgTypes.MODEL_ASSET);
            @Nonnull
            private final RequiredArg<PlayerRef> playerArg = this.withRequiredArg("player", "server.commands.argtype.player.desc", (ArgumentType)ArgTypes.PLAYER_REF);
            @Nonnull
            private final OptionalArg<Float> scaleArg = this.withOptionalArg("scale", "server.commands.model.set.scale.desc", (ArgumentType)ArgTypes.FLOAT);
            @Nonnull
            private final FlagArg bypassScaleLimitsFlag = this.withFlagArg("bypassScaleLimits", "server.commands.model.set.bypassScaleLimits.desc");

            ModelSetOtherCommand() {
                super("server.commands.model.set.other.desc");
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
                    float scale;
                    Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
                    if (playerComponent == null) {
                        context.sendMessage(Message.translation((String)"server.commands.errors.playerNotInWorld"));
                        return;
                    }
                    ModelAsset modelAsset = (ModelAsset)this.modelAssetArg.get(context);
                    float f = scale = this.scaleArg.provided(context) ? ((Float)this.scaleArg.get(context)).floatValue() : modelAsset.generateRandomScale();
                    if (!this.bypassScaleLimitsFlag.provided(context)) {
                        scale = MathUtil.clamp((float)scale, (float)modelAsset.getMinScale(), (float)modelAsset.getMaxScale());
                    }
                    Model model = Model.createScaledModel((ModelAsset)modelAsset, (float)scale);
                    store.putComponent(ref, ModelComponent.getComponentType(), (Component)new ModelComponent(model));
                    context.sendMessage(Message.translation((String)"server.commands.model.modelSet").param("playerName", targetPlayerRef.getUsername()).param("modelName", modelAsset.getId()));
                });
            }
        }
    }

    static class ModelResetCommand
    extends AbstractPlayerCommand {
        @Nonnull
        private final OptionalArg<Float> scaleArg = this.withOptionalArg("scale", "server.commands.model.reset.scale.desc", (ArgumentType)ArgTypes.FLOAT);

        ModelResetCommand() {
            super("reset", "server.commands.model.reset.desc");
            this.addAliases(new String[]{"clear"});
            this.addUsageVariant((AbstractCommand)new ModelResetOtherCommand());
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            PlayerSkinComponent skinComponent = (PlayerSkinComponent)store.getComponent(ref, PlayerSkinComponent.getComponentType());
            if (skinComponent == null) {
                context.sendMessage(Message.translation((String)"server.commands.model.noAuthSkinForPlayer").param("model", "Player"));
                return;
            }
            PlayerSkinComponent playerSkinComponent = (PlayerSkinComponent)store.getComponent(ref, PlayerSkinComponent.getComponentType());
            assert (playerSkinComponent != null);
            CosmeticsModule cosmeticsModule = CosmeticsModule.get();
            if (this.scaleArg.provided(context)) {
                Float scale = (Float)this.scaleArg.get(context);
                Model newModel = cosmeticsModule.createModel(playerSkinComponent.getPlayerSkin(), scale.floatValue());
                store.putComponent(ref, ModelComponent.getComponentType(), (Component)new ModelComponent(newModel));
            } else {
                Model newModel = cosmeticsModule.createModel(playerSkinComponent.getPlayerSkin());
                store.putComponent(ref, ModelComponent.getComponentType(), (Component)new ModelComponent(newModel));
            }
            playerSkinComponent.setNetworkOutdated();
            context.sendMessage(Message.translation((String)"server.commands.model.modelResetForPlayer"));
        }

        private static class ModelResetOtherCommand
        extends CommandBase {
            @Nonnull
            private final RequiredArg<PlayerRef> playerArg = this.withRequiredArg("player", "server.commands.argtype.player.desc", (ArgumentType)ArgTypes.PLAYER_REF);
            @Nonnull
            private final OptionalArg<Float> scaleArg = this.withOptionalArg("scale", "server.commands.model.reset.scale.desc", (ArgumentType)ArgTypes.FLOAT);

            ModelResetOtherCommand() {
                super("server.commands.model.reset.other.desc");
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
                    PlayerSkinComponent skinComponent = (PlayerSkinComponent)store.getComponent(ref, PlayerSkinComponent.getComponentType());
                    if (skinComponent == null) {
                        context.sendMessage(Message.translation((String)"server.commands.model.noAuthSkin").param("name", targetPlayerRef.getUsername()).param("model", "Player"));
                        return;
                    }
                    PlayerSkinComponent playerSkinComponent = (PlayerSkinComponent)store.getComponent(ref, PlayerSkinComponent.getComponentType());
                    assert (playerSkinComponent != null);
                    CosmeticsModule cosmeticsModule = CosmeticsModule.get();
                    if (this.scaleArg.provided(context)) {
                        Float scale = (Float)this.scaleArg.get(context);
                        Model newModel = cosmeticsModule.createModel(playerSkinComponent.getPlayerSkin(), scale.floatValue());
                        store.putComponent(ref, ModelComponent.getComponentType(), (Component)new ModelComponent(newModel));
                    } else {
                        Model newModel = cosmeticsModule.createModel(playerSkinComponent.getPlayerSkin());
                        store.putComponent(ref, ModelComponent.getComponentType(), (Component)new ModelComponent(newModel));
                    }
                    playerSkinComponent.setNetworkOutdated();
                    context.sendMessage(Message.translation((String)"server.commands.model.modelReset").param("name", targetPlayerRef.getUsername()));
                });
            }
        }
    }
}

