package com.mydisciples2.view;

import com.mydisciples2.App;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class VictoryView extends VBox {

    public VictoryView() {
        setAlignment(Pos.CENTER);
        setSpacing(20);
        setStyle("-fx-background-color: #1a1410;");

        Label title = new Label("ПОБЕДА!");
        title.setFont(Font.font("Serif", 64));
        title.setTextFill(Color.GOLD);

        Button menu = new Button("В главное меню");
        menu.setStyle("-fx-background-color: #3c2d1e; -fx-text-fill: #e8dcc0; " +
                "-fx-border-color: #b8860b; -fx-font-family: Serif; -fx-font-size: 16px;");
        menu.setOnAction(e -> App.returnToMainMenu());

        getChildren().addAll(title, menu);
    }
}