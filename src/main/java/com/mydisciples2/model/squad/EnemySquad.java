package com.mydisciples2.model.squad;

import com.mydisciples2.model.unit.UnitFactory;
import com.mydisciples2.model.unit.UnitType;

import java.util.List;

public class EnemySquad extends Squad {

    public EnemySquad() {
    }

    public EnemySquad(List<UnitType> types) {
        for (UnitType t : types) {
            add(UnitFactory.create(t));
        }
    }

    /** Суммарный опыт за победу над отрядом. */
    public int getTotalExperienceReward() {
        return units.stream().mapToInt(u -> u.getType().getStats().exp()).sum();
    }
}