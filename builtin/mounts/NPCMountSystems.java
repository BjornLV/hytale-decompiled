/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.mounts;

import com.hypixel.hytale.builtin.mounts.MountPlugin;
import com.hypixel.hytale.builtin.mounts.NPCMountComponent;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.protocol.ToClientPacket;
import com.hypixel.hytale.protocol.packets.interaction.MountNPC;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.Interactable;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathSystems;
import com.hypixel.hytale.server.core.modules.entity.tracker.NetworkId;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.systems.RoleChangeSystem;
import javax.annotation.Nonnull;

public class NPCMountSystems {

    public static class OnPlayerRemove
    extends RefSystem<EntityStore> {
        @Nonnull
        private final ComponentType<EntityStore, Player> playerComponentType;

        public OnPlayerRemove(@Nonnull ComponentType<EntityStore, Player> playerComponentType) {
            this.playerComponentType = playerComponentType;
        }

        public void onEntityAdded(@Nonnull Ref<EntityStore> ref, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }

        public void onEntityRemove(@Nonnull Ref<EntityStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            Player player = (Player)commandBuffer.getComponent(ref, this.playerComponentType);
            assert (player != null);
            MountPlugin.checkDismountNpc(commandBuffer, ref, player);
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.playerComponentType;
        }
    }

    public static class DismountOnMountDeath
    extends DeathSystems.OnDeathSystem {
        @Nonnull
        private final ComponentType<EntityStore, NPCMountComponent> npcMountComponentType;

        public DismountOnMountDeath(@Nonnull ComponentType<EntityStore, NPCMountComponent> npcMountComponentType) {
            this.npcMountComponentType = npcMountComponentType;
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.npcMountComponentType;
        }

        public void onComponentAdded(@Nonnull Ref<EntityStore> ref, @Nonnull DeathComponent component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            Ref playerEntityRef;
            NPCMountComponent mountComponent = (NPCMountComponent)store.getComponent(ref, this.npcMountComponentType);
            assert (mountComponent != null);
            PlayerRef playerRef = mountComponent.getOwnerPlayerRef();
            if (playerRef != null && (playerEntityRef = playerRef.getReference()) != null && playerEntityRef.isValid()) {
                MountPlugin.resetOriginalPlayerMovementSettings((Ref<EntityStore>)playerEntityRef, store);
            }
        }
    }

    public static class DismountOnPlayerDeath
    extends DeathSystems.OnDeathSystem {
        @Nonnull
        private final ComponentType<EntityStore, Player> playerComponentType;

        public DismountOnPlayerDeath(@Nonnull ComponentType<EntityStore, Player> playerComponentType) {
            this.playerComponentType = playerComponentType;
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.playerComponentType;
        }

        public void onComponentAdded(@Nonnull Ref<EntityStore> ref, @Nonnull DeathComponent component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            Player playerComponent = (Player)store.getComponent(ref, this.playerComponentType);
            assert (playerComponent != null);
            MountPlugin.checkDismountNpc(commandBuffer, ref, playerComponent);
        }
    }

    public static class OnAdd
    extends RefSystem<EntityStore> {
        @Nonnull
        private final ComponentType<EntityStore, NPCMountComponent> mountComponentType;
        @Nonnull
        private final ComponentType<EntityStore, NPCEntity> npcEntityComponentType;
        @Nonnull
        private final ComponentType<EntityStore, NetworkId> networkIdComponentType;
        @Nonnull
        private final Query<EntityStore> query;

        public OnAdd(@Nonnull ComponentType<EntityStore, NPCMountComponent> mountComponentType, @Nonnull ComponentType<EntityStore, NPCEntity> npcEntityComponentType, @Nonnull ComponentType<EntityStore, NetworkId> networkIdComponentType) {
            this.mountComponentType = mountComponentType;
            this.npcEntityComponentType = npcEntityComponentType;
            this.networkIdComponentType = networkIdComponentType;
            this.query = Query.and((Query[])new Query[]{mountComponentType, npcEntityComponentType, networkIdComponentType});
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public void onEntityAdded(@Nonnull Ref<EntityStore> ref, @Nonnull AddReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            NPCMountComponent mountComponent = (NPCMountComponent)store.getComponent(ref, this.mountComponentType);
            assert (mountComponent != null);
            PlayerRef playerRef = mountComponent.getOwnerPlayerRef();
            if (playerRef == null) {
                this.resetOriginalRoleMount(ref, store, commandBuffer, mountComponent);
                return;
            }
            NPCEntity npcComponent = (NPCEntity)store.getComponent(ref, this.npcEntityComponentType);
            assert (npcComponent != null);
            NetworkId networkIdComponent = (NetworkId)store.getComponent(ref, this.networkIdComponentType);
            assert (networkIdComponent != null);
            int networkId = networkIdComponent.getId();
            MountNPC packet = new MountNPC(mountComponent.getAnchorX(), mountComponent.getAnchorY(), mountComponent.getAnchorZ(), networkId);
            Player playerComponent = (Player)playerRef.getComponent(Player.getComponentType());
            if (playerComponent == null) {
                return;
            }
            playerComponent.setMountEntityId(networkId);
            playerRef.getPacketHandler().write((ToClientPacket)packet);
            commandBuffer.removeComponent(ref, Interactable.getComponentType());
        }

        private void resetOriginalRoleMount(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull NPCMountComponent mountComponent) {
            NPCEntity npcComponent = (NPCEntity)store.getComponent(ref, this.npcEntityComponentType);
            assert (npcComponent != null);
            RoleChangeSystem.requestRoleChange(ref, npcComponent.getRole(), mountComponent.getOriginalRoleIndex(), false, "Idle", null, store);
            commandBuffer.removeComponent(ref, this.mountComponentType);
            commandBuffer.ensureComponent(ref, Interactable.getComponentType());
        }

        public void onEntityRemove(@Nonnull Ref<EntityStore> ref, @Nonnull RemoveReason reason, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        }
    }
}

