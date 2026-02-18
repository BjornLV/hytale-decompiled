/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.parkour;

import com.hypixel.hytale.builtin.parkour.commands.CheckpointAddCommand;
import com.hypixel.hytale.builtin.parkour.commands.CheckpointRemoveCommand;
import com.hypixel.hytale.builtin.parkour.commands.CheckpointResetCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class ParkourCommand
extends AbstractCommandCollection {
    public ParkourCommand() {
        super("checkpoint", "server.commands.checkpoint.desc");
        this.addSubCommand((AbstractCommand)new CheckpointAddCommand());
        this.addSubCommand((AbstractCommand)new CheckpointRemoveCommand());
        this.addSubCommand((AbstractCommand)new CheckpointResetCommand());
    }
}

