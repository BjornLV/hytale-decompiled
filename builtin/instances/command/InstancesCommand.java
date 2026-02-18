/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.instances.command;

import com.hypixel.hytale.builtin.instances.command.InstanceEditCopyCommand;
import com.hypixel.hytale.builtin.instances.command.InstanceEditListCommand;
import com.hypixel.hytale.builtin.instances.command.InstanceEditLoadCommand;
import com.hypixel.hytale.builtin.instances.command.InstanceEditNewCommand;
import com.hypixel.hytale.builtin.instances.command.InstanceExitCommand;
import com.hypixel.hytale.builtin.instances.command.InstanceMigrateCommand;
import com.hypixel.hytale.builtin.instances.command.InstanceSpawnCommand;
import com.hypixel.hytale.builtin.instances.page.InstanceListPage;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class InstancesCommand
extends AbstractPlayerCommand {
    public InstancesCommand() {
        super("instances", "server.commands.instances.desc");
        this.addAliases(new String[]{"instance", "inst"});
        this.addSubCommand((AbstractCommand)new InstancesEditCommand());
        this.addSubCommand((AbstractCommand)new InstanceSpawnCommand());
        this.addSubCommand((AbstractCommand)new InstanceExitCommand());
        this.addSubCommand((AbstractCommand)new InstanceMigrateCommand());
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
        assert (playerComponent != null);
        playerComponent.getPageManager().openCustomPage(ref, store, (CustomUIPage)new InstanceListPage(playerRef));
    }

    public static class InstancesEditCommand
    extends AbstractCommandCollection {
        public InstancesEditCommand() {
            super("edit", "server.commands.instances.edit.desc");
            this.addAliases(new String[]{"modify"});
            this.addSubCommand((AbstractCommand)new InstanceEditNewCommand());
            this.addSubCommand((AbstractCommand)new InstanceEditCopyCommand());
            this.addSubCommand((AbstractCommand)new InstanceEditLoadCommand());
            this.addSubCommand((AbstractCommand)new InstanceEditListCommand());
        }
    }
}

