/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.adventure.objectives.task;

import com.hypixel.hytale.builtin.adventure.objectives.Objective;
import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.builtin.adventure.objectives.blockstates.TreasureChestState;
import com.hypixel.hytale.builtin.adventure.objectives.config.task.TreasureMapObjectiveTaskAsset;
import com.hypixel.hytale.builtin.adventure.objectives.events.TreasureChestOpeningEvent;
import com.hypixel.hytale.builtin.adventure.objectives.markers.ObjectiveTaskMarker;
import com.hypixel.hytale.builtin.adventure.objectives.task.ObjectiveTask;
import com.hypixel.hytale.builtin.adventure.objectives.transaction.RegistrationTransactionRecord;
import com.hypixel.hytale.builtin.adventure.objectives.transaction.SpawnTreasureChestTransactionRecord;
import com.hypixel.hytale.builtin.adventure.objectives.transaction.TransactionRecord;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.util.TrigMathUtil;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.item.ItemModule;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import com.hypixel.hytale.server.core.universe.world.meta.BlockStateModule;
import com.hypixel.hytale.server.core.universe.world.meta.state.ItemContainerState;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TreasureMapObjectiveTask
extends ObjectiveTask {
    @Nonnull
    public static final BuilderCodec<TreasureMapObjectiveTask> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(TreasureMapObjectiveTask.class, TreasureMapObjectiveTask::new, (BuilderCodec)BASE_CODEC).append(new KeyedCodec("CurrentCompletion", (Codec)Codec.INTEGER), (treasureMapObjectiveTask, integer) -> {
        treasureMapObjectiveTask.currentCompletion = integer;
    }, treasureMapObjectiveTask -> treasureMapObjectiveTask.currentCompletion).add()).append(new KeyedCodec("ChestCount", (Codec)Codec.INTEGER), (treasureMapObjectiveTask, integer) -> {
        treasureMapObjectiveTask.chestCount = integer;
    }, treasureMapObjectiveTask -> treasureMapObjectiveTask.chestCount).add()).append(new KeyedCodec("ChestUUIDs", (Codec)new ArrayCodec((Codec)Codec.UUID_BINARY, UUID[]::new)), (treasureMapObjectiveTask, uuids) -> {
        treasureMapObjectiveTask.chestUUIDs.clear();
        Collections.addAll(treasureMapObjectiveTask.chestUUIDs, uuids);
    }, treasureMapObjectiveTask -> (UUID[])treasureMapObjectiveTask.chestUUIDs.toArray(UUID[]::new)).add()).build();
    public static final int CHEST_SPAWN_TRY = 500;
    private int currentCompletion;
    private int chestCount;
    @Nonnull
    private final List<UUID> chestUUIDs = new ObjectArrayList();

    public TreasureMapObjectiveTask(@Nonnull TreasureMapObjectiveTaskAsset asset, int taskSetIndex, int taskIndex) {
        super(asset, taskSetIndex, taskIndex);
    }

    protected TreasureMapObjectiveTask() {
    }

    @Override
    @Nonnull
    public TreasureMapObjectiveTaskAsset getAsset() {
        return (TreasureMapObjectiveTaskAsset)super.getAsset();
    }

    @Nonnull
    public String getChestMarkerIDFromUUID(@Nonnull UUID uuid) {
        return "TreasureChest_" + uuid.toString();
    }

    @Override
    @Nonnull
    protected TransactionRecord[] setup0(@Nonnull Objective objective, @Nonnull World world, @Nonnull Store<EntityStore> store) {
        this.eventRegistry.register(TreasureChestOpeningEvent.class, (Object)world.getName(), event -> this.onTreasureChestOpeningEvent(objective, (TreasureChestOpeningEvent)event));
        TransactionRecord[] transactionRecords = this.serializedTransactionRecords;
        if (transactionRecords != null) {
            return RegistrationTransactionRecord.append(transactionRecords, this.eventRegistry);
        }
        TreasureMapObjectiveTaskAsset.ChestConfig[] chestConfigs = this.getAsset().getChestConfigs();
        transactionRecords = new TransactionRecord[chestConfigs.length];
        this.chestCount = chestConfigs.length;
        for (int i = 0; i < chestConfigs.length; ++i) {
            transactionRecords[i] = this.spawnChest(objective, world, chestConfigs[i], (ComponentAccessor<EntityStore>)store);
        }
        return RegistrationTransactionRecord.append(transactionRecords, this.eventRegistry);
    }

    @Override
    public boolean checkCompletion() {
        return this.currentCompletion >= this.chestCount;
    }

    private void onTreasureChestOpeningEvent(@Nonnull Objective objective, @Nonnull TreasureChestOpeningEvent event) {
        UUID chestUUID = event.getChestUUID();
        if (!this.chestUUIDs.contains(chestUUID)) {
            return;
        }
        ++this.currentCompletion;
        objective.markDirty();
        this.sendUpdateObjectiveTaskPacket(objective);
        String chestMarkerID = this.getChestMarkerIDFromUUID(chestUUID);
        this.removeMarker(chestMarkerID);
        Ref<EntityStore> playerRef = event.getPlayerRef();
        Store<EntityStore> store = event.getStore();
        if (this.checkCompletion()) {
            this.consumeTaskConditions((ComponentAccessor<EntityStore>)store, playerRef, objective.getActivePlayerUUIDs());
            this.complete(objective, (ComponentAccessor<EntityStore>)store);
            objective.checkTaskSetCompletion(store);
        }
    }

    @Nonnull
    private TransactionRecord spawnChest(@Nonnull Objective objective, @Nonnull World world, @Nonnull TreasureMapObjectiveTaskAsset.ChestConfig chestConfig, @Nonnull ComponentAccessor<EntityStore> componentAccessor) {
        Vector3i conditionPosition = this.calculateChestSpawnPosition(chestConfig, objective, world, componentAccessor);
        SpawnTreasureChestTransactionRecord transactionRecord = new SpawnTreasureChestTransactionRecord(world.getWorldConfig().getUuid(), conditionPosition);
        if (conditionPosition == null) {
            return transactionRecord.fail("Position not safe to spawn chest");
        }
        TreasureChestState treasureChestState = this.spawnChestBlock(world, conditionPosition, chestConfig.getChestBlockTypeKey(), transactionRecord);
        if (treasureChestState == null) {
            return transactionRecord;
        }
        UUID chestUUID = UUID.randomUUID();
        List stacks = ItemModule.get().getRandomItemDrops(chestConfig.getDroplistId());
        treasureChestState.setObjectiveData(objective.getObjectiveUUID(), chestUUID, stacks);
        this.chestUUIDs.add(chestUUID);
        treasureChestState.getChunk().setState(conditionPosition.getX(), conditionPosition.getY(), conditionPosition.getZ(), (BlockState)treasureChestState);
        ObjectivePlugin.get().getLogger().at(Level.INFO).log("Spawned chest at: " + String.valueOf(conditionPosition));
        ObjectiveTaskMarker marker = new ObjectiveTaskMarker(this.getChestMarkerIDFromUUID(chestUUID), new Transform(conditionPosition), "Home.png", Message.translation((String)"server.objectives.treasure.marker"));
        this.addMarker(marker);
        return transactionRecord;
    }

    @Nullable
    private TreasureChestState spawnChestBlock(@Nonnull World world, @Nonnull Vector3i conditionPosition, String chestBlockTypeKey, @Nonnull SpawnTreasureChestTransactionRecord transactionRecord) {
        long chunkIndex = ChunkUtil.indexChunkFromBlock((int)conditionPosition.x, (int)conditionPosition.z);
        WorldChunk worldChunk = world.getChunk(chunkIndex);
        if (worldChunk == null) {
            return null;
        }
        worldChunk.setBlock(conditionPosition.x, conditionPosition.y, conditionPosition.z, chestBlockTypeKey);
        BlockState blockState = worldChunk.getState(conditionPosition.x, conditionPosition.y, conditionPosition.z);
        if (!(blockState instanceof ItemContainerState)) {
            transactionRecord.fail("BlockState is not a container");
            return null;
        }
        TreasureChestState treasureChestState = (TreasureChestState)BlockStateModule.get().createBlockState(TreasureChestState.class, worldChunk, conditionPosition.clone(), blockState.getBlockType());
        if (treasureChestState == null) {
            transactionRecord.fail("Failed to create TreasureChestState!");
            return null;
        }
        return treasureChestState;
    }

    @Nullable
    private Vector3i calculateChestSpawnPosition(@Nonnull TreasureMapObjectiveTaskAsset.ChestConfig chestConfig, @Nonnull Objective objective, @Nonnull World world, @Nonnull ComponentAccessor<EntityStore> componentAccessor) {
        Vector3i conditionPosition = null;
        for (int currentTry = 0; currentTry < 500 && conditionPosition == null; ++currentTry) {
            double angle = Math.random() * 6.2831854820251465;
            float radius = MathUtil.randomFloat((float)chestConfig.getMinRadius(), (float)chestConfig.getMaxRadius());
            Vector3d objectivePosition = objective.getPosition(componentAccessor);
            Vector3d position = objectivePosition.clone().floor();
            position.add((double)(radius * TrigMathUtil.cos((double)angle)), 0.0, (double)(radius * TrigMathUtil.sin((double)angle)));
            position.y = world.getChunk(ChunkUtil.indexChunkFromBlock((double)position.x, (double)position.z)).getHeight(MathUtil.floor((double)position.x), MathUtil.floor((double)position.z));
            conditionPosition = chestConfig.getWorldLocationProvider().runCondition(world, position.toVector3i());
        }
        return conditionPosition;
    }

    @Nonnull
    public com.hypixel.hytale.protocol.ObjectiveTask toPacket(@Nonnull Objective objective) {
        com.hypixel.hytale.protocol.ObjectiveTask packet = new com.hypixel.hytale.protocol.ObjectiveTask();
        packet.taskDescriptionKey = Message.translation((String)this.asset.getDescriptionKey(objective.getObjectiveId(), this.taskSetIndex, this.taskIndex)).getFormattedMessage();
        packet.currentCompletion = this.currentCompletion;
        packet.completionNeeded = this.chestCount;
        return packet;
    }

    @Override
    @Nonnull
    public String toString() {
        return "TreasureMapObjectiveTask{currentCompletion=" + this.currentCompletion + ", chestCount=" + this.chestCount + ", chestUUIDs=" + String.valueOf(this.chestUUIDs) + "} " + super.toString();
    }
}

