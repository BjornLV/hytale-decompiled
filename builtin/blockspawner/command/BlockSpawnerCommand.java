/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.blockspawner.command;

import com.hypixel.hytale.builtin.blockspawner.command.BlockSpawnerGetCommand;
import com.hypixel.hytale.builtin.blockspawner.command.BlockSpawnerSetCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class BlockSpawnerCommand
extends AbstractCommandCollection {
    public BlockSpawnerCommand() {
        super("blockspawner", "server.commands.blockspawner.desc");
        this.addSubCommand((AbstractCommand)new BlockSpawnerSetCommand());
        this.addSubCommand((AbstractCommand)new BlockSpawnerGetCommand());
    }
}

