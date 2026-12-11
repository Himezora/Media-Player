package me.funkel.ui;

import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.Objects;
import java.util.function.Consumer;

/** Factory methods for the small building blocks every scene uses. */
public final class UI {

    private UI() {
    }

    // ---------- Labels ----------

    public static Label label(String text, double size, Color color) {
        Label label = new Label(text);
        label.setTextFill(color);
        label.setFont(Theme.font(size));
        return label;
    }

    public static Label wrapLabel(String text, double size, Color color) {
        Label label = label(text, size, color);
        label.setWrapText(true);
        return label;
    }

    public static Label boldLabel(String text, double size) {
        Label label = new Label(text);
        label.setTextFill(Theme.TEXT);
        label.setFont(Theme.boldFont(size));
        return label;
    }

    public static Label header(String text) {
        Label label = boldLabel(text, 22);
        VBox.setMargin(label, new Insets(0, 0, 10, 0));
        return label;
    }

    // ---------- Layout ----------

    public static Region hSpacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    public static Region vSpacer() {
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    // ---------- Buttons ----------

    /** Full width sidebar button with an icon in front of the text. */
    public static Button flatButton(String text, Icon icon, Pos pos) {
        Button button = new Button(text);
        if (icon != null) {
            button.setGraphic(icon.create(16, Theme.TEXT));
            button.setGraphicTextGap(12);
        }
        button.setAlignment(pos);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(40);
        // Prevent the first button from being focused/highlighted on start
        button.setFocusTraversable(false);
        applyStateStyles(button,
                Theme.FLAT_BUTTON_STYLE + "-fx-background-color: rgba(255, 255, 255, 0.06);",
                Theme.FLAT_BUTTON_STYLE + "-fx-background-color: rgba(255, 255, 255, 0.14);",
                Theme.FLAT_BUTTON_STYLE + "-fx-background-color: rgba(255, 255, 255, 0.24);");
        return button;
    }

    /** Full width sidebar button with an icon in front of the text. */
    public static Button flatButton(String text, Icon icon) {
        return flatButton(text, icon, Pos.CENTER_LEFT);
    }

    /** Full width sidebar button. */
    public static Button flatButton(String text, Pos pos) {
        return flatButton(text, null, pos);
    }

    /** Full width sidebar button. */
    public static Button flatButton(String text) {
        return flatButton(text, null, Pos.CENTER);
    }

    /** Round, background-less button that only shows an icon. */
    public static Button iconButton(Icon icon, double iconSize, Color color) {
        String base = "-fx-background-radius: 999px;" +
                "-fx-background-insets: 0;" +
                "-fx-padding: 8px;" +
                "-fx-cursor: hand;";
        Button button = new Button();
        button.setGraphic(icon.create(iconSize, color));
        button.setFocusTraversable(false);
        applyStateStyles(button,
                base + "-fx-background-color: transparent;",
                base + "-fx-background-color: rgba(255, 255, 255, 0.14);",
                base + "-fx-background-color: rgba(255, 255, 255, 0.24);");
        // Clicking the button must not also trigger the click handler of the row it sits in
        button.addEventHandler(MouseEvent.MOUSE_CLICKED, Event::consume);
        return button;
    }

    public static void setIcon(Button button, Icon icon, double iconSize, Color color) {
        button.setGraphic(icon.create(iconSize, color));
    }

    private static void applyStateStyles(Button button, String normal, String hover, String pressed) {
        button.setStyle(normal);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(normal));
        button.setOnMousePressed(e -> button.setStyle(pressed));
        button.setOnMouseReleased(e -> button.setStyle(button.isHover() ? hover : normal));
    }

    // ---------- Options menu ----------

    public static MenuItem menuItem(String text, Runnable action) {
        MenuItem item = new MenuItem(text);
        item.setOnAction(e -> action.run());
        return item;
    }

    /** The "⋮" marker at the right edge of a row that opens a menu with the given items. */
    public static Label optionsMarker(MenuItem... items) {
        Label marker = new Label("⋮");
        marker.setTextFill(Theme.MARKER_COLOR);
        marker.setFont(Theme.boldFont(20));
        marker.setPadding(new Insets(0, 8, 0, 8));
        marker.setStyle("-fx-cursor: hand;");
        marker.setOnMouseEntered(e -> marker.setTextFill(Theme.TEXT));
        marker.setOnMouseExited(e -> marker.setTextFill(Theme.MARKER_COLOR));

        ContextMenu menu = new ContextMenu(items);
        menu.setStyle(Theme.MENU_STYLE);

        marker.setOnMouseClicked(e -> {
            e.consume();
            menu.show(marker, Side.BOTTOM, 0, 0);
        });
        return marker;
    }

    // ---------- Inline editing ----------

    /**
     * Swaps {@code replaced} for a text field. Enter commits the (non-empty) text,
     * Escape or clicking away cancels. {@code onFinish} runs exactly once afterwards
     * and should rebuild the UI (which also removes the text field).
     */
    public static void startInlineEdit(Pane parent, Node replaced, String initialText,
                                       Consumer<String> onCommit, Runnable onFinish) {
        int replacedIndex = parent.getChildren().indexOf(replaced);
        if (replacedIndex < 0) return;

        TextField field = new TextField(initialText);
        field.setStyle(Theme.INPUT_STYLE);
        field.setOnMouseClicked(Event::consume);

        boolean[] finished = {false};
        Runnable finish = () -> {
            if (finished[0]) return;
            finished[0] = true;
            onFinish.run();
        };

        field.setOnAction(e -> {
            String text = field.getText().trim();
            if (!text.isEmpty()) {
                onCommit.accept(text);
            }
            finish.run();
        });
        field.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) finish.run();
        });
        field.focusedProperty().addListener((obs, wasFocused, focused) -> {
            if (!focused) finish.run();
        });

//        ObservableList<Node> nodes = parent.getChildren();
//        if (nodes.contains(replaced)) nodes.set(nodes.indexOf(replaced), field);

        parent.getChildren().set(replacedIndex, field);
        field.requestFocus();
        field.selectAll();
    }

    // ---------- Background ----------

    public static void setBackground(Pane parent, String resource) {
        Image image = new Image(
                Objects.requireNonNull(
                        UI.class.getResource(resource),
                        "Background resource not found: " + resource
                ).toExternalForm()
        );
        applyBackground(parent, image);
    }

    public static void setBackgroundFromUrl(Pane parent, String url) {
        Image image = new Image(url);
        applyBackground(parent, image);
    }

    private static void applyBackground(Pane parent, Image image) {
        BackgroundSize size = new BackgroundSize(
                100, 100, true, true, false, true
        );

        BackgroundImage backgroundImage = new BackgroundImage(
                image,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                size
        );

        parent.setBackground(new Background(backgroundImage));
    }

}