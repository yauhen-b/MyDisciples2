package com.mydisciples2.view;

import com.mydisciples2.App;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.Scene;

public class GameOverView extends VBox {

    public GameOverView() {
        setAlignment(Pos.CENTER);
        setSpacing(20);
        setStyle("-fx-background-color: #1a0a0a;");

        Label title = new Label("ПОРАЖЕНИЕ");
        title.setFont(Font.font("Serif", 64));
        title.setTextFill(Color.DARKRED);

        Button menu = new Button("В главное меню");
        menu.setStyle("-fx-background-color: #3c2d1e; -fx-text-fill: #e8dcc0; " +
                "-fx-border-color: #b8860b; -fx-font-family: Serif; -fx-font-size: 16px;");
        menu.setOnAction(e -> App.returnToMainMenu());

        getChildren().addAll(title, menu);
    }
}