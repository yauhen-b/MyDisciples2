package com.mydisciples2.model.unit;

import java.util.ArrayList;
import java.util.List;

public abstract class MageUnit extends Unit {

    protected MageUnit(UnitType type) {
        super(type);
    }

    @Override
    public UnitRole getRole() {
        return UnitRole.MAGE;
    }

    @Override
    public List<Unit> getValidTargets(List<Unit> enemySlots,
                                      List<Unit> allySlots,
                                      int mySlot) {
        List<Unit> result = new ArrayList<>();
        for (Unit u : enemySlots) {
            if (u != null && u.isAlive()) result.add(u);
        }
        return result;
    }

    /** AoE: бьёт всех живых врагов. */
    public void attackAll(List<Unit> enemies) {
        for (Unit target : enemies) {
            if (target.isAlive()) attack(target);
        }
    }
}