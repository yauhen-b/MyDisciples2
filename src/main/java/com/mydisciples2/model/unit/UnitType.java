package com.mydisciples2.model.unit;

public enum UnitType {

    // ---------- ЛЮДИ (наши) ----------
    HERO("hero", "Главный герой", UnitRole.MELEE,
            new UnitStats(200, 120, 50, 80, 0, 50), null),

    SWORDSMAN("swordsman", "Мечник", UnitRole.MELEE,
            new UnitStats(100, 100, 30, 80, 0, 45), null),
    SQUIRE("squire", "Оруженосец", UnitRole.MELEE,
            new UnitStats(200, 150, 50, 80, 10, 50), null),
    KNIGHT("knight", "Рыцарь", UnitRole.MELEE,
            new UnitStats(300, 200, 80, 80, 20, 50), null),

    APPRENTICE_MAGE("apprentice_mage", "Маг-послушник", UnitRole.MAGE,
            new UnitStats(100, 70, 15, 70, 0, 35), null),
    FIRE_MAGE("fire_mage", "Маг огня", UnitRole.MAGE,
            new UnitStats(200, 100, 25, 70, 0, 35), null),
    ARCHMAGE("archmage", "Верховный маг", UnitRole.MAGE,
            new UnitStats(300, 130, 40, 70, 0, 35), null),

    RECRUIT_ARCHER("recruit_archer", "Лучник-новобранец", UnitRole.RANGED,
            new UnitStats(100, 70, 25, 80, 0, 50), null),
    EXPERT_ARCHER("expert_archer", "Опытный лучник", UnitRole.RANGED,
            new UnitStats(200, 100, 30, 80, 0, 50), null),
    CROSSBOWMAN("crossbowman", "Арбалетчик", UnitRole.RANGED,
            new UnitStats(300, 150, 65, 80, 0, 50), null),

    HEALER("healer", "Целитель", UnitRole.HEALER,
            new UnitStats(100, 60, 30, 100, 0, 10), null),
    LIGHT_PRIEST("light_priest", "Жрец света", UnitRole.HEALER,
            new UnitStats(200, 90, 50, 100, 0, 10), null),
    PRIEST("priest", "Священник", UnitRole.HEALER,
            new UnitStats(300, 140, 50, 100, 0, 10), null),

    // ---------- ОРКИ ----------
    GOBLIN("goblin", "Гоблин", UnitRole.MELEE,
            new UnitStats(50, 60, 15, 80, 0, 40), null),
    GOBLIN_ARCHER("goblin_archer", "Гоблин-лучник", UnitRole.RANGED,
            new UnitStats(60, 50, 15, 80, 0, 50), null),
    ORC("orc", "Орк", UnitRole.MELEE,
            new UnitStats(140, 120, 30, 80, 0, 30), null),
    ORC_CHIEF("orc_chief", "Орк-вождь", UnitRole.MELEE,
            new UnitStats(220, 250, 50, 80, 20, 30), null),
    ORC_SHAMAN("orc_shaman", "Орк-шаман", UnitRole.MAGE,
            new UnitStats(120, 80, 15, 70, 0, 20), null),

    // ---------- НЕЖИТЬ ----------
    ZOMBIE("zombie", "Зомби", UnitRole.MELEE,
            new UnitStats(70, 120, 20, 60, 0, 30), null),
    SKELETON("skeleton", "Скелет", UnitRole.MELEE,
            new UnitStats(70, 70, 25, 80, 0, 40), null),
    SKELETON_ARCHER("skeleton_archer", "Скелет-лучник", UnitRole.RANGED,
            new UnitStats(90, 60, 20, 80, 0, 40), null),
    BANSHEE("banshee", "Призрак-баньши", UnitRole.MELEE,
            new UnitStats(120, 70, 0, 60, 0, 20), null),
    LICH("lich", "Лич", UnitRole.MAGE,
            new UnitStats(220, 150, 25, 70, 15, 40), null),

    // ---------- ДЕМОНЫ ----------
    IMP("imp", "Бес", UnitRole.MELEE,
            new UnitStats(60, 60, 15, 80, 0, 40), null),
    FIRE_IMP("fire_imp", "Огненный бес", UnitRole.RANGED,
            new UnitStats(80, 60, 15, 80, 0, 50), null),
    DEMON("demon", "Демон", UnitRole.MELEE,
            new UnitStats(140, 100, 35, 80, 0, 40), null),
    SUCCUBUS("succubus", "Суккуб", UnitRole.MELEE,
            new UnitStats(120, 80, 0, 60, 0, 20), null),
    ARCHDEMON("archdemon", "Архидемон", UnitRole.MAGE,
            new UnitStats(270, 180, 35, 70, 10, 30), null),
    BOSS("boss", "Тёмный рыцарь", UnitRole.MELEE,
            new UnitStats(320, 300, 100, 80, 25, 50), null);

    private final String iconKey;
    private final String displayName;
    private final UnitRole role;
    private final UnitStats stats;
    private UnitType nextEvolution; // заполняется статически ниже

    UnitType(String iconKey, String displayName, UnitRole role, UnitStats stats, UnitType nextEvolution) {
        this.iconKey = iconKey;
        this.displayName = displayName;
        this.role = role;
        this.stats = stats;
        this.nextEvolution = nextEvolution;
    }

    static {
        SWORDSMAN.nextEvolution = SQUIRE;
        SQUIRE.nextEvolution = KNIGHT;
        APPRENTICE_MAGE.nextEvolution = FIRE_MAGE;
        FIRE_MAGE.nextEvolution = ARCHMAGE;
        RECRUIT_ARCHER.nextEvolution = EXPERT_ARCHER;
        EXPERT_ARCHER.nextEvolution = CROSSBOWMAN;
        HEALER.nextEvolution = LIGHT_PRIEST;
        LIGHT_PRIEST.nextEvolution = PRIEST;
    }

    public String getIconKey() { return iconKey; }
    public String getDisplayName() { return displayName; }
    public UnitRole getRole() { return role; }
    public UnitStats getStats() { return stats; }
    public UnitType getNextEvolution() { return nextEvolution; }

    public boolean isHuman() {
        return this == HERO || this == SWORDSMAN || this == SQUIRE || this == KNIGHT
                || this == APPRENTICE_MAGE || this == FIRE_MAGE || this == ARCHMAGE
                || this == RECRUIT_ARCHER || this == EXPERT_ARCHER || this == CROSSBOWMAN
                || this == HEALER || this == LIGHT_PRIEST || this == PRIEST;
    }

    public boolean canEvolve() {
        return nextEvolution != null;
    }
}