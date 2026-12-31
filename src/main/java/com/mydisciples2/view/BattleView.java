package com.mydisciples2.view;

import com.mydisciples2.model.battle.Battle;
import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.util.Constants;
import com.mydisciples2.util.ResourceLoader;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.List;

public class BattleView extends BorderPane {

    private final Battle battle;
    private final Canvas canvas;
    private final Label statusLabel;

    private final Button attackBtn;
    private final Button defendBtn;
    private final Button skipBtn;
    private final Button surrenderBtn;

    private static final int ROWS = 3;
    private static final int GAP = 90;

    public BattleView(Battle battle) {
        this.battle = battle;

        int cw = Constants.BATTLE_CELL_WIDTH;
        int ch = Constants.BATTLE_CELL_HEIGHT;
        int w = 4 * cw + GAP + 80;
        int h = ROWS * ch + 120;
        canvas = new Canvas(w, h);

        Pane pane = new Pane(canvas);
        pane.setStyle("-fx-background-color: #1a1410;");

        HBox bottom = new HBox(10);
        bottom.setStyle("-fx-padding: 8; -fx-background-color: #2b2118;");

        attackBtn = makeImageButton(Constants.IMG_BTN_ATTACK, "Атака");
        defendBtn = makeImageButton(Constants.IMG_BTN_DEFEND, "Защита");
        skipBtn = makeImageButton(Constants.IMG_BTN_SKIP, "Пропуск");
        surrenderBtn = makeImageButton(Constants.IMG_BTN_MENU, "Сдаться");

        statusLabel = new Label("Раунд " + battle.getRoundNumber());
        statusLabel.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif;");

        bottom.getChildren().addAll(statusLabel, attackBtn, defendBtn, skipBtn, surrenderBtn);
        setCenter(pane);
        setBottom(bottom);

        // ПКМ по юниту — контекстное меню со статами
        canvas.setOnContextMenuRequested(e -> {
            Unit u = getUnitAt(e.getX(), e.getY());
            if (u != null) {
                UnitContextMenu.build(u).show(canvas, e.getScreenX(), e.getScreenY());
            }
        });

        redraw();
    }

