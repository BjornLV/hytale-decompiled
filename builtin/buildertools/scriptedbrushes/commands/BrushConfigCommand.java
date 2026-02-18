/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.scriptedbrushes.commands;

import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.commands.BrushConfigClearCommand;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.commands.BrushConfigDebugStepCommand;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.commands.BrushConfigExitCommand;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.commands.BrushConfigListCommand;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.commands.BrushConfigLoadCommand;
import com.hypixel.hytale.builtin.buildertools.tooloperations.ToolOperation;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class BrushConfigCommand
extends AbstractCommandCollection {
    public BrushConfigCommand() {
        super("scriptedbrushes", "server.commands.scriptedbrushes.desc");
        this.addAliases(new String[]{"scriptbrush", "scriptedbrush", "sb"});
        this.requirePermission("hytale.editor.brush.config");
        this.addSubCommand((AbstractCommand)new BrushConfigClearCommand());
        this.addSubCommand((AbstractCommand)new BrushConfigListCommand());
        this.addSubCommand((AbstractCommand)new BrushConfigDebugStepCommand());
        this.addSubCommand((AbstractCommand)new BrushConfigExitCommand());
        this.addSubCommand((AbstractCommand)new BrushConfigLoadCommand());
        this.addSubCommand((AbstractCommand)new AbstractPlayerCommand(this, "info", "server.commands.scriptedbrushes.info.desc"){

            protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
                String infoString = ToolOperation.getOrCreatePrototypeSettings(playerRef.getUuid()).getBrushConfig().getInfo();
                context.sendMessage(Message.raw((String)infoString));
            }
        });
    }
}

