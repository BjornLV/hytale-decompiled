/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.npc.systems;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.SystemDependency;
import com.hypixel.hytale.component.dependency.SystemTypeDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.modules.debug.DebugUtils;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.physics.component.Velocity;
import com.hypixel.hytale.server.core.modules.physics.systems.GenericVelocityInstructionSystem;
import com.hypixel.hytale.server.core.modules.splitvelocity.VelocityConfig;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.role.Role;
import java.util.Set;
import javax.annotation.Nonnull;

public class NPCVelocityInstructionSystem
extends EntityTickingSystem<EntityStore> {
    @Nonnull
    private final Set<Dependency<EntityStore>> dependencies = Set.of(new SystemDependency(Order.BEFORE, GenericVelocityInstructionSystem.class), new SystemTypeDependency(Order.AFTER, EntityModule.get().getVelocityModifyingSystemType()));
    @Nonnull
    private final Query<EntityStore> query = Query.and((Query[])new Query[]{NPCEntity.getComponentType(), Velocity.getComponentType()});

    public void tick(float dt, int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        NPCEntity npcComponent = (NPCEntity)archetypeChunk.getComponent(index, NPCEntity.getComponentType());
        assert (npcComponent != null);
        Role role = npcComponent.getRole();
        if (role == null) {
            return;
        }
        Velocity velocityComponent = (Velocity)archetypeChunk.getComponent(index, Velocity.getComponentType());
        assert (velocityComponent != null);
        block4: for (Velocity.Instruction instruction : velocityComponent.getInstructions()) {
            switch (instruction.getType()) {
                case Set: {
                    TransformComponent transformComponent;
                    Vector3d velocity = instruction.getVelocity();
                    VelocityConfig velocityConfig = instruction.getConfig();
                    role.processSetVelocityInstruction(velocity, velocityConfig);
                    if (!DebugUtils.DISPLAY_FORCES || (transformComponent = (TransformComponent)archetypeChunk.getComponent(index, TransformComponent.getComponentType())) == null) continue block4;
                    World world = ((EntityStore)commandBuffer.getExternalData()).getWorld();
                    DebugUtils.addForce((World)world, (Vector3d)transformComponent.getPosition(), (Vector3d)velocity, (VelocityConfig)velocityConfig);
                    break;
                }
                case Add: {
                    TransformComponent transformComponent;
                    Vector3d velocity = instruction.getVelocity();
                    VelocityConfig velocityConfig = instruction.getConfig();
                    role.processAddVelocityInstruction(velocity, velocityConfig);
                    if (!DebugUtils.DISPLAY_FORCES || (transformComponent = (TransformComponent)archetypeChunk.getComponent(index, TransformComponent.getComponentType())) == null) break;
                    World world = ((EntityStore)commandBuffer.getExternalData()).getWorld();
                    DebugUtils.addForce((World)world, (Vector3d)transformComponent.getPosition(), (Vector3d)velocity, (VelocityConfig)velocityConfig);
                }
            }
        }
        velocityComponent.getInstructions().clear();
    }

    @Nonnull
    public Set<Dependency<EntityStore>> getDependencies() {
        return this.dependencies;
    }

    @Nonnull
    public Query<EntityStore> getQuery() {
        return this.query;
    }
}

