/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.npc.corecomponents.debug;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.npc.NPCPlugin;
import com.hypixel.hytale.server.npc.asset.builder.BuilderSupport;
import com.hypixel.hytale.server.npc.corecomponents.ActionBase;
import com.hypixel.hytale.server.npc.corecomponents.debug.builders.BuilderActionTest;
import java.util.Arrays;
import java.util.logging.Level;
import javax.annotation.Nonnull;

public class ActionTest
extends ActionBase {
    public ActionTest(@Nonnull BuilderActionTest builder, @Nonnull BuilderSupport support) {
        super(builder);
        HytaleLogger logger = NPCPlugin.get().getLogger();
        logger.at(Level.INFO).log("==== Test Action Build Start ===");
        logger.at(Level.INFO).log("Boolean %s", (Object)builder.getBoolean(support));
        logger.at(Level.INFO).log("Double %s", (Object)builder.getDouble(support));
        logger.at(Level.INFO).log("Float %s", (Object)Float.valueOf(builder.getFloat(support)));
        logger.at(Level.INFO).log("Int %s", builder.getInt(support));
        logger.at(Level.INFO).log("String %s", (Object)builder.getString(support));
        logger.at(Level.INFO).log("Enum %s", (Object)builder.getEnum(support));
        logger.at(Level.INFO).log("EnumSet %s", builder.getEnumSet(support));
        logger.at(Level.INFO).log("Asset %s", (Object)builder.getAsset(support));
        logger.at(Level.INFO).log("DoubleArray %s", (Object)Arrays.toString(builder.getNumberArray(support)));
        logger.at(Level.INFO).log("StringArray %s", (Object)Arrays.toString(builder.getStringArray(support)));
        logger.at(Level.INFO).log("===== Test Action Build End ====");
    }
}

