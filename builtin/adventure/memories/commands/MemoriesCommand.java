/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.memories.commands;

import com.hypixel.hytale.builtin.adventure.memories.commands.MemoriesCapacityCommand;
import com.hypixel.hytale.builtin.adventure.memories.commands.MemoriesClearCommand;
import com.hypixel.hytale.builtin.adventure.memories.commands.MemoriesLevelCommand;
import com.hypixel.hytale.builtin.adventure.memories.commands.MemoriesSetCountCommand;
import com.hypixel.hytale.builtin.adventure.memories.commands.MemoriesUnlockCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class MemoriesCommand
extends AbstractCommandCollection {
    public MemoriesCommand() {
        super("memories", "server.commands.memories.desc");
        this.addSubCommand((AbstractCommand)new MemoriesClearCommand());
        this.addSubCommand((AbstractCommand)new MemoriesCapacityCommand());
        this.addSubCommand((AbstractCommand)new MemoriesLevelCommand());
        this.addSubCommand((AbstractCommand)new MemoriesUnlockCommand());
        this.addSubCommand((AbstractCommand)new MemoriesSetCountCommand());
    }
}

