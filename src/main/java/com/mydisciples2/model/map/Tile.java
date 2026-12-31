package com.mydisciples2.model.map;

import com.mydisciples2.model.squad.EnemySquad;

public class Tile {

    private final int x;
    private final int y;
    private final TileType type;
    private final boolean passable;

    private boolean visited = false;
    private EnemySquad enemy;
    private Chest chest;

    public Tile(int x, int y, TileType type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.passable = type == TileType.START
                || type == TileType.ROAD
                || type == TileType.DEAD_END
                || type == TileType.BOSS;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public TileType getType() { return type; }
    public boolean isPassable() { return passable; }
    public boolean isVisited() { return visited; }
    public void setVisited(boolean visited) { this.visited = visited; }

    public EnemySquad getEnemy() { return enemy; }
    public void setEnemy(EnemySquad enemy) { this.enemy = enemy; }

    public Chest getChest() { return chest; }
    public void setChest(Chest chest) { this.chest = chest; }

    public boolean hasEnemy() { return enemy != null && !enemy.isDefeated(); }
    public boolean hasChest() { return chest != null && !chest.isOpened(); }

    /** Освободить клетку после победы над врагом. */
    public void clearEnemy() { this.enemy = null; }

    @Override
    public String toString() {
        return "Tile(" + x + "," + y + "," + type + ")";
    }
}