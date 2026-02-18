/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.objectives.commands;

import com.hypixel.hytale.builtin.adventure.objectives.commands.ObjectiveCompleteCommand;
import com.hypixel.hytale.builtin.adventure.objectives.commands.ObjectiveHistoryCommand;
import com.hypixel.hytale.builtin.adventure.objectives.commands.ObjectiveLocationMarkerCommand;
import com.hypixel.hytale.builtin.adventure.objectives.commands.ObjectivePanelCommand;
import com.hypixel.hytale.builtin.adventure.objectives.commands.ObjectiveReachLocationMarkerCommand;
import com.hypixel.hytale.builtin.adventure.objectives.commands.ObjectiveStartCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class ObjectiveCommand
extends AbstractCommandCollection {
    public ObjectiveCommand() {
        super("objective", "server.commands.objective");
        this.addAliases(new String[]{"obj"});
        this.addSubCommand((AbstractCommand)new ObjectiveStartCommand());
        this.addSubCommand((AbstractCommand)new ObjectiveCompleteCommand());
        this.addSubCommand((AbstractCommand)new ObjectivePanelCommand());
        this.addSubCommand((AbstractCommand)new ObjectiveHistoryCommand());
        this.addSubCommand((AbstractCommand)new ObjectiveLocationMarkerCommand());
        this.addSubCommand((AbstractCommand)new ObjectiveReachLocationMarkerCommand());
    }
}

