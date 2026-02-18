/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.spawning;

import com.hypixel.hytale.assetstore.AssetMap;
import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.event.LoadedAssetsEvent;
import com.hypixel.hytale.assetstore.event.RemovedAssetsEvent;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.IndexedAssetMap;
import com.hypixel.hytale.assetstore.map.IndexedLookupTableAssetMap;
import com.hypixel.hytale.builtin.tagset.config.NPCGroup;
import com.hypixel.hytale.builtin.weather.components.WeatherTracker;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.common.map.IWeightedMap;
import com.hypixel.hytale.common.util.FormatUtil;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.data.unknown.UnknownComponents;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.RootDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.spatial.KDTree;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.component.system.ISystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.server.core.Options;
import com.hypixel.hytale.server.core.asset.HytaleAssetStore;
import com.hypixel.hytale.server.core.asset.LoadAssetEvent;
import com.hypixel.hytale.server.core.asset.type.blockset.config.BlockSet;
import com.hypixel.hytale.server.core.asset.type.environment.config.Environment;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelAsset;
import com.hypixel.hytale.server.core.asset.type.responsecurve.config.ResponseCurve;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.entity.Entity;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.nameplate.Nameplate;
import com.hypixel.hytale.server.core.modules.entity.AllLegacyEntityTypesQuery;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.HiddenFromAdventurePlayers;
import com.hypixel.hytale.server.core.modules.entity.component.PersistentModel;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.meta.BlockStateModule;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.Config;
import com.hypixel.hytale.server.flock.config.FlockAsset;
import com.hypixel.hytale.server.npc.AllNPCsLoadedEvent;
import com.hypixel.hytale.server.npc.NPCPlugin;
import com.hypixel.hytale.server.npc.asset.builder.BuilderInfo;
import com.hypixel.hytale.server.npc.components.SpawnBeaconReference;
import com.hypixel.hytale.server.npc.components.SpawnMarkerReference;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.systems.SpawnReferenceSystems;
import com.hypixel.hytale.server.spawning.assets.spawnmarker.config.SpawnMarker;
import com.hypixel.hytale.server.spawning.assets.spawns.config.BeaconNPCSpawn;
import com.hypixel.hytale.server.spawning.assets.spawns.config.NPCSpawn;
import com.hypixel.hytale.server.spawning.assets.spawns.config.RoleSpawnParameters;
import com.hypixel.hytale.server.spawning.assets.spawns.config.WorldNPCSpawn;
import com.hypixel.hytale.server.spawning.assets.spawnsuppression.SpawnSuppression;
import com.hypixel.hytale.server.spawning.beacons.InitialBeaconDelay;
import com.hypixel.hytale.server.spawning.beacons.LegacySpawnBeaconEntity;
import com.hypixel.hytale.server.spawning.beacons.SpawnBeacon;
import com.hypixel.hytale.server.spawning.beacons.SpawnBeaconSystems;
import com.hypixel.hytale.server.spawning.blockstates.SpawnMarkerBlockReference;
import com.hypixel.hytale.server.spawning.blockstates.SpawnMarkerBlockState;
import com.hypixel.hytale.server.spawning.blockstates.SpawnMarkerBlockStateSystems;
import com.hypixel.hytale.server.spawning.commands.SpawnCommand;
import com.hypixel.hytale.server.spawning.corecomponents.builders.BuilderActionTriggerSpawnBeacon;
import com.hypixel.hytale.server.spawning.interactions.TriggerSpawnMarkersInteraction;
import com.hypixel.hytale.server.spawning.local.LocalSpawnBeacon;
import com.hypixel.hytale.server.spawning.local.LocalSpawnBeaconSystem;
import com.hypixel.hytale.server.spawning.local.LocalSpawnController;
import com.hypixel.hytale.server.spawning.local.LocalSpawnControllerSystem;
import com.hypixel.hytale.server.spawning.local.LocalSpawnForceTriggerSystem;
import com.hypixel.hytale.server.spawning.local.LocalSpawnSetupSystem;
import com.hypixel.hytale.server.spawning.local.LocalSpawnState;
import com.hypixel.hytale.server.spawning.managers.BeaconSpawnManager;
import com.hypixel.hytale.server.spawning.managers.SpawnManager;
import com.hypixel.hytale.server.spawning.spawnmarkers.SpawnMarkerEntity;
import com.hypixel.hytale.server.spawning.spawnmarkers.SpawnMarkerSystems;
import com.hypixel.hytale.server.spawning.suppression.component.ChunkSuppressionEntry;
import com.hypixel.hytale.server.spawning.suppression.component.ChunkSuppressionQueue;
import com.hypixel.hytale.server.spawning.suppression.component.SpawnSuppressionComponent;
import com.hypixel.hytale.server.spawning.suppression.component.SpawnSuppressionController;
import com.hypixel.hytale.server.spawning.suppression.system.ChunkSuppressionSystems;
import com.hypixel.hytale.server.spawning.suppression.system.SpawnMarkerSuppressionSystem;
import com.hypixel.hytale.server.spawning.suppression.system.SpawnSuppressionSystems;
import com.hypixel.hytale.server.spawning.systems.BeaconSpatialSystem;
import com.hypixel.hytale.server.spawning.systems.LegacyBeaconSpatialSystem;
import com.hypixel.hytale.server.spawning.systems.SpawnMarkerSpatialSystem;
import com.hypixel.hytale.server.spawning.util.FloodFillEntryPoolProviderSimple;
import com.hypixel.hytale.server.spawning.util.FloodFillPositionSelector;
import com.hypixel.hytale.server.spawning.world.WorldEnvironmentSpawnData;
import com.hypixel.hytale.server.spawning.world.WorldNPCSpawnStat;
import com.hypixel.hytale.server.spawning.world.component.ChunkSpawnData;
import com.hypixel.hytale.server.spawning.world.component.ChunkSpawnedNPCData;
import com.hypixel.hytale.server.spawning.world.component.SpawnJobData;
import com.hypixel.hytale.server.spawning.world.component.WorldSpawnData;
import com.hypixel.hytale.server.spawning.world.manager.EnvironmentSpawnParameters;
import com.hypixel.hytale.server.spawning.world.manager.WorldSpawnManager;
import com.hypixel.hytale.server.spawning.world.manager.WorldSpawnWrapper;
import com.hypixel.hytale.server.spawning.world.system.ChunkSpawningSystems;
import com.hypixel.hytale.server.spawning.world.system.MoonPhaseChangeEventSystem;
import com.hypixel.hytale.server.spawning.world.system.WorldSpawnJobSystems;
import com.hypixel.hytale.server.spawning.world.system.WorldSpawnTrackingSystem;
import com.hypixel.hytale.server.spawning.world.system.WorldSpawningSystem;
import com.hypixel.hytale.server.spawning.wrappers.BeaconSpawnWrapper;
import com.hypixel.hytale.server.spawning.wrappers.SpawnWrapper;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.bson.BsonDocument;

