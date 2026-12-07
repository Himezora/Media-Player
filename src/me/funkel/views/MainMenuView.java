package me.funkel.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import me.funkel.Client;
import me.funkel.ui.Theme;
import me.funkel.ui.UI;

import java.util.Objects;

public class MainMenuView {

    private final AnchorPane root = new AnchorPane();

    public MainMenuView(ViewManager viewManager) {
        VBox sidebar = createSidebar();
        AnchorPane.setTopAnchor(sidebar, 0.0);
        AnchorPane.setBottomAnchor(sidebar, 0.0);
        AnchorPane.setLeftAnchor(sidebar, 0.0);

        Label title = new Label(Client.getClient().getProgramName());
        title.setTextFill(Color.WHITE);
        title.setFont(Theme.boldFont(28));

        Button buttonAccount = UI.flatButton("Account");
        Button buttonPlaylist = UI.flatButton("Playlist");
        Button buttonSettings = UI.flatButton("Settings");
        buttonAccount.setOnAction(e -> {
            viewManager.showAccountView();
        });
        buttonPlaylist.setOnAction(e -> {
            viewManager.showPlaylistView();
        });
        buttonSettings.setOnAction(e -> {
            viewManager.showSettingsView();
        });

        VBox buttons = new VBox(10);
        buttons.setPadding(new Insets(0, 10, 0, 10));
        buttons.setAlignment(Pos.CENTER);
        buttons.getChildren().addAll(buttonAccount, buttonPlaylist, buttonSettings);

        sidebar.getChildren().addAll(title, buttons);

//        String backgroundURL = "https://images.unsplash.com/photo-1501854140801-50d01698950b" +
//                "?q=80&w=1950&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D";
        String backgroundPath = "/images/cherry blossom.jpg";
        UI.setBackground(root, backgroundPath);

        root.getChildren().addAll(sidebar);
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setStyle(
                "-fx-background-color: rgba(30, 30, 30, 0.72);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.55);" +
                        "-fx-border-width: 0 1px 0 0;"
        );
        double sidebarWidth = 250;
        sidebar.setPrefWidth(sidebarWidth);
        sidebar.setMaxWidth(sidebarWidth);
        sidebar.setPadding(new Insets(10, 0, 0, 0));
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setFillWidth(true);
        return sidebar;
    }

    public AnchorPane getRoot() {
        return root;
    }
}
