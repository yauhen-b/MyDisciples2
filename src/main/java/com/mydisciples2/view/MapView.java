package com.mydisciples2.view;

import com.mydisciples2.model.map.GameMap;
import com.mydisciples2.model.map.GameState;
import com.mydisciples2.model.map.Tile;
import com.mydisciples2.model.squad.EnemySquad;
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

public class MapView extends BorderPane {

    private final GameState state;
    private final Canvas canvas;
    private final Label manaLabel;
    private final Label moveLabel;
    private final Label turnLabel;

    private final Button squadBtn;
    private final Button spellHealBtn;
    private final Button spellArmorBtn;
    private final Button spellMoveBtn;
    private final Button spellDamageBtn;
    private final Button endTurnBtn;
    private final Button menuBtn;

    public MapView(GameState state) {
        this.state = state;

        GameMap map = state.getMap();
        canvas = new Canvas(map.getWidth() * Constants.MAP_TILE_SIZE,
                map.getHeight() * Constants.MAP_TILE_SIZE);

        Pane mapPane = new Pane(canvas);
        mapPane.setStyle("-fx-background-color: " + Constants.COLOR_BG + ";");

        HBox bottom = new HBox(8);
        bottom.setStyle("-fx-padding: 8; -fx-background-color: " + Constants.COLOR_BG_LIGHT + ";");

        squadBtn = makeImageButton(Constants.IMG_BTN_SQUAD, "Отряд");
        manaLabel = makeLabel("Мана: " + state.getMana());
        moveLabel = makeLabel("Мув: " + state.getMovePoints());
        turnLabel = makeLabel("Ход: " + state.getTurnNumber());

        spellHealBtn = makeImageButton(Constants.IMG_BTN_SPELL_HEAL, "Лечить 25%");
        spellArmorBtn = makeImageButton(Constants.IMG_BTN_SPELL_ARMOR, "Броня 25%");
        spellMoveBtn = makeImageButton(Constants.IMG_BTN_SPELL_MOVE, "Мув 50%");
        spellDamageBtn = makeImageButton(Constants.IMG_BTN_SPELL_DAMAGE, "Урон 30");

        endTurnBtn = makeImageButton(Constants.IMG_BTN_END_TURN, "Конец хода");
        menuBtn = makeImageButton(Constants.IMG_BTN_MENU, "В меню");

        bottom.getChildren().addAll(
                squadBtn, manaLabel, moveLabel, turnLabel,
                spellHealBtn, spellArmorBtn, spellMoveBtn, spellDamageBtn,
                endTurnBtn, menuBtn
        );

        setCenter(mapPane);
        setBottom(bottom);

        redraw();
    }

    private Button makeImageButton(String imageFile, String text) {
        Button b = new Button(text);
        ImageView iv = new ImageView(ResourceLoader.load(imageFile));
        iv.setFitWidth(120);
        iv.setFitHeight(40);
        b.setGraphic(iv);
        b.setContentDisplay(javafx.scene.control.ContentDisplay.CENTER);
        b.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-padding: 0;" +
                        "-fx-border-color: transparent;" +
                        "-fx-text-fill: #fff3d0;" +
                        "-fx-font-family: Serif;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 4, 0.8, 0, 0);"
        );
        return b;
    }

    private Label makeLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 13px;");
        return l;
    }

    public Canvas getCanvas() { return canvas; }

    public Button getSquadBtn() { return squadBtn; }
    public Button getSpellHealBtn() { return spellHealBtn; }
    public Button getSpellArmorBtn() { return spellArmorBtn; }
    public Button getSpellMoveBtn() { return spellMoveBtn; }
    public Button getSpellDamageBtn() { return spellDamageBtn; }
    public Button getEndTurnBtn() { return endTurnBtn; }
    public Button getMenuBtn() { return menuBtn; }

    public void updateLabels() {
        manaLabel.setText("Мана: " + state.getMana());
        moveLabel.setText("Мув: " + state.getMovePoints());
        turnLabel.setText("Ход: " + state.getTurnNumber());
    }

    public void redraw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        GameMap map = state.getMap();
        int ts = Constants.MAP_TILE_SIZE;

        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                Tile t = map.getTile(x, y);
                double px = x * ts;
                double py = y * ts;

                if (!t.isVisited()) {
                    g.setFill(Color.BLACK);
                    g.fillRect(px, py, ts, ts);
                    continue;
                }

                switch (t.getType()) {
                    case START -> g.setFill(Color.DARKGOLDENROD);
                    case ROAD -> g.setFill(new Color(0.45, 0.36, 0.22, 1));
                    case DEAD_END -> g.setFill(new Color(0.35, 0.28, 0.18, 1));
                    case BOSS -> g.setFill(new Color(0.45, 0.08, 0.08, 1));
                    case FOREST -> g.setFill(new Color(0.10, 0.22, 0.10, 1));
                    case MOUNTAIN -> g.setFill(new Color(0.30, 0.30, 0.32, 1));
                }
                g.fillRect(px, py, ts, ts);

                g.setStroke(new Color(0, 0, 0, 0.35));
                g.strokeRect(px, py, ts, ts);

                if (t.hasChest()) {
                    Image chest = ResourceLoader.load(Constants.IMG_CHEST);
                    g.drawImage(chest, px + 4, py + 4, ts - 8, ts - 8);
                }

                if (t.hasEnemy()) {
                    EnemySquad sq = t.getEnemy();
                    Unit strongest = sq.getStrongest();
                    if (strongest != null) {
                        String key = Constants.UNIT_ICON_PREFIX + strongest.getType().getIconKey() + ".png";
                        Image icon = ResourceLoader.load(key);
                        g.drawImage(icon, px + 2, py + 2, ts - 4, ts - 4);
                    }
                }
            }
        }

        double hx = state.getHeroX() * ts;
        double hy = state.getHeroY() * ts;
        Image heroIcon = ResourceLoader.load(Constants.UNIT_ICON_PREFIX + "hero.png");
        g.drawImage(heroIcon, hx + 2, hy + 2, ts - 4, ts - 4);

        g.setStroke(Color.GOLD);
        g.setLineWidth(2);
        g.strokeRect(hx + 1, hy + 1, ts - 2, ts - 2);

        // Индикатор баффа брони
        if (state.isArmorBuffActive()) {
            Image shieldIcon = ResourceLoader.load(Constants.IMG_STAT_ARMOR);
            g.drawImage(shieldIcon, hx + ts - 14, hy - 10, 18, 18);
        }
    }

    public int tileXAt(double canvasX) { return (int) (canvasX / Constants.MAP_TILE_SIZE); }
    public int tileYAt(double canvasY) { return (int) (canvasY / Constants.MAP_TILE_SIZE); }
}