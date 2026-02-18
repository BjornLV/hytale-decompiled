/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.path.commands;

import com.hypixel.hytale.builtin.path.commands.PrefabPathAddCommand;
import com.hypixel.hytale.builtin.path.commands.PrefabPathEditCommand;
import com.hypixel.hytale.builtin.path.commands.PrefabPathListCommand;
import com.hypixel.hytale.builtin.path.commands.PrefabPathMergeCommand;
import com.hypixel.hytale.builtin.path.commands.PrefabPathNewCommand;
import com.hypixel.hytale.builtin.path.commands.PrefabPathNodesCommand;
import com.hypixel.hytale.builtin.path.commands.PrefabPathUpdateCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class PrefabPathCommand
extends AbstractCommandCollection {
    public PrefabPathCommand() {
        super("path", "server.commands.npcpath.desc");
        this.addSubCommand((AbstractCommand)new PrefabPathListCommand());
        this.addSubCommand((AbstractCommand)new PrefabPathNodesCommand());
        this.addSubCommand((AbstractCommand)new PrefabPathNewCommand());
        this.addSubCommand((AbstractCommand)new PrefabPathEditCommand());
        this.addSubCommand((AbstractCommand)new PrefabPathAddCommand());
        this.addSubCommand((AbstractCommand)new PrefabPathMergeCommand());
        this.addSubCommand((AbstractCommand)new PrefabPathUpdateCommand());
    }
}

