/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.teleport.commands.warp;

import com.hypixel.hytale.builtin.teleport.TeleportPlugin;
import com.hypixel.hytale.builtin.teleport.Warp;
import com.hypixel.hytale.builtin.teleport.commands.warp.WarpGoCommand;
import com.hypixel.hytale.builtin.teleport.commands.warp.WarpGoVariantCommand;
import com.hypixel.hytale.builtin.teleport.commands.warp.WarpListCommand;
import com.hypixel.hytale.builtin.teleport.commands.warp.WarpReloadCommand;
import com.hypixel.hytale.builtin.teleport.commands.warp.WarpRemoveCommand;
import com.hypixel.hytale.builtin.teleport.commands.warp.WarpSetCommand;
import com.hypixel.hytale.builtin.teleport.components.TeleportHistory;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class WarpCommand
extends AbstractCommandCollection {
    @Nonnull
    private static final Message MESSAGE_COMMANDS_TELEPORT_WARP_NOT_LOADED = Message.translation((String)"server.commands.teleport.warp.notLoaded");

    public WarpCommand() {
        super("warp", "server.commands.warp.desc");
        this.addUsageVariant((AbstractCommand)new WarpGoVariantCommand());
        this.addSubCommand((AbstractCommand)new WarpGoCommand());
        this.addSubCommand((AbstractCommand)new WarpSetCommand());
        this.addSubCommand((AbstractCommand)new WarpListCommand());
        this.addSubCommand((AbstractCommand)new WarpRemoveCommand());
        this.addSubCommand((AbstractCommand)new WarpReloadCommand());
    }

    static void tryGo(@Nonnull CommandContext context, @Nonnull String warp, @Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store) {
        if (!TeleportPlugin.get().isWarpsLoaded()) {
            context.sendMessage(MESSAGE_COMMANDS_TELEPORT_WARP_NOT_LOADED);
            return;
        }
        Warp targetWarp = TeleportPlugin.get().getWarps().get(warp.toLowerCase());
        if (targetWarp == null) {
            context.sendMessage(Message.translation((String)"server.commands.teleport.warp.unknownWarp").param("name", warp));
            return;
        }
        String worldName = targetWarp.getWorld();
        World world = Universe.get().getWorld(worldName);
        Teleport teleportComponent = targetWarp.toTeleport();
        if (world == null || teleportComponent == null) {
            context.sendMessage(Message.translation((String)"server.commands.teleport.warp.worldNameForWarpNotFound").param("worldName", worldName).param("warp", warp));
            return;
        }
        TransformComponent transformComponent = (TransformComponent)store.getComponent(ref, TransformComponent.getComponentType());
        assert (transformComponent != null);
        HeadRotation headRotationComponent = (HeadRotation)store.getComponent(ref, HeadRotation.getComponentType());
        assert (headRotationComponent != null);
        Vector3d playerPosition = transformComponent.getPosition();
        Vector3f playerHeadRotation = headRotationComponent.getRotation();
        ((TeleportHistory)store.ensureAndGetComponent(ref, TeleportHistory.getComponentType())).append(world, playerPosition.clone(), playerHeadRotation.clone(), "Warp '" + warp + "'");
        store.addComponent(ref, Teleport.getComponentType(), (Component)teleportComponent);
        context.sendMessage(Message.translation((String)"server.commands.teleport.warp.warpedTo").param("name", warp));
    }
}

