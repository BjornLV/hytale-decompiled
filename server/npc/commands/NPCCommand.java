/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.npc.commands;

import com.hypixel.hytale.common.util.StringUtil;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.command.system.CommandUtil;
import com.hypixel.hytale.server.core.command.system.ParseResult;
import com.hypixel.hytale.server.core.command.system.arguments.types.SingleArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.suggestion.SuggestionResult;
import com.hypixel.hytale.server.flock.commands.NPCFlockCommand;
import com.hypixel.hytale.server.npc.NPCPlugin;
import com.hypixel.hytale.server.npc.asset.builder.BuilderInfo;
import com.hypixel.hytale.server.npc.commands.NPCAllCommand;
import com.hypixel.hytale.server.npc.commands.NPCAppearanceCommand;
import com.hypixel.hytale.server.npc.commands.NPCAttackCommand;
import com.hypixel.hytale.server.npc.commands.NPCBenchmarkCommand;
import com.hypixel.hytale.server.npc.commands.NPCBlackboardCommand;
import com.hypixel.hytale.server.npc.commands.NPCCleanCommand;
import com.hypixel.hytale.server.npc.commands.NPCDebugCommand;
import com.hypixel.hytale.server.npc.commands.NPCDumpCommand;
import com.hypixel.hytale.server.npc.commands.NPCFreezeCommand;
import com.hypixel.hytale.server.npc.commands.NPCGiveCommand;
import com.hypixel.hytale.server.npc.commands.NPCMessageCommand;
import com.hypixel.hytale.server.npc.commands.NPCPathCommand;
import com.hypixel.hytale.server.npc.commands.NPCRoleCommand;
import com.hypixel.hytale.server.npc.commands.NPCRunTestsCommand;
import com.hypixel.hytale.server.npc.commands.NPCSensorStatsCommand;
import com.hypixel.hytale.server.npc.commands.NPCSpawnCommand;
import com.hypixel.hytale.server.npc.commands.NPCStepCommand;
import com.hypixel.hytale.server.npc.commands.NPCTestCommand;
import com.hypixel.hytale.server.npc.commands.NPCThawCommand;
import java.awt.Color;
import java.util.List;
import javax.annotation.Nonnull;

public class NPCCommand
extends AbstractCommandCollection {
    public static final SingleArgumentType<BuilderInfo> NPC_ROLE = new SingleArgumentType<BuilderInfo>("server.commands.parsing.argtype.npcrole.name", "server.commands.parsing.argtype.npcrole.usage", new String[0]){

        public BuilderInfo parse(@Nonnull String input, @Nonnull ParseResult parseResult) {
            try {
                NPCPlugin npcPlugin = NPCPlugin.get();
                int index = npcPlugin.getIndex(input);
                if (index == Integer.MIN_VALUE) {
                    List<String> roles = npcPlugin.getRoleTemplateNames(false);
                    parseResult.fail(Message.translation((String)"server.commands.notfound").param("type", "NPC Role").param("id", input).color(Color.RED), new Message[]{Message.translation((String)"server.general.failed.didYouMean").param("choices", StringUtil.sortByFuzzyDistance((String)input, roles, (int)CommandUtil.RECOMMEND_COUNT).toString())});
                    return null;
                }
                BuilderInfo builderInfo = npcPlugin.getRoleBuilderInfo(index);
                if (builderInfo == null) {
                    parseResult.fail(Message.translation((String)"server.commands.notfound").param("type", "NPC Role").param("id", input).color(Color.RED));
                    return null;
                }
                return builderInfo;
            }
            catch (Exception e) {
                parseResult.fail(Message.translation((String)"server.commands.notfound").param("type", "NPC Role").param("id", input).color(Color.RED));
                return null;
            }
        }

        public void suggest(@Nonnull CommandSender sender, @Nonnull String textAlreadyEntered, int numParametersTyped, @Nonnull SuggestionResult result) {
            try {
                NPCPlugin npcPlugin = NPCPlugin.get();
                List<String> roles = npcPlugin.getRoleTemplateNames(false);
                textAlreadyEntered = textAlreadyEntered.toLowerCase();
                for (String role : roles) {
                    if (!role.toLowerCase().startsWith(textAlreadyEntered)) continue;
                    result.suggest(role);
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    };

    public NPCCommand() {
        super("npc", "server.commands.npc");
        this.addSubCommand((AbstractCommand)new NPCAllCommand());
        this.addSubCommand((AbstractCommand)new NPCAppearanceCommand());
        this.addSubCommand((AbstractCommand)new NPCAttackCommand());
        this.addSubCommand((AbstractCommand)new NPCBenchmarkCommand());
        this.addSubCommand((AbstractCommand)new NPCBlackboardCommand());
        this.addSubCommand((AbstractCommand)new NPCCleanCommand());
        this.addSubCommand((AbstractCommand)new NPCDebugCommand());
        this.addSubCommand((AbstractCommand)new NPCDumpCommand());
        this.addSubCommand((AbstractCommand)new NPCFlockCommand());
        this.addSubCommand((AbstractCommand)new NPCFreezeCommand());
        this.addSubCommand((AbstractCommand)new NPCGiveCommand());
        this.addSubCommand((AbstractCommand)new NPCPathCommand());
        this.addSubCommand((AbstractCommand)new NPCRoleCommand());
        this.addSubCommand((AbstractCommand)new NPCRunTestsCommand());
        this.addSubCommand((AbstractCommand)new NPCSensorStatsCommand());
        this.addSubCommand((AbstractCommand)new NPCSpawnCommand());
        this.addSubCommand((AbstractCommand)new NPCStepCommand());
        this.addSubCommand((AbstractCommand)new NPCTestCommand());
        this.addSubCommand((AbstractCommand)new NPCThawCommand());
        this.addSubCommand((AbstractCommand)new NPCMessageCommand());
    }
}

