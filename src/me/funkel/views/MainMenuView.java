package me.funkel.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import me.funkel.Client;
import me.funkel.ui.NowPlayingBar;
import me.funkel.ui.Theme;
import me.funkel.ui.UI;

public class MainMenuView implements ViewController {

//    private final AnchorPane root = new AnchorPane();
    private final HBox root = new HBox();

    public MainMenuView(ViewManager viewManager) {
        root.setPadding(new Insets(5));

        VBox sidebar = createSidebar();

//        AnchorPane.setTopAnchor(sidebar, 0.0);
//        AnchorPane.setBottomAnchor(sidebar, 0.0);
//        AnchorPane.setLeftAnchor(sidebar, 0.0);

        Label title = new Label(Client.getInstance().getProgramName());
        title.setTextFill(Color.WHITE);
        title.setFont(Theme.boldFont(28));

        Button buttonAccount = UI.flatButton("Account");
        Button buttonMedia_library = UI.flatButton("Media library");
        Button buttonSettings = UI.flatButton("Settings");
        buttonAccount.setOnAction(e -> {
            viewManager.showAccountView();
        });
        buttonMedia_library.setOnAction(e -> {
            viewManager.showPlaylistView();
        });
        buttonSettings.setOnAction(e -> {
            viewManager.showSettingsView();
        });

        VBox buttons = new VBox(10);
        buttons.setPadding(new Insets(0, 10, 0, 10));
        buttons.setAlignment(Pos.CENTER);
        buttons.getChildren().addAll(buttonAccount, buttonMedia_library, buttonSettings);

        sidebar.getChildren().addAll(title, buttons);

        VBox rightColumn = new VBox();
        HBox.setHgrow(rightColumn, Priority.ALWAYS);

        Label info = UI.label("© [2026] " + Client.getInstance().getCompanyName(), 14, Color.CORAL);
//        info.setAlignment(Pos.BOTTOM_RIGHT);
//        AnchorPane.setRightAnchor(info, 0.0);
//        AnchorPane.setBottomAnchor(info, 0.0);
//        rightColumn.setAlignment(Pos.CENTER_RIGHT);



        rightColumn.getChildren().addAll(info, UI.vSpacer(), new NowPlayingBar());

//        String backgroundURL = "https://images.unsplash.com/photo-1501854140801-50d01698950b" +
//                "?q=80&w=1950&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D";
//        String backgroundPath = "/images/cherry blossom.jpg";
        UI.setBackground(root, Theme.MAIN_BACKGROUND_PATH);

//        root.getChildren().addAll(sidebar, info);
        root.getChildren().addAll(sidebar, rightColumn);
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setStyle(Theme.PANEL_STYLE + Theme.DIVIDER_STYLE);
        double sidebarWidth = 250;
        sidebar.setPrefWidth(sidebarWidth);
        sidebar.setMaxWidth(sidebarWidth);
        sidebar.setPadding(new Insets(10, 0, 0, 0));
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setFillWidth(true);
        return sidebar;
    }

//    public AnchorPane getRoot() {
//        return root;
//    }

    @Override
    public Parent getRoot() {
        return root;
    }

//    public HBox getRoot() {
//        return root;
//    }
}
