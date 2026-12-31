package com.mydisciples2.view;

import com.mydisciples2.model.item.Equipment;
import com.mydisciples2.model.item.Inventory;
import com.mydisciples2.model.item.Item;
import com.mydisciples2.model.item.ItemSlot;
import com.mydisciples2.model.squad.PlayerSquad;
import com.mydisciples2.model.unit.Hero;
import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.util.Constants;
import com.mydisciples2.util.ResourceLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class SquadView extends BorderPane {

    private final PlayerSquad squad;
    private final Hero hero;

    private final VBox inventoryBox;
    private final Label potionLabel;
    private final ImageView potionIconView;
    private final Button backBtn;
    private ItemSlot highlightedSlot = null;
    private final GridPane unitsGrid;
    private final VBox dollBox;

    // Callbacks
    public interface SlotDropHandler { void accept(int inventoryIndex, ItemSlot slot); }
    public interface SlotUnequipHandler { void accept(ItemSlot slot); }
    public interface PotionDropHandler { void accept(Unit target); }

    private SlotDropHandler onItemDroppedOnSlot;
    private SlotUnequipHandler onItemUnequipped;
    private PotionDropHandler onPotionDropped;

    public SquadView(PlayerSquad squad) {
        this.squad = squad;
        this.hero = squad.getHero();

        setStyle("-fx-background-color: #1a1410;");

        // Левая часть — юниты
        unitsGrid = new GridPane();
        unitsGrid.setHgap(10);
        unitsGrid.setVgap(10);
        unitsGrid.setPadding(new Insets(10));

        // Правая часть — кукла + слоты
        dollBox = new VBox(8);
        dollBox.setPadding(new Insets(10));
        dollBox.setAlignment(Pos.TOP_CENTER);

        // Инвентарь
        inventoryBox = new VBox(6);
        inventoryBox.setPadding(new Insets(8));
        inventoryBox.setStyle("-fx-background-color: #2b2118; -fx-border-color: #b8860b;");

        ScrollPane invScroll = new ScrollPane(inventoryBox);
        invScroll.setFitToWidth(true);
        invScroll.setPrefHeight(180);
        invScroll.setStyle("-fx-background: #2b2118;");

        potionLabel = new Label("Зелья: 0");
        potionLabel.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif;");

        potionIconView = new ImageView(ResourceLoader.load(Constants.IMG_POTION));
        potionIconView.setFitWidth(40);
        potionIconView.setFitHeight(40);
        potionIconView.setOnDragDetected(e -> {
            Dragboard db = potionIconView.startDragAndDrop(TransferMode.COPY);
            ClipboardContent content = new ClipboardContent();
            content.putString("potion");
            db.setContent(content);
            e.consume();
        });

        backBtn = new Button("Назад");
        backBtn.setStyle("-fx-background-color: #3c2d1e; -fx-text-fill: #e8dcc0; " +
                "-fx-border-color: #b8860b; -fx-font-family: Serif;");

        HBox bottom = new HBox(10, potionIconView, potionLabel, backBtn);
        bottom.setPadding(new Insets(8));
        bottom.setStyle("-fx-background-color: #2b2118;");
        bottom.setAlignment(Pos.CENTER_LEFT);

        Label heroTitle = new Label("Герой");
        heroTitle.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 16px;");

        VBox rightPane = new VBox(10, heroTitle, dollBox, invScroll);
        rightPane.setPadding(new Insets(10));
        rightPane.setPrefWidth(360);

        Label leftTitle = new Label("Отряд");
        leftTitle.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 16px;");

        VBox leftPane = new VBox(8, leftTitle, unitsGrid);
        leftPane.setPadding(new Insets(10));

        setLeft(leftPane);
        setCenter(rightPane);
        setBottom(bottom);

        rebuildAll();
    }

    public Button getBackBtn() { return backBtn; }

    public void setOnItemDroppedOnSlot(SlotDropHandler h) { this.onItemDroppedOnSlot = h; }
    public void setOnItemUnequipped(SlotUnequipHandler h) { this.onItemUnequipped = h; }
    public void setOnPotionDropped(PotionDropHandler h) { this.onPotionDropped = h; }

    public void rebuildAll() {
        rebuildUnits();
        rebuildDoll();
        rebuildInventory();
        rebuildPotions();
    }

    private void rebuildUnits() {
        unitsGrid.getChildren().clear();
        List<Unit> units = squad.getUnits();
        for (int i = 0; i < units.size(); i++) {
            Unit u = units.get(i);
            VBox cell = new VBox(4);
            cell.setAlignment(Pos.CENTER);
            cell.setStyle("-fx-background-color: #2b2118; -fx-border-color: #b8860b; -fx-padding: 6;");
            cell.setPrefWidth(110);

            String iconPath = Constants.UNIT_ICON_PREFIX + u.getType().getIconKey() + ".png";
            ImageView iv = new ImageView(ResourceLoader.load(iconPath));
            iv.setFitWidth(64);
            iv.setFitHeight(64);

            Label name = new Label(u.getName());
            name.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 11px;");
            Label hp = new Label(u.getHealth() + "/" + u.getMaxHealth());
            hp.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 11px;");
            Label xp = new Label("XP " + u.getExperience() + "/" + u.getExpToNextLevel());
            xp.setStyle("-fx-text-fill: #d4af37; -fx-font-family: Serif; -fx-font-size: 10px;");

            cell.getChildren().addAll(iv, name, hp, xp);

            cell.setOnContextMenuRequested(e -> {
                UnitContextMenu.build(u).show(cell, e.getScreenX(), e.getScreenY());
            });

            if (u.canLevelUp() && u.isAlive()) {
                Label ready = new Label("★ ЭВОЛЮЦИЯ");
                ready.setStyle("-fx-text-fill: #00ff66; -fx-font-family: Serif; -fx-font-size: 10px;");
                cell.getChildren().add(ready);
            }

            // Приём зелья
            cell.setOnDragOver(e -> {
                if (e.getDragboard().hasString() && e.getDragboard().getString().startsWith("potion")) {
                    e.acceptTransferModes(TransferMode.COPY);
                }
                e.consume();
            });
            cell.setOnDragDropped(e -> {
                String data = e.getDragboard().getString();
                if (data != null && data.startsWith("potion")) {
                    if (onPotionDropped != null) onPotionDropped.accept(u);
                    e.setDropCompleted(true);
                }
                e.consume();
            });

            // Наш ближний ряд — правая колонка (i 0..2), дальний — левая (i 3..5)
            unitsGrid.add(cell, i < 3 ? 1 : 0, i % 3);
        }
    }

    private void rebuildDoll() {
        dollBox.getChildren().clear();

        ImageView doll = new ImageView(ResourceLoader.load(Constants.IMG_HERO_DOLL));
        doll.setFitWidth(160);
        doll.setFitHeight(260);
        dollBox.getChildren().add(doll);

        GridPane slots = new GridPane();
        slots.setHgap(6);
        slots.setVgap(6);

        Equipment eq = hero.getEquipment();
        ItemSlot[] order = {
                ItemSlot.WEAPON, ItemSlot.ARMOR, ItemSlot.SHIELD,
                ItemSlot.BOOTS, ItemSlot.BANNER, ItemSlot.ARTIFACT
        };

        for (int i = 0; i < order.length; i++) {
            ItemSlot slot = order[i];
            Item item = eq.get(slot);
            StackPane slotPane = new StackPane();
            slotPane.setPrefSize(56, 56);
            boolean isHighlighted = (slot == highlightedSlot);
            slotPane.setStyle("-fx-background-color: #2b2118; -fx-border-color: "
                    + (isHighlighted ? "#00ff66" : "#b8860b")
                    + "; -fx-border-width: " + (isHighlighted ? 3 : 1) + ";");

            if (item != null) {
                ImageView iv = new ImageView(ResourceLoader.load(item.getType().getIconKey()));
                iv.setFitWidth(48);
                iv.setFitHeight(48);
                slotPane.getChildren().add(iv);
            }

            // Принимаем только предмет, подходящий к этому слоту
            slotPane.setOnDragOver(e -> {
                if (!e.getDragboard().hasString()) { e.consume(); return; }
                String data = e.getDragboard().getString();
                if (data.startsWith("inv:")) {
                    int idx = Integer.parseInt(data.substring(4));
                    List<Item> items = hero.getInventory().getItems();
                    if (idx >= 0 && idx < items.size()) {
                        Item dragged = items.get(idx);
                        if (dragged.getSlot() == slot) {
                            e.acceptTransferModes(TransferMode.MOVE);
                        }
                    }
                }
                e.consume();
            });
            slotPane.setOnDragDropped(e -> {
                String data = e.getDragboard().getString();
                if (data != null && data.startsWith("inv:")) {
                    int idx = Integer.parseInt(data.substring(4));
                    if (onItemDroppedOnSlot != null) onItemDroppedOnSlot.accept(idx, slot);
                    e.setDropCompleted(true);
                }
                e.consume();
            });

            if (item != null) {
                slotPane.setOnDragDetected(e -> {
                    Dragboard db = slotPane.startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent content = new ClipboardContent();
                    content.putString("slot:" + slot.name());
                    db.setContent(content);
                    e.consume();
                });
            }
            if (item != null) {
                slotPane.setOnContextMenuRequested(e -> {
                    ItemContextMenu.build(item).show(slotPane, e.getScreenX(), e.getScreenY());
                });
            }

            slots.add(slotPane, i % 3, i / 3);
        }

        dollBox.getChildren().add(slots);
    }

    private void rebuildInventory() {
        inventoryBox.getChildren().clear();
        Inventory inv = hero.getInventory();
        List<Item> items = inv.getItems();
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            final int index = i;
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);

            ImageView iv = new ImageView(ResourceLoader.load(item.getType().getIconKey()));
            iv.setFitWidth(36);
            iv.setFitHeight(36);

            Label name = new Label(item.getName());
            name.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 12px;");

            row.getChildren().addAll(iv, name);

            // ПКМ по предмету в инвентаре — контекстное меню с описанием
            row.setOnContextMenuRequested(e -> {
                ItemContextMenu.build(item).show(row, e.getScreenX(), e.getScreenY());
            });

            row.setOnDragDetected(e -> {
                highlightedSlot = item.getSlot();
                rebuildDoll();
                Dragboard db = row.startDragAndDrop(TransferMode.MOVE);
                ClipboardContent content = new ClipboardContent();
                content.putString("inv:" + index);
                db.setContent(content);
                e.consume();
            });

            row.setOnDragDone(e -> {
                highlightedSlot = null;
                rebuildDoll();
            });

            row.setOnDragOver(e -> {
                if (e.getDragboard().hasString() && e.getDragboard().getString().startsWith("slot:")) {
                    e.acceptTransferModes(TransferMode.MOVE);
                }
                e.consume();
            });
            row.setOnDragDropped(e -> {
                String data = e.getDragboard().getString();
                if (data != null && data.startsWith("slot:")) {
                    ItemSlot slot = ItemSlot.valueOf(data.substring(5));
                    if (onItemUnequipped != null) onItemUnequipped.accept(slot);
                    e.setDropCompleted(true);
                }
                e.consume();
            });

            inventoryBox.getChildren().add(row);
        }
    }

    private void rebuildPotions() {
        int count = hero.getInventory().getPotionCount();
        potionLabel.setText("Зелья: " + count);
        potionIconView.setVisible(count > 0);
    }
}