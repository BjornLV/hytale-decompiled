/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.npc.commands;

import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.FlagArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.arguments.types.EntityWrappedArg;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractWorldCommand;
import com.hypixel.hytale.server.core.entity.Frozen;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import com.hypixel.hytale.server.npc.components.StepComponent;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class NPCStepCommand
extends AbstractWorldCommand {
    @Nonnull
    private final FlagArg allArg = this.withFlagArg("all", "server.commands.npc.step.all");
    @Nonnull
    private final EntityWrappedArg entityArg = (EntityWrappedArg)this.withOptionalArg("entity", "server.commands.entity.entity.desc", ArgTypes.ENTITY_ID);
    @Nonnull
    private final OptionalArg<Float> dtArg = (OptionalArg)this.withOptionalArg("dt", "server.commands.npc.step.dt.desc", (ArgumentType)ArgTypes.FLOAT).addValidator(Validators.greaterThan((Comparable)Float.valueOf(0.0f)));

    public NPCStepCommand() {
        super("step", "server.commands.npc.step.desc");
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull World world, @Nonnull Store<EntityStore> store) {
        float dt;
        float f = dt = this.dtArg.provided(context) ? ((Float)this.dtArg.get(context)).floatValue() : 1.0f / (float)world.getTps();
        if (((Boolean)this.allArg.get(context)).booleanValue()) {
            store.forEachEntityParallel(NPCEntity.getComponentType(), (index, archetypeChunk, commandBuffer) -> {
                commandBuffer.ensureComponent(archetypeChunk.getReferenceTo(index), Frozen.getComponentType());
                commandBuffer.addComponent(archetypeChunk.getReferenceTo(index), StepComponent.getComponentType(), (Component)new StepComponent(dt));
            });
            return;
        }
        NPCEntity npc = this.getNPC(context, store);
        if (npc == null) {
            return;
        }
        Ref ref = npc.getReference();
        if (ref == null || !ref.isValid()) {
            return;
        }
        store.ensureComponent(ref, Frozen.getComponentType());
        store.addComponent(ref, StepComponent.getComponentType(), (Component)new StepComponent(dt));
    }

    @Nullable
    private NPCEntity getNPC(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store) {
        Ref ref;
        if (this.entityArg.provided(context)) {
            ref = this.entityArg.get(store, context);
        } else if (context.isPlayer()) {
            Ref playerRef = context.senderAsPlayerRef();
            if (playerRef == null || !playerRef.isValid()) {
                context.sendMessage(Message.translation((String)"server.commands.errors.playerOrArg").param("option", "entity"));
                return null;
            }
            ref = TargetUtil.getTargetEntity((Ref)playerRef, store);
            if (ref == null) {
                context.sendMessage(Message.translation((String)"server.commands.errors.no_entity_in_view").param("option", "entity"));
                return null;
            }
        } else {
            context.sendMessage(Message.translation((String)"server.commands.errors.playerOrArg").param("option", "entity"));
            return null;
        }
        NPCEntity npcComponent = (NPCEntity)store.getComponent(ref, NPCEntity.getComponentType());
        if (npcComponent == null) {
            UUIDComponent uuidComponent = (UUIDComponent)store.getComponent(ref, UUIDComponent.getComponentType());
            assert (uuidComponent != null);
            UUID uuid = uuidComponent.getUuid();
            context.sendMessage(Message.translation((String)"server.commands.errors.not_npc").param("uuid", uuid.toString()));
            return null;
        }
        return npcComponent;
    }
}

