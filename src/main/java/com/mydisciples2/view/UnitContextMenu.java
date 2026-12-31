package com.mydisciples2.view;

import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.util.Constants;
import com.mydisciples2.util.ResourceLoader;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

public final class UnitContextMenu {

    private UnitContextMenu() {}

    public static ContextMenu build(Unit u) {
        ContextMenu menu = new ContextMenu();

        menu.setStyle(
                "-fx-background-color: #2b2118;" +
                        "-fx-border-color: #b8860b;" +
                        "-fx-border-width: 1;"
        );

        menu.getItems().add(row(Constants.IMG_STAT_HP, "Здоровье", u.getHealth() + " / " + u.getMaxHealth()));
        menu.getItems().add(row(Constants.IMG_STAT_DAMAGE, "Урон", String.valueOf(u.getDamage())));
        menu.getItems().add(row(Constants.IMG_STAT_ACCURACY, "Меткость", u.getAccuracy() + "%"));
        menu.getItems().add(row(Constants.IMG_STAT_ARMOR, "Броня", u.getEffectiveArmor() + "%"));
        menu.getItems().add(row(Constants.IMG_STAT_INITIATIVE, "Инициатива", String.valueOf(u.getInitiative())));
        menu.getItems().add(row(Constants.IMG_STAT_XP, "Опыт", u.getExperience() + " / " + u.getExpToNextLevel()));

        menu.setAutoHide(true);
        return menu;
    }

    private static CustomMenuItem row(String iconFile, String label, String value) {
        ImageView icon = new ImageView(ResourceLoader.load(iconFile));
        icon.setFitWidth(20);
        icon.setFitHeight(20);

        Label l = new Label(label + ":");
        l.setStyle("-fx-text-fill: #b8860b; -fx-font-family: Serif; -fx-font-size: 12px;");
        Label v = new Label(value);
        v.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 12px;");

        HBox box = new HBox(8, icon, l, v);
        box.setStyle("-fx-padding: 4 8 4 8; -fx-background-color: #2b2118;");
        return new CustomMenuItem(box, true);
    }
}