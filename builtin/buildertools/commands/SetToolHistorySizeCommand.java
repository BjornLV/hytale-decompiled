/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.commands;

import com.hypixel.hytale.builtin.buildertools.BuilderToolsPlugin;
import com.hypixel.hytale.codec.validation.Validator;
import com.hypixel.hytale.codec.validation.validator.RangeValidator;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import javax.annotation.Nonnull;

public class SetToolHistorySizeCommand
extends CommandBase {
    @Nonnull
    private final RequiredArg<Integer> historyLengthArg = (RequiredArg)this.withRequiredArg("historyLength", "server.commands.settoolhistorysize.historyLength.desc", (ArgumentType)ArgTypes.INTEGER).addValidator((Validator)new RangeValidator((Comparable)Integer.valueOf(10), (Comparable)Integer.valueOf(250), true));

    public SetToolHistorySizeCommand() {
        super("setToolHistorySize", "server.commands.settoolhistorysize.desc");
        this.setPermissionGroup(GameMode.Creative);
    }

    protected void executeSync(@Nonnull CommandContext context) {
        BuilderToolsPlugin.get().setToolHistorySize((Integer)this.historyLengthArg.get(context));
        context.sendMessage(Message.translation((String)"server.commands.settoolhistorysize.set").param("size", ((Integer)this.historyLengthArg.get(context)).intValue()));
    }
}

