package me.funkel.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class SettingsView implements ViewController {

    private final StackPane root = new StackPane();

    public SettingsView(ViewManager viewManager) {
        Button backButton = new Button("Return");
        backButton.setPrefSize(200, 50);
        StackPane.setMargin(backButton, new Insets(0, 0, 20, 20));
        root.setAlignment(Pos.BOTTOM_LEFT);
        root.getChildren().add(backButton);
        backButton.setOnAction(e -> {
            viewManager.showMainMenuView();
        });
    }

    @Override
    public Parent getRoot() {
        return root;
    }

//    public StackPane getRoot() {
//        return root;
//    }
}
