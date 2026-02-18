/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.beds.respawn;

import com.hypixel.hytale.builtin.beds.respawn.RespawnPointPage;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.data.PlayerRespawnPointData;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.meta.state.RespawnBlock;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

public class SetNameRespawnPointPage
extends RespawnPointPage {
    @Nonnull
    private final Vector3i respawnBlockPosition;
    @Nonnull
    private final RespawnBlock respawnBlock;

    public SetNameRespawnPointPage(@Nonnull PlayerRef playerRef, @Nonnull InteractionType interactionType, @Nonnull Vector3i respawnBlockPosition, @Nonnull RespawnBlock respawnBlock) {
        super(playerRef, interactionType);
        this.respawnBlockPosition = respawnBlockPosition;
        this.respawnBlock = respawnBlock;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder commandBuilder, @Nonnull UIEventBuilder eventBuilder, @Nonnull Store<EntityStore> store) {
        commandBuilder.append("Pages/NameRespawnPointPage.ui");
        Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
        if (playerComponent == null) {
            return;
        }
        PlayerRef playerRefComponent = (PlayerRef)store.getComponent(ref, PlayerRef.getComponentType());
        if (playerRefComponent == null) {
            return;
        }
        World world = ((EntityStore)store.getExternalData()).getWorld();
        PlayerRespawnPointData[] respawnPoints = playerComponent.getPlayerConfigData().getPerWorldData(world.getName()).getRespawnPoints();
        String respawnPointName = null;
        if (respawnPoints != null) {
            for (PlayerRespawnPointData respawnPoint : respawnPoints) {
                if (!respawnPoint.getBlockPosition().equals((Object)this.respawnBlockPosition)) continue;
                respawnPointName = respawnPoint.getName();
                break;
            }
        }
        if (respawnPointName == null) {
            commandBuilder.set("#NameInput.Value", Message.translation((String)"server.customUI.defaultRespawnPointName").param("name", playerRefComponent.getUsername()));
        } else {
            commandBuilder.set("#NameInput.Value", respawnPointName);
        }
        eventBuilder.addEventBinding(CustomUIEventBindingType.Activating, "#SetButton", EventData.of((String)"@RespawnPointName", (String)"#NameInput.Value"));
        eventBuilder.addEventBinding(CustomUIEventBindingType.Activating, "#CancelButton", EventData.of((String)"Action", (String)"Cancel"));
    }

    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull RespawnPointPage.RespawnPointEventData data) {
        Player playerComponent;
        String respawnPointName = data.getRespawnPointName();
        if (respawnPointName != null) {
            this.setRespawnPointForPlayer(ref, store, this.respawnBlockPosition, this.respawnBlock, respawnPointName, new PlayerRespawnPointData[0]);
        } else if ("Cancel".equals(data.getAction()) && (playerComponent = (Player)store.getComponent(ref, Player.getComponentType())) != null) {
            playerComponent.getPageManager().setPage(ref, store, Page.None);
        }
    }
}

