/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.objectives.commands;

import com.hypixel.hytale.builtin.adventure.objectives.Objective;
import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.builtin.adventure.objectives.config.ObjectiveAsset;
import com.hypixel.hytale.builtin.adventure.objectives.config.ObjectiveLineAsset;
import com.hypixel.hytale.common.util.StringUtil;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.CommandUtil;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.HashSet;
import java.util.UUID;
import javax.annotation.Nonnull;

public class ObjectiveStartCommand
extends AbstractCommandCollection {
    public ObjectiveStartCommand() {
        super("start", "server.commands.objective.start");
        this.addSubCommand((AbstractCommand)new StartObjectiveCommand());
        this.addSubCommand((AbstractCommand)new StartObjectiveLineCommand());
    }

    public static class StartObjectiveCommand
    extends AbstractPlayerCommand {
        @Nonnull
        private final RequiredArg<String> objectiveArg = this.withRequiredArg("objectiveId", "server.commands.objective.start.objective.arg.objectiveId.desc", (ArgumentType)ArgTypes.STRING);

        public StartObjectiveCommand() {
            super("objective", "server.commands.objective.start.objective");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            String objectiveId = (String)this.objectiveArg.get(context);
            ObjectiveAsset asset = (ObjectiveAsset)ObjectiveAsset.getAssetMap().getAsset((Object)objectiveId);
            if (asset == null) {
                context.sendMessage(Message.translation((String)"server.commands.objective.objectiveNotFound").param("id", objectiveId));
                context.sendMessage(Message.translation((String)"server.general.failed.didYouMean").param("choices", StringUtil.sortByFuzzyDistance((String)objectiveId, ObjectiveAsset.getAssetMap().getAssetMap().keySet(), (int)CommandUtil.RECOMMEND_COUNT).toString()));
                return;
            }
            HashSet<UUID> playerSet = new HashSet<UUID>();
            playerSet.add(playerRef.getUuid());
            Objective objective = ObjectivePlugin.get().startObjective(objectiveId, playerSet, world.getWorldConfig().getUuid(), null, store);
            if (objective == null) {
                return;
            }
            objective.checkTaskSetCompletion(store);
        }
    }

    public static class StartObjectiveLineCommand
    extends AbstractPlayerCommand {
        @Nonnull
        private final RequiredArg<String> objectiveLineArg = this.withRequiredArg("objectiveLineId", "server.commands.objective.start.objectiveLine.arg.objectiveLineId.desc", (ArgumentType)ArgTypes.STRING);

        public StartObjectiveLineCommand() {
            super("line", "server.commands.objective.start.objectiveLine");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            String objectiveLineId = (String)this.objectiveLineArg.get(context);
            if (ObjectiveLineAsset.getAssetMap().getAsset((Object)objectiveLineId) == null) {
                context.sendMessage(Message.translation((String)"server.commands.objective.objectiveLineNotFound").param("id", objectiveLineId));
                context.sendMessage(Message.translation((String)"server.general.failed.didYouMean").param("choices", StringUtil.sortByFuzzyDistance((String)objectiveLineId, ObjectiveLineAsset.getAssetMap().getAssetMap().keySet(), (int)CommandUtil.RECOMMEND_COUNT).toString()));
                return;
            }
            HashSet<UUID> playerSet = new HashSet<UUID>();
            playerSet.add(playerRef.getUuid());
            ObjectivePlugin.get().startObjectiveLine(store, objectiveLineId, playerSet, world.getWorldConfig().getUuid(), null);
        }
    }
}

