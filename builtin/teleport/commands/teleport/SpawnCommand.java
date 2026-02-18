/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.teleport.commands.teleport;

import com.hypixel.hytale.builtin.teleport.commands.teleport.SpawnSetCommand;
import com.hypixel.hytale.builtin.teleport.commands.teleport.SpawnSetDefaultCommand;
import com.hypixel.hytale.builtin.teleport.components.TeleportHistory;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.command.system.exceptions.GeneralCommandException;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.permissions.HytalePermissions;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.spawn.ISpawnProvider;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class SpawnCommand
extends AbstractPlayerCommand {
    @Nonnull
    private final OptionalArg<Integer> spawnIndexArg = this.withOptionalArg("spawnIndex", "server.commands.spawn.index.desc", (ArgumentType)ArgTypes.INTEGER);

    public SpawnCommand() {
        super("spawn", "server.commands.spawn.desc");
        this.requirePermission(HytalePermissions.fromCommand((String)"spawn.self"));
        this.addUsageVariant((AbstractCommand)new SpawnOtherCommand());
        this.addSubCommand((AbstractCommand)new SpawnSetCommand());
        this.addSubCommand((AbstractCommand)new SpawnSetDefaultCommand());
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        Transform spawnTransform = SpawnCommand.resolveSpawn(context, world, playerRef, this.spawnIndexArg);
        TransformComponent transformComponent = (TransformComponent)store.getComponent(ref, TransformComponent.getComponentType());
        assert (transformComponent != null);
        HeadRotation headRotationComponent = (HeadRotation)store.getComponent(ref, HeadRotation.getComponentType());
        assert (headRotationComponent != null);
        Vector3d previousPos = transformComponent.getPosition().clone();
        Vector3f previousRotation = headRotationComponent.getRotation().clone();
        TeleportHistory teleportHistoryComponent = (TeleportHistory)store.ensureAndGetComponent(ref, TeleportHistory.getComponentType());
        teleportHistoryComponent.append(world, previousPos, previousRotation, "World " + world.getName() + "'s spawn");
        Teleport teleportComponent = Teleport.createForPlayer((World)world, (Transform)spawnTransform);
        store.addComponent(ref, Teleport.getComponentType(), (Component)teleportComponent);
        Vector3d position = spawnTransform.getPosition();
        context.sendMessage(Message.translation((String)"server.commands.spawn.teleported").param("x", position.getX()).param("y", position.getY()).param("z", position.getZ()));
    }

    private static Transform resolveSpawn(@Nonnull CommandContext context, @Nonnull World world, @Nonnull PlayerRef playerRef, @Nonnull OptionalArg<Integer> spawnIndexArg) {
        ISpawnProvider spawnProvider = world.getWorldConfig().getSpawnProvider();
        if (spawnIndexArg.provided(context)) {
            int spawnIndex = (Integer)spawnIndexArg.get(context);
            Transform[] spawnPoints = spawnProvider.getSpawnPoints();
            if (spawnIndex < 0 || spawnIndex >= spawnPoints.length) {
                int maxIndex = spawnPoints.length - 1;
                context.sendMessage(Message.translation((String)"server.commands.spawn.indexNotFound").param("maxIndex", maxIndex));
                throw new GeneralCommandException(Message.translation((String)"server.commands.errors.spawnIndexOutOfRange").param("index", spawnIndex).param("maxIndex", maxIndex));
            }
            return spawnPoints[spawnIndex];
        }
        return spawnProvider.getSpawnPoint(world, playerRef.getUuid());
    }

    private static class SpawnOtherCommand
    extends CommandBase {
        private static final Message MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD = Message.translation((String)"server.commands.errors.playerNotInWorld");
        @Nonnull
        private final RequiredArg<PlayerRef> playerArg = this.withRequiredArg("player", "server.commands.argtype.player.desc", (ArgumentType)ArgTypes.PLAYER_REF);
        @Nonnull
        private final OptionalArg<Integer> spawnIndexArg = this.withOptionalArg("spawnIndex", "server.commands.spawn.index.desc", (ArgumentType)ArgTypes.INTEGER);

        SpawnOtherCommand() {
            super("server.commands.spawn.other.desc");
            this.requirePermission(HytalePermissions.fromCommand((String)"spawn.other"));
        }

        protected void executeSync(@Nonnull CommandContext context) {
            PlayerRef targetPlayerRef = (PlayerRef)this.playerArg.get(context);
            Ref ref = targetPlayerRef.getReference();
            if (ref == null || !ref.isValid()) {
                context.sendMessage(MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD);
                return;
            }
            Store store = ref.getStore();
            World world = ((EntityStore)store.getExternalData()).getWorld();
            world.execute(() -> {
                Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
                if (playerComponent == null) {
                    context.sendMessage(MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD);
                    return;
                }
                PlayerRef playerRefComponent = (PlayerRef)store.getComponent(ref, PlayerRef.getComponentType());
                assert (playerRefComponent != null);
                Transform spawn = SpawnCommand.resolveSpawn(context, world, targetPlayerRef, this.spawnIndexArg);
                TransformComponent transformComponent = (TransformComponent)store.getComponent(ref, TransformComponent.getComponentType());
                assert (transformComponent != null);
                HeadRotation headRotationComponent = (HeadRotation)store.getComponent(ref, HeadRotation.getComponentType());
                assert (headRotationComponent != null);
                Vector3d previousPos = transformComponent.getPosition().clone();
                Vector3f previousRotation = headRotationComponent.getRotation().clone();
                TeleportHistory teleportHistoryComponent = (TeleportHistory)store.ensureAndGetComponent(ref, TeleportHistory.getComponentType());
                teleportHistoryComponent.append(world, previousPos, previousRotation, "World " + world.getName() + "'s spawn");
                Teleport teleportComponent = Teleport.createForPlayer((World)world, (Transform)spawn);
                store.addComponent(ref, Teleport.getComponentType(), (Component)teleportComponent);
                Vector3d position = spawn.getPosition();
                context.sendMessage(Message.translation((String)"server.commands.spawn.teleportedOther").param("username", targetPlayerRef.getUsername()).param("x", position.getX()).param("y", position.getY()).param("z", position.getZ()));
            });
        }
    }
}

