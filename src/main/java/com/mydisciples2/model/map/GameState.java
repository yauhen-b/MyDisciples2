package com.mydisciples2.model.map;

import com.mydisciples2.model.squad.PlayerSquad;
import com.mydisciples2.model.unit.Hero;
import com.mydisciples2.util.Constants;

public class GameState {

    public static final int START_MANA = 200;
    public static final int MAX_MANA = 10000;
    public static final int MANA_PER_TURN = 100;
    public static final int START_MOVE_POINTS = 30;

    private final GameMap map;
    private final PlayerSquad playerSquad;
    private final Hero hero;

    private int heroX, heroY;
    private int mana = START_MANA;
    private int movePoints = START_MOVE_POINTS;
    private int turnNumber = 1;
    private final com.mydisciples2.service.LootService lootService = new com.mydisciples2.service.LootService();

    public com.mydisciples2.service.LootService getLootService() {
        return lootService;
    }

    public GameState() {
        this.map = new GameMap();
        this.playerSquad = new PlayerSquad();
        this.hero = playerSquad.getHero();
        this.heroX = map.getStartX();
        this.heroY = map.getStartY();
        markVisible();
    }


    public void markVisible() {
        for (Tile t : map.getTilesInRadius(heroX, heroY, Constants.FOG_OF_WAR_RADIUS)) {
            t.setVisited(true);
        }
    }

    public GameMap getMap() { return map; }
    public PlayerSquad getPlayerSquad() { return playerSquad; }
    public Hero getHero() { return hero; }
    public int getHeroX() { return heroX; }
    public int getHeroY() { return heroY; }
    public int getMana() { return mana; }
    public int getMovePoints() { return movePoints; }
    public int getTurnNumber() { return turnNumber; }

    public void setHeroPosition(int x, int y) {
        this.heroX = x;
        this.heroY = y;
        markVisible();
    }

    /** Максимум очков движения с учётом экипировки и уровня героя. */
    public int getMaxMovePoints() {
        return hero.getMovePoints();
    }


    public void syncMovePointsWithHero() {
        int max = getMaxMovePoints();
        if (movePoints > max) {
            movePoints = max;
        }
    }

    public boolean isArmorBuffActive() {
        return playerSquad.getAliveUnits().stream()
                .anyMatch(u -> u.getEffectiveArmor() > u.getArmor());
    }

    public void spendMana(int amount) {
        this.mana = Math.max(0, mana - amount);
    }

    public void addMana(int amount) {
        this.mana = Math.min(MAX_MANA, mana + amount);
    }

    public void spendMovePoints(int amount) {
        this.movePoints = Math.max(0, movePoints - amount);
    }

    /** Увеличить текущие очки движения (например, при экипировке сапог). */
    public void addMovePoints(int amount) {
        this.movePoints = Math.min(getMaxMovePoints(), this.movePoints + amount);
    }

    /** Конец хода: +100 маны, восстановление move points, +20% hp каждому. */
    public void endTurn() {
        turnNumber++;
        addMana(MANA_PER_TURN);
        movePoints = getMaxMovePoints();
        for (var u : playerSquad.getUnits()) {
            if (u.isAlive()) {
                int heal = (int) Math.ceil(u.getMaxHealth() * 0.2);
                u.heal(heal);
            }
        }
        for (var u : playerSquad.getUnits()) {
            u.clearTemporaryArmorBonus();
        }
        markVisible();
    }
}