/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.modules.entitystats.asset;

import com.hypixel.hytale.assetstore.map.IndexedLookupTableAssetMap;
import com.hypixel.hytale.server.core.modules.entitystats.asset.EntityStatType;

public abstract class DefaultEntityStatTypes {
    private static int HEALTH;
    private static int OXYGEN;
    private static int STAMINA;
    private static int MANA;
    private static int SIGNATURE_ENERGY;
    private static int AMMO;

    public static int getHealth() {
        return HEALTH;
    }

    public static int getOxygen() {
        return OXYGEN;
    }

    public static int getStamina() {
        return STAMINA;
    }

    public static int getMana() {
        return MANA;
    }

    public static int getSignatureEnergy() {
        return SIGNATURE_ENERGY;
    }

    public static int getAmmo() {
        return AMMO;
    }

    private DefaultEntityStatTypes() {
    }

    public static void update() {
        IndexedLookupTableAssetMap<String, EntityStatType> assetMap = EntityStatType.getAssetMap();
        HEALTH = assetMap.getIndex((Object)"Health");
        OXYGEN = assetMap.getIndex((Object)"Oxygen");
        STAMINA = assetMap.getIndex((Object)"Stamina");
        MANA = assetMap.getIndex((Object)"Mana");
        SIGNATURE_ENERGY = assetMap.getIndex((Object)"SignatureEnergy");
        AMMO = assetMap.getIndex((Object)"Ammo");
    }
}

