package me.funkel.ui;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * Central place for all colors, fonts and styles, so every scene looks the same
 * and the design can be changed in one spot.
 */
public final class Theme {

    private Theme() {
    }

    // ---------- Fonts ----------

//    public static final String FONT_FAMILY = "Segoe UI";
    public static final String FONT_FAMILY = "Century Gothic";

    public static Font font(double size) {
        return Font.font(FONT_FAMILY, size);
    }

    public static Font boldFont(double size) {
        return Font.font(FONT_FAMILY, FontWeight.BOLD, size);
    }

    public static Font loadFont(String name, String extension, double size) {
        String path = "/fonts/" + name + "." + extension;
        try (InputStream stream = Theme.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalArgumentException("Font not found: " + path);
            }

            Font font = Font.loadFont(stream, size);
            if (font == null) {
                throw new IllegalArgumentException("Invalid or unsupported font: " + path);
            }

            return font;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load font: " + path, e);
        }
    }

    // ---------- Colors ----------

    public static final Color TEXT = Color.WHITE;
    public static final Color TEXT_SECONDARY = Color.rgb(255, 255, 255, 0.75);
    public static final Color TEXT_FAINT = Color.rgb(255, 255, 255, 0.55);
    public static final Color MARKER_COLOR = Color.rgb(255, 255, 255, 0.6);
    public static final Color COVER_BLANK = Color.rgb(255, 255, 255, 0.12);
    public static final Color COVER_OVERLAY = Color.rgb(0, 0, 0, 0.55);
    public static final Color SLIDER_TRACK = Color.rgb(255, 255, 255, 0.2);
    public static final Color SLIDER_FILL = Color.WHITE;

    // ---------- Sizes ----------

    public static final double SIDEBAR_WIDTH = 250;
    public static final double CORNER_RADIUS = 6;

    // ---------- Styles ----------

    public static final String BACKGROUND_STYLE = "-fx-background-color: #669cd1;";
    public static final String PANEL_STYLE = "-fx-background-color: rgba(30, 30, 30, 0.85);";
    public static final String DIALOG_STYLE = "-fx-background-color: rgb(30, 30, 30);";
    public static final String DIVIDER_STYLE = "-fx-border-color: rgba(255, 255, 255, 0.55);";
    public static final String TRANSPARENT_SCROLL_STYLE = "-fx-background-color: transparent; -fx-background: transparent;";

    // Playlist rows (headers)
//    public static final String ROW_STYLE = "-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 6px; -fx-cursor: hand;";
    public static final String ROW_STYLE = "-fx-background-color: rgba(0, 0, 0, 0.48); -fx-background-radius: 6px; -fx-cursor: hand;";
//    public static final String ROW_SELECTED_STYLE = "-fx-background-color: rgba(255, 255, 255, 0.22); -fx-background-radius: 6px; -fx-cursor: hand;";
    public static final String ROW_SELECTED_STYLE = "-fx-background-color: rgba(0, 0, 0, 0.62); -fx-background-radius: 6px; -fx-cursor: hand;";

    // Song rows, darker than playlist rows to tell them apart
//    public static final String TRACK_ROW_STYLE = "-fx-background-color: rgba(0, 0, 0, 0.18); -fx-background-radius: 6px; -fx-cursor: hand;";
    public static final String TRACK_ROW_STYLE = "-fx-background-color: rgba(0, 0, 0, 0.38); -fx-background-radius: 6px; -fx-cursor: hand;";
    public static final String TRACK_ROW_SELECTED_STYLE = "-fx-background-color: rgba(0, 0, 0, 0.48); -fx-background-radius: 6px; -fx-cursor: hand;";
//    public static final String TRACK_ROW_SELECTED_STYLE = "-fx-background-color: rgba(0, 0, 0, 0.38); -fx-background-radius: 6px; -fx-cursor: hand;";

    public static final String FLAT_BUTTON_STYLE = "-fx-font-size: 15px;" +
            "-fx-font-family: '" + Theme.FONT_FAMILY + "';" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 16px;" +
            "-fx-background-insets: 0;" +
            "-fx-padding: 0 14px 0 14px;" +
            "-fx-cursor: hand;";

    public static final String INPUT_STYLE = "-fx-background-color: rgba(255, 255, 255, 0.08);" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: rgba(255, 255, 255, 0.45);" +
            "-fx-background-radius: 6px;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 8px;";

    public static final String MENU_STYLE = "-fx-background-color: rgb(40, 40, 40);" +
            "-fx-background-radius: 6px;" +
            "-fx-text-base-color: white;" +
            "-fx-focused-text-base-color: white;" +
            "-fx-selection-bar: rgba(255, 255, 255, 0.14);";

    public static final String DROP_ZONE_STYLE = "-fx-background-color: rgba(255, 255, 255, 0.04);" +
            "-fx-background-radius: 6px;" +
            "-fx-border-color: rgba(255, 255, 255, 0.3);" +
            "-fx-border-style: segments(8, 6);" +
            "-fx-border-radius: 6px;";
    public static final String DROP_ZONE_ACTIVE_STYLE = "-fx-background-color: rgba(255, 255, 255, 0.12);" +
            "-fx-background-radius: 6px;" +
            "-fx-border-color: white;" +
            "-fx-border-style: segments(8, 6);" +
            "-fx-border-radius: 6px;";

//    public static final String BUTTON_STYLE = "-fx-background-color: rgb(40, 40, 40);" +
//            "-fx-background-radius: 6px;" +
//            "-fx-text-base-color: white;" +
//            "-fx-focused-text-base-color: white;" +
//            "-fx-selection-bar: rgba(255, 255, 255, 0.14);";

    // ---------- Resources ----------

//    public static final String MAIN_BACKGROUND_PATH = "/images/cherry blossom.jpg";
    public static final String MAIN_BACKGROUND_PATH = "/images/135921730_p0.png";

}