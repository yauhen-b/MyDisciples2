package com.mydisciples2.controller;

import com.mydisciples2.model.battle.Battle;
import com.mydisciples2.model.battle.BattleState;
import com.mydisciples2.model.unit.HealerUnit;
import com.mydisciples2.model.unit.MageUnit;
import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.service.BattleService;
import com.mydisciples2.view.BattleView;
import javafx.application.Platform;
import javafx.scene.input.MouseEvent;

import java.util.List;
import java.util.Random;

public class BattleController {

    private final Battle battle;
    private final BattleView view;
    private final Runnable onBattleEnd;
    private final Random rng = new Random();

    private boolean awaitingTarget = false;
    private List<Unit> pendingTargets = List.of();

    public BattleController(Battle battle, BattleView view, Runnable onBattleEnd) {
        this.battle = battle;
        this.view = view;
        this.onBattleEnd = onBattleEnd;
        bindButtons();
        view.getCanvas().setOnMouseClicked(this::onCanvasClick);
        processTurn();
    }

    private void bindButtons() {
        view.getAttackBtn().setOnAction(e -> onAttackClicked());
        view.getDefendBtn().setOnAction(e -> onDefendClicked());
        view.getSkipBtn().setOnAction(e -> onSkipClicked());
        view.getSurrenderBtn().setOnAction(e -> surrender());
    }

    private void onAttackClicked() {
        Unit current = battle.getCurrentUnit();
        if (current == null || !battle.isAlly(current)) return;

        // Маг — AoE сразу, без выбора цели
        if (current instanceof MageUnit mage) {
            BattleService.mageAttackAll(mage, battle.getEnemies());
            finishAction();
            return;
        }

        List<Unit> enemySlots = battle.getEnemySlots();
        List<Unit> allySlots = battle.getAllySlots();
        int mySlot = battle.getSlotOf(current);

        List<Unit> targets = current.getValidTargets(enemySlots, allySlots, mySlot);
        if (targets.isEmpty()) {
            System.out.println("Нет доступных целей");
            return;
        }

        awaitingTarget = true;
        pendingTargets = targets;
        view.setHighlighted(targets);
        view.updateStatus();
    }

    private void onCanvasClick(MouseEvent e) {
        if (!awaitingTarget) return;
        Unit clicked = view.getUnitAt(e.getX(), e.getY());
        if (clicked == null) return;
        if (!pendingTargets.contains(clicked)) {
            System.out.println("Эта цель недоступна");
            return;
        }

        Unit current = battle.getCurrentUnit();
        if (current == null) return;

        if (current instanceof HealerUnit healer) {
            BattleService.heal(healer, clicked);
        } else {
            BattleService.attack(current, clicked);
        }

        awaitingTarget = false;
        pendingTargets = List.of();
        view.setHighlighted(List.of());
        finishAction();
    }

    private void onDefendClicked() {
        Unit current = battle.getCurrentUnit();
        if (current == null || !battle.isAlly(current)) return;
        current.startDefending();
        finishAction();
    }

    private void onSkipClicked() {
        Unit current = battle.getCurrentUnit();
        if (current == null || !battle.isAlly(current)) return;
        battle.skipCurrent();
        processTurn();
    }

    private void surrender() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Сдаться");
        alert.setHeaderText("Сдаться и выйти в меню?");
        alert.setContentText("Бой будет проигран.");
        alert.showAndWait().ifPresent(res -> {
            if (res == javafx.scene.control.ButtonType.OK) {
                battle.setState(BattleState.DEFEAT);
                onBattleEnd.run();
            }
        });
    }

    private void processTurn() {
        if (battle.getState() != BattleState.ONGOING) {
            onBattleEnd.run();
            return;
        }

        Unit current = battle.getCurrentUnit();
        if (current == null) {
            battle.nextTurn();
            processTurn();
            return;
        }

        if (current.isParalyzed()) {
            current.clearParalysis();
            System.out.println(current.getName() + " парализован и пропускает ход");
            battle.nextTurn();
            processTurn();
            return;
        }

        // снять защиту в начале хода
        current.stopDefending();

        view.redraw();

        if (battle.isEnemy(current)) {
            Platform.runLater(() -> {
                aiTurn(current);
                finishAction();
            });
        }
    }

    /** AI: использует ту же логику getValidTargets, что и игрок. */
    private void aiTurn(Unit current) {
        // Для врага "вражеские слоты" — это наши слоты, и наоборот
        List<Unit> targetSlots = battle.getAllySlots();
        List<Unit> ownSlots = battle.getEnemySlots();
        int mySlot = battle.getSlotOf(current);

        if (current instanceof MageUnit mage) {
            BattleService.mageAttackAll(mage, battle.getAllies());
            return;
        }

        List<Unit> targets = current.getValidTargets(targetSlots, ownSlots, mySlot);
        if (targets.isEmpty()) {
            System.out.println(current.getName() + " не может найти цель");
            return;
        }

        // лекарь лечит раненого, иначе — атака
        if (current instanceof HealerUnit healer) {
            Unit target = targets.stream()
                    .filter(u -> u.getHealth() < u.getMaxHealth())
                    .findFirst().orElse(targets.get(0));
            BattleService.heal(healer, target);
        } else {
            Unit target = targets.get(rng.nextInt(targets.size()));
            BattleService.attack(current, target);
        }
    }

    private void finishAction() {
        battle.nextTurn();
        battle.checkEnd();
        view.redraw();
        if (battle.getState() != BattleState.ONGOING) {
            onBattleEnd.run();
        } else {
            processTurn();
        }
    }
}