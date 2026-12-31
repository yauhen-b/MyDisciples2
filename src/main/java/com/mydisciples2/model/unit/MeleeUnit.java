package com.mydisciples2.model.unit;

import java.util.ArrayList;
import java.util.List;

public abstract class MeleeUnit extends Unit {

    protected MeleeUnit(UnitType type) {
        super(type);
    }

    @Override
    public UnitRole getRole() {
        return UnitRole.MELEE;
    }

    @Override
    public List<Unit> getValidTargets(List<Unit> enemySlots,
                                      List<Unit> allySlots,
                                      int mySlot) {
        List<Unit> result = new ArrayList<>();
        boolean frontAlive = hasAliveInRange(enemySlots, 0, 2);

        if (frontAlive) {
            if (mySlot == 1) {
                // центр — весь передний ряд
                addIfAlive(result, enemySlots, 0, 1, 2);
            } else {
                // край — напротив и центр, потом диагональ
                int opposite = (mySlot == 0) ? 0 : 2;
                addIfAlive(result, enemySlots, opposite, 1);
                if (result.isEmpty()) {
                    int diagonal = (mySlot == 0) ? 2 : 0;
                    addIfAlive(result, enemySlots, diagonal);
                }
            }
        } else {
            // передний ряд пуст — дальний ряд с той же логикой
            if (mySlot == 1) {
                addIfAlive(result, enemySlots, 3, 4, 5);
            } else {
                int opposite = (mySlot == 0) ? 3 : 5;
                addIfAlive(result, enemySlots, opposite, 4);
                if (result.isEmpty()) {
                    int diagonal = (mySlot == 0) ? 5 : 3;
                    addIfAlive(result, enemySlots, diagonal);
                }
            }
        }
        return result;
    }

    protected static boolean hasAliveInRange(List<Unit> slots, int from, int to) {
        for (int i = from; i <= to && i < slots.size(); i++) {
            Unit u = slots.get(i);
            if (u != null && u.isAlive()) return true;
        }
        return false;
    }

    protected static void addIfAlive(List<Unit> result, List<Unit> slots, int... indices) {
        for (int i : indices) {
            if (i < slots.size()) {
                Unit u = slots.get(i);
                if (u != null && u.isAlive()) result.add(u);
            }
        }
    }
}