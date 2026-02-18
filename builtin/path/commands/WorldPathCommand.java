/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.path.commands;

import com.hypixel.hytale.builtin.path.commands.WorldPathBuilderCommand;
import com.hypixel.hytale.builtin.path.commands.WorldPathListCommand;
import com.hypixel.hytale.builtin.path.commands.WorldPathRemoveCommand;
import com.hypixel.hytale.builtin.path.commands.WorldPathSaveCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class WorldPathCommand
extends AbstractCommandCollection {
    public WorldPathCommand() {
        super("worldpath", "server.commands.worldpath.desc");
        this.addSubCommand((AbstractCommand)new WorldPathListCommand());
        this.addSubCommand((AbstractCommand)new WorldPathRemoveCommand());
        this.addSubCommand((AbstractCommand)new WorldPathSaveCommand());
        this.addSubCommand((AbstractCommand)new WorldPathBuilderCommand());
    }
}

