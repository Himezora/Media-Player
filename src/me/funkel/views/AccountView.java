package me.funkel.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class AccountView {

    private VBox root = new VBox(10);

    public AccountView(ViewManager viewManager) {
        Button backButton = new Button("Go back");
        backButton.setPrefSize(200, 50);
        //backButton.setAlignment(Pos.BOTTOM_LEFT);
        //BorderPane.setAlignment(backButton, Pos.BOTTOM_LEFT);
        VBox.setMargin(backButton, new Insets(0, 0, 20, 20));
        root.setAlignment(Pos.BOTTOM_LEFT);
        root.getChildren().add(backButton);
        backButton.setOnAction(e -> {
            viewManager.showMainMenuView();
        });
    }

    public void showTest() {

    }

    public VBox getRoot() {
        return root;
    }
}
