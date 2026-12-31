package com.mydisciples2.service;

import com.mydisciples2.model.squad.Squad;
import com.mydisciples2.model.unit.Hero;
import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.model.unit.UnitFactory;
import com.mydisciples2.model.unit.UnitType;

import java.util.List;

public final class ProgressionService {

    private ProgressionService() {}

    /**
     * Проверить всех юнитов отряда и применить эволюцию/level-up.
     * Возвращает true, если что-то изменилось.
     */
    public static boolean processSquad(Squad squad) {
        boolean changed = false;
        List<Unit> units = squad.getUnits();
        for (int i = 0; i < units.size(); i++) {
            Unit u = units.get(i);
            if (!u.isAlive()) continue;
            if (!u.canLevelUp()) continue;

            if (u instanceof Hero hero) {
                hero.levelUp();
                changed = true;
            } else if (u.getType().canEvolve()) {
                UnitType next = u.getType().getNextEvolution();
                Unit evolved = UnitFactory.create(next);
                // сохраняем накопленный опыт сверх порога (по желанию — можно сбросить)
                evolved.gainExperience(u.getExperience() - u.getExpToNextLevel());
                units.set(i, evolved);
                changed = true;
            } else {
                // максимальная эволюция — level-up как у героя
                levelUpMaxEvolution(u);
                changed = true;
            }
        }
        return changed;
    }

    /** Прибавка после максимальной эволюции. */
    public static void levelUpMaxEvolution(Unit u) {
        u.applyMaxEvolutionLevelUp();
    }
}