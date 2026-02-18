/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.reputation.command;

import com.hypixel.hytale.builtin.adventure.reputation.command.ReputationAddCommand;
import com.hypixel.hytale.builtin.adventure.reputation.command.ReputationRankCommand;
import com.hypixel.hytale.builtin.adventure.reputation.command.ReputationSetCommand;
import com.hypixel.hytale.builtin.adventure.reputation.command.ReputationValueCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class ReputationCommand
extends AbstractCommandCollection {
    public ReputationCommand() {
        super("reputation", "server.commands.reputation.desc");
        this.addSubCommand((AbstractCommand)new ReputationAddCommand());
        this.addSubCommand((AbstractCommand)new ReputationSetCommand());
        this.addSubCommand((AbstractCommand)new ReputationRankCommand());
        this.addSubCommand((AbstractCommand)new ReputationValueCommand());
    }
}

