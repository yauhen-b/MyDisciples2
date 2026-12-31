package com.mydisciples2.model.unit;

import java.util.ArrayList;
import java.util.List;

public abstract class RangedUnit extends Unit {

    protected RangedUnit(UnitType type) {
        super(type);
    }

    @Override
    public UnitRole getRole() {
        return UnitRole.RANGED;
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
}