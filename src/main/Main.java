package main;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import me.funkel.Client;
import me.funkel.views.ViewManager;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Client.getInstance().initializeClient();

        stage.setTitle(Client.getInstance().getClientName());

        double screenWidth = Screen.getPrimary().getVisualBounds().getWidth();
        double screenHeight = Screen.getPrimary().getVisualBounds().getHeight();

        stage.setWidth(screenWidth * 0.52);
        stage.setHeight(screenHeight * 0.6);

        // Create the initial scene graph.
        Scene scene = new Scene(new Pane());

        // Remove fullscreen exit hint
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        // F11 toggles fullscreen
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
                event.consume();
            }
        });

        // Show Stage & Process initial UI work
        stage.setScene(scene);
        stage.show();

//        ViewManager viewManager = new ViewManager(scene);
//        viewManager.showMainMenuView();
//        viewManager.preloadViews();

        new AnimationTimer() {
            @Override
            public void handle(long l) {
                stop();
                ViewManager viewManager = new ViewManager(scene);
                viewManager.showMainMenuView();

                viewManager.preloadViews();
                // Wait for another pulse before preloading
//                new AnimationTimer() {
//                    @Override
//                    public void handle(long now) {
//                        stop();
//                        viewManager.preloadViews();
//                    }
//                }.start();
            }
        }.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
