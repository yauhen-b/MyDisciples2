package com.mydisciples2.model.unit;

import com.mydisciples2.model.squad.EnemySquad;
import com.mydisciples2.model.squad.PlayerSquad;
import com.mydisciples2.service.ProgressionService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UnitTest {

    @Test
    void statsAreLoadedFromType() {
        Unit goblin = UnitFactory.create(UnitType.GOBLIN);
        assertEquals(60, goblin.getMaxHealth());
        assertEquals(15, goblin.getDamage());
        assertEquals(80, goblin.getAccuracy());
        assertEquals(0, goblin.getArmor());
        assertEquals(40, goblin.getInitiative());
    }

    @Test
    void armorCapsAt70() {
        Unit knight = UnitFactory.create(UnitType.KNIGHT);
        assertEquals(20, knight.getEffectiveArmor());
    }

    @Test
    void attackReducesHealth() {
        Unit swordsman = UnitFactory.create(UnitType.SWORDSMAN);
        Unit goblin = UnitFactory.create(UnitType.GOBLIN);
        // принудительно 100% меткость, чтобы тест был детерминированным
        swordsman.setAccuracy(100);
        swordsman.attack(goblin);
        assertTrue(goblin.getHealth() < goblin.getMaxHealth());
    }

    @Test
    void healerHealsAlly() {
        Unit healer = UnitFactory.create(UnitType.HEALER);
        Unit ally = UnitFactory.create(UnitType.SWORDSMAN);
        ally.takeDamage(50);
        int before = ally.getHealth();
        ((HealerUnit) healer).healTarget(ally);
        assertEquals(before + healer.getDamage(), ally.getHealth());
    }

    @Test
    void mageHitsAllEnemies() {
        MageUnit mage = (MageUnit) UnitFactory.create(UnitType.APPRENTICE_MAGE);
        mage.setAccuracy(100);
        List<Unit> enemies = List.of(
                UnitFactory.create(UnitType.GOBLIN),
                UnitFactory.create(UnitType.GOBLIN)
        );
        mage.attackAll(enemies);
        assertTrue(enemies.stream().allMatch(e -> e.getHealth() < e.getMaxHealth()));
    }

    @Test
    void playerSquadHasSixUnits() {
        PlayerSquad squad = new PlayerSquad();
        assertEquals(6, squad.getUnits().size());
        assertNotNull(squad.getHero());
    }

    @Test
    void heroIsInCenterOfFrontRow() {
        PlayerSquad squad = new PlayerSquad();
        assertEquals(UnitType.HERO, squad.getUnits().get(1).getType());
    }

    @Test
    void enemySquadRewardSumsExp() {
        EnemySquad squad = new EnemySquad(List.of(UnitType.GOBLIN, UnitType.ORC));
        assertEquals(50 + 140, squad.getTotalExperienceReward());
    }

    @Test
    void swordsmanEvolvesToSquire() {
        PlayerSquad squad = new PlayerSquad();
        Unit swordsman = squad.getUnits().stream()
                .filter(u -> u.getType() == UnitType.SWORDSMAN)
                .findFirst().orElseThrow();
        swordsman.gainExperience(200); // порог мечника
        ProgressionService.processSquad(squad);
        assertTrue(squad.getUnits().stream().anyMatch(u -> u.getType() == UnitType.SQUIRE));
    }
}