package com.mydisciples2.service;

import com.mydisciples2.model.battle.Battle;
import com.mydisciples2.model.battle.BattleState;
import com.mydisciples2.model.unit.HealerUnit;
import com.mydisciples2.model.unit.MageUnit;
import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.model.unit.UnitType;

import java.util.List;
import java.util.Random;

public final class BattleService {

    private static final Random RNG = new Random();

    private BattleService() {}

    /** Атака одного юнита по одному. */
    public static void attack(Unit attacker, Unit target) {
        if (!attacker.isAlive() || target == null || !target.isAlive()) return;

        if (!rollHit(attacker)) {
            System.out.println(attacker.getName() + " промахивается по " + target.getName());
            return;
        }

        int raw = attacker.getDamage();
        if (target.isDefending()) raw /= 2;

        int armor = target.getEffectiveArmor();
        // Арбалетчик игнорирует 10 брони
        if (attacker.getType() == UnitType.CROSSBOWMAN) {
            armor = Math.max(0, armor - 10);
        }

        int finalDamage = Math.max(0, raw - (int) (raw * armor / 100.0));
        target.takeDamage(finalDamage);

        // Паралич от баньши/суккуба (только если попал)
        if (attacker.getType() == UnitType.BANSHEE || attacker.getType() == UnitType.SUCCUBUS) {
            target.paralyze();
        }

        System.out.println(attacker.getName() + " бьёт " + target.getName()
                + " на " + finalDamage + " (броня " + armor + "%)");
    }

    /** Лечение лекарем. */
    public static void heal(HealerUnit healer, Unit target) {
        if (!healer.isAlive() || target == null || !target.isAlive()) return;
        healer.healTarget(target);
        System.out.println(healer.getName() + " лечит " + target.getName()
                + " на " + healer.getDamage());
    }

    /** AoE магов: по каждому врагу отдельно меткость. */
    public static void mageAttackAll(MageUnit mage, List<Unit> enemies) {
        for (Unit e : enemies) {
            if (e.isAlive()) attack(mage, e);
        }
    }

    /** Опыт за победу: сумма / 6 вверх каждому юниту отряда (включая павших). */
    public static int calculateExperienceReward(List<Unit> enemies, int squadSize) {
        int sum = enemies.stream().mapToInt(u -> u.getType().getStats().exp()).sum();
        return (int) Math.ceil(sum / (double) squadSize);
    }

    private static boolean rollHit(Unit attacker) {
        return RNG.nextInt(100) < attacker.getAccuracy();
    }
}