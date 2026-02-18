/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.teleport.commands.warp;

import com.hypixel.hytale.builtin.teleport.TeleportPlugin;
import com.hypixel.hytale.builtin.teleport.Warp;
import com.hypixel.hytale.builtin.teleport.WarpListPage;
import com.hypixel.hytale.builtin.teleport.commands.warp.WarpCommand;
import com.hypixel.hytale.common.util.ListUtil;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.permissions.HytalePermissions;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.sneakythrow.SneakyThrow;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

public class WarpListCommand
extends CommandBase {
    private static final int WARPS_PER_LIST_PAGE = 8;
    private static final Message MESSAGE_COMMANDS_TELEPORT_WARP_NOT_LOADED = Message.translation((String)"server.commands.teleport.warp.notLoaded");
    private static final Message MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD = Message.translation((String)"server.commands.errors.playerNotInWorld");
    private static final Message MESSAGE_COMMANDS_TELEPORT_WARP_NO_WARPS = Message.translation((String)"server.commands.teleport.warp.noWarps");
    private static final Message MESSAGE_COMMANDS_TELEPORT_WARP_PAGE_NUM_TOO_HIGH = Message.translation((String)"server.commands.teleport.warp.pageNumTooHigh");
    @Nonnull
    private final OptionalArg<Integer> pageArg = this.withOptionalArg("page", "server.commands.warp.list.page.desc", (ArgumentType)ArgTypes.INTEGER);

    public WarpListCommand() {
        super("list", "server.commands.warp.list.desc");
        this.requirePermission(HytalePermissions.fromCommand((String)"warp.list"));
    }

    protected void executeSync(@Nonnull CommandContext context) {
        int pageNumber;
        if (!TeleportPlugin.get().isWarpsLoaded()) {
            context.sendMessage(MESSAGE_COMMANDS_TELEPORT_WARP_NOT_LOADED);
            return;
        }
        Map<String, Warp> warps = TeleportPlugin.get().getWarps();
        if (context.isPlayer() && !this.pageArg.provided(context)) {
            Ref ref = context.senderAsPlayerRef();
            if (ref == null || !ref.isValid()) {
                context.sendMessage(MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD);
                return;
            }
            Store store = ref.getStore();
            World playerWorld = ((EntityStore)store.getExternalData()).getWorld();
            playerWorld.execute(() -> {
                Player playerComponent = (Player)store.getComponent(ref, Player.getComponentType());
                assert (playerComponent != null);
                PlayerRef playerRefComponent = (PlayerRef)store.getComponent(ref, PlayerRef.getComponentType());
                assert (playerRefComponent != null);
                playerComponent.getPageManager().openCustomPage(ref, store, (CustomUIPage)new WarpListPage(playerRefComponent, warps, warp -> {
                    try {
                        WarpCommand.tryGo(context, warp, (Ref<EntityStore>)ref, (Store<EntityStore>)store);
                    }
                    catch (Exception e) {
                        throw SneakyThrow.sneakyThrow((Throwable)e);
                    }
                }));
            });
            return;
        }
        if (warps.isEmpty()) {
            context.sendMessage(MESSAGE_COMMANDS_TELEPORT_WARP_NO_WARPS);
            return;
        }
        int n = pageNumber = this.pageArg.provided(context) ? (Integer)this.pageArg.get(context) : 1;
        if (pageNumber < 1) {
            context.sendMessage(Message.translation((String)"server.commands.teleport.warp.pageNumTooLow").param("page", pageNumber));
            return;
        }
        ObjectArrayList innerWarps = new ObjectArrayList(warps.values());
        innerWarps.sort((o1, o2) -> o2.getCreationDate().compareTo(o1.getCreationDate()));
        List paginated = ListUtil.partition((List)innerWarps, (int)8);
        if (paginated.size() < pageNumber) {
            context.sendMessage(MESSAGE_COMMANDS_TELEPORT_WARP_PAGE_NUM_TOO_HIGH);
        } else {
            context.sendMessage(Message.translation((String)"server.commands.teleport.warp.listHeader").param("page", pageNumber).param("pages", paginated.size()));
            int startIndex = (pageNumber - 1) * 8;
            List page = (List)paginated.get(pageNumber - 1);
            int i = 1;
            for (Warp w : page) {
                context.sendMessage(Message.translation((String)"server.commands.teleport.warp.listEntry").param("index", startIndex + i).param("name", w.getId()).param("creator", w.getCreator()));
                ++i;
            }
        }
    }
}

