package com.mydisciples2.view;

import com.mydisciples2.model.item.Item;
import com.mydisciples2.model.item.ItemType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class ItemContextMenu {

    private ItemContextMenu() {}

    public static ContextMenu build(Item item) {
        ItemType t = item.getType();
        ContextMenu menu = new ContextMenu();

        // Тёмный фон меню
        menu.setStyle(
                "-fx-background-color: #2b2118;" +
                        "-fx-border-color: #b8860b;" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 0;" +
                        "-fx-border-radius: 0;"
        );

        Label name = new Label(t.getDisplayName());
        name.setStyle("-fx-text-fill: #d4af37; -fx-font-family: Serif; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label slot = new Label("Слот: " + (t.getSlot() != null ? t.getSlot().name() : "—"));
        slot.setStyle("-fx-text-fill: #8a7f6a; -fx-font-family: Serif; -fx-font-size: 11px;");

        VBox head = new VBox(2, name, slot);
        head.setStyle("-fx-padding: 4 8 4 8; -fx-background-color: #2b2118;");
        menu.getItems().add(new CustomMenuItem(head, true));

        for (String line : describeEffects(t)) {
            Label l = new Label(line);
            l.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 12px;");
            HBox box = new HBox(l);
            box.setStyle("-fx-padding: 2 8 2 8; -fx-background-color: #2b2118;");
            menu.getItems().add(new CustomMenuItem(box, true));
        }

        menu.setAutoHide(true);
        return menu;
    }

    private static java.util.List<String> describeEffects(ItemType t) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        if (t.getBonusDamage() > 0) lines.add("+" + t.getBonusDamage() + " к урону героя");
        if (t.getBonusArmor() > 0) {
            if ("armor_banner".equals(t.getSpecial()))
                lines.add("+" + t.getBonusArmor() + " к броне всем юнитам отряда");
            else
                lines.add("+" + t.getBonusArmor() + " к броне героя");
        }
        if (t.getBonusMaxHealth() > 0) lines.add("+" + t.getBonusMaxHealth() + " к макс. здоровью героя");
        if (t.getBonusSquadMaxHealth() > 0) lines.add("+" + t.getBonusSquadMaxHealth() + " к макс. здоровью всему отряду");
        if (t.getBonusAccuracy() > 0) lines.add("+" + t.getBonusAccuracy() + " к меткости (до 95%)");
        if (t.getBonusMove() > 0) lines.add("+" + t.getBonusMove() + " к очкам движения");
        if (t.getBonusDamagePercent() > 0) lines.add("+" + t.getBonusDamagePercent() + "% к урону/лечению отряда");
        if (t.getParalysisChance() > 0) lines.add("Паралич цели с шансом " + t.getParalysisChance() + "% при попадании");
        if ("double_attack".equals(t.getSpecial())) lines.add("Герой может атаковать дважды за ход");
        if ("potion".equals(t.getSpecial())) lines.add("Восстанавливает 80 HP юниту (вне боя)");
        if (lines.isEmpty()) lines.add("Без эффекта");
        return lines;
    }
}