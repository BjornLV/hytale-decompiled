/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.teleport.commands.teleport;

import com.hypixel.hytale.builtin.teleport.components.TeleportHistory;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.permissions.HytalePermissions;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class TeleportForwardCommand
extends AbstractPlayerCommand {
    @Nonnull
    private final OptionalArg<Integer> countArg = this.withOptionalArg("count", "server.commands.teleport.forward.count.desc", (ArgumentType)ArgTypes.INTEGER);

    public TeleportForwardCommand() {
        super("forward", "server.commands.teleport.next.desc");
        this.requirePermission(HytalePermissions.fromCommand((String)"teleport.forward"));
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        int counter = this.countArg.provided(context) ? (Integer)this.countArg.get(context) : 1;
        TeleportHistory history = (TeleportHistory)store.ensureAndGetComponent(ref, TeleportHistory.getComponentType());
        history.forward(ref, counter);
    }
}

