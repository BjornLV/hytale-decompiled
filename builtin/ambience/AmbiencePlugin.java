/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.ambience;

import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.builtin.ambience.commands.AmbienceCommands;
import com.hypixel.hytale.builtin.ambience.components.AmbienceTracker;
import com.hypixel.hytale.builtin.ambience.components.AmbientEmitterComponent;
import com.hypixel.hytale.builtin.ambience.resources.AmbienceResource;
import com.hypixel.hytale.builtin.ambience.systems.AmbientEmitterSystems;
import com.hypixel.hytale.builtin.ambience.systems.ForcedMusicSystems;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.ComponentRegistryProxy;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.system.ISystem;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelAsset;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.AudioComponent;
import com.hypixel.hytale.server.core.modules.entity.component.Intangible;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.tracker.NetworkId;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.prefab.PrefabCopyableComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.Config;
import java.util.logging.Level;
import javax.annotation.Nonnull;

public class AmbiencePlugin
extends JavaPlugin {
    @Nonnull
    private static final String DEFAULT_AMBIENT_EMITTER_MODEL = "NPC_Spawn_Marker";
    private static AmbiencePlugin instance;
    private ComponentType<EntityStore, AmbienceTracker> ambienceTrackerComponentType;
    private ComponentType<EntityStore, AmbientEmitterComponent> ambientEmitterComponentType;
    private ResourceType<EntityStore, AmbienceResource> ambienceResourceType;
    @Nonnull
    private final Config<AmbiencePluginConfig> config = this.withConfig("AmbiencePlugin", AmbiencePluginConfig.CODEC);
    private Model ambientEmitterModel;

    public static AmbiencePlugin get() {
        return instance;
    }

    public AmbiencePlugin(@Nonnull JavaPluginInit init) {
        super(init);
        instance = this;
    }

    protected void setup() {
        ComponentRegistryProxy entityStoreRegistry = this.getEntityStoreRegistry();
        this.ambienceTrackerComponentType = entityStoreRegistry.registerComponent(AmbienceTracker.class, AmbienceTracker::new);
        this.ambientEmitterComponentType = entityStoreRegistry.registerComponent(AmbientEmitterComponent.class, "AmbientEmitter", AmbientEmitterComponent.CODEC);
        this.ambienceResourceType = entityStoreRegistry.registerResource(AmbienceResource.class, AmbienceResource::new);
        ComponentType transformComponentType = TransformComponent.getComponentType();
        ComponentType networkIdComponentType = NetworkId.getComponentType();
        ComponentType intangibleComponentType = Intangible.getComponentType();
        ComponentType prefabCopyableComponentType = PrefabCopyableComponent.getComponentType();
        ComponentType audioComponentType = AudioComponent.getComponentType();
        ComponentType playerComponentType = Player.getComponentType();
        ComponentType playerRefComponentType = PlayerRef.getComponentType();
        entityStoreRegistry.registerSystem((ISystem)new AmbientEmitterSystems.EntityAdded(this.ambientEmitterComponentType, (ComponentType<EntityStore, TransformComponent>)transformComponentType, (ComponentType<EntityStore, NetworkId>)networkIdComponentType, (ComponentType<EntityStore, Intangible>)intangibleComponentType, (ComponentType<EntityStore, PrefabCopyableComponent>)prefabCopyableComponentType));
        entityStoreRegistry.registerSystem((ISystem)new AmbientEmitterSystems.EntityRefAdded(this.ambientEmitterComponentType, (ComponentType<EntityStore, TransformComponent>)transformComponentType, (ComponentType<EntityStore, AudioComponent>)audioComponentType, (ComponentType<EntityStore, NetworkId>)networkIdComponentType, (ComponentType<EntityStore, Intangible>)intangibleComponentType));
        entityStoreRegistry.registerSystem((ISystem)new AmbientEmitterSystems.Ticking(this.ambientEmitterComponentType, (ComponentType<EntityStore, TransformComponent>)transformComponentType));
        entityStoreRegistry.registerSystem((ISystem)new ForcedMusicSystems.Tick((ComponentType<EntityStore, Player>)playerComponentType, (ComponentType<EntityStore, PlayerRef>)playerRefComponentType, this.ambienceTrackerComponentType, this.ambienceResourceType));
        entityStoreRegistry.registerSystem((ISystem)new ForcedMusicSystems.PlayerAdded((ComponentType<EntityStore, PlayerRef>)playerRefComponentType, this.ambienceTrackerComponentType));
        this.getCommandRegistry().registerCommand((AbstractCommand)new AmbienceCommands());
    }

    protected void start() {
        AmbiencePluginConfig config = (AmbiencePluginConfig)this.config.get();
        String ambientEmitterModelId = config.ambientEmitterModel;
        DefaultAssetMap modelAssetMap = ModelAsset.getAssetMap();
        ModelAsset modelAsset = (ModelAsset)modelAssetMap.getAsset((Object)ambientEmitterModelId);
        if (modelAsset == null) {
            this.getLogger().at(Level.SEVERE).log("Ambient emitter model %s does not exist");
            modelAsset = (ModelAsset)modelAssetMap.getAsset((Object)DEFAULT_AMBIENT_EMITTER_MODEL);
            if (modelAsset == null) {
                throw new IllegalStateException(String.format("Default ambient emitter marker '%s' not found", DEFAULT_AMBIENT_EMITTER_MODEL));
            }
        }
        this.ambientEmitterModel = Model.createUnitScaleModel((ModelAsset)modelAsset);
    }

    public ComponentType<EntityStore, AmbienceTracker> getAmbienceTrackerComponentType() {
        return this.ambienceTrackerComponentType;
    }

    public ComponentType<EntityStore, AmbientEmitterComponent> getAmbientEmitterComponentType() {
        return this.ambientEmitterComponentType;
    }

    public ResourceType<EntityStore, AmbienceResource> getAmbienceResourceType() {
        return this.ambienceResourceType;
    }

    public Model getAmbientEmitterModel() {
        return this.ambientEmitterModel;
    }

    public static class AmbiencePluginConfig {
        @Nonnull
        public static final BuilderCodec<AmbiencePluginConfig> CODEC = ((BuilderCodec.Builder)BuilderCodec.builder(AmbiencePluginConfig.class, AmbiencePluginConfig::new).append(new KeyedCodec("AmbientEmitterModel", (Codec)Codec.STRING), (o, i) -> {
            o.ambientEmitterModel = i;
        }, o -> o.ambientEmitterModel).add()).build();
        private String ambientEmitterModel = "NPC_Spawn_Marker";
    }
}