    private Button makeImageButton(String imageFile, String text) {
        Button b = new Button(text);
        ImageView iv = new ImageView(ResourceLoader.load(imageFile));
        iv.setFitWidth(260);
        iv.setFitHeight(86);
        b.setGraphic(iv);
        b.setContentDisplay(javafx.scene.control.ContentDisplay.CENTER);
        b.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-padding: 0;" +
                        "-fx-border-color: transparent;" +
                        "-fx-text-fill: #fff3d0;" +
                        "-fx-font-family: Serif;" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 4, 0.8, 0, 0);"
        );
        return b;
    }

    public Canvas getCanvas() { return canvas; }
    public Button getAttackBtn() { return attackBtn; }
    public Button getDefendBtn() { return defendBtn; }
    public Button getSkipBtn() { return skipBtn; }
    public Button getSurrenderBtn() { return surrenderBtn; }

    public void updateStatus() {
        Unit cur = battle.getCurrentUnit();
        statusLabel.setText("Раунд " + battle.getRoundNumber()
                + "  |  Ход: " + (cur != null ? cur.getName() : "—"));
    }

    private List<Unit> highlighted = List.of();

    public void setHighlighted(List<Unit> units) {
        this.highlighted = units == null ? List.of() : units;
        redraw();
    }

    public Unit getUnitAt(double canvasX, double canvasY) {
        int cw = Constants.BATTLE_CELL_WIDTH;
        int ch = Constants.BATTLE_CELL_HEIGHT;
        int offsetX = 40;
        int offsetY = 40;

        int col = -1;
        if (canvasX >= offsetX && canvasX < offsetX + cw) col = 0;
        else if (canvasX >= offsetX + cw && canvasX < offsetX + 2 * cw) col = 1;
        else if (canvasX >= offsetX + 2 * cw + GAP && canvasX < offsetX + 3 * cw + GAP) col = 2;
        else if (canvasX >= offsetX + 3 * cw + GAP && canvasX < offsetX + 4 * cw + GAP) col = 3;

        if (col < 0) return null;
        int row = (int) ((canvasY - offsetY) / ch);
        if (row < 0 || row >= ROWS) return null;

        List<Unit> side = (col < 2) ? battle.getAllies() : battle.getEnemies();
        int index;
        if (col == 0) index = 3 + row;
        else if (col == 1) index = row;
        else if (col == 2) index = row;
        else index = 3 + row;

        if (index < 0 || index >= side.size()) return null;
        Unit u = side.get(index);
        return (u != null && u.isAlive()) ? u : null;
    }

    public void redraw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        int cw = Constants.BATTLE_CELL_WIDTH;
        int ch = Constants.BATTLE_CELL_HEIGHT;
        int offsetX = 40;
        int offsetY = 40;

        int col0 = offsetX;
        int col1 = offsetX + cw;
        int col2 = offsetX + 2 * cw + GAP;
        int col3 = offsetX + 3 * cw + GAP;

        g.setFill(Color.GOLD);
        g.setFont(Font.font("Serif", 16));
        g.fillText("Наш дальний", col0, 25);
        g.fillText("Наш ближний", col1, 25);
        g.fillText("Враг ближний", col2, 25);
        g.fillText("Враг дальний", col3, 25);

        for (int row = 0; row < ROWS; row++) {
            drawCell(g, col0, offsetY + row * ch, cw, ch);
            drawCell(g, col1, offsetY + row * ch, cw, ch);
            drawCell(g, col2, offsetY + row * ch, cw, ch);
            drawCell(g, col3, offsetY + row * ch, cw, ch);
        }

        int frontX = offsetX + 2 * cw + GAP / 2;
        g.setStroke(new Color(0.55, 0.08, 0.08, 1));
        g.setLineWidth(3);
        g.strokeLine(frontX, offsetY - 10, frontX, offsetY + ROWS * ch + 10);

        drawSide(g, battle.getAllies(), col1, col0, offsetY, cw, ch);
        drawSide(g, battle.getEnemies(), col2, col3, offsetY, cw, ch);

        // Подсветка валидных целей
        for (Unit u : highlighted) {
            int idx = battle.getAllies().indexOf(u);
            boolean ally = idx >= 0;
            if (!ally) idx = battle.getEnemies().indexOf(u);
            if (idx < 0) continue;
            int row = idx % 3;
            int col = ally ? (idx < 3 ? 1 : 0) : (idx < 3 ? 2 : 3);
            int x = offsetX + col * cw + (col >= 2 ? GAP : 0);
            int y = offsetY + row * ch;
            g.setStroke(Color.YELLOW);
            g.setLineWidth(4);
            g.strokeRect(x + 2, y + 2, cw - 8, ch - 8);
        }

        updateStatus();
    }

    private void drawCell(GraphicsContext g, int x, int y, int cw, int ch) {
        g.setFill(new Color(0.25, 0.20, 0.14, 1));
        g.fillRect(x, y, cw - 4, ch - 4);
        g.setStroke(new Color(0.72, 0.52, 0.04, 1));
        g.strokeRect(x, y, cw - 4, ch - 4);
    }

    private void drawSide(GraphicsContext g, List<Unit> units,
                          int frontX, int backX, int offsetY, int cw, int ch) {
        Unit current = battle.getCurrentUnit();
        for (int i = 0; i < units.size() && i < 6; i++) {
            int row = i % 3;
            int x = (i < 3) ? frontX : backX;
            int y = offsetY + row * ch;
            Unit u = units.get(i);

            if (!u.isAlive()) {
                Image corpse = ResourceLoader.load(Constants.IMG_CORPSE);
                g.drawImage(corpse, x + 15, y + 20, cw - 40, ch - 60);
                continue;
            }

            // Подсветка ходящего юнита (заливка + рамка)
            if (u == current) {
                g.setFill(new Color(1, 0.84, 0, 0.15));
                g.fillRect(x + 2, y + 2, cw - 8, ch - 8);
                g.setStroke(battle.isAlly(u) ? Color.GOLD : Color.CRIMSON);
                g.setLineWidth(4);
                g.strokeRect(x + 2, y + 2, cw - 8, ch - 8);
            }

            String key = Constants.UNIT_ICON_PREFIX + u.getType().getIconKey() + ".png";
            Image icon = ResourceLoader.load(key);
            g.drawImage(icon, x + 10, y + 10, cw - 24, ch - 50);

            g.setFill(Color.WHITE);
            g.setFont(Font.font("Serif", 12));
            String hp = u.getHealth() + "/" + u.getMaxHealth();
            g.fillText(hp, x + 15, y + ch - 10);

            if (u.isParalyzed()) {
                g.setFill(Color.MAGENTA);
                g.fillText("ПАРАЛИЧ", x + 10, y + 20);
            }

            if (u == current) {
                g.setFill(Color.GOLD);
                g.setFont(Font.font("Serif", 12));
                g.fillText("ХОД", x + 8, y + 16);
            }
        }
    }
}