/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.npc.systems;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.ResourceType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.asset.type.gameplay.DeathConfig;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageEventSystem;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageModule;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathSystems;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerSettings;
import com.hypixel.hytale.server.core.modules.item.ItemModule;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.blackboard.Blackboard;
import com.hypixel.hytale.server.npc.blackboard.view.event.entity.EntityEventType;
import com.hypixel.hytale.server.npc.blackboard.view.event.entity.EntityEventView;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.npc.util.DamageData;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class NPCDamageSystems {

    public static class DropDeathItems
    extends DeathSystems.OnDeathSystem {
        @Nonnull
        private static final Query<EntityStore> QUERY = Query.and((Query[])new Query[]{NPCEntity.getComponentType(), TransformComponent.getComponentType(), HeadRotation.getComponentType(), Query.not((Query)Player.getComponentType())});

        @Nonnull
        public Query<EntityStore> getQuery() {
            return QUERY;
        }

        public void onComponentAdded(@Nonnull Ref<EntityStore> ref, @Nonnull DeathComponent component, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
            ItemModule itemModule;
            String dropListId;
            if (component.getItemsLossMode() != DeathConfig.ItemsLossMode.ALL) {
                return;
            }
            NPCEntity npcComponent = (NPCEntity)commandBuffer.getComponent(ref, NPCEntity.getComponentType());
            assert (npcComponent != null);
            Role role = npcComponent.getRole();
            if (role == null) {
                return;
            }
            ObjectArrayList itemsToDrop = new ObjectArrayList();
            if (role.isPickupDropOnDeath()) {
                Inventory inventory = npcComponent.getInventory();
                itemsToDrop.addAll(inventory.getStorage().dropAllItemStacks());
            }
            if ((dropListId = role.getDropListId()) != null && (itemModule = ItemModule.get()).isEnabled()) {
                List randomItemsToDrop = itemModule.getRandomItemDrops(dropListId);
                itemsToDrop.addAll(randomItemsToDrop);
            }
            if (!itemsToDrop.isEmpty()) {
                TransformComponent transformComponent = (TransformComponent)store.getComponent(ref, TransformComponent.getComponentType());
                assert (transformComponent != null);
                Vector3d position = transformComponent.getPosition();
                HeadRotation headRotationComponent = (HeadRotation)store.getComponent(ref, HeadRotation.getComponentType());
                assert (headRotationComponent != null);
                Vector3f headRotation = headRotationComponent.getRotation();
                Vector3d dropPosition = position.clone().add(0.0, 1.0, 0.0);
                Holder[] drops = ItemComponent.generateItemDrops(store, (List)itemsToDrop, (Vector3d)dropPosition, (Vector3f)headRotation.clone());
                commandBuffer.addEntities(drops, AddReason.SPAWN);
            }
        }
    }

    public static class DamageReceivedEventViewSystem
    extends DamageEventSystem {
        @Nonnull
        private final ComponentType<EntityStore, Player> playerComponentType = Player.getComponentType();
        @Nonnull
        private final ComponentType<EntityStore, TransformComponent> transformComponentType = TransformComponent.getComponentType();
        @Nonnull
        private final ResourceType<EntityStore, Blackboard> blackboardResourceType = Blackboard.getResourceType();
        @Nonnull
        private final Query<EntityStore> query = Query.and((Query[])new Query[]{Query.or((Query[])new Query[]{NPCEntity.getComponentType(), this.playerComponentType}), this.transformComponentType});

        @Nullable
        public SystemGroup<EntityStore> getGroup() {
            return DamageModule.get().getInspectDamageGroup();
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull Damage damage) {
            PlayerSettings playerSettingsComponent;
            TransformComponent transformComponent = (TransformComponent)archetypeChunk.getComponent(index, this.transformComponentType);
            assert (transformComponent != null);
            Blackboard blackboard = (Blackboard)commandBuffer.getResource(this.blackboardResourceType);
            EntityEventView view = blackboard.getView(EntityEventView.class, ChunkUtil.chunkCoordinate((double)transformComponent.getPosition().x), ChunkUtil.chunkCoordinate((double)transformComponent.getPosition().z));
            Damage.Source source = damage.getSource();
            if (!(source instanceof Damage.EntitySource)) {
                return;
            }
            Damage.EntitySource entitySource = (Damage.EntitySource)source;
            Ref sourceRef = entitySource.getRef();
            if (!sourceRef.isValid()) {
                return;
            }
            Player sourcePlayerComponent = (Player)commandBuffer.getComponent(sourceRef, Player.getComponentType());
            if (!(sourcePlayerComponent == null || sourcePlayerComponent.getGameMode() != GameMode.Creative || (playerSettingsComponent = (PlayerSettings)commandBuffer.getComponent(sourceRef, PlayerSettings.getComponentType())) != null && playerSettingsComponent.creativeSettings().allowNPCDetection())) {
                return;
            }
            view.processAttackedEvent((Ref<EntityStore>)archetypeChunk.getReferenceTo(index), (Ref<EntityStore>)sourceRef, (ComponentAccessor<EntityStore>)commandBuffer, EntityEventType.DAMAGE);
        }
    }

    public static class DamageDealtSystem
    extends DamageEventSystem {
        @Nullable
        public SystemGroup<EntityStore> getGroup() {
            return DamageModule.get().getInspectDamageGroup();
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return Archetype.empty();
        }

        public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull Damage damage) {
            Damage.Source source = damage.getSource();
            if (!(source instanceof Damage.EntitySource)) {
                return;
            }
            Damage.EntitySource entitySource = (Damage.EntitySource)source;
            Ref sourceRef = entitySource.getRef();
            if (!sourceRef.isValid()) {
                return;
            }
            NPCEntity sourceNpcComponent = (NPCEntity)commandBuffer.getComponent(sourceRef, NPCEntity.getComponentType());
            if (sourceNpcComponent != null) {
                sourceNpcComponent.getDamageData().onInflictedDamage((Ref<EntityStore>)archetypeChunk.getReferenceTo(index), damage.getAmount());
            }
        }
    }

    public static class DamageReceivedSystem
    extends DamageEventSystem {
        @Nonnull
        private final Query<EntityStore> query = NPCEntity.getComponentType();

        @Nullable
        public SystemGroup<EntityStore> getGroup() {
            return DamageModule.get().getInspectDamageGroup();
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull Damage damage) {
            NPCEntity npcComponent = (NPCEntity)archetypeChunk.getComponent(index, NPCEntity.getComponentType());
            assert (npcComponent != null);
            DamageData damageData = npcComponent.getDamageData();
            damageData.onSufferedDamage(commandBuffer, damage);
        }
    }

    public static class FilterDamageSystem
    extends DamageEventSystem {
        @Nonnull
        private final Query<EntityStore> query = NPCEntity.getComponentType();

        @Nullable
        public SystemGroup<EntityStore> getGroup() {
            return DamageModule.get().getFilterDamageGroup();
        }

        @Nonnull
        public Query<EntityStore> getQuery() {
            return this.query;
        }

        public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer, @Nonnull Damage damage) {
            NPCEntity npcComponent = (NPCEntity)archetypeChunk.getComponent(index, NPCEntity.getComponentType());
            assert (npcComponent != null);
            Damage.Source source = damage.getSource();
            if (!(source instanceof Damage.EntitySource)) {
                return;
            }
            Damage.EntitySource entitySource = (Damage.EntitySource)source;
            Ref sourceRef = entitySource.getRef();
            if (!sourceRef.isValid()) {
                return;
            }
            if (!npcComponent.getCanCauseDamage((Ref<EntityStore>)sourceRef, (ComponentAccessor<EntityStore>)commandBuffer)) {
                damage.setCancelled(true);
            }
        }
    }
}

