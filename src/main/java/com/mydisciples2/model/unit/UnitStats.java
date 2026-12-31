package com.mydisciples2.model.unit;

/**
 * Характеристики юнита из таблицы ТЗ.
 * exp — для врагов: сколько опыта дадут за победу;
 *       для людей: сколько нужно до следующего уровня/эволюции.
 */
public record UnitStats(
        int exp,
        int maxHealth,
        int damage,
        int accuracy,
        int armor,
        int initiative
) {
    public UnitStats {
        if (maxHealth <= 0) throw new IllegalArgumentException("maxHealth must be > 0");
        if (damage < 0) throw new IllegalArgumentException("damage must be >= 0");
        if (accuracy < 0 || accuracy > 100) throw new IllegalArgumentException("accuracy must be 0..100");
        if (armor < 0 || armor > 70) throw new IllegalArgumentException("armor must be 0..70");
        if (initiative < 0) throw new IllegalArgumentException("initiative must be >= 0");
    }
}