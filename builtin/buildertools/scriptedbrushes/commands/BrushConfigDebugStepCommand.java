/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.scriptedbrushes.commands;

import com.hypixel.hytale.builtin.buildertools.PrototypePlayerBuilderToolSettings;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.BrushConfig;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.BrushConfigCommandExecutor;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.operations.system.BrushOperationSetting;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.operations.system.SequenceBrushOperation;
import com.hypixel.hytale.builtin.buildertools.tooloperations.ToolOperation;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.message.MessageFormat;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.Map;
import javax.annotation.Nonnull;

public class BrushConfigDebugStepCommand
extends AbstractPlayerCommand {
    private final DefaultArg<Integer> numStepsArg = (DefaultArg)this.withDefaultArg("steps", "server.commands.scriptedbrushes.step.steps.desc", (ArgumentType)ArgTypes.INTEGER, 1, "server.commands.scriptedbrushes.step.steps.default").addValidator(Validators.range((Comparable)Integer.valueOf(1), (Comparable)Integer.valueOf(100)));

    public BrushConfigDebugStepCommand() {
        super("step", "server.commands.scriptedbrushes.step.desc");
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        UUIDComponent uuidComponent = (UUIDComponent)store.getComponent(ref, UUIDComponent.getComponentType());
        assert (uuidComponent != null);
        int numSteps = (Integer)this.numStepsArg.get(context);
        PrototypePlayerBuilderToolSettings prototypeSettings = ToolOperation.getOrCreatePrototypeSettings(uuidComponent.getUuid());
        BrushConfig brushConfig = prototypeSettings.getBrushConfig();
        BrushConfigCommandExecutor brushConfigCommandExecutor = prototypeSettings.getBrushConfigCommandExecutor();
        if (!brushConfig.isCurrentlyExecuting()) {
            playerRef.sendMessage(Message.translation((String)"server.commands.brushConfig.debug.notStarted"));
            return;
        }
        int indexAtStart = brushConfigCommandExecutor.getCurrentOperationIndex();
        int indexAtEnd = 0;
        BrushConfig.BCExecutionStatus status = null;
        for (int i = 0; i < numSteps; ++i) {
            indexAtEnd = brushConfigCommandExecutor.getCurrentOperationIndex();
            status = brushConfigCommandExecutor.step(ref, true, (ComponentAccessor<EntityStore>)store);
            if (!status.equals((Object)BrushConfig.BCExecutionStatus.Continue)) break;
        }
        if (status == BrushConfig.BCExecutionStatus.Complete) {
            playerRef.sendMessage(Message.translation((String)"server.commands.brushConfig.debug.finished"));
        }
        Message header = Message.translation((String)"server.commands.brushConfig.debug.executed");
        ObjectArrayList values = new ObjectArrayList();
        for (int i = indexAtStart; i <= indexAtEnd; ++i) {
            SequenceBrushOperation brushOperation = brushConfigCommandExecutor.getSequentialOperations().get(i);
            values.add(Message.translation((String)"server.commands.brushConfig.list.sequentialOperation").param("index", i).param("name", brushOperation.getName()));
            for (Map.Entry<String, BrushOperationSetting<?>> entry : brushOperation.getRegisteredOperationSettings().entrySet()) {
                values.add(Message.translation((String)"server.commands.brushConfig.list.setting").param("name", entry.getKey()).param("value", entry.getValue().getValueString()));
            }
        }
        playerRef.sendMessage(MessageFormat.list((Message)header, (Collection)values));
    }
}

