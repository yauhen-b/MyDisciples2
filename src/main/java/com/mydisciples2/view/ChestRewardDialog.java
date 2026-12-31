package com.mydisciples2.view;

import com.mydisciples2.model.map.GameState;
import com.mydisciples2.model.unit.Unit;
import com.mydisciples2.service.LootService;
import com.mydisciples2.model.item.Item;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ChestRewardDialog {

    public enum Reward { POTION, XP, ARTIFACT, MANA }

    public static void show(GameState state, Runnable onDone) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Сундук");

        Label title = new Label("Выберите награду");
        title.setStyle("-fx-text-fill: #e8dcc0; -fx-font-family: Serif; -fx-font-size: 18px;");

        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: #1a1410; -fx-border-color: #b8860b; -fx-border-width: 2;");
        box.getChildren().add(title);

        LootService loot = state.getLootService();

        Button potionBtn = makeButton("Зелье лечения (+80 hp)");
        potionBtn.setOnAction(e -> {
            state.getHero().getInventory().add(new Item(com.mydisciples2.model.item.ItemType.POTION));
            stage.close();
            onDone.run();
        });

        Button xpBtn = makeButton("+100 опыта герою");
        xpBtn.setOnAction(e -> {
            state.getHero().gainExperience(100);
            System.out.println("Герой получил 100 опыта");
            stage.close();
            onDone.run();
        });

        Button artifactBtn = makeButton("Артефакт");
        artifactBtn.setOnAction(e -> {
            Item art = loot.nextArtifact();
            if (art != null) {
                state.getHero().getInventory().add(art);
                System.out.println("Получен артефакт: " + art.getName());
            } else {
                // все артефакты выданы — fallback
                state.getHero().getInventory().add(new Item(com.mydisciples2.model.item.ItemType.POTION));
                state.getHero().gainExperience(100);
                System.out.println("Все артефакты собраны: +100 опыта и зелье");
            }
            stage.close();
            onDone.run();
        });

        Button manaBtn = makeButton("+100 маны");
        manaBtn.setOnAction(e -> {
            state.addMana(100);
            stage.close();
            onDone.run();
        });

        box.getChildren().addAll(potionBtn, xpBtn, artifactBtn, manaBtn);

        Scene scene = new Scene(box, 360, 260);
        stage.setScene(scene);
        stage.showAndWait();
    }

    private static Button makeButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #3c2d1e; -fx-text-fill: #e8dcc0; " +
                "-fx-border-color: #b8860b; -fx-font-family: Serif; -fx-font-size: 13px;");
        return b;
    }
}