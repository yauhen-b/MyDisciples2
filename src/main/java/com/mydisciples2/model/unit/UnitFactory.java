package com.mydisciples2.model.unit;

public final class UnitFactory {

    private UnitFactory() {}

    public static Unit create(UnitType type) {
        if (type == UnitType.HERO) return new Hero();
        if (type == UnitType.BOSS) return new Boss();

        return switch (type.getRole()) {
            case MELEE -> new MeleeUnit(type) {};
            case RANGED -> new RangedUnit(type) {};
            case HEALER -> new HealerUnit(type) {};
            case MAGE -> new MageUnit(type) {};
        };
    }
}