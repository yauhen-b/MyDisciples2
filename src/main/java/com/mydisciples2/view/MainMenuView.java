package com.mydisciples2.view;

import com.mydisciples2.util.Constants;
import com.mydisciples2.util.ResourceLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainMenuView extends StackPane {

    private final Button newGameBtn;
    private final Button exitBtn;

    public MainMenuView() {
        ImageView bg = new ImageView(ResourceLoader.load(Constants.IMG_MENU_BG));
        bg.setFitWidth(1280);
        bg.setFitHeight(720);

        newGameBtn = makeImageButton(Constants.IMG_BTN_NEW_GAME, "Новая игра");
        exitBtn = makeImageButton(Constants.IMG_BTN_EXIT, "Выход");

        VBox buttons = new VBox(20, newGameBtn, exitBtn);
        buttons.setAlignment(Pos.CENTER);
        buttons.setTranslateY(180);

        getChildren().addAll(bg, buttons);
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

    public Button getNewGameBtn() { return newGameBtn; }
    public Button getExitBtn() { return exitBtn; }
}