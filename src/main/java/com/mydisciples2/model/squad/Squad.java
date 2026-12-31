package com.mydisciples2.model.squad;

import com.mydisciples2.model.unit.Unit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Squad {

    protected final List<Unit> units = new ArrayList<>();

    public void add(Unit unit) {
        units.add(unit);
    }

    public void remove(Unit unit) {
        units.remove(unit);
    }

    public List<Unit> getUnits() {
        return units;
    }

    public List<Unit> getAliveUnits() {
        return units.stream().filter(Unit::isAlive).toList();
    }

    public boolean isDefeated() {
        return getAliveUnits().isEmpty();
    }

    /** Самый сильный юнит по опыту — для мини-иконки на карте. */
    public Unit getStrongest() {
        return units.stream()
                .max(Comparator.comparingInt(Unit::getExperience))
                .orElse(null);
    }
}