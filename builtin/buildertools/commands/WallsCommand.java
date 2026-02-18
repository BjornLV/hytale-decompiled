/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.commands;

import com.hypixel.hytale.builtin.buildertools.BuilderToolsPlugin;
import com.hypixel.hytale.builtin.buildertools.PrototypePlayerBuilderToolSettings;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.FlagArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.prefab.selection.mask.BlockPattern;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class WallsCommand
extends AbstractPlayerCommand {
    @Nonnull
    private final RequiredArg<BlockPattern> patternArg = this.withRequiredArg("pattern", "server.commands.walls.blockType.desc", ArgTypes.BLOCK_PATTERN);
    @Nonnull
    private final DefaultArg<Integer> thicknessArg = (DefaultArg)this.withDefaultArg("thickness", "server.commands.walls.thickness.desc", (ArgumentType)ArgTypes.INTEGER, 1, "Thickness of one").addValidator(Validators.range((Comparable)Integer.valueOf(1), (Comparable)Integer.valueOf(128)));
    @Nonnull
    private final FlagArg floorArg = (FlagArg)this.withFlagArg("floor", "server.commands.walls.floor.desc").addAliases(new String[]{"bottom"});
    @Nonnull
    private final FlagArg roofArg = (FlagArg)this.withFlagArg("roof", "server.commands.walls.roof.desc").addAliases(new String[]{"ceiling", "top"});
    @Nonnull
    private final FlagArg perimeterArg = (FlagArg)this.withFlagArg("perimeter", "server.commands.walls.perimeter.desc").addAliases(new String[]{"all"});

    public WallsCommand() {
        super("wall", "server.commands.walls.desc");
        this.setPermissionGroup(GameMode.Creative);
        this.addAliases(new String[]{"walls", "side", "sides"});
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
        assert (playerComponent != null);
        if (!PrototypePlayerBuilderToolSettings.isOkayToDoCommandsOnSelection(ref, playerComponent, store)) {
            return;
        }
        BlockPattern pattern = (BlockPattern)this.patternArg.get(context);
        if (pattern == null || pattern.isEmpty()) {
            context.sendMessage(Message.translation((String)"server.builderTools.invalidBlockType").param("name", "").param("key", ""));
            return;
        }
        Boolean floor = (Boolean)this.floorArg.get(context);
        Boolean roof = (Boolean)this.roofArg.get(context);
        Boolean perimeter = (Boolean)this.perimeterArg.get(context);
        BuilderToolsPlugin.addToQueue(playerComponent, playerRef, (r, s, componentAccessor) -> s.walls((Ref<EntityStore>)r, pattern, (int)((Integer)this.thicknessArg.get(context)), roof != false || perimeter != false, floor != false || perimeter != false, (ComponentAccessor<EntityStore>)componentAccessor));
    }
}

