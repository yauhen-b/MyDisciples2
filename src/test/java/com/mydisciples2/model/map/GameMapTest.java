package com.mydisciples2.model.map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameMapTest {

    @Test
    void startAndBossExist() {
        GameMap map = new GameMap();
        Tile start = map.getTile(map.getStartX(), map.getStartY());
        assertNotNull(start);
        assertEquals(TileType.START, start.getType());

        Tile boss = map.getTile(map.getBossX(), map.getBossY());
        assertNotNull(boss);
        assertEquals(TileType.BOSS, boss.getType());
        assertNotNull(boss.getEnemy());
    }

    @Test
    void roadTilesArePassableForestIsNot() {
        GameMap map = new GameMap();
        // старт проходим
        assertTrue(map.getTile(map.getStartX(), map.getStartY()).isPassable());
        // угол (0,0) — лес, непроходим
        assertFalse(map.getTile(0, 0).isPassable());
    }

    @Test
    void deadEndsHaveEnemyAndChest() {
        GameMap map = new GameMap();
        int enemies = 0;
        int chests = 0;
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                Tile t = map.getTile(x, y);
                if (t.getType() == TileType.DEAD_END) {
                    if (t.getEnemy() != null) enemies++;
                    if (t.getChest() != null) chests++;
                }
            }
        }
        assertTrue(enemies > 0, "Должны быть тупички с врагами");
        assertTrue(chests > 0, "Должны быть тупички с сундуками");
    }

    @Test
    void atLeastTwentyEnemySquads() {
        GameMap map = new GameMap();
        long enemies = 0;
        for (int x = 0; x < map.getWidth(); x++)
            for (int y = 0; y < map.getHeight(); y++)
                if (map.getTile(x, y).hasEnemy()) enemies++;
        assertTrue(enemies >= 20, "Должно быть не меньше 20 отрядов, а их " + enemies);
    }

    @Test
    void gameStateStartsCorrectly() {
        GameState state = new GameState();
        assertEquals(200, state.getMana());
        assertEquals(30, state.getMovePoints());
        assertEquals(1, state.getTurnNumber());
        assertNotNull(state.getHero());
    }
}