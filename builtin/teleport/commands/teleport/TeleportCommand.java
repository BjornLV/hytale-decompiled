/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.teleport.commands.teleport;

import com.hypixel.hytale.builtin.teleport.commands.teleport.TeleportAllCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.TeleportBackCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.TeleportForwardCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.TeleportHistoryCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.TeleportHomeCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.TeleportTopCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.TeleportWorldCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.variant.TeleportOtherToPlayerCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.variant.TeleportPlayerToCoordinatesCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.variant.TeleportToCoordinatesCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.variant.TeleportToPlayerCommand;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class TeleportCommand
extends AbstractCommandCollection {
    public TeleportCommand() {
        super("tp", "server.commands.tp.desc");
        this.setPermissionGroup(GameMode.Creative);
        this.addAliases(new String[]{"teleport"});
        this.addUsageVariant((AbstractCommand)new TeleportToCoordinatesCommand());
        this.addUsageVariant((AbstractCommand)new TeleportPlayerToCoordinatesCommand());
        this.addUsageVariant((AbstractCommand)new TeleportToPlayerCommand());
        this.addUsageVariant((AbstractCommand)new TeleportOtherToPlayerCommand());
        this.addSubCommand((AbstractCommand)new TeleportAllCommand());
        this.addSubCommand((AbstractCommand)new TeleportHomeCommand());
        this.addSubCommand((AbstractCommand)new TeleportTopCommand());
        this.addSubCommand((AbstractCommand)new TeleportBackCommand());
        this.addSubCommand((AbstractCommand)new TeleportForwardCommand());
        this.addSubCommand((AbstractCommand)new TeleportHistoryCommand());
        this.addSubCommand((AbstractCommand)new TeleportWorldCommand());
    }
}

