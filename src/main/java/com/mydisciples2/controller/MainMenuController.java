package com.mydisciples2.controller;

import com.mydisciples2.App;
import com.mydisciples2.view.MainMenuView;
import javafx.application.Platform;

public class MainMenuController {

    private final MainMenuView view;

    public MainMenuController(MainMenuView view) {
        this.view = view;
        view.getNewGameBtn().setOnAction(e -> App.startNewGame());
        view.getExitBtn().setOnAction(e -> Platform.exit());
    }
}