public class SpawningPlugin
extends JavaPlugin {
    private static final String DEFAULT_SPAWN_MARKER_MODEL = "NPC_Spawn_Marker";
    private static final int TICK_COLUMN_BUDGET = 20480;
    private static final float OVERPOPULATION_RATIO = 0.25f;
    private static final int OVERPOPULATION_GROUP_BUFFER = 4;
    private static SpawningPlugin instance;
    private Model spawnMarkerModel;
    private double localSpawnControllerJoinDelay;
    private int tickColumnBudget;
    private final WorldSpawnManager worldSpawnManager = new WorldSpawnManager();
    private final BeaconSpawnManager beaconSpawnManager = new BeaconSpawnManager();
    private final Config<NPCSpawningConfig> config = this.withConfig("SpawningModule", NPCSpawningConfig.CODEC);
    private ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> legacyBeaconSpatialResource;
    private ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> spawnMarkerSpatialResource;
    private ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> manualSpawnBeaconSpatialResource;
    private ComponentType<EntityStore, SpawnMarkerEntity> spawnMarkerComponentType;
    private ComponentType<EntityStore, LocalSpawnController> localSpawnControllerComponentType;
    private ResourceType<EntityStore, WorldSpawnData> worldSpawnDataResourceType;
    private ComponentType<EntityStore, SpawnSuppressionComponent> spawnSuppressorComponentType;
    private ResourceType<EntityStore, SpawnSuppressionController> spawnSuppressionControllerResourceType;
    private ComponentType<EntityStore, LocalSpawnBeacon> localSpawnBeaconComponentType;
    private ResourceType<EntityStore, LocalSpawnState> localSpawnStateResourceType;
    private ComponentType<ChunkStore, SpawnJobData> spawnJobDataComponentType;
    private ComponentType<ChunkStore, ChunkSpawnData> chunkSpawnDataComponentType;
    private ComponentType<ChunkStore, ChunkSpawnedNPCData> chunkSpawnedNPCDataComponentType;
    private ResourceType<ChunkStore, ChunkSuppressionQueue> chunkSuppressionQueueResourceType;
    private ComponentType<ChunkStore, ChunkSuppressionEntry> chunkSuppressionEntryComponentType;
    private ComponentType<EntityStore, InitialBeaconDelay> initialBeaconDelayComponentType;
    private ComponentType<EntityStore, SpawnMarkerReference> spawnMarkerReferenceComponentType;
    private ComponentType<EntityStore, SpawnBeaconReference> spawnBeaconReferenceComponentType;
    private ComponentType<EntityStore, FloodFillPositionSelector> floodFillPositionSelectorComponentType;
    private ResourceType<EntityStore, FloodFillEntryPoolProviderSimple> floodFillEntryPoolProviderSimpleResourceType;
    private ComponentType<EntityStore, SpawnMarkerBlockReference> spawnMarkerBlockReferenceComponentType;

    public static SpawningPlugin get() {
        return instance;
    }

    public SpawningPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    public void setup() {
        instance = this;
        this.getCommandRegistry().registerCommand((AbstractCommand)new SpawnCommand());
        this.getEventRegistry().register(LoadedAssetsEvent.class, Environment.class, this::onEnvironmentChange);
        this.getEventRegistry().register(AllNPCsLoadedEvent.class, this::onLoadedNPCEvent);
        this.getEventRegistry().register(LoadedAssetsEvent.class, SpawnMarker.class, this::onSpawnMarkersChange);
        this.getEventRegistry().register(RemovedAssetsEvent.class, SpawnMarker.class, SpawningPlugin::onSpawnMarkersRemove);
        this.getEventRegistry().register(LoadedAssetsEvent.class, WorldNPCSpawn.class, this::onWorldNPCSpawnsLoaded);
        this.getEventRegistry().register(LoadedAssetsEvent.class, BeaconNPCSpawn.class, this::onBeaconNPCSpawnsLoaded);
        this.getEventRegistry().register(RemovedAssetsEvent.class, WorldNPCSpawn.class, this::onWorldNPCSpawnsRemoved);
        this.getEventRegistry().register(RemovedAssetsEvent.class, BeaconNPCSpawn.class, this::onBeaconNPCSpawnsRemoved);
        this.getEventRegistry().register(LoadedAssetsEvent.class, ModelAsset.class, this::onModelAssetChange);
        this.getEventRegistry().register((short)-7, LoadAssetEvent.class, this::onLoadAsset);
        this.getEntityRegistry().registerEntity("LegacySpawnBeacon", LegacySpawnBeaconEntity.class, LegacySpawnBeaconEntity::new, LegacySpawnBeaconEntity.CODEC);
        this.getEntityRegistry().registerEntity("SpawnBeacon", SpawnBeacon.class, SpawnBeacon::new, SpawnBeacon.CODEC);
        AssetRegistry.register((AssetStore)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)HytaleAssetStore.builder(SpawnMarker.class, (AssetMap)new DefaultAssetMap()).setPath("NPC/Spawn/Markers")).setCodec(SpawnMarker.CODEC)).setKeyFunction(SpawnMarker::getId)).loadsAfter(new Class[]{FlockAsset.class, ModelAsset.class})).loadsBefore(new Class[]{Interaction.class})).build());
        AssetRegistry.register((AssetStore)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)HytaleAssetStore.builder(WorldNPCSpawn.class, (AssetMap)new IndexedLookupTableAssetMap(WorldNPCSpawn[]::new)).setPath("NPC/Spawn/World")).setCodec(WorldNPCSpawn.CODEC)).setKeyFunction(WorldNPCSpawn::getId)).setReplaceOnRemove(WorldNPCSpawn::new)).loadsAfter(new Class[]{Environment.class, BlockSet.class, FlockAsset.class})).build());
        AssetRegistry.register((AssetStore)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)HytaleAssetStore.builder(BeaconNPCSpawn.class, (AssetMap)new IndexedLookupTableAssetMap(BeaconNPCSpawn[]::new)).setPath("NPC/Spawn/Beacons")).setCodec(BeaconNPCSpawn.CODEC)).setKeyFunction(BeaconNPCSpawn::getId)).setReplaceOnRemove(BeaconNPCSpawn::new)).loadsAfter(new Class[]{Environment.class, BlockSet.class, SpawnSuppression.class, FlockAsset.class, ModelAsset.class, ResponseCurve.class})).build());
        AssetRegistry.register((AssetStore)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)((HytaleAssetStore.Builder)HytaleAssetStore.builder(SpawnSuppression.class, (AssetMap)new IndexedAssetMap()).setPath("NPC/Spawn/Suppression")).setCodec(SpawnSuppression.CODEC)).setKeyFunction(SpawnSuppression::getId)).setReplaceOnRemove(SpawnSuppression::new)).loadsAfter(new Class[]{NPCGroup.class})).build());
        NPCPlugin.get().registerCoreComponentType("TriggerSpawnBeacon", BuilderActionTriggerSpawnBeacon::new);
        BlockStateModule.get().registerBlockState(SpawnMarkerBlockState.class, "SpawnMarkerBlock", SpawnMarkerBlockState.CODEC, SpawnMarkerBlockState.Data.class, SpawnMarkerBlockState.Data.CODEC);
        this.spawnMarkerComponentType = this.getEntityStoreRegistry().registerComponent(SpawnMarkerEntity.class, "SpawnMarkerComponent", SpawnMarkerEntity.CODEC);
        this.localSpawnControllerComponentType = this.getEntityStoreRegistry().registerComponent(LocalSpawnController.class, LocalSpawnController::new);
        this.worldSpawnDataResourceType = this.getEntityStoreRegistry().registerResource(WorldSpawnData.class, WorldSpawnData::new);
        this.localSpawnBeaconComponentType = this.getEntityStoreRegistry().registerComponent(LocalSpawnBeacon.class, "LocalSpawnBeacon", LocalSpawnBeacon.CODEC);
        this.localSpawnStateResourceType = this.getEntityStoreRegistry().registerResource(LocalSpawnState.class, LocalSpawnState::new);
        this.legacyBeaconSpatialResource = this.getEntityStoreRegistry().registerSpatialResource(() -> new KDTree(Ref::isValid));
        this.spawnMarkerSpatialResource = this.getEntityStoreRegistry().registerSpatialResource(() -> new KDTree(Ref::isValid));
        this.manualSpawnBeaconSpatialResource = this.getEntityStoreRegistry().registerSpatialResource(() -> new KDTree(Ref::isValid));
        this.spawnSuppressorComponentType = this.getEntityStoreRegistry().registerComponent(SpawnSuppressionComponent.class, "SpawnSuppression", SpawnSuppressionComponent.CODEC);
        this.spawnSuppressionControllerResourceType = this.getEntityStoreRegistry().registerResource(SpawnSuppressionController.class, "SpawnSuppressionController", SpawnSuppressionController.CODEC);
        this.initialBeaconDelayComponentType = this.getEntityStoreRegistry().registerComponent(InitialBeaconDelay.class, InitialBeaconDelay::new);
        this.spawnMarkerReferenceComponentType = this.getEntityStoreRegistry().registerComponent(SpawnMarkerReference.class, "SpawnMarkerReference", SpawnMarkerReference.CODEC);
        this.spawnBeaconReferenceComponentType = this.getEntityStoreRegistry().registerComponent(SpawnBeaconReference.class, "SpawnBeaconReference", SpawnBeaconReference.CODEC);
        this.floodFillPositionSelectorComponentType = this.getEntityStoreRegistry().registerComponent(FloodFillPositionSelector.class, () -> {
            throw new UnsupportedOperationException("Not implemented");
        });
        this.floodFillEntryPoolProviderSimpleResourceType = this.getEntityStoreRegistry().registerResource(FloodFillEntryPoolProviderSimple.class, FloodFillEntryPoolProviderSimple::new);
        this.spawnMarkerBlockReferenceComponentType = this.getEntityStoreRegistry().registerComponent(SpawnMarkerBlockReference.class, "SpawnMarkerBlockReference", SpawnMarkerBlockReference.CODEC);
        this.spawnJobDataComponentType = this.getChunkStoreRegistry().registerComponent(SpawnJobData.class, SpawnJobData::new);
        this.chunkSpawnDataComponentType = this.getChunkStoreRegistry().registerComponent(ChunkSpawnData.class, ChunkSpawnData::new);
        this.chunkSpawnedNPCDataComponentType = this.getChunkStoreRegistry().registerComponent(ChunkSpawnedNPCData.class, "ChunkSpawnedNPCData", ChunkSpawnedNPCData.CODEC);
        this.chunkSuppressionQueueResourceType = this.getChunkStoreRegistry().registerResource(ChunkSuppressionQueue.class, ChunkSuppressionQueue::new);
        this.chunkSuppressionEntryComponentType = this.getChunkStoreRegistry().registerComponent(ChunkSuppressionEntry.class, () -> {
            throw new UnsupportedOperationException("Not implemented");
        });
        EntityModule entityModule = EntityModule.get();
        ComponentType playerComponentType = entityModule.getPlayerComponentType();
        ComponentType transformComponentType = entityModule.getTransformComponentType();
        ComponentType legacySpawnBeaconComponentType = entityModule.getComponentType(LegacySpawnBeaconEntity.class);
        ComponentType spawnBeaconComponentType = entityModule.getComponentType(SpawnBeacon.class);
        ResourceType playerSpatialComponent = entityModule.getPlayerSpatialResourceType();
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnSuppressionSystems.EnsureNetworkSendable());
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnSuppressionSystems.Load(this.spawnSuppressionControllerResourceType, this.spawnMarkerComponentType, this.chunkSuppressionQueueResourceType, this.chunkSuppressionEntryComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnSuppressionSystems.Suppressor(this.spawnSuppressorComponentType, this.spawnSuppressionControllerResourceType, this.spawnMarkerComponentType, this.chunkSuppressionQueueResourceType, this.spawnMarkerSpatialResource));
        this.getEntityStoreRegistry().registerSystem((ISystem)new LegacyBeaconSpatialSystem(this.legacyBeaconSpatialResource));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSpatialSystem(this.spawnMarkerSpatialResource));
        this.getEntityStoreRegistry().registerSystem((ISystem)new BeaconSpatialSystem(this.manualSpawnBeaconSpatialResource));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSuppressionSystem(this.spawnMarkerComponentType, this.spawnSuppressionControllerResourceType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new ChunkSuppressionSystems.ChunkAdded(this.chunkSuppressionEntryComponentType, this.spawnSuppressionControllerResourceType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new ChunkSuppressionSystems.Ticking(this.chunkSuppressionEntryComponentType, this.chunkSuppressionQueueResourceType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new LocalSpawnSetupSystem((ComponentType<EntityStore, Player>)playerComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new LocalSpawnControllerSystem(this.localSpawnControllerComponentType, (ComponentType<EntityStore, TransformComponent>)transformComponentType, WeatherTracker.getComponentType(), this.localSpawnBeaconComponentType, (ComponentType<EntityStore, LegacySpawnBeaconEntity>)legacySpawnBeaconComponentType, this.localSpawnStateResourceType, this.legacyBeaconSpatialResource));
        this.getEntityStoreRegistry().registerSystem((ISystem)new LocalSpawnBeaconSystem(this.localSpawnBeaconComponentType, this.localSpawnStateResourceType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new LocalSpawnForceTriggerSystem(this.localSpawnControllerComponentType, this.localSpawnStateResourceType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnBeaconSystems.LegacyEntityAdded((ComponentType<EntityStore, LegacySpawnBeaconEntity>)legacySpawnBeaconComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnBeaconSystems.EntityAdded((ComponentType<EntityStore, SpawnBeacon>)spawnBeaconComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnBeaconSystems.CheckDespawn((ComponentType<EntityStore, LegacySpawnBeaconEntity>)legacySpawnBeaconComponentType, this.initialBeaconDelayComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnBeaconSystems.PositionSelectorUpdate(this.floodFillPositionSelectorComponentType, this.floodFillEntryPoolProviderSimpleResourceType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnBeaconSystems.ControllerTick((ComponentType<EntityStore, LegacySpawnBeaconEntity>)legacySpawnBeaconComponentType, this.floodFillPositionSelectorComponentType, this.initialBeaconDelayComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnBeaconSystems.SpawnJobTick((ComponentType<EntityStore, LegacySpawnBeaconEntity>)legacySpawnBeaconComponentType, this.initialBeaconDelayComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnBeaconSystems.LoadTimeDelay(this.initialBeaconDelayComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSystems.LegacyEntityMigration());
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSystems.EnsureNetworkSendable());
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSystems.CacheMarker(this.spawnMarkerComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSystems.EntityAdded(this.spawnMarkerComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSystems.EntityAddedFromExternal(this.spawnMarkerComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSystems.AddedFromWorldGen());
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerSystems.Ticking(this.spawnMarkerComponentType, (ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>>)playerSpatialComponent));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnReferenceSystems.MarkerAddRemoveSystem(SpawnMarkerReference.getComponentType(), this.spawnMarkerComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnReferenceSystems.BeaconAddRemoveSystem(SpawnBeaconReference.getComponentType(), (ComponentType<EntityStore, LegacySpawnBeaconEntity>)legacySpawnBeaconComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new WorldSpawnTrackingSystem(this.worldSpawnDataResourceType, this.chunkSpawnDataComponentType, this.chunkSpawnedNPCDataComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new MoonPhaseChangeEventSystem());
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnReferenceSystems.TickingSpawnMarkerSystem(this.spawnMarkerReferenceComponentType, this.spawnMarkerComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnReferenceSystems.TickingSpawnBeaconSystem(this.spawnBeaconReferenceComponentType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new WorldSpawningSystem(this.worldSpawnDataResourceType, this.chunkSpawnDataComponentType, this.chunkSpawnedNPCDataComponentType, this.spawnJobDataComponentType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new WorldSpawnJobSystems.EntityRemoved(this.worldSpawnDataResourceType, this.spawnJobDataComponentType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new WorldSpawnJobSystems.Ticking(this.worldSpawnDataResourceType, this.spawnSuppressionControllerResourceType, this.spawnJobDataComponentType, this.chunkSpawnDataComponentType, this.chunkSpawnedNPCDataComponentType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new WorldSpawnJobSystems.TickingState(this.worldSpawnDataResourceType, this.spawnJobDataComponentType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new ChunkSpawningSystems.ChunkRefAdded(this.worldSpawnDataResourceType, this.chunkSpawnDataComponentType, this.chunkSpawnedNPCDataComponentType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new ChunkSpawningSystems.TickingState(this.worldSpawnDataResourceType, this.chunkSpawnDataComponentType, this.chunkSpawnedNPCDataComponentType));
        ComponentType spawnMarkerBlockStateComponentType = BlockStateModule.get().getComponentType(SpawnMarkerBlockState.class);
        this.getChunkStoreRegistry().registerSystem((ISystem)new SpawnMarkerBlockStateSystems.AddOrRemove((ComponentType<ChunkStore, SpawnMarkerBlockState>)spawnMarkerBlockStateComponentType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new SpawnMarkerBlockStateSystems.TickHeartbeat((ComponentType<ChunkStore, SpawnMarkerBlockState>)spawnMarkerBlockStateComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerBlockStateSystems.SpawnMarkerAddedFromExternal(this.spawnMarkerBlockReferenceComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new SpawnMarkerBlockStateSystems.SpawnMarkerTickHeartbeat(this.spawnMarkerBlockReferenceComponentType));
        this.getEntityStoreRegistry().registerSystem((ISystem)new EntityModule.HiddenFromPlayerMigrationSystem(this.spawnSuppressorComponentType), true);
        this.getEntityStoreRegistry().registerSystem((ISystem)new LegacySpawnSuppressorEntityMigration());
        Interaction.CODEC.register("TriggerSpawnMarkers", TriggerSpawnMarkersInteraction.class, TriggerSpawnMarkersInteraction.CODEC);
    }

    public void start() {
        NPCSpawningConfig config = (NPCSpawningConfig)this.config.get();
        String spawnMarkerModelId = config.defaultMarkerModel;
        this.localSpawnControllerJoinDelay = config.localSpawnControllerJoinDelay;
        this.tickColumnBudget = MathUtil.floor((double)(config.spawnBudgetFactor * 20480.0));
        DefaultAssetMap modelAssetMap = ModelAsset.getAssetMap();
        ModelAsset modelAsset = (ModelAsset)modelAssetMap.getAsset((Object)spawnMarkerModelId);
        if (modelAsset == null) {
            this.getLogger().at(Level.SEVERE).log("Spawn marker model %s does not exist");
            modelAsset = (ModelAsset)modelAssetMap.getAsset((Object)DEFAULT_SPAWN_MARKER_MODEL);
            if (modelAsset == null) {
                throw new IllegalStateException(String.format("Default spawn marker '%s' not found", DEFAULT_SPAWN_MARKER_MODEL));
            }
        }
        this.spawnMarkerModel = Model.createUnitScaleModel((ModelAsset)modelAsset);
        this.setUpWithAllRoles();
    }

    public void shutdown() {
    }

    public ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> getSpawnMarkerSpatialResource() {
        return this.spawnMarkerSpatialResource;
    }

    public ResourceType<EntityStore, SpatialResource<Ref<EntityStore>, EntityStore>> getManualSpawnBeaconSpatialResource() {
        return this.manualSpawnBeaconSpatialResource;
    }

    public ComponentType<EntityStore, SpawnMarkerEntity> getSpawnMarkerComponentType() {
        return this.spawnMarkerComponentType;
    }

    public ComponentType<EntityStore, LocalSpawnController> getLocalSpawnControllerComponentType() {
        return this.localSpawnControllerComponentType;
    }

    public ResourceType<EntityStore, WorldSpawnData> getWorldSpawnDataResourceType() {
        return this.worldSpawnDataResourceType;
    }

    public ComponentType<EntityStore, SpawnSuppressionComponent> getSpawnSuppressorComponentType() {
        return this.spawnSuppressorComponentType;
    }

    public ResourceType<EntityStore, SpawnSuppressionController> getSpawnSuppressionControllerResourceType() {
        return this.spawnSuppressionControllerResourceType;
    }

    public ComponentType<EntityStore, LocalSpawnBeacon> getLocalSpawnBeaconComponentType() {
        return this.localSpawnBeaconComponentType;
    }

    public ResourceType<EntityStore, LocalSpawnState> getLocalSpawnStateResourceType() {
        return this.localSpawnStateResourceType;
    }

    public ComponentType<EntityStore, InitialBeaconDelay> getInitialBeaconDelayComponentType() {
        return this.initialBeaconDelayComponentType;
    }

    public ComponentType<ChunkStore, SpawnJobData> getSpawnJobDataComponentType() {
        return this.spawnJobDataComponentType;
    }

    public ComponentType<ChunkStore, ChunkSpawnData> getChunkSpawnDataComponentType() {
        return this.chunkSpawnDataComponentType;
    }

    public ComponentType<ChunkStore, ChunkSpawnedNPCData> getChunkSpawnedNPCDataComponentType() {
        return this.chunkSpawnedNPCDataComponentType;
    }

    public ResourceType<ChunkStore, ChunkSuppressionQueue> getChunkSuppressionQueueResourceType() {
        return this.chunkSuppressionQueueResourceType;
    }

    public ResourceType<EntityStore, FloodFillEntryPoolProviderSimple> getFloodFillEntryPoolProviderSimpleResourceType() {
        return this.floodFillEntryPoolProviderSimpleResourceType;
    }

    public ComponentType<ChunkStore, ChunkSuppressionEntry> getChunkSuppressionEntryComponentType() {
        return this.chunkSuppressionEntryComponentType;
    }

    public BeaconSpawnWrapper getBeaconSpawnWrapper(int configId) {
        return (BeaconSpawnWrapper)this.beaconSpawnManager.getSpawnWrapper(configId);
    }

    public ComponentType<EntityStore, SpawnMarkerReference> getSpawnMarkerReferenceComponentType() {
        return this.spawnMarkerReferenceComponentType;
    }

    public ComponentType<EntityStore, SpawnBeaconReference> getSpawnBeaconReferenceComponentType() {
        return this.spawnBeaconReferenceComponentType;
    }

    public ComponentType<EntityStore, FloodFillPositionSelector> getFloodFillPositionSelectorComponentType() {
        return this.floodFillPositionSelectorComponentType;
    }

    public ComponentType<EntityStore, SpawnMarkerBlockReference> getSpawnMarkerBlockReferenceComponentType() {
        return this.spawnMarkerBlockReferenceComponentType;
    }

    public boolean shouldNPCDespawn(@Nonnull Store<EntityStore> store, @Nonnull NPCEntity npcComponent, @Nonnull WorldTimeResource timeManager, int configuration, boolean beaconSpawn) {
        WorldNPCSpawnStat npcSpawnData;
        WorldSpawnData worldSpawnData;
        WorldEnvironmentSpawnData environmentSpawnData;
        int environment;
        if (configuration == Integer.MIN_VALUE) {
            return false;
        }
        SpawnManager manager = beaconSpawn ? this.beaconSpawnManager : this.worldSpawnManager;
        Object wrapper = manager.getSpawnWrapper(configuration);
        if (wrapper == null) {
            return false;
        }
        if (!beaconSpawn && (environment = npcComponent.getEnvironment()) != Integer.MIN_VALUE && (environmentSpawnData = (worldSpawnData = (WorldSpawnData)store.getResource(WorldSpawnData.getResourceType())).getWorldEnvironmentSpawnData(environment)) != null && (npcSpawnData = (WorldNPCSpawnStat)environmentSpawnData.getNpcStatMap().get(npcComponent.getRoleIndex())) != null && (double)npcSpawnData.getActual() > npcSpawnData.getExpected() * 1.25 + 4.0) {
            SpawningPlugin.get().getLogger().at(Level.WARNING).log("Removing NPC of type %s due to overpopulation (expected: %f, actual: %d)", (Object)npcComponent.getRoleName(), (Object)npcSpawnData.getExpected(), (Object)npcSpawnData.getActual());
            return true;
        }
        World world = ((EntityStore)store.getExternalData()).getWorld();
        return ((SpawnWrapper)wrapper).shouldDespawn(world, timeManager);
    }

    public Model getSpawnMarkerModel() {
        return this.spawnMarkerModel;
    }

    public EnvironmentSpawnParameters getWorldEnvironmentSpawnParameters(int environmentIndex) {
        return this.worldSpawnManager.getEnvironmentSpawnParameters(environmentIndex);
    }

    public List<BeaconSpawnWrapper> getBeaconSpawnsForEnvironment(int environmentIndex) {
        return this.beaconSpawnManager.getBeaconSpawns(environmentIndex);
    }

    public IntSet getRolesForEnvironment(int environment) {
        return this.worldSpawnManager.getRolesForEnvironment(environment);
    }

    public int getTickColumnBudget() {
        return this.tickColumnBudget;
    }

    public int getMaxActiveJobs() {
        return ((NPCSpawningConfig)this.config.get()).maxActiveJobs;
    }

    public double getLocalSpawnControllerJoinDelay() {
        return this.localSpawnControllerJoinDelay;
    }

    public static <T extends NPCSpawn> void validateSpawnsConfigurations(@Nonnull String type, @Nonnull Map<String, T> spawns, @Nonnull List<String> errors) {
        for (Map.Entry<String, T> spawn : spawns.entrySet()) {
            RoleSpawnParameters[] spawnParameters;
            for (RoleSpawnParameters spawnParameter : spawnParameters = ((NPCSpawn)spawn.getValue()).getNPCs()) {
                try {
                    NPCPlugin.get().validateSpawnableRole(spawnParameter.getId());
                }
                catch (IllegalArgumentException e) {
                    errors.add(type + " " + spawn.getKey() + ": " + e.getMessage());
                }
            }
        }
    }

    public static void validateSpawnMarkers(@Nonnull Map<String, SpawnMarker> markers, @Nonnull List<String> errors) {
        for (Map.Entry<String, SpawnMarker> marker : markers.entrySet()) {
            IWeightedMap<SpawnMarker.SpawnConfiguration> configs = marker.getValue().getWeightedConfigurations();
            if (configs == null) {
                errors.add("Spawn marker " + marker.getKey() + ": No configurations defined");
                continue;
            }
            configs.forEach(config -> {
                try {
                    String npcConfig = config.getNpc();
                    if (npcConfig != null) {
                        NPCPlugin.get().validateSpawnableRole(npcConfig);
                    }
                }
                catch (IllegalArgumentException e) {
                    errors.add("Spawn marker " + (String)marker.getKey() + ": " + e.getMessage());
                }
            });
        }
    }

    public double getEnvironmentDensity(int environmentIndex) {
        EnvironmentSpawnParameters environment = this.getWorldEnvironmentSpawnParameters(environmentIndex);
        return environment != null ? environment.getSpawnDensity() : 0.0;
    }

    protected void onSpawnMarkersChange(@Nonnull LoadedAssetsEvent<String, SpawnMarker, DefaultAssetMap<String, SpawnMarker>> event) {
        Map loadedAssets = event.getLoadedAssets();
        Universe.get().getWorlds().forEach((name, world) -> world.execute(() -> world.getEntityStore().getStore().forEachChunk(SpawnMarkerEntity.getComponentType(), (archetypeChunk, commandBuffer) -> {
            for (int index = 0; index < archetypeChunk.size(); ++index) {
                SpawnMarkerEntity spawnMarkerEntity = (SpawnMarkerEntity)archetypeChunk.getComponent(index, SpawnMarkerEntity.getComponentType());
                if (!loadedAssets.containsKey(spawnMarkerEntity.getSpawnMarkerId())) continue;
                Holder holder = commandBuffer.removeEntity(archetypeChunk.getReferenceTo(index), EntityStore.REGISTRY.newHolder(), RemoveReason.UNLOAD);
                commandBuffer.addEntity(holder, AddReason.LOAD);
            }
        })));
        if (NPCPlugin.get().getBuilderManager().isEmpty()) {
            return;
        }
        ObjectArrayList errors = new ObjectArrayList();
        SpawningPlugin.validateSpawnMarkers(event.getLoadedAssets(), (List<String>)errors);
        for (String error : errors) {
            this.getLogger().at(Level.SEVERE).log(error);
        }
    }

    protected static void onSpawnMarkersRemove(@Nonnull RemovedAssetsEvent<String, SpawnMarker, DefaultAssetMap<String, SpawnMarker>> event) {
        Set removedAssets = event.getRemovedAssets();
        Universe.get().getWorlds().forEach((name, world) -> world.execute(() -> world.getEntityStore().getStore().forEachChunk(SpawnMarkerEntity.getComponentType(), (archetypeChunk, commandBuffer) -> {
            for (int index = 0; index < archetypeChunk.size(); ++index) {
                SpawnMarkerEntity spawnMarkerEntityComponent = (SpawnMarkerEntity)archetypeChunk.getComponent(index, SpawnMarkerEntity.getComponentType());
                if (spawnMarkerEntityComponent == null || !removedAssets.contains(spawnMarkerEntityComponent.getSpawnMarkerId())) continue;
                commandBuffer.removeEntity(archetypeChunk.getReferenceTo(index), RemoveReason.REMOVE);
            }
        })));
    }

    private void onEnvironmentChange(@Nonnull LoadedAssetsEvent<String, Environment, IndexedLookupTableAssetMap<String, Environment>> event) {
        IndexedLookupTableAssetMap environmentAssetMap = Environment.getAssetMap();
        for (Map.Entry entry : event.getLoadedAssets().entrySet()) {
            String environment = (String)entry.getKey();
            int index = environmentAssetMap.getIndex((Object)environment);
            if (index == Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Unknown key! " + environment);
            }
            this.worldSpawnManager.updateSpawnParameters(index, (Environment)entry.getValue());
        }
        WorldSpawnManager.onEnvironmentChanged();
    }

    private void onWorldNPCSpawnsLoaded(@Nonnull LoadedAssetsEvent<String, WorldNPCSpawn, IndexedLookupTableAssetMap<String, WorldNPCSpawn>> event) {
        if (NPCPlugin.get().getBuilderManager().isEmpty()) {
            return;
        }
        IntOpenHashSet changeSet = new IntOpenHashSet();
        for (String config : event.getLoadedAssets().keySet()) {
            int index = ((IndexedLookupTableAssetMap)event.getAssetMap()).getIndex((Object)config);
            if (index == Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Unknown key! " + config);
            }
            changeSet.add(index);
        }
        this.worldSpawnManager.rebuildConfigurations((IntSet)changeSet);
        ObjectArrayList errors = new ObjectArrayList();
        SpawningPlugin.validateSpawnsConfigurations("World spawn", event.getLoadedAssets(), (List<String>)errors);
        for (String error : errors) {
            this.getLogger().at(Level.SEVERE).log(error);
        }
    }

    private void onBeaconNPCSpawnsLoaded(@Nonnull LoadedAssetsEvent<String, BeaconNPCSpawn, IndexedLookupTableAssetMap<String, BeaconNPCSpawn>> event) {
        if (NPCPlugin.get().getBuilderManager().isEmpty()) {
            return;
        }
        IntOpenHashSet changeSet = new IntOpenHashSet();
        for (String config : event.getLoadedAssets().keySet()) {
            int index = ((IndexedLookupTableAssetMap)event.getAssetMap()).getIndex((Object)config);
            if (index == Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Unknown key! " + config);
            }
            changeSet.add(index);
        }
        this.rebuildBeaconSpawnConfigurations((IntSet)changeSet);
        Map loadedAssets = event.getLoadedAssets();
        Universe.get().getWorlds().forEach((name, world) -> world.execute(() -> {
            Store store = world.getEntityStore().getStore();
            store.forEachChunk(LegacySpawnBeaconEntity.getComponentType(), (archetypeChunk, commandBuffer) -> {
                for (int index = 0; index < archetypeChunk.size(); ++index) {
                    LegacySpawnBeaconEntity legacySpawnBeaconComponent = (LegacySpawnBeaconEntity)archetypeChunk.getComponent(index, LegacySpawnBeaconEntity.getComponentType());
                    assert (legacySpawnBeaconComponent != null);
                    if (!loadedAssets.containsKey(legacySpawnBeaconComponent.getSpawnConfigId())) continue;
                    Ref spawnBeaconRef = archetypeChunk.getReferenceTo(index);
                    Holder holder = commandBuffer.removeEntity(spawnBeaconRef, EntityStore.REGISTRY.newHolder(), RemoveReason.UNLOAD);
                    commandBuffer.addEntity(holder, AddReason.LOAD);
                }
            });
            store.forEachChunk(SpawnBeacon.getComponentType(), (archetypeChunk, commandBuffer) -> {
                for (int index = 0; index < archetypeChunk.size(); ++index) {
                    SpawnBeacon legacySpawnBeaconComponent = (SpawnBeacon)archetypeChunk.getComponent(index, SpawnBeacon.getComponentType());
                    assert (legacySpawnBeaconComponent != null);
                    if (!loadedAssets.containsKey(legacySpawnBeaconComponent.getSpawnConfigId())) continue;
                    Ref spawnBeaconRef = archetypeChunk.getReferenceTo(index);
                    Holder holder = commandBuffer.removeEntity(spawnBeaconRef, EntityStore.REGISTRY.newHolder(), RemoveReason.UNLOAD);
                    commandBuffer.addEntity(holder, AddReason.LOAD);
                }
            });
        }));
        ObjectArrayList errors = new ObjectArrayList();
        SpawningPlugin.validateSpawnsConfigurations("Beacon spawn", event.getLoadedAssets(), (List<String>)errors);
        for (String error : errors) {
            this.getLogger().at(Level.SEVERE).log(error);
        }
    }

    private void onWorldNPCSpawnsRemoved(@Nonnull RemovedAssetsEvent<String, WorldNPCSpawn, IndexedLookupTableAssetMap<String, WorldNPCSpawn>> event) {
        for (String removed : event.getRemovedAssets()) {
            this.worldSpawnManager.onNPCSpawnRemoved(removed);
        }
        WorldSpawnManager.onEnvironmentChanged();
    }

    private void onBeaconNPCSpawnsRemoved(@Nonnull RemovedAssetsEvent<String, BeaconNPCSpawn, IndexedLookupTableAssetMap<String, BeaconNPCSpawn>> event) {
        for (String removed : event.getRemovedAssets()) {
            this.beaconSpawnManager.onNPCSpawnRemoved(removed);
        }
        Set removedAssets = event.getRemovedAssets();
        Universe.get().getWorlds().forEach((name, world) -> world.execute(() -> {
            Store store = world.getEntityStore().getStore();
            store.forEachChunk(LegacySpawnBeaconEntity.getComponentType(), (archetypeChunk, commandBuffer) -> {
                for (int index = 0; index < archetypeChunk.size(); ++index) {
                    LegacySpawnBeaconEntity spawnBeaconComponent = (LegacySpawnBeaconEntity)archetypeChunk.getComponent(index, LegacySpawnBeaconEntity.getComponentType());
                    assert (spawnBeaconComponent != null);
                    if (!removedAssets.contains(spawnBeaconComponent.getSpawnConfigId())) continue;
                    Ref spawnBeaconRef = archetypeChunk.getReferenceTo(index);
                    commandBuffer.removeEntity(spawnBeaconRef, RemoveReason.REMOVE);
                }
            });
            store.forEachChunk(SpawnBeacon.getComponentType(), (archetypeChunk, commandBuffer) -> {
                for (int index = 0; index < archetypeChunk.size(); ++index) {
                    SpawnBeacon spawnBeaconComponent = (SpawnBeacon)archetypeChunk.getComponent(index, SpawnBeacon.getComponentType());
                    assert (spawnBeaconComponent != null);
                    if (!removedAssets.contains(spawnBeaconComponent.getSpawnConfigId())) continue;
                    Ref spawnBeaconRef = archetypeChunk.getReferenceTo(index);
                    commandBuffer.removeEntity(spawnBeaconRef, RemoveReason.REMOVE);
                }
            });
        }));
    }

    private void onLoadedNPCEvent(@Nonnull AllNPCsLoadedEvent loadedNPCEvent) {
        IntOpenHashSet changeSet = new IntOpenHashSet();
        Int2ObjectMap<BuilderInfo> loadedNPCs = loadedNPCEvent.getLoadedNPCs();
        for (BuilderInfo builder : loadedNPCs.values()) {
            String key = builder.getKeyName();
            this.worldSpawnManager.onNPCLoaded(key, (IntSet)changeSet);
            this.beaconSpawnManager.onNPCLoaded(key, (IntSet)changeSet);
        }
        this.worldSpawnManager.rebuildConfigurations((IntSet)changeSet);
        this.rebuildBeaconSpawnConfigurations((IntSet)changeSet);
    }

    private void setUpWithAllRoles() {
        IntOpenHashSet changeSet = new IntOpenHashSet();
        IndexedLookupTableAssetMap<String, WorldNPCSpawn> npcWorldSpawnMap = WorldNPCSpawn.getAssetMap();
        Map assetMap = npcWorldSpawnMap.getAssetMap();
        int worldSetupCount = 0;
        for (Map.Entry entry : assetMap.entrySet()) {
            String key;
            int index;
            WorldNPCSpawn value = (WorldNPCSpawn)entry.getValue();
            if (this.worldSpawnManager.addSpawnWrapper(new WorldSpawnWrapper(value))) {
                ++worldSetupCount;
            }
            if ((index = npcWorldSpawnMap.getIndex((Object)(key = (String)entry.getKey()))) == Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Unknown key! " + key);
            }
            changeSet.add(index);
        }
        IndexedLookupTableAssetMap<String, BeaconNPCSpawn> beaconSpawnMap = BeaconNPCSpawn.getAssetMap();
        Map beaconSpawnAssetMap = beaconSpawnMap.getAssetMap();
        int beaconSetupCount = 0;
        for (Map.Entry entry : beaconSpawnAssetMap.entrySet()) {
            String key;
            int index;
            BeaconNPCSpawn value = (BeaconNPCSpawn)entry.getValue();
            if (this.beaconSpawnManager.addSpawnWrapper(new BeaconSpawnWrapper(value))) {
                ++beaconSetupCount;
            }
            if ((index = beaconSpawnMap.getIndex((Object)(key = (String)entry.getKey()))) == Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Unknown key! " + key);
            }
            changeSet.add(index);
        }
        WorldSpawnManager.trackNPCs((IntSet)changeSet);
        this.getLogger().at(Level.INFO).log("Successfully set up %s world spawn configurations", worldSetupCount);
        this.getLogger().at(Level.INFO).log("Successfully set up %s beacon spawn configurations", beaconSetupCount);
    }

    private void rebuildBeaconSpawnConfigurations(@Nullable IntSet changeSet) {
        if (changeSet == null || changeSet.isEmpty()) {
            return;
        }
        int setupCount = 0;
        IntIterator intIterator = changeSet.iterator();
        while (intIterator.hasNext()) {
            int configIndex = (Integer)intIterator.next();
            this.beaconSpawnManager.removeSpawnWrapper(configIndex);
            BeaconNPCSpawn spawn = (BeaconNPCSpawn)BeaconNPCSpawn.getAssetMap().getAssetOrDefault(configIndex, null);
            if (spawn == null || !this.beaconSpawnManager.addSpawnWrapper(new BeaconSpawnWrapper(spawn))) continue;
            ++setupCount;
        }
        this.getLogger().at(Level.INFO).log("Successfully rebuilt %s beacon spawn configurations", setupCount);
    }

    private void onModelAssetChange(@Nonnull LoadedAssetsEvent<String, ModelAsset, DefaultAssetMap<String, ModelAsset>> event) {
        if (this.spawnMarkerModel == null) {
            return;
        }
        Map modelMap = event.getLoadedAssets();
        ModelAsset modelAsset = (ModelAsset)modelMap.get(this.spawnMarkerModel.getModelAssetId());
        if (modelAsset == null) {
            return;
        }
        this.spawnMarkerModel = Model.createUnitScaleModel((ModelAsset)modelAsset);
    }

    private void onLoadAsset(@Nonnull LoadAssetEvent event) {
        HytaleLogger.getLogger().at(Level.INFO).log("Validating Spawn assets phase...");
        long start = System.nanoTime();
        ObjectArrayList errors = new ObjectArrayList();
        SpawningPlugin.validateSpawnsConfigurations("World spawn", WorldNPCSpawn.getAssetMap().getAssetMap(), (List<String>)errors);
        SpawningPlugin.validateSpawnsConfigurations("Beacon spawn", BeaconNPCSpawn.getAssetMap().getAssetMap(), (List<String>)errors);
        SpawningPlugin.validateSpawnMarkers(SpawnMarker.getAssetMap().getAssetMap(), (List<String>)errors);
        for (String error : errors) {
            this.getLogger().at(Level.SEVERE).log(error);
        }
        if (!errors.isEmpty()) {
            event.failed(Options.getOptionSet().has(Options.VALIDATE_ASSETS), "failed to validate spawning assets");
        }
        HytaleLogger.getLogger().at(Level.INFO).log("Spawn assets validation phase completed! Boot time %s, Took %s", (Object)FormatUtil.nanosToString((long)(System.nanoTime() - event.getBootStart())), (Object)FormatUtil.nanosToString((long)(System.nanoTime() - start)));
    }

    public static class NPCSpawningConfig {
        @Nonnull
        public static final BuilderCodec<NPCSpawningConfig> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(NPCSpawningConfig.class, NPCSpawningConfig::new).append(new KeyedCodec("SpawnBudgetFactor", (Codec)Codec.DOUBLE), (o, i) -> {
            o.spawnBudgetFactor = i;
        }, o -> o.spawnBudgetFactor).add()).append(new KeyedCodec("MaxActiveJobs", (Codec)Codec.INTEGER), (o, i) -> {
            o.maxActiveJobs = i;
        }, o -> o.maxActiveJobs).add()).append(new KeyedCodec("DefaultSpawnMarkerModel", (Codec)Codec.STRING), (o, i) -> {
            o.defaultMarkerModel = i;
        }, o -> o.defaultMarkerModel).add()).append(new KeyedCodec("LocalSpawnControllerJoinDelay", (Codec)Codec.DOUBLE), (o, i) -> {
            o.localSpawnControllerJoinDelay = i;
        }, o -> o.localSpawnControllerJoinDelay).add()).build();
        private double spawnBudgetFactor = 1.0;
        private int maxActiveJobs = 20;
        private String defaultMarkerModel = "NPC_Spawn_Marker";
        private double localSpawnControllerJoinDelay = 15.0;
    }

    @Deprecated(forRemoval=true)
    public static class LegacySpawnSuppressorEntityMigration
    extends EntityModule.MigrationSystem {
        private final ComponentType<EntityStore, PersistentModel> persistentModelComponentType = PersistentModel.getComponentType();
        private final ComponentType<EntityStore, Nameplate> nameplateComponentType = Nameplate.getComponentType();
        private final ComponentType<EntityStore, UUIDComponent> uuidComponentType = UUIDComponent.getComponentType();
        private final ComponentType<EntityStore, UnknownComponents<EntityStore>> unknownComponentsComponentType = EntityStore.REGISTRY.getUnknownComponentType();
        private final Query<EntityStore> query = Query.and((Query[])new Query[]{this.unknownComponentsComponentType, Query.not((Query)AllLegacyEntityTypesQuery.INSTANCE)});

        public void onEntityAdd(@Nonnull Holder<EntityStore> holder, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store) {
            UnknownComponents unknownComponent = (UnknownComponents)holder.getComponent(this.unknownComponentsComponentType);
            assert (unknownComponent != null);
            Map unknownComponents = unknownComponent.getUnknownComponents();
            BsonDocument spawnSuppressor = (BsonDocument)unknownComponents.remove("SpawnSuppressor");
            if (spawnSuppressor == null) {
                return;
            }
            Archetype archetype = holder.getArchetype();
            if (!archetype.contains(this.persistentModelComponentType)) {
                Model.ModelReference modelReference = (Model.ModelReference)Entity.MODEL.get(spawnSuppressor).get();
                holder.addComponent(this.persistentModelComponentType, (Component)new PersistentModel(modelReference));
            }
            if (!archetype.contains(this.nameplateComponentType)) {
                holder.addComponent(this.nameplateComponentType, (Component)new Nameplate((String)Entity.DISPLAY_NAME.get(spawnSuppressor).get()));
            }
            if (!archetype.contains(this.uuidComponentType)) {
                holder.addComponent(this.uuidComponentType, (Component)new UUIDComponent((UUID)Entity.UUID.get(spawnSuppressor).get()));
            }
            holder.ensureComponent(HiddenFromAdventurePlayers.getComponentType());
        }

        public void onEntityRemoved(@Nonnull Holder<EntityStore> holder, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store) {
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        @Nonnull
        public Set<Dependency<EntityStore>> getDependencies() {
            return RootDependency.firstSet();
        }
    }
}

