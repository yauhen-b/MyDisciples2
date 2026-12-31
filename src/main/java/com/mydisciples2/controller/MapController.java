package com.mydisciples2.controller;

import com.mydisciples2.App;
import com.mydisciples2.model.battle.Battle;
import com.mydisciples2.model.battle.BattleState;
import com.mydisciples2.model.map.GameState;
import com.mydisciples2.model.map.Tile;
import com.mydisciples2.model.squad.EnemySquad;
import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.service.BattleService;
import com.mydisciples2.util.Constants;
import com.mydisciples2.view.BattleView;
import com.mydisciples2.view.ChestRewardDialog;
import com.mydisciples2.view.MapView;
import com.mydisciples2.view.SquadView;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class MapController {

    private final GameState state;
    private final MapView view;
    private ContextMenu currentMenu;
    private boolean awaitingSpellTarget = false;

    public MapController(GameState state, MapView view) {
        this.state = state;
        this.view = view;
        bindCanvas();
        bindButtons();
    }

    /** BFS-путь от (sx,sy) до (tx,ty) по проходимым клеткам. Возвращает список клеток без стартовой. */
    private java.util.List<int[]> findPath(int sx, int sy, int tx, int ty) {
        int w = state.getMap().getWidth();
        int h = state.getMap().getHeight();
        boolean[][] visited = new boolean[w][h];
        int[][] prevX = new int[w][h];
        int[][] prevY = new int[w][h];
        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
        queue.add(new int[]{sx, sy});
        visited[sx][sy] = true;

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            if (cur[0] == tx && cur[1] == ty) break;
            for (int d = 0; d < 4; d++) {
                int nx = cur[0] + dx[d];
                int ny = cur[1] + dy[d];
                if (nx < 0 || nx >= w || ny < 0 || ny >= h) continue;
                if (visited[nx][ny]) continue;
                Tile t = state.getMap().getTile(nx, ny);
                if (t == null || !t.isPassable()) continue;
                visited[nx][ny] = true;
                prevX[nx][ny] = cur[0];
                prevY[nx][ny] = cur[1];
                queue.add(new int[]{nx, ny});
            }
        }

        if (!visited[tx][ty]) return null;
        java.util.LinkedList<int[]> path = new java.util.LinkedList<>();
        int cx = tx, cy = ty;
        while (cx != sx || cy != sy) {
            path.addFirst(new int[]{cx, cy});
            int px = prevX[cx][cy];
            int py = prevY[cx][cy];
            cx = px; cy = py;
        }
        return path;
    }

    private void bindCanvas() {
        view.getCanvas().setOnMouseClicked(this::onCanvasClick);
    }

    private void onCanvasClick(MouseEvent e) {
        closeContextMenu();

        if (awaitingSpellTarget) {
            if (e.getButton() == MouseButton.PRIMARY) {
                int tx = view.tileXAt(e.getX());
                int ty = view.tileYAt(e.getY());
                Tile tile = state.getMap().getTile(tx, ty);

                if (tile != null && tile.hasEnemy()) {
                    int dx = tx - state.getHeroX();
                    int dy = ty - state.getHeroY();
                    boolean inRange = dx * dx + dy * dy
                            <= Constants.FOG_OF_WAR_RADIUS * Constants.FOG_OF_WAR_RADIUS;

                    if (inRange) {
                        // Вот здесь списываем ману — только когда цель выбрана и она в радиусе
                        state.spendMana(100);
                        for (Unit u : tile.getEnemy().getUnits()) {
                            if (u.isAlive()) u.takeDamage(30);
                        }
                        System.out.println("Заклинание: 30 урона отряду врага");
                        if (tile.getEnemy().isDefeated()) {
                            tile.clearEnemy();
                        }
                        view.updateLabels();
                        view.redraw();
                    } else {
                        System.out.println("Цель вне зоны видимости — мана не потрачена");
                    }
                } else {
                    System.out.println("Кликните по отряду врага");
                }
            }
            awaitingSpellTarget = false;
            return;
        }

        int tx = view.tileXAt(e.getX());
        int ty = view.tileYAt(e.getY());
        Tile tile = state.getMap().getTile(tx, ty);
        if (tile == null) return;

        if (e.getButton() == MouseButton.SECONDARY) {
            if (tile.hasEnemy()) showEnemyContextMenu(e, tile.getEnemy());
            return;
        }

        if (e.getButton() != MouseButton.PRIMARY) return;

        if (e.getButton() != MouseButton.PRIMARY) return;

        // Клик по врагу — атака/бой только если он соседний
        if (tile.hasEnemy()) {
            int dx = Math.abs(tx - state.getHeroX());
            int dy = Math.abs(ty - state.getHeroY());
            if (dx + dy != 1) {
                // Попробуем дойти до соседней с врагом клетки
                // Для простоты: если враг не соседний, ищем путь до клетки перед ним
                System.out.println("Подойдите к врагу вплотную");
                return;
            }
            if (state.getMovePoints() < 5) {
                System.out.println("Не хватает очков движения (нужно 5)");
                return;
            }
            state.spendMovePoints(5);
            startBattle(tile);
            return;
        }

        // Клик по сундуку — только если он соседний
        if (tile.hasChest()) {
            int dx = Math.abs(tx - state.getHeroX());
            int dy = Math.abs(ty - state.getHeroY());
            if (dx + dy != 1) {
                System.out.println("Подойдите к сундуку вплотную");
                return;
            }
            if (state.getMovePoints() < 1) {
                System.out.println("Не хватает очков движения");
                return;
            }
            state.spendMovePoints(1);
            tile.getChest().open();
            view.updateLabels();
            view.redraw();
            ChestRewardDialog.show(state, () -> {
                view.updateLabels();
                view.redraw();
            });
            return;
        }

        // Движение по пути
        if (!tile.isPassable()) return;
        java.util.List<int[]> path = findPath(state.getHeroX(), state.getHeroY(), tx, ty);
        if (path == null || path.isEmpty()) {
            System.out.println("Путь не найден");
            return;
        }

        // Идём по пути, пока хватает movePoints; если на клетке враг/сундук — останавливаемся
        for (int[] step : path) {
            Tile next = state.getMap().getTile(step[0], step[1]);
            if (next == null || !next.isPassable()) break;
            if (next.hasEnemy() || next.hasChest()) {
                System.out.println("На пути препятствие — подойдите вплотную");
                break;
            }
            if (state.getMovePoints() < 1) {
                System.out.println("Не хватает очков движения");
                break;
            }
            state.spendMovePoints(1);
            state.setHeroPosition(step[0], step[1]);
        }

        view.updateLabels();
        view.redraw();
    }

    private void startBattle(Tile enemyTile) {
        Battle battle = new Battle(
                state.getPlayerSquad().getUnits(),
                enemyTile.getEnemy().getUnits()
        );
        BattleView battleView = new BattleView(battle);

        Scene battleScene = new Scene(battleView, 1280, 720);
        App.primaryStage.setScene(battleScene);
        App.primaryStage.setTitle("My Disciples 2 — Бой");

        new BattleController(battle, battleView, () -> endBattle(battle, enemyTile));
    }

    private void endBattle(Battle battle, Tile enemyTile) {
        if (battle.getState() == BattleState.VICTORY) {
            int reward = BattleService.calculateExperienceReward(
                    enemyTile.getEnemy().getUnits(), 6);
            state.getPlayerSquad().getUnits().forEach(u -> {
                if (u.isAlive()) u.gainExperience(reward);
            });
            // павшие восстанавливаются с 1 hp
            state.getPlayerSquad().getUnits().forEach(u -> {
                if (!u.isAlive()) u.reviveWithOneHp();
            });
            enemyTile.clearEnemy();
            System.out.println("Победа! Опыт: " + reward);
            com.mydisciples2.service.ProgressionService.processSquad(state.getPlayerSquad());
            if (enemyTile.getType() == com.mydisciples2.model.map.TileType.BOSS) {
                App.primaryStage.setScene(new javafx.scene.Scene(
                        new com.mydisciples2.view.VictoryView(), 1280, 720));
                return;
            }
            returnToMap();
        } else {
            System.out.println("Поражение (геймовер)");
            App.primaryStage.setScene(new javafx.scene.Scene(new com.mydisciples2.view.GameOverView(), 1280, 720));
        }
    }

    private void returnToMap() {
        // Возвращаем исходную сцену карты (не создаём новую с тем же корнем)
        App.primaryStage.setScene(App.mapScene);
        App.primaryStage.setTitle("My Disciples 2 — Карта");
        view.updateLabels();
        view.redraw();
    }

    private void showEnemyContextMenu(MouseEvent e, EnemySquad squad) {
        closeContextMenu();
        ContextMenu menu = new ContextMenu();
        for (Unit u : squad.getUnits()) {
            MenuItem item = new MenuItem(u.getName() + "  HP " + u.getHealth() + "/" + u.getMaxHealth()
                    + "  DMG " + u.getDamage() + "  INIT " + u.getInitiative());
            item.setDisable(true);
            menu.getItems().add(item);
        }
        menu.setAutoHide(true);
        currentMenu = menu;
        menu.show(view.getCanvas(), e.getScreenX(), e.getScreenY());
    }

    private void openSquadView() {
        SquadView squadView = new SquadView(state.getPlayerSquad());
        new SquadController(state, state.getPlayerSquad(), squadView);
        javafx.scene.Scene scene = new javafx.scene.Scene(squadView, 1280, 720);
        App.primaryStage.setScene(scene);
        App.primaryStage.setTitle("My Disciples 2 — Отряд");
    }

    private void closeContextMenu() {
        if (currentMenu != null && currentMenu.isShowing()) currentMenu.hide();
        currentMenu = null;
    }

    private void bindButtons() {
        view.getSquadBtn().setOnAction(ev -> {
            closeContextMenu();
            openSquadView();
        });
        view.getSpellHealBtn().setOnAction(ev -> {
            closeContextMenu();
            if (state.getMana() < 100) {
                System.out.println("Не хватает маны на лечение");
                return;
            }
            state.spendMana(100);
            for (Unit u : state.getPlayerSquad().getAliveUnits()) {
                int heal = (int) Math.ceil(u.getMaxHealth() * 0.25);
                u.heal(heal);
            }
            System.out.println("Заклинание: лечение отряда на 25%");
            view.updateLabels();
            view.redraw();
        });
        view.getSpellArmorBtn().setOnAction(ev -> {
            closeContextMenu();
            if (state.getMana() < 100) {
                System.out.println("Не хватает маны на броню");
                return;
            }
            state.spendMana(100);
            for (Unit u : state.getPlayerSquad().getAliveUnits()) {
                u.addTemporaryArmorBonus(25);
            }
            System.out.println("Заклинание: броня +25% отряду на ход");
            view.updateLabels();
            view.redraw();
        });
        view.getSpellMoveBtn().setOnAction(ev -> {
            closeContextMenu();
            if (state.getMana() < 100) {
                System.out.println("Не хватает маны на восстановление мува");
                return;
            }
            state.spendMana(100);
            int maxMove = 30 + (state.getHero().getLevel() - 1) * 5;
            state.addMovePoints((int) Math.ceil(maxMove * 0.5));
            System.out.println("Заклинание: +50% мув поинтов");
            view.updateLabels();
            view.redraw();
        });
        view.getSpellDamageBtn().setOnAction(ev -> {
            closeContextMenu();
            if (state.getMana() < 100) {
                System.out.println("Не хватает маны на Урон 30");
                return;
            }
            awaitingSpellTarget = true;
            System.out.println("Выберите отряд врага в зоне видимости");
        });

        view.getEndTurnBtn().setOnAction(ev -> {
            closeContextMenu();
            state.endTurn();
            view.updateLabels();
            view.redraw();
            System.out.println("Ход " + state.getTurnNumber());
        });

        view.getMenuBtn().setOnAction(ev -> {
            closeContextMenu();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.CONFIRMATION);
            alert.setTitle("Выход");
            alert.setHeaderText("Выйти в главное меню?");
            alert.setContentText("Прогресс не сохраняется.");
            alert.showAndWait().ifPresent(res -> {
                if (res == javafx.scene.control.ButtonType.OK) {
                    App.returnToMainMenu();
                }
            });
        });
    }

    private void castSpell(String name) {
        if (state.getMana() < 100) {
            System.out.println("Не хватает маны на " + name);
            return;
        }
        state.spendMana(100);
        view.updateLabels();
        System.out.println("Заклинание: " + name + " (заглушка)");
    }
}