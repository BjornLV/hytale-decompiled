/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.blockspawner.command;

import com.hypixel.hytale.builtin.blockspawner.BlockSpawnerTable;
import com.hypixel.hytale.builtin.blockspawner.state.BlockSpawner;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.FlagArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.arguments.types.AssetArgumentType;
import com.hypixel.hytale.server.core.command.system.arguments.types.RelativeIntPosition;
import com.hypixel.hytale.server.core.command.system.arguments.types.SingleArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractWorldCommand;
import com.hypixel.hytale.server.core.command.system.exceptions.GeneralCommandException;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import javax.annotation.Nonnull;

public class BlockSpawnerSetCommand
extends AbstractWorldCommand {
    @Nonnull
    private static final Message MESSAGE_GENERAL_BLOCK_TARGET_NOT_IN_RANGE = Message.translation((String)"server.general.blockTargetNotInRange");
    @Nonnull
    private static final Message MESSAGE_COMMANDS_ERRORS_PROVIDE_POSITION = Message.translation((String)"server.commands.errors.providePosition");
    @Nonnull
    private static final Message MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD = Message.translation((String)"server.commands.errors.playerNotInWorld");
    @Nonnull
    private static final SingleArgumentType<BlockSpawnerTable> BLOCK_SPAWNER_ASSET_TYPE = new AssetArgumentType("server.commands.parsing.argtype.asset.blockspawnertable.name", BlockSpawnerTable.class, "server.commands.parsing.argtype.asset.blockspawnertable.usage");
    @Nonnull
    private final RequiredArg<BlockSpawnerTable> blockSpawnerIdArg = this.withRequiredArg("blockSpawnerId", "server.commands.blockspawner.set.blockSpawnerId.desc", (ArgumentType)BLOCK_SPAWNER_ASSET_TYPE);
    @Nonnull
    private final OptionalArg<RelativeIntPosition> positionArg = this.withOptionalArg("position", "server.commands.blockspawner.position.desc", ArgTypes.RELATIVE_BLOCK_POSITION);
    @Nonnull
    private final FlagArg ignoreChecksFlag = this.withFlagArg("ignoreChecks", "server.commands.blockspawner.arg.ignoreChecks");

    public BlockSpawnerSetCommand() {
        super("set", "server.commands.blockspawner.set.desc");
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull World world, @Nonnull Store<EntityStore> store) {
        String spawnerId;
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
        WorldChunk worldChunk = world.getChunk(ChunkUtil.indexChunkFromBlock((int)position.x, (int)position.z));
        if (worldChunk == null) {
            context.sendMessage(Message.translation((String)"server.general.containerNotFound").param("block", position.toString()));
            return;
        }
        Ref blockRef = worldChunk.getBlockComponentEntity(position.x, position.y, position.z);
        if (blockRef == null || !blockRef.isValid()) {
            context.sendMessage(Message.translation((String)"server.general.containerNotFound").param("block", position.toString()));
            return;
        }
        Store chunkStore = world.getChunkStore().getStore();
        BlockSpawner spawnerState = (BlockSpawner)chunkStore.getComponent(blockRef, BlockSpawner.getComponentType());
        if (spawnerState == null) {
            context.sendMessage(Message.translation((String)"server.general.containerNotFound").param("block", position.toString()));
            return;
        }
        if (((Boolean)this.ignoreChecksFlag.get(context)).booleanValue()) {
            String[] input = context.getInput(this.blockSpawnerIdArg);
            String string = spawnerId = input != null && input.length > 0 ? input[0] : null;
            if (spawnerId == null) {
                context.sendMessage(Message.translation((String)"errors.validation_failure").param("message", "blockSpawnerId is required when --ignoreChecks is set"));
                return;
            }
        } else {
            spawnerId = ((BlockSpawnerTable)this.blockSpawnerIdArg.get(context)).getId();
        }
        spawnerState.setBlockSpawnerId(spawnerId);
        worldChunk.markNeedsSaving();
        context.sendMessage(Message.translation((String)"server.commands.blockspawner.blockSpawnerSet").param("id", spawnerId));
    }
}

