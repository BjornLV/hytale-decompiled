/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.ambience.commands;

import com.hypixel.hytale.builtin.ambience.commands.AmbienceClearCommand;
import com.hypixel.hytale.builtin.ambience.commands.AmbienceEmitterAddCommand;
import com.hypixel.hytale.builtin.ambience.commands.AmbienceSetMusicCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class AmbienceCommands
extends AbstractCommandCollection {
    public AmbienceCommands() {
        super("ambience", "server.commands.ambience.desc");
        this.addAliases(new String[]{"ambiance"});
        this.addAliases(new String[]{"ambient"});
        this.addSubCommand((AbstractCommand)new AmbienceEmitterCommands());
        this.addSubCommand((AbstractCommand)new AmbienceSetMusicCommand());
        this.addSubCommand((AbstractCommand)new AmbienceClearCommand());
    }

    public static class AmbienceEmitterCommands
    extends AbstractCommandCollection {
        public AmbienceEmitterCommands() {
            super("emitter", "server.commands.ambience.emitter.desc");
            this.addSubCommand((AbstractCommand)new AmbienceEmitterAddCommand());
        }
    }
}

