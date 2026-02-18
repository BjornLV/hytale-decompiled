/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.blockspawner.command;

import com.hypixel.hytale.builtin.blockspawner.state.BlockSpawner;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.RelativeIntPosition;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractWorldCommand;
import com.hypixel.hytale.server.core.command.system.exceptions.GeneralCommandException;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import javax.annotation.Nonnull;

public class BlockSpawnerGetCommand
extends AbstractWorldCommand {
    @Nonnull
    private static final Message MESSAGE_GENERAL_BLOCK_TARGET_NOT_IN_RANGE = Message.translation((String)"server.general.blockTargetNotInRange");
    @Nonnull
    private static final Message MESSAGE_COMMANDS_ERRORS_PROVIDE_POSITION = Message.translation((String)"server.commands.errors.providePosition");
    @Nonnull
    private static final Message MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD = Message.translation((String)"server.commands.errors.playerNotInWorld");
    @Nonnull
    private static final Message MESSAGE_COMMANDS_BLOCK_SPAWNER_NO_BLOCK_SPAWNER_SET = Message.translation((String)"server.commands.blockspawner.noBlockSpawnerSet");
    @Nonnull
    private final OptionalArg<RelativeIntPosition> positionArg = this.withOptionalArg("position", "server.commands.blockspawner.position.desc", ArgTypes.RELATIVE_BLOCK_POSITION);

    public BlockSpawnerGetCommand() {
        super("get", "server.commands.blockspawner.get.desc");
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull World world, @Nonnull Store<EntityStore> store) {
        Vector3i position;
        if (this.positionArg.provided(context)) {
            RelativeIntPosition relativePosition = (RelativeIntPosition)this.positionArg.get(context);
            position = relativePosition.getBlockPosition(context, store);
        } else if (context.isPlayer()) {
            Ref ref = context.senderAsPlayerRef();
            if (ref == null || !ref.isValid()) {
                throw new GeneralCommandException(MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD);
            }
            Vector3i targetBlock = TargetUtil.getTargetBlock((Ref)ref, (double)10.0, store);
            if (targetBlock == null) {
                throw new GeneralCommandException(MESSAGE_GENERAL_BLOCK_TARGET_NOT_IN_RANGE);
            }
            position = targetBlock;
        } else {
            throw new GeneralCommandException(MESSAGE_COMMANDS_ERRORS_PROVIDE_POSITION);
        }
        ChunkStore chunkStore = world.getChunkStore();
        long chunkIndex = ChunkUtil.indexChunkFromBlock((int)position.x, (int)position.z);
        Ref chunkRef = chunkStore.getChunkReference(chunkIndex);
        if (chunkRef == null || !chunkRef.isValid()) {
            context.sendMessage(Message.translation((String)"server.general.containerNotFound").param("block", position.toString()));
            return;
        }
        WorldChunk worldChunkComponent = (WorldChunk)chunkStore.getStore().getComponent(chunkRef, WorldChunk.getComponentType());
        assert (worldChunkComponent != null);
        Ref blockRef = worldChunkComponent.getBlockComponentEntity(position.x, position.y, position.z);
        if (blockRef == null || !blockRef.isValid()) {
            context.sendMessage(Message.translation((String)"server.general.containerNotFound").param("block", position.toString()));
            return;
        }
        BlockSpawner spawnerState = (BlockSpawner)chunkStore.getStore().getComponent(blockRef, BlockSpawner.getComponentType());
        if (spawnerState == null) {
            context.sendMessage(Message.translation((String)"server.general.containerNotFound").param("block", position.toString()));
            return;
        }
        if (spawnerState.getBlockSpawnerId() == null) {
            context.sendMessage(MESSAGE_COMMANDS_BLOCK_SPAWNER_NO_BLOCK_SPAWNER_SET);
        } else {
            context.sendMessage(Message.translation((String)"server.commands.blockspawner.currentBlockSpawner").param("id", spawnerState.getBlockSpawnerId()));
        }
    }
}

