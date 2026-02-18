/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.prefabeditor.commands;

import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditCreateNewCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditExitCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditInfoCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditKillEntitiesCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditLoadCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditModifiedCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditSaveAsCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditSaveCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditSaveUICommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditSelectCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditTeleportCommand;
import com.hypixel.hytale.builtin.buildertools.prefabeditor.commands.PrefabEditUpdateBoxCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class PrefabEditCommand
extends AbstractCommandCollection {
    public PrefabEditCommand() {
        super("editprefab", "server.commands.editprefab.desc");
        this.addAliases(new String[]{"prefabedit", "pedit"});
        this.addSubCommand((AbstractCommand)new PrefabEditExitCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditLoadCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditCreateNewCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditSelectCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditSaveCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditSaveUICommand());
        this.addSubCommand((AbstractCommand)new PrefabEditKillEntitiesCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditSaveAsCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditUpdateBoxCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditInfoCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditTeleportCommand());
        this.addSubCommand((AbstractCommand)new PrefabEditModifiedCommand());
    }
}

