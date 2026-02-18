/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.spawning.commands;

import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractWorldCommand;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.spawning.commands.SpawnBeaconsCommand;
import com.hypixel.hytale.server.spawning.commands.SpawnMarkersCommand;
import com.hypixel.hytale.server.spawning.commands.SpawnPopulateCommand;
import com.hypixel.hytale.server.spawning.commands.SpawnStatsCommand;
import com.hypixel.hytale.server.spawning.commands.SpawnSuppressionCommand;
import javax.annotation.Nonnull;

public class SpawnCommand
extends AbstractCommandCollection {
    public SpawnCommand() {
        super("spawning", "server.commands.spawning.desc");
        this.addAliases(new String[]{"sp"});
        this.addSubCommand((AbstractCommand)new EnableCommand());
        this.addSubCommand((AbstractCommand)new DisableCommand());
        this.addSubCommand((AbstractCommand)new SpawnBeaconsCommand());
        this.addSubCommand((AbstractCommand)new SpawnMarkersCommand());
        this.addSubCommand((AbstractCommand)new SpawnPopulateCommand());
        this.addSubCommand((AbstractCommand)new SpawnStatsCommand());
        this.addSubCommand((AbstractCommand)new SpawnSuppressionCommand());
    }

    private static class EnableCommand
    extends AbstractWorldCommand {
        public EnableCommand() {
            super("enable", "server.commands.spawning.enable.desc");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull World world, @Nonnull Store<EntityStore> store) {
            WorldConfig worldConfig = world.getWorldConfig();
            worldConfig.setSpawningNPC(true);
            worldConfig.markChanged();
            context.sendMessage(Message.translation((String)"server.commands.spawning.enabled").param("worldName", world.getName()));
        }
    }

    private static class DisableCommand
    extends AbstractWorldCommand {
        public DisableCommand() {
            super("disable", "server.commands.spawning.disable.desc");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull World world, @Nonnull Store<EntityStore> store) {
            WorldConfig worldConfig = world.getWorldConfig();
            worldConfig.setSpawningNPC(false);
            worldConfig.markChanged();
            context.sendMessage(Message.translation((String)"server.commands.spawning.disabled").param("worldName", world.getName()));
        }
    }
}

