package com.mydisciples2.model.unit;

import java.util.ArrayList;
import java.util.List;

public abstract class HealerUnit extends Unit {

    protected HealerUnit(UnitType type) {
        super(type);
    }

    @Override
    public UnitRole getRole() {
        return UnitRole.HEALER;
    }

    @Override
    public List<Unit> getValidTargets(List<Unit> enemySlots,
                                      List<Unit> allySlots,
                                      int mySlot) {
        List<Unit> result = new ArrayList<>();
        for (Unit u : allySlots) {
            if (u != null && u.isAlive()) result.add(u);
        }
        return result;
    }

    public void healTarget(Unit target) {
        if (!isAlive() || target == null || !target.isAlive()) return;
        target.heal(getDamage());
    }
}