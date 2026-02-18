/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.commands;

import com.hypixel.hytale.builtin.buildertools.BuilderToolsPlugin;
import com.hypixel.hytale.builtin.buildertools.PrototypePlayerBuilderToolSettings;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.Axis;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.arguments.types.EnumArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class RotateCommand
extends AbstractCommandCollection {
    public RotateCommand() {
        super("rotate", "server.commands.rotate.desc");
        this.setPermissionGroup(GameMode.Creative);
        this.addUsageVariant((AbstractCommand)new RotateArbitraryVariant());
        this.addUsageVariant((AbstractCommand)new RotateAxisVariant());
    }

    private static class RotateArbitraryVariant
    extends AbstractPlayerCommand {
        @Nonnull
        private final RequiredArg<Float> yawArg = this.withRequiredArg("yaw", "server.commands.rotate.yaw.desc", (ArgumentType)ArgTypes.FLOAT);
        @Nonnull
        private final RequiredArg<Float> pitchArg = this.withRequiredArg("pitch", "server.commands.rotate.pitch.desc", (ArgumentType)ArgTypes.FLOAT);
        @Nonnull
        private final RequiredArg<Float> rollArg = this.withRequiredArg("roll", "server.commands.rotate.roll.desc", (ArgumentType)ArgTypes.FLOAT);

        RotateArbitraryVariant() {
            super("server.commands.rotate.arbitrary.variant.desc");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            boolean isSimple90Degree;
            Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
            assert (playerComponent != null);
            if (!PrototypePlayerBuilderToolSettings.isOkayToDoCommandsOnSelection(ref, playerComponent, store)) {
                return;
            }
            float yaw = ((Float)this.yawArg.get(context)).floatValue();
            float pitch = ((Float)this.pitchArg.get(context)).floatValue();
            float roll = ((Float)this.rollArg.get(context)).floatValue();
            boolean bl = isSimple90Degree = yaw % 90.0f == 0.0f && pitch % 90.0f == 0.0f && roll % 90.0f == 0.0f;
            if (isSimple90Degree && pitch == 0.0f && roll == 0.0f) {
                BuilderToolsPlugin.addToQueue(playerComponent, playerRef, (r, s, componentAccessor) -> s.rotate((Ref<EntityStore>)r, Axis.Y, (int)yaw, (ComponentAccessor<EntityStore>)componentAccessor));
            } else {
                BuilderToolsPlugin.addToQueue(playerComponent, playerRef, (r, s, componentAccessor) -> s.rotateArbitrary((Ref<EntityStore>)r, yaw, pitch, roll, (ComponentAccessor<EntityStore>)componentAccessor));
            }
        }
    }

    private static class RotateAxisVariant
    extends AbstractPlayerCommand {
        @Nonnull
        private static final Message MESSAGE_BUILDER_TOOLS_ROTATE_ANGLE_USAGE = Message.translation((String)"server.builderTools.rotate.angleUsage");
        @Nonnull
        private final RequiredArg<Integer> angleArg = this.withRequiredArg("angle", "server.commands.rotate.angle.desc", (ArgumentType)ArgTypes.INTEGER);
        @Nonnull
        private final DefaultArg<Axis> axisArg = this.withDefaultArg("axis", "server.commands.rotate.axis.desc", (ArgumentType)new EnumArgumentType("server.commands.parsing.argtype.axis.name", Axis.class), Axis.Y, "Y");

        RotateAxisVariant() {
            super("server.commands.rotate.axis.variant.desc");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
            assert (playerComponent != null);
            if (!PrototypePlayerBuilderToolSettings.isOkayToDoCommandsOnSelection(ref, playerComponent, store)) {
                return;
            }
            int angle = (Integer)this.angleArg.get(context);
            Axis axis = (Axis)this.axisArg.get(context);
            if (angle % 90 != 0) {
                context.sendMessage(MESSAGE_BUILDER_TOOLS_ROTATE_ANGLE_USAGE);
                return;
            }
            BuilderToolsPlugin.addToQueue(playerComponent, playerRef, (r, s, componentAccessor) -> s.rotate((Ref<EntityStore>)r, axis, angle, (ComponentAccessor<EntityStore>)componentAccessor));
        }
    }
}

