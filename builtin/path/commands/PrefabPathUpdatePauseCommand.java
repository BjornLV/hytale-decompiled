/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.path.commands;

import com.hypixel.hytale.builtin.path.entities.PatrolPathMarkerEntity;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.arguments.types.EntityWrappedArg;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractWorldCommand;
import com.hypixel.hytale.server.core.command.system.exceptions.GeneralCommandException;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import javax.annotation.Nonnull;

public class PrefabPathUpdatePauseCommand
extends AbstractWorldCommand {
    @Nonnull
    private final EntityWrappedArg entityIdArg = (EntityWrappedArg)this.withOptionalArg("entityId", "server.commands.npcpath.update.pause.entityId.desc", ArgTypes.ENTITY_ID);
    @Nonnull
    private final RequiredArg<Double> pauseTimeArg = this.withRequiredArg("pauseTime", "server.commands.npcpath.update.pause.pauseTime.desc", (ArgumentType)ArgTypes.DOUBLE);

    public PrefabPathUpdatePauseCommand() {
        super("pause", "server.commands.npcpath.update.pause.desc");
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull World world, @Nonnull Store<EntityStore> store) {
        Ref ref;
        Double pauseTime = (Double)this.pauseTimeArg.get(context);
        if (this.entityIdArg.provided(context)) {
            ref = this.entityIdArg.get(store, context);
        } else {
            Ref playerRef = context.senderAsPlayerRef();
            if (playerRef == null) {
                throw new GeneralCommandException(Message.translation((String)"server.commands.errors.playerOrArg").param("option", "entity"));
            }
            if (!playerRef.isValid()) {
                throw new GeneralCommandException(Message.translation((String)"server.commands.errors.playerNotInWorld").param("option", "entity"));
            }
            Ref entityRef = TargetUtil.getTargetEntity((Ref)playerRef, store);
            if (entityRef == null) {
                throw new GeneralCommandException(Message.translation((String)"server.commands.errors.no_entity_in_view").param("option", "entity"));
            }
            ref = entityRef;
        }
        PatrolPathMarkerEntity patrolPathMarkerComponent = (PatrolPathMarkerEntity)store.getComponent(ref, PatrolPathMarkerEntity.getComponentType());
        if (patrolPathMarkerComponent == null) {
            context.sendMessage(Message.translation((String)"server.general.entityNotFound").param("id", ref.getIndex()));
            return;
        }
        patrolPathMarkerComponent.setPauseTime(pauseTime);
        TransformComponent transformComponent = (TransformComponent)store.getComponent(ref, TransformComponent.getComponentType());
        assert (transformComponent != null);
        transformComponent.markChunkDirty(store);
    }
}

