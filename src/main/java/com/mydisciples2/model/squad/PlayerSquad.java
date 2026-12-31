package com.mydisciples2.model.squad;

import com.mydisciples2.model.unit.Hero;
import com.mydisciples2.model.unit.UnitFactory;
import com.mydisciples2.model.unit.UnitType;

public class PlayerSquad extends Squad {

    private final Hero hero;

    public PlayerSquad() {
        this.hero = new Hero();

        // Ближний ряд: мечник — ГЕРОЙ (центр) — мечник
        add(UnitFactory.create(UnitType.SWORDSMAN));
        add(hero);
        add(UnitFactory.create(UnitType.SWORDSMAN));

        // Дальний ряд: маг — лекарь — лучник
        add(UnitFactory.create(UnitType.APPRENTICE_MAGE));
        add(UnitFactory.create(UnitType.HEALER));
        add(UnitFactory.create(UnitType.RECRUIT_ARCHER));
    }

    public Hero getHero() {
        return hero;
    }
}