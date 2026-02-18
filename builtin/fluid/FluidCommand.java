/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.fluid;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.fluid.Fluid;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.arguments.types.AssetArgumentType;
import com.hypixel.hytale.server.core.command.system.arguments.types.RelativeIntPosition;
import com.hypixel.hytale.server.core.command.system.arguments.types.SingleArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.ChunkSection;
import com.hypixel.hytale.server.core.universe.world.chunk.section.FluidSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import java.util.concurrent.Executor;
import javax.annotation.Nonnull;

public class FluidCommand
extends AbstractCommandCollection {
    @Nonnull
    private static final SingleArgumentType<Fluid> FLUID_ARG = new AssetArgumentType("Fluid", Fluid.class, "server.commands.fluid.fluidArgType.desc");

    public FluidCommand() {
        super("fluid", "server.commands.fluid.desc");
        this.addSubCommand((AbstractCommand)new SetCommand());
        this.addSubCommand((AbstractCommand)new GetCommand());
        this.addSubCommand((AbstractCommand)new SetRadiusCommand());
    }

    public static class SetCommand
    extends AbstractPlayerCommand {
        @Nonnull
        private static final Message MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_LOOKING_AT_BLOCK = Message.translation((String)"server.commands.errors.playerNotLookingAtBlock");
        @Nonnull
        private static final Message MESSAGE_COMMANDS_SET_UNKNOWN_FLUID = Message.translation((String)"server.commands.set.unknownFluid");
        @Nonnull
        private static final Message MESSAGE_COMMANDS_NO_SECTION_COMPONENT = Message.translation((String)"server.commands.noSectionComponent");
        @Nonnull
        private final RequiredArg<Fluid> fluid = this.withRequiredArg("fluid", "server.commands.fluid.set.fluid.desc", (ArgumentType)FLUID_ARG);
        @Nonnull
        private final RequiredArg<Integer> level = this.withRequiredArg("level", "server.commands.fluid.set.level.desc", (ArgumentType)ArgTypes.INTEGER);
        @Nonnull
        private final OptionalArg<RelativeIntPosition> targetOffset = this.withOptionalArg("offset", "server.commands.fluid.set.offset.desc", ArgTypes.RELATIVE_BLOCK_POSITION);

        public SetCommand() {
            super("set", "server.commands.fluid.set.desc");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            RelativeIntPosition offset = (RelativeIntPosition)this.targetOffset.get(context);
            Vector3i blockTarget = TargetUtil.getTargetBlock(ref, (double)8.0, store);
            if (blockTarget == null) {
                playerRef.sendMessage(MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_LOOKING_AT_BLOCK);
                return;
            }
            ChunkStore chunkStore = world.getChunkStore();
            Vector3i pos = offset == null ? blockTarget : offset.getBlockPosition(blockTarget.toVector3d(), chunkStore);
            Fluid fluid = (Fluid)this.fluid.get(context);
            if (fluid == null) {
                playerRef.sendMessage(MESSAGE_COMMANDS_SET_UNKNOWN_FLUID);
                return;
            }
            Integer level = (Integer)this.level.get(context);
            if (level > fluid.getMaxFluidLevel()) {
                level = fluid.getMaxFluidLevel();
                playerRef.sendMessage(Message.translation((String)"server.commands.set.maxFluidLevelClamped").param("level", fluid.getMaxFluidLevel()));
            }
            Integer finalLevel = level;
            chunkStore.getChunkSectionReferenceAsync(ChunkUtil.chunkCoordinate((int)pos.x), ChunkUtil.chunkCoordinate((int)pos.y), ChunkUtil.chunkCoordinate((int)pos.z)).thenAcceptAsync(section -> {
                Store sectionStore = section.getStore();
                FluidSection fluidSection = (FluidSection)sectionStore.getComponent(section, FluidSection.getComponentType());
                if (fluidSection == null) {
                    playerRef.sendMessage(MESSAGE_COMMANDS_NO_SECTION_COMPONENT);
                    return;
                }
                int index = ChunkUtil.indexBlock((int)pos.x, (int)pos.y, (int)pos.z);
                fluidSection.setFluid(index, fluid, finalLevel.byteValue());
                playerRef.sendMessage(Message.translation((String)"server.commands.set.success").param("x", pos.x).param("y", pos.y).param("z", pos.z).param("id", fluid.getId()).param("level", finalLevel.intValue()));
                ChunkSection chunkSection = (ChunkSection)sectionStore.getComponent(section, ChunkSection.getComponentType());
                WorldChunk worldChunk = (WorldChunk)sectionStore.getComponent(chunkSection.getChunkColumnReference(), WorldChunk.getComponentType());
                worldChunk.markNeedsSaving();
                worldChunk.setTicking(pos.x, pos.y, pos.z, true);
            }, (Executor)world);
        }
    }

    public static class GetCommand
    extends AbstractPlayerCommand {
        @Nonnull
        private static final Message MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_LOOKING_AT_BLOCK = Message.translation((String)"server.commands.errors.playerNotLookingAtBlock");
        @Nonnull
        private static final Message MESSAGE_COMMANDS_NO_SECTION_COMPONENT = Message.translation((String)"server.commands.noSectionComponent");
        @Nonnull
        private final OptionalArg<RelativeIntPosition> targetOffset = this.withOptionalArg("offset", "server.commands.fluid.get.offset.desc", ArgTypes.RELATIVE_BLOCK_POSITION);

        public GetCommand() {
            super("get", "server.commands.fluid.get.desc");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            RelativeIntPosition offset = (RelativeIntPosition)this.targetOffset.get(context);
            Vector3i blockTarget = TargetUtil.getTargetBlock(ref, (double)8.0, store);
            if (blockTarget == null) {
                playerRef.sendMessage(MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_LOOKING_AT_BLOCK);
                return;
            }
            ChunkStore chunkStore = world.getChunkStore();
            Vector3i pos = offset == null ? blockTarget : offset.getBlockPosition(blockTarget.toVector3d(), chunkStore);
            chunkStore.getChunkSectionReferenceAsync(ChunkUtil.chunkCoordinate((int)pos.x), ChunkUtil.chunkCoordinate((int)pos.y), ChunkUtil.chunkCoordinate((int)pos.z)).thenAcceptAsync(section -> {
                Store sectionStore = section.getStore();
                FluidSection fluidSection = (FluidSection)sectionStore.getComponent(section, FluidSection.getComponentType());
                if (fluidSection == null) {
                    playerRef.sendMessage(MESSAGE_COMMANDS_NO_SECTION_COMPONENT);
                    return;
                }
                int index = ChunkUtil.indexBlock((int)pos.x, (int)pos.y, (int)pos.z);
                Fluid fluid = fluidSection.getFluid(index);
                byte level = fluidSection.getFluidLevel(index);
                playerRef.sendMessage(Message.translation((String)"server.commands.get.success").param("x", pos.x).param("y", pos.y).param("z", pos.z).param("id", fluid.getId()).param("level", (int)level));
            }, (Executor)world);
        }
    }

    public static class SetRadiusCommand
    extends AbstractPlayerCommand {
        @Nonnull
        private static final Message MESSAGE_COMMANDS_SET_UNKNOWN_FLUID = Message.translation((String)"server.commands.set.unknownFluid");
        @Nonnull
        private static final Message MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_LOOKING_AT_BLOCK = Message.translation((String)"server.commands.errors.playerNotLookingAtBlock");
        @Nonnull
        private final RequiredArg<Integer> radius = this.withRequiredArg("radius", "server.commands.fluid.setradius.radius.desc", (ArgumentType)ArgTypes.INTEGER);
        @Nonnull
        private final RequiredArg<Fluid> fluid = this.withRequiredArg("fluid", "server.commands.fluid.setradius.fluid.desc", (ArgumentType)FLUID_ARG);
        @Nonnull
        private final RequiredArg<Integer> level = this.withRequiredArg("level", "server.commands.fluid.setradius.level.desc", (ArgumentType)ArgTypes.INTEGER);
        @Nonnull
        private final OptionalArg<RelativeIntPosition> targetOffset = this.withOptionalArg("offset", "server.commands.fluid.setradius.offset.desc", ArgTypes.RELATIVE_BLOCK_POSITION);

        public SetRadiusCommand() {
            super("setradius", "server.commands.fluid.setradius.desc");
        }

        protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
            RelativeIntPosition offset = (RelativeIntPosition)this.targetOffset.get(context);
            Vector3i blockTarget = TargetUtil.getTargetBlock(ref, (double)8.0, store);
            if (blockTarget == null) {
                playerRef.sendMessage(MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_LOOKING_AT_BLOCK);
                return;
            }
            ChunkStore chunkStore = world.getChunkStore();
            Vector3i pos = offset == null ? blockTarget : offset.getBlockPosition(blockTarget.toVector3d(), chunkStore);
            Fluid fluid = (Fluid)this.fluid.get(context);
            if (fluid == null) {
                playerRef.sendMessage(MESSAGE_COMMANDS_SET_UNKNOWN_FLUID);
                return;
            }
            Integer level = (Integer)this.level.get(context);
            if (level > fluid.getMaxFluidLevel()) {
                level = fluid.getMaxFluidLevel();
                playerRef.sendMessage(Message.translation((String)"server.commands.set.maxFluidLevelClamped").param("level", fluid.getMaxFluidLevel()));
            }
            Integer radius = (Integer)this.radius.get(context);
            int minX = pos.x - radius;
            int maxX = pos.x + radius;
            int minY = pos.y - radius;
            int maxY = pos.y + radius;
            int minZ = pos.z - radius;
            int maxZ = pos.z + radius;
            int minCX = ChunkUtil.chunkCoordinate((int)minX);
            int maxCX = ChunkUtil.chunkCoordinate((int)maxX);
            int minCY = ChunkUtil.chunkCoordinate((int)minY);
            int maxCY = ChunkUtil.chunkCoordinate((int)maxY);
            int minCZ = ChunkUtil.chunkCoordinate((int)minZ);
            int maxCZ = ChunkUtil.chunkCoordinate((int)maxZ);
            byte levelByteValue = level.byteValue();
            for (int cx = minCX; cx <= maxCX; ++cx) {
                for (int cz = minCZ; cz <= maxCZ; ++cz) {
                    int minBlockX = ChunkUtil.minBlock((int)cx);
                    int minBlockZ = ChunkUtil.minBlock((int)cz);
                    int relMinX = MathUtil.clamp((int)(minX - minBlockX), (int)0, (int)32);
                    int relMaxX = MathUtil.clamp((int)(maxX - minBlockX), (int)0, (int)32);
                    int relMinZ = MathUtil.clamp((int)(minZ - minBlockZ), (int)0, (int)32);
                    int relMaxZ = MathUtil.clamp((int)(maxZ - minBlockZ), (int)0, (int)32);
                    for (int cy = minCY; cy <= maxCY; ++cy) {
                        chunkStore.getChunkSectionReferenceAsync(cx, cy, cz).thenAcceptAsync(section -> {
                            Store sectionStore = section.getStore();
                            FluidSection fluidSectionComponent = (FluidSection)sectionStore.getComponent(section, FluidSection.getComponentType());
                            if (fluidSectionComponent == null) {
                                return;
                            }
                            ChunkSection chunkSectionComponent = (ChunkSection)sectionStore.getComponent(section, ChunkSection.getComponentType());
                            if (chunkSectionComponent == null) {
                                return;
                            }
                            WorldChunk worldChunkComponent = (WorldChunk)sectionStore.getComponent(chunkSectionComponent.getChunkColumnReference(), WorldChunk.getComponentType());
                            if (worldChunkComponent == null) {
                                return;
                            }
                            int relMinY = MathUtil.clamp((int)(minY - ChunkUtil.minBlock((int)fluidSectionComponent.getY())), (int)0, (int)32);
                            int relMaxY = MathUtil.clamp((int)(maxY - ChunkUtil.minBlock((int)fluidSectionComponent.getY())), (int)0, (int)32);
                            for (int y = relMinY; y < relMaxY; ++y) {
                                for (int z = relMinZ; z < relMaxZ; ++z) {
                                    for (int x = relMinX; x < relMaxX; ++x) {
                                        int blockIndex = ChunkUtil.indexBlock((int)x, (int)y, (int)z);
                                        fluidSectionComponent.setFluid(blockIndex, fluid, levelByteValue);
                                        worldChunkComponent.setTicking(pos.x, pos.y, pos.z, true);
                                    }
                                }
                            }
                            worldChunkComponent.markNeedsSaving();
                        }, (Executor)world);
                    }
                }
            }
        }
    }
}

