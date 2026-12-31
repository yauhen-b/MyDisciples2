package com.mydisciples2.model.unit;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Абстрактный базовый класс юнита.
 * Наследование: MeleeUnit, RangedUnit, HealerUnit, MageUnit, Hero, Boss.
 * Полиморфизм: getValidTargets() и attack() переопределяются в подклассах.
 */
public abstract class Unit {

    private static final Random RNG = new Random();

    private final UnitType type;
    private final String name;
    private int experience;      // накопленный опыт (для людей — до эволюции/уровня)
    private int health;
    private int maxHealth;
    private int damage;
    private int accuracy;
    private int armor;
    private int initiative;
    private boolean alive = true;
    private boolean defending = false;
    private boolean paralyzed = false;
    private int temporaryArmorBonus = 0;

    public void addTemporaryArmorBonus(int bonus) { this.temporaryArmorBonus += bonus; }
    public void clearTemporaryArmorBonus() { this.temporaryArmorBonus = 0; }

    public boolean isParalyzed() { return paralyzed; }
    public void paralyze() { this.paralyzed = true; }
    public void clearParalysis() { this.paralyzed = false; }

    protected Unit(UnitType type) {
        this.type = type;
        this.name = type.getDisplayName();
        UnitStats s = type.getStats();
        this.maxHealth = s.maxHealth();
        this.health = s.maxHealth();
        this.damage = s.damage();
        this.accuracy = s.accuracy();
        this.armor = s.armor();
        this.initiative = s.initiative();
        this.experience = 0;
    }

    // ---------- Абстрактные методы (полиморфизм) ----------

    /**
     * Кого может атаковать/лечить этот юнит.
     * @param enemySlots  слоты врага (0..2 — ближний ряд, 3..5 — дальний), null — мёртв/пусто
     * @param allySlots   слоты союзников (то же самое)
     * @param mySlot      индекс слота, в котором стоит этот юнит (0..5)
     */
    public abstract List<Unit> getValidTargets(List<Unit> enemySlots,
                                               List<Unit> allySlots,
                                               int mySlot);

    /** Роль юнита (для UI и логики). */
    public abstract UnitRole getRole();

    // ---------- Боевые действия ----------

    /**
     * Базовая атака: проверка меткости, расчёт урона с бронёй, применение.
     * Переопределяется в MageUnit (AoE) и HealerUnit (лечение).
     */
    public void attack(Unit target) {
        if (!alive || target == null || !target.isAlive()) return;

        if (!rollHit(this.accuracy)) {
            System.out.println(name + " промахивается по " + target.name);
            return;
        }

        int raw = this.damage;
        if (target.isDefending()) raw = raw / 2;

        int armorValue = target.getEffectiveArmor();
        int finalDamage = Math.max(0, raw - (int) (raw * armorValue / 100.0));

        target.takeDamage(finalDamage);
        System.out.println(name + " бьёт " + target.name + " на " + finalDamage
                + " (броня " + armorValue + "%, защита=" + target.isDefending() + ")");
    }

    /** Применить урон (уже после брони и защиты). */
    public void takeDamage(int amount) {
        if (amount < 0) amount = 0;
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            this.alive = false;
        }
    }

    /** Воскресить павшего юнита с 1 HP (после победы в бою). */
    public void reviveWithOneHp() {
        if (!alive) {
            this.alive = true;
            this.health = 1;
            this.defending = false;
            this.paralyzed = false;
        }
    }

    /** Лечение (для лекарей и зелий). Броня не влияет. */
    public void heal(int amount) {
        if (!alive || amount <= 0) return;
        this.health = Math.min(maxHealth, this.health + amount);
    }

    /** Защита: -50% входящего урона до следующего хода юнита. */
    public void startDefending() {
        this.defending = true;
    }

    /** Снять защиту в начале следующего хода юнита. */
    public void stopDefending() {
        this.defending = false;
    }

    // ---------- Опыт и эволюция ----------

    public void gainExperience(int xp) {
        if (xp <= 0) return;
        this.experience += xp;
    }

    /** Сколько опыта нужно до следующего уровня/эволюции. */
    public int getExpToNextLevel() {
        return type.getStats().exp();
    }

    /** Готов ли юнит к эволюции/level-up. */
    public boolean canLevelUp() {
        return experience >= getExpToNextLevel();
    }

    // ---------- Геттеры/сеттеры ----------

    public UnitType getType() { return type; }
    public String getName() { return name; }
    public int getExperience() { return experience; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getDamage() { return damage; }
    public int getAccuracy() { return accuracy; }
    public int getArmor() { return armor; }
    public int getInitiative() { return initiative; }
    public boolean isAlive() { return alive; }
    public boolean isDefending() { return defending; }

    /** Эффективная броня (может быть переопределена предметами/эффектами). */
    public int getEffectiveArmor() {
        return Math.min(70, armor + temporaryArmorBonus);
    }

    protected void setMaxHealth(int v) { this.maxHealth = v; }
    protected void setHealth(int v) { this.health = Math.min(v, maxHealth); }
    protected void setDamage(int v) { this.damage = v; }
    protected void setAccuracy(int v) { this.accuracy = Math.min(100, v); }
    protected void setArmor(int v) { this.armor = Math.min(70, v); }
    protected void setInitiative(int v) { this.initiative = v; }
    protected void setExperience(int v) { this.experience = v; }

    // ---------- Утилиты ----------

    protected static boolean rollHit(int accuracyPercent) {
        return RNG.nextInt(100) < accuracyPercent;
    }


    @Override
    public String toString() {
        return name + " [" + health + "/" + maxHealth + "]";
    }

    /** Прибавка после достижения максимальной эволюции. */
    public void applyMaxEvolutionLevelUp() {
        this.experience -= getExpToNextLevel();
        this.maxHealth += 10;
        this.health = this.maxHealth;
        this.damage += 5;
        if (getRole() != UnitRole.HEALER) {
            this.accuracy = Math.min(95, this.accuracy + 1);
        }
        this.armor = Math.min(70, this.armor + 1);
        this.initiative += 1;
    }
}