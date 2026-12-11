package main;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main2 extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        VBox root = new VBox(20);

        for (String smoothing : new String[]{"gray", "lcd"}) {
            Label label = new Label("The quick brown fox jumps over the lazy dog");
            label.setStyle("""
            -fx-font-family: "Arial";
            -fx-font-size: 16px;
            -fx-font-smoothing-type: %s;
            """.formatted(smoothing));

            root.getChildren().add(label);
        }

        Scene scene = new Scene(root, 600, 200);
        stage.setScene(scene);
        stage.show();
    }

}
