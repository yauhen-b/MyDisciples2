package com.mydisciples2.model.map;

import com.mydisciples2.model.squad.EnemySquad;
import com.mydisciples2.model.unit.UnitType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameMap {

    public static final int DEFAULT_WIDTH = 36;
    public static final int DEFAULT_HEIGHT = 20;

    private final int width;
    private final int height;
    private final Tile[][] tiles;
    private final Random rng;

    private int startX, startY;
    private int bossX, bossY;

    public GameMap() {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT, new Random(42));
    }

    public GameMap(int width, int height, Random rng) {
        this.width = width;
        this.height = height;
        this.rng = rng;
        this.tiles = new Tile[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = new Tile(x, y, TileType.FOREST);
            }
        }

        generateRoad();
        generateDeadEnds();
        placeBoss();
    }

    // ---------- Дорога ----------

    private void generateRoad() {
        int[] rowYs = {2, 6, 10, 14, 18};
        int leftX = 1;
        int rightX = width - 2;

        for (int i = 0; i < rowYs.length; i++) {
            int y = rowYs[i];
            boolean leftToRight = (i % 2 == 0);

            if (leftToRight) {
                for (int x = leftX; x <= rightX; x++) setRoad(x, y);
            } else {
                for (int x = rightX; x >= leftX; x--) setRoad(x, y);
            }

            if (i < rowYs.length - 1) {
                int connX = leftToRight ? rightX : leftX;
                int yFrom = Math.min(y, rowYs[i + 1]);
                int yTo = Math.max(y, rowYs[i + 1]);
                for (int yy = yFrom; yy <= yTo; yy++) setRoad(connX, yy);
            }
        }

        startX = leftX;
        startY = rowYs[0];
        tiles[startX][startY] = new Tile(startX, startY, TileType.START);

        bossX = rightX;
        bossY = rowYs[rowYs.length - 1];
    }

    private void setRoad(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return;
        tiles[x][y] = new Tile(x, y, TileType.ROAD);
    }

    private void placeBoss() {
        tiles[bossX][bossY] = new Tile(bossX, bossY, TileType.BOSS);
        EnemySquad bossSquad = new EnemySquad(List.of(
                UnitType.DEMON, UnitType.SUCCUBUS, UnitType.ARCHDEMON,
                UnitType.DEMON, UnitType.FIRE_IMP, UnitType.BOSS
        ));
        tiles[bossX][bossY].setEnemy(bossSquad);
    }

    // ---------- Тупички ----------

    private void generateDeadEnds() {
        int[] rowYs = {2, 6, 10, 14, 18};
        // Свои X для каждого ряда — шаг ~6, чтобы тупички не пересекались по вертикали
        int[][] branchXsByRow = {
                {4, 10, 16, 22},
                {7, 13, 19, 25},
                {5, 11, 17, 23},
                {8, 14, 20, 26},
                {6, 12, 18, 24}
        };
        int depth = 0;

        for (int i = 0; i < rowYs.length; i++) {
            int y = rowYs[i];
            for (int bIdx = 0; bIdx < branchXsByRow[i].length; bIdx++) {
                int bx = branchXsByRow[i][bIdx];
                if (bx <= 1 || bx >= width - 2) continue;

                // Направление чередуем: чётные — вверх, нечётные — вниз
                int dir = ((bIdx + i) % 2 == 0) ? -1 : 1;
                int enemyY = y + dir;
                int chestY = y + dir * 2;

                // Если не влезает — пробуем в другую сторону
                if (enemyY < 1 || enemyY >= height - 1 || chestY < 1 || chestY >= height - 1) {
                    dir = -dir;
                    enemyY = y + dir;
                    chestY = y + dir * 2;
                }
                if (enemyY < 1 || enemyY >= height - 1 || chestY < 1 || chestY >= height - 1) continue;

                Tile enemyTile = tiles[bx][enemyY];
                Tile chestTile = tiles[bx][chestY];

                // Не наезжать на дорогу, старт, босс, другие тупички
                if (enemyTile.getType() != TileType.FOREST || chestTile.getType() != TileType.FOREST) {
                    continue;
                }
                if (enemyTile.getEnemy() != null || chestTile.getChest() != null) continue;

                tiles[bx][enemyY] = new Tile(bx, enemyY, TileType.DEAD_END);
                tiles[bx][enemyY].setEnemy(createEnemySquadForDepth(depth));

                tiles[bx][chestY] = new Tile(bx, chestY, TileType.DEAD_END);
                tiles[bx][chestY].setChest(new Chest());

                depth++;
            }
        }
    }

    /** 20 отрядов: глубина 0..19, 5 этапов по 4 отряда. */
    private EnemySquad createEnemySquadForDepth(int depth) {
        int tier = depth / 4; // 0..4
        return switch (tier) {
            case 0 -> squad(UnitType.GOBLIN, UnitType.GOBLIN, UnitType.GOBLIN,
                    UnitType.GOBLIN, UnitType.GOBLIN_ARCHER, UnitType.GOBLIN);
            case 1 -> squad(UnitType.GOBLIN, UnitType.GOBLIN, UnitType.GOBLIN_ARCHER,
                    UnitType.ORC, UnitType.ORC, UnitType.GOBLIN);
            case 2 -> squad(UnitType.ZOMBIE, UnitType.ORC, UnitType.ORC,
                    UnitType.SKELETON_ARCHER, UnitType.ORC_SHAMAN, UnitType.ORC);
            case 3 -> squad(UnitType.ZOMBIE, UnitType.SKELETON, UnitType.ORC_CHIEF,
                    UnitType.BANSHEE, UnitType.SKELETON_ARCHER, UnitType.LICH);
            default -> squad(UnitType.IMP, UnitType.DEMON, UnitType.DEMON,
                    UnitType.FIRE_IMP, UnitType.SUCCUBUS, UnitType.ARCHDEMON);
        };
    }

    private EnemySquad squad(UnitType... types) {
        return new EnemySquad(List.of(types));
    }

    // ---------- Доступ ----------

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public Tile getTile(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return null;
        return tiles[x][y];
    }

    public int getStartX() { return startX; }
    public int getStartY() { return startY; }
    public int getBossX() { return bossX; }
    public int getBossY() { return bossY; }

    public List<Tile> getTilesInRadius(int cx, int cy, int radius) {
        List<Tile> result = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int dx = x - cx;
                int dy = y - cy;
                if (dx * dx + dy * dy <= radius * radius) {
                    result.add(tiles[x][y]);
                }
            }
        }
        return result;
    }
}