/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.mounts;

import com.hypixel.hytale.builtin.mounts.BlockMountComponent;
import com.hypixel.hytale.builtin.mounts.MountGamePacketHandler;
import com.hypixel.hytale.builtin.mounts.MountSystems;
import com.hypixel.hytale.builtin.mounts.MountedByComponent;
import com.hypixel.hytale.builtin.mounts.MountedComponent;
import com.hypixel.hytale.builtin.mounts.NPCMountComponent;
import com.hypixel.hytale.builtin.mounts.NPCMountSystems;
import com.hypixel.hytale.builtin.mounts.commands.MountCommand;
import com.hypixel.hytale.builtin.mounts.interactions.MountInteraction;
import com.hypixel.hytale.builtin.mounts.interactions.SeatingInteraction;
import com.hypixel.hytale.builtin.mounts.interactions.SpawnMinecartInteraction;
import com.hypixel.hytale.builtin.mounts.minecart.MinecartComponent;
import com.hypixel.hytale.builtin.mounts.npc.builders.BuilderActionMount;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentRegistryProxy;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.system.ISystem;
import com.hypixel.hytale.protocol.ToClientPacket;
import com.hypixel.hytale.protocol.packets.interaction.DismountNPC;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.entity.movement.MovementStatesComponent;
import com.hypixel.hytale.server.core.io.ServerManager;
import com.hypixel.hytale.server.core.modules.entity.component.Interactable;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerInput;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.modules.entity.tracker.EntityTrackerSystems;
import com.hypixel.hytale.server.core.modules.entity.tracker.NetworkId;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.modules.time.TimeResource;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.prefab.PrefabCopyableComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.NPCPlugin;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.systems.RoleChangeSystem;
import javax.annotation.Nonnull;

