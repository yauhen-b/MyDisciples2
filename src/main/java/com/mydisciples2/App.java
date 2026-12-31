package com.mydisciples2;

import com.mydisciples2.controller.MainMenuController;
import com.mydisciples2.controller.MapController;
import com.mydisciples2.model.map.GameState;
import com.mydisciples2.view.MainMenuView;
import com.mydisciples2.view.MapView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class App extends Application {

    public static Stage primaryStage;
    public static Scene mapScene;
    public static Scene menuScene;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        MainMenuView menuView = new MainMenuView();
        new MainMenuController(menuView);
        menuScene = new Scene(menuView, 1280, 720);

        stage.setTitle("My Disciples 2");
        stage.setScene(menuScene);
        stage.show();
    }

    /** Запуск новой игры: создаём GameState, MapView, MapController, показываем карту. */
    public static void startNewGame() {
        GameState state = new GameState();
        MapView mapView = new MapView(state);
        new MapController(state, mapView);

        mapScene = new Scene(mapView, 1280, 720);
        primaryStage.setTitle("My Disciples 2 — Карта");
        primaryStage.setScene(mapScene);
    }

    /** Возврат в главное меню. */
    public static void returnToMainMenu() {
        primaryStage.setTitle("My Disciples 2");
        primaryStage.setScene(menuScene);
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        launch(args);
    }
}