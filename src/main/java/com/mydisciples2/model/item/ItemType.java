package com.mydisciples2.model.item;

public enum ItemType {

    BOOTS_1("Сапоги 1 ур.", ItemSlot.BOOTS,
            0, 0, 0, 0, 10, 0, 0, 0, null),
    SWORD_1("Меч 1 ур.", ItemSlot.WEAPON,
            10, 0, 0, 0, 0, 0, 0, 0, null),
    ARMOR_1("Броня 1 ур.", ItemSlot.ARMOR,
            0, 5, 0, 0, 0, 0, 0, 0, null),
    SHIELD_1("Щит 1 ур.", ItemSlot.SHIELD,
            0, 0, 15, 0, 0, 0, 0, 0, null),
    BANNER_ACCURACY("Знамя меткости", ItemSlot.BANNER,
            0, 0, 0, 10, 0, 0, 0, 0, null),
    ARTIFACT_1("Артефакт 1 ур. (паралич)", ItemSlot.ARTIFACT,
            0, 0, 0, 0, 0, 0, 70, 0, "paralysis"),

    BOOTS_2("Сапоги 2 ур.", ItemSlot.BOOTS,
            0, 0, 0, 0, 20, 0, 0, 0, null),
    SWORD_2("Меч 2 ур.", ItemSlot.WEAPON,
            20, 0, 0, 0, 0, 0, 0, 0, null),
    ARMOR_2("Броня 2 ур.", ItemSlot.ARMOR,
            0, 10, 0, 0, 0, 0, 0, 0, null),
    SHIELD_2("Щит 2 ур.", ItemSlot.SHIELD,
            0, 0, 30, 0, 0, 0, 0, 0, null),
    BANNER_ARMOR_1("Знамя брони 1 ур.", ItemSlot.BANNER,
            0, 10, 0, 0, 0, 0, 0, 0, "armor_banner"),
    ARTIFACT_2("Артефакт 2 ур. (двойная атака)", ItemSlot.ARTIFACT,
            0, 0, 0, 0, 0, 0, 0, 0, "double_attack"),

    SWORD_3("Меч 3 ур.", ItemSlot.WEAPON,
            30, 0, 0, 0, 0, 0, 0, 0, null),
    ARMOR_3("Броня 3 ур.", ItemSlot.ARMOR,
            0, 15, 0, 0, 0, 0, 0, 0, null),
    BANNER_ATTACK("Знамя атаки", ItemSlot.BANNER,
            0, 0, 0, 0, 0, 30, 0, 0, "damage_banner"),
    SHIELD_3("Щит 3 ур. (+10 hp всему отряду)", ItemSlot.SHIELD,
            0, 0, 0, 0, 0, 0, 0, 10, "shield_squad_hp"),
    ARMOR_4("Броня 4 ур.", ItemSlot.ARMOR,
            0, 20, 0, 0, 0, 0, 0, 0, null),
    BANNER_ARMOR_2("Знамя брони 2 ур.", ItemSlot.BANNER,
            0, 20, 0, 0, 0, 0, 0, 0, "armor_banner"),

    POTION("Зелье лечения (+80 hp)", null,
            0, 0, 0, 0, 0, 0, 0, 0, "potion");

    private final String displayName;
    private final ItemSlot slot;
    private final int bonusDamage;
    private final int bonusArmor;
    private final int bonusMaxHealth;
    private final int bonusAccuracy;
    private final int bonusMove;
    private final int bonusDamagePercent;
    private final int paralysisChance;
    private final int bonusSquadMaxHealth;
    private final String special;

    ItemType(String displayName, ItemSlot slot,
             int bonusDamage, int bonusArmor, int bonusMaxHealth, int bonusAccuracy,
             int bonusMove, int bonusDamagePercent, int paralysisChance,
             int bonusSquadMaxHealth, String special) {
        this.displayName = displayName;
        this.slot = slot;
        this.bonusDamage = bonusDamage;
        this.bonusArmor = bonusArmor;
        this.bonusMaxHealth = bonusMaxHealth;
        this.bonusAccuracy = bonusAccuracy;
        this.bonusMove = bonusMove;
        this.bonusDamagePercent = bonusDamagePercent;
        this.paralysisChance = paralysisChance;
        this.bonusSquadMaxHealth = bonusSquadMaxHealth;
        this.special = special;
    }

    public String getDisplayName() { return displayName; }
    public ItemSlot getSlot() { return slot; }
    public int getBonusDamage() { return bonusDamage; }
    public int getBonusArmor() { return bonusArmor; }
    public int getBonusMaxHealth() { return bonusMaxHealth; }
    public int getBonusAccuracy() { return bonusAccuracy; }
    public int getBonusMove() { return bonusMove; }
    public int getBonusDamagePercent() { return bonusDamagePercent; }
    public int getParalysisChance() { return paralysisChance; }
    public int getBonusSquadMaxHealth() { return bonusSquadMaxHealth; }
    public String getSpecial() { return special; }

    public boolean isPotion() { return this == POTION; }

    public String getIconKey() {
        return switch (this) {
            case BOOTS_1 -> "item_boots1.png";
            case SWORD_1 -> "item_sword1.png";
            case ARMOR_1 -> "item_armor1.png";
            case SHIELD_1 -> "item_shield1.png";
            case BANNER_ACCURACY -> "item_banner_accuracy.png";
            case ARTIFACT_1 -> "item_artifact1_paralysis.png";
            case BOOTS_2 -> "item_boots2.png";
            case SWORD_2 -> "item_sword2.png";
            case ARMOR_2 -> "item_armor2.png";
            case SHIELD_2 -> "item_shield2.png";
            case BANNER_ARMOR_1 -> "item_banner_armor1.png";
            case ARTIFACT_2 -> "item_artifact2_double_attack.png";
            case SWORD_3 -> "item_sword3.png";
            case ARMOR_3 -> "item_armor3.png";
            case BANNER_ATTACK -> "item_banner_attack.png";
            case SHIELD_3 -> "item_shield3.png";
            case ARMOR_4 -> "item_armor4.png";
            case BANNER_ARMOR_2 -> "item_banner_armor2.png";
            case POTION -> "item_potion.png";
        };
    }
}