public class MountPlugin
extends JavaPlugin {
    private static MountPlugin instance;
    private ComponentType<ChunkStore, BlockMountComponent> blockMountComponentType;
    private ComponentType<EntityStore, NPCMountComponent> mountComponentType;
    private ComponentType<EntityStore, MountedComponent> mountedComponentType;
    private ComponentType<EntityStore, MountedByComponent> mountedByComponentType;
    private ComponentType<EntityStore, MinecartComponent> minecartComponentType;

    public static MountPlugin getInstance() {
        return instance;
    }

    public MountPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    public ComponentType<EntityStore, NPCMountComponent> getMountComponentType() {
        return this.mountComponentType;
    }

    public ComponentType<EntityStore, MountedComponent> getMountedComponentType() {
        return this.mountedComponentType;
    }

    public ComponentType<EntityStore, MountedByComponent> getMountedByComponentType() {
        return this.mountedByComponentType;
    }

    public ComponentType<EntityStore, MinecartComponent> getMinecartComponentType() {
        return this.minecartComponentType;
    }

    protected void setup() {
        ComponentRegistryProxy entityStoreRegistry = this.getEntityStoreRegistry();
        instance = this;
        this.blockMountComponentType = this.getChunkStoreRegistry().registerComponent(BlockMountComponent.class, BlockMountComponent::new);
        NPCPlugin.get().registerCoreComponentType("Mount", BuilderActionMount::new);
        this.mountComponentType = entityStoreRegistry.registerComponent(NPCMountComponent.class, "Mount", NPCMountComponent.CODEC);
        this.mountedComponentType = entityStoreRegistry.registerComponent(MountedComponent.class, () -> {
            throw new UnsupportedOperationException("Mounted component cannot be default constructed");
        });
        this.mountedByComponentType = entityStoreRegistry.registerComponent(MountedByComponent.class, MountedByComponent::new);
        this.minecartComponentType = entityStoreRegistry.registerComponent(MinecartComponent.class, "Minecart", MinecartComponent.CODEC);
        ComponentType<EntityStore, NPCEntity> npcEntityComponentType = NPCEntity.getComponentType();
        ComponentType networkIdComponentType = NetworkId.getComponentType();
        ComponentType playerComponentType = Player.getComponentType();
        ComponentType visibleComponentType = EntityTrackerSystems.Visible.getComponentType();
        ComponentType playerInputComponentType = PlayerInput.getComponentType();
        ComponentType movementStatesComponentType = MovementStatesComponent.getComponentType();
        ComponentType transformComponentType = TransformComponent.getComponentType();
        ComponentType teleportComponentType = Teleport.getComponentType();
        ComponentType deathComponentType = DeathComponent.getComponentType();
        ComponentType interactableComponentType = Interactable.getComponentType();
        ComponentType prefabCopyableComponentType = PrefabCopyableComponent.getComponentType();
        ResourceType timeResourceType = TimeResource.getResourceType();
        entityStoreRegistry.registerSystem((ISystem)new NPCMountSystems.OnAdd(this.mountComponentType, npcEntityComponentType, (ComponentType<EntityStore, NetworkId>)networkIdComponentType));
        entityStoreRegistry.registerSystem((ISystem)new NPCMountSystems.DismountOnPlayerDeath((ComponentType<EntityStore, Player>)playerComponentType));
        entityStoreRegistry.registerSystem((ISystem)new NPCMountSystems.DismountOnMountDeath(this.mountComponentType));
        entityStoreRegistry.registerSystem((ISystem)new NPCMountSystems.OnPlayerRemove((ComponentType<EntityStore, Player>)playerComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.TrackerUpdate((ComponentType<EntityStore, EntityTrackerSystems.Visible>)visibleComponentType, this.mountedComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.TrackerRemove(this.mountedComponentType, (ComponentType<EntityStore, EntityTrackerSystems.Visible>)visibleComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.RemoveMountedBy(this.mountedByComponentType, this.mountedComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.RemoveMounted(this.mountedComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.RemoveMountedHolder(this.mountedComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.TeleportMountedEntity(this.mountedComponentType, (ComponentType<EntityStore, Teleport>)teleportComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.MountedEntityDeath(this.mountedComponentType, (ComponentType<EntityStore, DeathComponent>)deathComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.PlayerMount(this.mountedComponentType, (ComponentType<EntityStore, PlayerInput>)playerInputComponentType, (ComponentType<EntityStore, NetworkId>)networkIdComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.HandleMountInput(this.mountedComponentType, (ComponentType<EntityStore, PlayerInput>)playerInputComponentType, (ComponentType<EntityStore, MovementStatesComponent>)movementStatesComponentType, (ComponentType<EntityStore, TransformComponent>)transformComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.TrackedMounted(this.mountedComponentType, this.mountedByComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.EnsureMinecartComponents(this.minecartComponentType, (ComponentType<EntityStore, Interactable>)interactableComponentType, (ComponentType<EntityStore, NetworkId>)networkIdComponentType, (ComponentType<EntityStore, PrefabCopyableComponent>)prefabCopyableComponentType));
        entityStoreRegistry.registerSystem((ISystem)new MountSystems.OnMinecartHit(this.minecartComponentType, (ComponentType<EntityStore, TransformComponent>)transformComponentType, (ComponentType<EntityStore, Player>)playerComponentType, (ResourceType<EntityStore, TimeResource>)timeResourceType));
        this.getChunkStoreRegistry().registerSystem((ISystem)new MountSystems.RemoveBlockSeat(this.blockMountComponentType, this.mountedComponentType));
        ServerManager.get().registerSubPacketHandlers(MountGamePacketHandler::new);
        this.getCommandRegistry().registerCommand((AbstractCommand)new MountCommand());
        Interaction.CODEC.register("SpawnMinecart", SpawnMinecartInteraction.class, SpawnMinecartInteraction.CODEC);
        Interaction.CODEC.register("Mount", MountInteraction.class, MountInteraction.CODEC);
        Interaction.CODEC.register("Seating", SeatingInteraction.class, SeatingInteraction.CODEC);
    }

    public ComponentType<ChunkStore, BlockMountComponent> getBlockMountComponentType() {
        return this.blockMountComponentType;
    }

    public static void checkDismountNpc(@Nonnull ComponentAccessor<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull Player playerComponent) {
        int mountEntityId = playerComponent.getMountEntityId();
        if (mountEntityId == 0) {
            return;
        }
        playerComponent.setMountEntityId(0);
        MountPlugin.dismountNpc(store, ref, mountEntityId);
    }

    private static void dismountNpc(@Nonnull ComponentAccessor<EntityStore> store, @Nonnull Ref<EntityStore> playerRef, int mountEntityId) {
        Ref entityReference = ((EntityStore)store.getExternalData()).getRefFromNetworkId(mountEntityId);
        if (entityReference == null || !entityReference.isValid()) {
            return;
        }
        NPCMountComponent mountComponent = (NPCMountComponent)store.getComponent(entityReference, NPCMountComponent.getComponentType());
        assert (mountComponent != null);
        MountPlugin.resetOriginalMountRole((Ref<EntityStore>)entityReference, store, mountComponent);
        MountPlugin.resetOriginalPlayerMovementSettings(playerRef, store);
    }

    private static void resetOriginalMountRole(@Nonnull Ref<EntityStore> entityReference, @Nonnull ComponentAccessor<EntityStore> store, @Nonnull NPCMountComponent mountComponent) {
        NPCEntity npcComponent = (NPCEntity)store.getComponent(entityReference, NPCEntity.getComponentType());
        assert (npcComponent != null);
        RoleChangeSystem.requestRoleChange(entityReference, npcComponent.getRole(), mountComponent.getOriginalRoleIndex(), false, "Idle", null, store);
        store.removeComponent(entityReference, NPCMountComponent.getComponentType());
    }

    public static void resetOriginalPlayerMovementSettings(@Nonnull Ref<EntityStore> ref, @Nonnull ComponentAccessor<EntityStore> store) {
        PlayerRef playerRef = (PlayerRef)store.getComponent(ref, PlayerRef.getComponentType());
        if (playerRef == null) {
            return;
        }
        playerRef.getPacketHandler().write((ToClientPacket)new DismountNPC());
        MovementManager movementManagerComponent = (MovementManager)store.getComponent(ref, MovementManager.getComponentType());
        assert (movementManagerComponent != null);
        movementManagerComponent.resetDefaultsAndUpdate(ref, store);
    }
}

