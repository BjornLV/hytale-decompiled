/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.commands;

import com.hypixel.hytale.builtin.buildertools.BuilderToolsPlugin;
import com.hypixel.hytale.common.util.StringUtil;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.environment.config.Environment;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.CommandUtil;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class EnvironmentCommand
extends AbstractPlayerCommand {
    @Nonnull
    private final RequiredArg<String> environmentArg = this.withRequiredArg("environment", "server.commands.environment.environment.desc", (ArgumentType)ArgTypes.STRING);

    public EnvironmentCommand() {
        super("environment", "server.commands.environment.desc");
        this.setPermissionGroup(GameMode.Creative);
        this.addAliases(new String[]{"setenv", "setenvironment"});
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
        assert (playerComponent != null);
        String envName = (String)this.environmentArg.get(context);
        Environment environment = (Environment)Environment.getAssetMap().getAsset((Object)envName);
        if (environment == null) {
            context.sendMessage(Message.translation((String)"server.builderTools.environment.envNotFound").param("name", envName));
            context.sendMessage(Message.translation((String)"server.general.failed.didYouMean").param("choices", StringUtil.sortByFuzzyDistance((String)envName, Environment.getAssetMap().getAssetMap().keySet(), (int)CommandUtil.RECOMMEND_COUNT).toString()));
            return;
        }
        String key = environment.getId();
        int index = Environment.getAssetMap().getIndex((Object)key);
        if (index == Integer.MIN_VALUE) {
            throw new IllegalArgumentException("Unknown key! " + key);
        }
        BuilderToolsPlugin.addToQueue(playerComponent, playerRef, (r, s, componentAccessor) -> s.environment((Ref<EntityStore>)r, index, (ComponentAccessor<EntityStore>)componentAccessor));
    }
}

