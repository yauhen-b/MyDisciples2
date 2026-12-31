package com.mydisciples2.model.battle;

import com.mydisciples2.model.unit.Unit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Battle {

    private static final Random RNG = new Random();

    private final List<Unit> allies;
    private final List<Unit> enemies;
    private final List<Unit> turnOrder = new ArrayList<>();

    private int currentIndex = 0;
    private int roundNumber = 1;
    private BattleState state = BattleState.ONGOING;

    public Battle(List<Unit> allies, List<Unit> enemies) {
        this.allies = new ArrayList<>(allies);
        this.enemies = new ArrayList<>(enemies);
        buildTurnOrder();
    }

    /** Пересобрать очередь по инициативе. Тай-брейк случайный каждый раунд. */
    public void buildTurnOrder() {
        turnOrder.clear();
        turnOrder.addAll(allies);
        turnOrder.addAll(enemies);

        // Случайный разброс для равной инициативы
        List<Unit> shuffled = new ArrayList<>(turnOrder);
        Collections.shuffle(shuffled, RNG);

        shuffled.sort(Comparator.comparingInt(Unit::getInitiative).reversed());
        turnOrder.clear();
        turnOrder.addAll(shuffled);
        currentIndex = 0;
    }

    /** Текущий юнит (пропуская мёртвых). */
    public Unit getCurrentUnit() {
        while (currentIndex < turnOrder.size()) {
            Unit u = turnOrder.get(currentIndex);
            if (u.isAlive()) return u;
            currentIndex++;
        }
        return null;
    }

    /** Перейти к следующему ходу. Если очередь кончилась — новый раунд. */
    public void nextTurn() {
        currentIndex++;
        if (getCurrentUnit() == null) {
            roundNumber++;
            buildTurnOrder();
        }
    }

    /** Пропустить ход текущего юнита (ставит его в конец очереди). */
    public void skipCurrent() {
        Unit u = getCurrentUnit();
        if (u == null) return;
        turnOrder.remove(u);
        turnOrder.add(u);
        // currentIndex остаётся, так как элемент удалён
        if (currentIndex >= turnOrder.size()) {
            roundNumber++;
            buildTurnOrder();
        }
    }

    public List<Unit> getAllies() { return allies; }
    public List<Unit> getEnemies() { return enemies; }
    public List<Unit> getTurnOrder() { return turnOrder; }
    public int getRoundNumber() { return roundNumber; }
    public BattleState getState() { return state; }
    public void setState(BattleState state) { this.state = state; }

    public boolean isAlly(Unit u) { return allies.contains(u); }
    public boolean isEnemy(Unit u) { return enemies.contains(u); }

    /** Слоты союзников: 0..2 — ближний, 3..5 — дальний. null — пусто/мёртв. */
    public List<Unit> getAllySlots() {
        List<Unit> slots = new ArrayList<>(Collections.nCopies(6, (Unit) null));
        for (int i = 0; i < allies.size() && i < 6; i++) {
            Unit u = allies.get(i);
            if (u.isAlive()) slots.set(i, u);
        }
        return slots;
    }

    /** Слоты врагов: 0..2 — ближний, 3..5 — дальний. */
    public List<Unit> getEnemySlots() {
        List<Unit> slots = new ArrayList<>(Collections.nCopies(6, (Unit) null));
        for (int i = 0; i < enemies.size() && i < 6; i++) {
            Unit u = enemies.get(i);
            if (u.isAlive()) slots.set(i, u);
        }
        return slots;
    }

    /** Индекс слота юнита в своём отряде (0..5), или -1. */
    public int getSlotOf(Unit u) {
        int idx = allies.indexOf(u);
        if (idx >= 0) return idx;
        idx = enemies.indexOf(u);
        return idx;
    }

    /** Проверка условия конца боя. */
    public void checkEnd() {
        boolean alliesAlive = allies.stream().anyMatch(Unit::isAlive);
        boolean enemiesAlive = enemies.stream().anyMatch(Unit::isAlive);
        if (!enemiesAlive) state = BattleState.VICTORY;
        else if (!alliesAlive) state = BattleState.DEFEAT;
    }
}