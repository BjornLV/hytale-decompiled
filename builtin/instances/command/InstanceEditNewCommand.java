/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.instances.command;

import com.hypixel.hytale.assetstore.AssetPack;
import com.hypixel.hytale.common.util.PathUtil;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.AssetModule;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;

public class InstanceEditNewCommand
extends AbstractAsyncCommand {
    @Nonnull
    private static final Message MESSAGE_SERVER_COMMANDS_INSTANCES_EDIT_ASSETS_IMMUTABLE = Message.translation((String)"server.commands.instances.edit.assetsImmutable");
    @Nonnull
    private final RequiredArg<String> instanceNameArg = this.withRequiredArg("instanceName", "server.commands.instances.edit.arg.name", (ArgumentType)ArgTypes.STRING);
    @Nonnull
    private final OptionalArg<String> packName = this.withOptionalArg("pack", "server.commands.instances.edit.arg.packName", (ArgumentType)ArgTypes.STRING);

    public InstanceEditNewCommand() {
        super("new", "server.commands.instances.edit.new.desc");
    }

    @Nonnull
    public CompletableFuture<Void> executeAsync(@Nonnull CommandContext context) {
        Path path;
        AssetPack pack;
        if (AssetModule.get().getBaseAssetPack().isImmutable()) {
            context.sendMessage(MESSAGE_SERVER_COMMANDS_INSTANCES_EDIT_ASSETS_IMMUTABLE);
            return CompletableFuture.completedFuture(null);
        }
        String packId = (String)this.packName.get(context);
        if (packId != null) {
            pack = AssetModule.get().getAssetPack(packId);
            if (pack == null) {
                throw new IllegalArgumentException("Unknown asset pack: " + packId);
            }
        } else {
            pack = AssetModule.get().getBaseAssetPack();
        }
        if ((path = PathUtil.resolveName((Path)pack.getRoot().resolve("Server").resolve("Instances"), (String)((String)this.instanceNameArg.get(context)))) == null) {
            context.sendMessage(Message.translation((String)"server.commands.instances.edit.new.invalidPath"));
            return CompletableFuture.completedFuture(null);
        }
        try {
            Files.createDirectories(path, new FileAttribute[0]);
        }
        catch (IOException e) {
            context.sendMessage(Message.translation((String)"server.commands.instances.createDirectory.failed").param("errormsg", e.getMessage()));
            return CompletableFuture.completedFuture(null);
        }
        return WorldConfig.save((Path)path.resolve("instance.bson"), (WorldConfig)new WorldConfig()).thenRun(() -> context.sendMessage(Message.translation((String)"server.commands.instances.createdInstanceAssetConfig").param("name", path.getFileName().toString())));
    }
}

