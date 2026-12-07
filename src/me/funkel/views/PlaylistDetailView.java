package me.funkel.views;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import me.funkel.playlists.Playlist;
import me.funkel.ui.Theme;
import me.funkel.ui.UI;

public class PlaylistDetailView {

    private final VBox root = new VBox(10);
    private final Label title = UI.boldLabel("temp", 28);

    public PlaylistDetailView(ViewManager viewManager) {
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #181818;");

        Label placeholder = new Label("This playlist is empty.");
        placeholder.setTextFill(Color.rgb(255, 255, 255, 0.6));
        placeholder.setFont(Theme.font(15));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button backButton = UI.flatButton("Go back");
        backButton.setOnAction(e -> viewManager.showPlaylistView());

        root.getChildren().addAll(title, placeholder, spacer, backButton);
    }

    public void setPlaylist(Playlist playlist) {
        title.setText(playlist.getName());
    }

    public VBox getRoot() {
        return root;
    }
}
