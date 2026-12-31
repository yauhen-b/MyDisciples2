package com.mydisciples2.service;

import com.mydisciples2.model.item.Item;
import com.mydisciples2.model.item.ItemType;

public final class LootService {

    private static final ItemType[] ORDER = {
            ItemType.BOOTS_1,
            ItemType.SWORD_1,
            ItemType.ARMOR_1,
            ItemType.SHIELD_1,
            ItemType.BANNER_ACCURACY,
            ItemType.ARTIFACT_1,
            ItemType.BOOTS_2,
            ItemType.SWORD_2,
            ItemType.ARMOR_2,
            ItemType.SHIELD_2,
            ItemType.BANNER_ARMOR_1,
            ItemType.ARTIFACT_2,
            ItemType.SWORD_3,
            ItemType.ARMOR_3,
            ItemType.BANNER_ATTACK,
            ItemType.SHIELD_3,
            ItemType.ARMOR_4,
            ItemType.BANNER_ARMOR_2
    };

    private int nextIndex = 0;

    public Item nextArtifact() {
        if (nextIndex < ORDER.length) {
            return new Item(ORDER[nextIndex++]);
        }
        return null;
    }

    public boolean hasMoreArtifacts() {
        return nextIndex < ORDER.length;
    }
}