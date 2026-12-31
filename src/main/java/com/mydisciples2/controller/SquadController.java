package com.mydisciples2.controller;

import com.mydisciples2.App;
import com.mydisciples2.model.item.Item;
import com.mydisciples2.model.item.ItemSlot;
import com.mydisciples2.model.map.GameState;
import com.mydisciples2.model.squad.PlayerSquad;
import com.mydisciples2.model.unit.Hero;
import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.view.SquadView;

import java.util.List;

public class SquadController {

    private final GameState state;
    private final PlayerSquad squad;
    private final SquadView view;
    private final Hero hero;

    public SquadController(GameState state, PlayerSquad squad, SquadView view) {
        this.state = state;
        this.squad = squad;
        this.view = view;
        this.hero = squad.getHero();

        view.getBackBtn().setOnAction(e -> returnToMap());

        // --- Перетаскивание предмета из инвентаря на слот куклы ---
        view.setOnItemDroppedOnSlot((inventoryIndex, slot) -> {
            List<Item> items = hero.getInventory().getItems();
            if (inventoryIndex < 0 || inventoryIndex >= items.size()) return;
            Item item = items.get(inventoryIndex);

            if (item.getSlot() != slot) {
                System.out.println("Предмет не подходит к слоту " + slot);
                return;
            }

            hero.getInventory().remove(item);
            Item previous = hero.getEquipment().equip(item);
            if (previous != null) {
                hero.getInventory().add(previous);
            }

            // Если надели сапоги — увеличиваем текущие мув-поинты на бонус
            if (item.getType().getBonusMove() > 0) {
                state.addMovePoints(item.getType().getBonusMove());
            }
            // Если сняли старые сапоги (заменили на новые) — обрезаем по новому максимуму
            if (previous != null && previous.getType().getBonusMove() > 0) {
                state.syncMovePointsWithHero();
            }

            view.rebuildAll();
        });

        // --- Перетаскивание предмета со слота обратно в инвентарь ---
        view.setOnItemUnequipped(slot -> {
            Item removed = hero.getEquipment().unequip(slot);
            if (removed != null) {
                hero.getInventory().add(removed);
                if (removed.getType().getBonusMove() > 0) {
                    state.syncMovePointsWithHero();
                }
                view.rebuildAll();
            }
        });

        // --- Перетаскивание зелья на юнита ---
        view.setOnPotionDropped(target -> {
            if (target == null || !target.isAlive()) return;
            if (hero.getInventory().getPotionCount() <= 0) return;
            if (target.getHealth() >= target.getMaxHealth()) {
                System.out.println("Юнит полностью здоров");
                return;
            }
            hero.getInventory().usePotion();
            target.heal(80);
            view.rebuildAll();
        });
    }

    private void returnToMap() {
        App.primaryStage.setScene(App.mapScene);
        App.primaryStage.setTitle("My Disciples 2 — Карта");
    }
}