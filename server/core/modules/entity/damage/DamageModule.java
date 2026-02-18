/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.entity.damage;

import com.hypixel.hytale.common.plugin.PluginManifest;
import com.hypixel.hytale.component.ComponentRegistryProxy;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.SystemGroupDependency;
import com.hypixel.hytale.component.system.ISystem;
import com.hypixel.hytale.server.core.entity.knockback.KnockbackSystems;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCalculatorSystems;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageSystems;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathSystems;
import com.hypixel.hytale.server.core.modules.entity.damage.DeferredCorpseRemoval;
import com.hypixel.hytale.server.core.modules.entity.damage.RespawnSystems;
import com.hypixel.hytale.server.core.modules.entity.damage.commands.DesyncDamageCommand;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatsModule;
import com.hypixel.hytale.server.core.modules.entityui.EntityUIModule;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.Set;
import javax.annotation.Nonnull;

public class DamageModule
extends JavaPlugin {
    public static final PluginManifest MANIFEST = PluginManifest.corePlugin(DamageModule.class).depends(EntityModule.class).depends(EntityStatsModule.class).depends(EntityUIModule.class).build();
    private static DamageModule instance;
    private ComponentType<EntityStore, DeathComponent> deathComponentType;
    private ComponentType<EntityStore, DeferredCorpseRemoval> deferredCorpseRemovalComponentType;
    private SystemGroup<EntityStore> gatherDamageGroup;
    private SystemGroup<EntityStore> filterDamageGroup;
    private SystemGroup<EntityStore> inspectDamageGroup;

    public static DamageModule get() {
        return instance;
    }

    public DamageModule(@Nonnull JavaPluginInit init) {
        super(init);
        instance = this;
    }

    @Override
    protected void setup() {
        ComponentRegistryProxy<EntityStore> entityStoreRegistry = this.getEntityStoreRegistry();
        this.deathComponentType = entityStoreRegistry.registerComponent(DeathComponent.class, "Death", DeathComponent.CODEC);
        this.deferredCorpseRemovalComponentType = entityStoreRegistry.registerComponent(DeferredCorpseRemoval.class, () -> {
            throw new UnsupportedOperationException("not supported");
        });
        this.gatherDamageGroup = entityStoreRegistry.registerSystemGroup();
        this.filterDamageGroup = entityStoreRegistry.registerSystemGroup();
        this.inspectDamageGroup = entityStoreRegistry.registerSystemGroup();
        entityStoreRegistry.registerSystem((ISystem)new OrderGatherFilter());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.ApplyDamage());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.CanBreathe());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.OutOfWorldDamage());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.FallDamagePlayers());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.FallDamageNPCs());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.FilterPlayerWorldConfig());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.FilterNPCWorldConfig());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.FilterUnkillable());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.PlayerDamageFilterSystem());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.WieldingDamageReduction());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.WieldingKnockbackReduction());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.ArmorKnockbackReduction());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.ArmorDamageReduction());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.HackKnockbackValues());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.RecordLastCombat());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.ApplyParticles());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.ApplySoundEffects());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.HitAnimation());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.TrackLastDamage());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.DamageArmor());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.DamageStamina());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.DamageAttackerTool());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.PlayerHitIndicators());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.ReticleEvents());
        entityStoreRegistry.registerSystem((ISystem)new DamageSystems.EntityUIEvents());
        entityStoreRegistry.registerSystem((ISystem)new KnockbackSystems.ApplyKnockback());
        entityStoreRegistry.registerSystem((ISystem)new KnockbackSystems.ApplyPlayerKnockback());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.ClearHealth());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.ClearInteractions());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.ClearEntityEffects());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.PlayerKilledPlayer());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.DropPlayerDeathItems());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.PlayerDropItemsConfig());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.RunDeathInteractions());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.KillFeed());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.PlayerDeathScreen());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.PlayerDeathMarker());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.CorpseRemoval());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.DeathAnimation());
        entityStoreRegistry.registerSystem((ISystem)new DeathSystems.SpawnedDeathAnimation());
        entityStoreRegistry.registerSystem((ISystem)new RespawnSystems.ResetStatsRespawnSystem());
        entityStoreRegistry.registerSystem((ISystem)new RespawnSystems.ResetPlayerRespawnSystem());
        entityStoreRegistry.registerSystem((ISystem)new RespawnSystems.ClearEntityEffectsRespawnSystem());
        entityStoreRegistry.registerSystem((ISystem)new RespawnSystems.ClearInteractionsRespawnSystem());
        entityStoreRegistry.registerSystem((ISystem)new RespawnSystems.CheckBrokenItemsRespawnSystem());
        entityStoreRegistry.registerSystem((ISystem)new RespawnSystems.ClearRespawnUI());
        entityStoreRegistry.registerSystem((ISystem)new DamageCalculatorSystems.SequenceModifier());
        this.getCommandRegistry().registerCommand(new DesyncDamageCommand());
    }

    public ComponentType<EntityStore, DeathComponent> getDeathComponentType() {
        return this.deathComponentType;
    }

    public ComponentType<EntityStore, DeferredCorpseRemoval> getDeferredCorpseRemovalComponentType() {
        return this.deferredCorpseRemovalComponentType;
    }

    public SystemGroup<EntityStore> getGatherDamageGroup() {
        return this.gatherDamageGroup;
    }

    public SystemGroup<EntityStore> getFilterDamageGroup() {
        return this.filterDamageGroup;
    }

    public SystemGroup<EntityStore> getInspectDamageGroup() {
        return this.inspectDamageGroup;
    }

    @Deprecated
    public static class OrderGatherFilter
    implements ISystem<EntityStore> {
        private final Set<Dependency<EntityStore>> dependencies = Set.of(new SystemGroupDependency(Order.AFTER, DamageModule.get().getGatherDamageGroup()), new SystemGroupDependency(Order.BEFORE, DamageModule.get().getFilterDamageGroup()));

        @Nonnull
        public Set<Dependency<EntityStore>> getDependencies() {
            return this.dependencies;
        }
    }
}

