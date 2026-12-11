package me.funkel.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Window;
import me.funkel.Client;
import me.funkel.media.AudioTrack;
import me.funkel.playlists.Playlist;
import me.funkel.ui.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlaylistView {

    private static final double PLAYLIST_COVER_SIZE = 52;
    private static final double TRACK_COVER_SIZE = 38;
    private static final double TRACK_INDENT = 28;

    private final ViewManager viewManager;
    private final HBox root = new HBox();
    private final VBox playlistEntries = new VBox(8);
    private final VBox infoContent = new VBox(10);
    private final TextField nameField = new TextField();
    private final VBox right;
    /** Playlists whose songs are currently shown (all are collapsed at first). */
    private final Set<Playlist> expanded = new HashSet<>();

    private Playlist selected;

    public PlaylistView(ViewManager viewManager) {
        this.viewManager = viewManager;

        root.setPadding(new Insets(5));
        root.setStyle(Theme.BACKGROUND_STYLE);

        VBox middle = createMiddleColumn();
        HBox.setHgrow(middle, Priority.ALWAYS);

        right = createRightColumn();

        HBox middleAndRight = new HBox(middle, right);
        VBox.setVgrow(middleAndRight, Priority.ALWAYS);

        VBox content = new VBox(middleAndRight, new NowPlayingBar());
        HBox.setHgrow(content, Priority.ALWAYS);

        root.getChildren().addAll(createLeftColumn(), content);
        refresh();
    }

    // ---------- Left column: actions ----------

    private VBox createLeftColumn() {
        VBox left = new VBox(10);
        left.setPrefWidth(Theme.SIDEBAR_WIDTH);
        left.setMinWidth(220);
        left.setPadding(new Insets(20));
        left.setStyle(Theme.PANEL_STYLE + Theme.DIVIDER_STYLE + "-fx-border-width: 0 1px 0 0;");

//        Label header = createHeader("Playlists");
        Label header = UI.header("Playlists");

        nameField.setPromptText("Playlist name");
        nameField.setStyle(Theme.INPUT_STYLE);
        nameField.setOnAction(e -> createPlaylist());

        Button createButton = UI.flatButton("Create Playlist", Icon.ADD);
        createButton.setOnAction(e -> createPlaylist());

        Region spacer = UI.vSpacer();

        Button backButton = UI.flatButton("Return", Icon.BACK);
        backButton.setOnAction(e -> viewManager.showMainMenuView());

        left.getChildren().addAll(header, nameField, createButton, spacer, backButton);
        return left;
    }

    private void createPlaylist() {
        // Highest id + 1, so ids stay unique even after deleting playlists
        int id = getPlaylists().stream().mapToInt(Playlist::getId).max().orElse(0) + 1;
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            name = "Playlist Nr. " + id;
        }
        Playlist playlist = new Playlist(name, id);
        getPlaylists().add(playlist);
        nameField.clear();
        selectAndRefresh(playlist);
    }

    private void toggleExpanded(Playlist playlist) {
        if (!expanded.remove(playlist)) {
            expanded.add(playlist);
        }
        refresh();
    }

    private void deletePlaylist(Playlist playlist) {
        int selectedIndex = getPlaylists().indexOf(selected);
        int deleteIndex = getPlaylists().indexOf(playlist);

        if (getPlaylists().size() > 1) {
            if (selectedIndex == deleteIndex) {
                select(getPlaylists().get(selectedIndex > 0
                        ? selectedIndex - 1
                        : selectedIndex + 1));
            }
        } else {
            select(null);
        }

        getPlaylists().remove(playlist);
        expanded.remove(playlist);
        refresh();
    }

    private void toggleInfo() {
        right.setVisible(!right.isVisible());
        right.setManaged(right.isVisible());
    }

    // ---------- Middle column: playlist list ----------

    private VBox createMiddleColumn() {
        VBox middle = new VBox(10);
        middle.setPadding(new Insets(20));

        Label header = UI.header("Your Playlists");

        playlistEntries.setPadding(new Insets(0, 4, 0, 0));
        // Clicking empty space in the list unselects the current playlist
        playlistEntries.setOnMouseClicked(e -> selectAndRefresh(null));

        ScrollPane scrollPane = new ScrollPane(playlistEntries);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle(Theme.TRANSPARENT_SCROLL_STYLE);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        middle.getChildren().addAll(header, scrollPane);
        return middle;
    }

    /** A playlist row as header, followed by its songs when expanded. */
    private VBox createPlaylistBlock(Playlist playlist) {
        VBox block = new VBox(4);
        block.getChildren().add(createPlaylistRow(playlist));
        if (expanded.contains(playlist)) {
            block.getChildren().add(createTrackList(playlist));
        }
        return block;
    }

    private HBox createPlaylistRow(Playlist playlist) {
//        HBox row = new HBox();
//        row.setAlignment(Pos.CENTER_LEFT);
//        row.setPadding(new Insets(0, 8, 0, 14));
//        row.setPrefHeight(50);
//        row.setMinHeight(50);
//        row.setStyle(playlist == selected ? Theme.ROW_SELECTED_STYLE : Theme.ROW_STYLE);//doesn't select when switching from another view back

        CoverView cover = new CoverView(PLAYLIST_COVER_SIZE);
        cover.setImage(playlist.getCover());
        cover.setOnPlay(() -> play(playlist, 0));

        Label name = UI.label(playlist.getName(), 18, Color.WHITE);
        // Underline on hover to show the name itself is clickable
        name.setOnMouseEntered(e -> name.setUnderline(true));
        name.setOnMouseExited(e -> name.setUnderline(false));

        // Clicking the name opens the playlist
        name.setOnMouseClicked(e -> {
            e.consume();
            selected = playlist;
            viewManager.showPlaylistDetailView(playlist);
        });

        Label count = UI.label(Formats.songCount(playlist.getTracks().size()), 13, Theme.TEXT_FAINT);
        VBox texts = new VBox(2, name, count);
        texts.setAlignment(Pos.CENTER_LEFT);
        texts.setMinWidth(0);

        Button expandButton = UI.iconButton(expanded.contains(playlist) ? Icon.TRIANGLE_DOWN : Icon.TRIANGLE_UP,
                7, Theme.MARKER_COLOR);
        expandButton.setOnAction(e -> toggleExpanded(playlist));

        HBox row = new HBox(14, cover, texts, UI.hSpacer(), expandButton, createOptionsMarker(texts, name, playlist));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 8, 8, 8));
        row.setMinHeight(PLAYLIST_COVER_SIZE + 16);
        row.setStyle(playlist == selected ? Theme.ROW_SELECTED_STYLE : Theme.ROW_STYLE);

        // Clicking anywhere else on the row selects it, clicking it again unselects it
        row.setOnMouseClicked(e -> {
            e.consume();
            selectAndRefresh(playlist == selected ? null : playlist);
        });

//        Region spacer = UI.hSpacer();
//
//        row.getChildren().addAll(name, spacer, UI.optionsMarker(
//                UI.menuItem("Rename", ()  -> UI.startInlineEdit(row, name, playlist.getName(), playlist::setName, this::refresh)),
//                UI.menuItem("Delete", () -> deletePlaylist(playlist)),
//                UI.menuItem("Infos", this::toggleInfo)));
        return row;
    }

    private Label createOptionsMarker(VBox texts, Label name, Playlist playlist) {
        return UI.optionsMarker(
                UI.menuItem("Infos", this::toggleInfo),
                UI.menuItem("Add songs", () -> addSongs(playlist)),
                UI.menuItem("Change cover", () -> changeCover(playlist)),
                UI.menuItem("Rename", () -> UI.startInlineEdit(texts, name, playlist.getName(), playlist::setName, this::refresh)),
                UI.menuItem("Delete", () -> deletePlaylist(playlist))
        );
    }

    // ---------- Song rows ----------

    private VBox createTrackList(Playlist playlist) {
        VBox list = new VBox(4);
        list.setPadding(new Insets(0, 0, 4, TRACK_INDENT));

        List<AudioTrack> tracks = playlist.getTracks();
        if (tracks.isEmpty()) {
            Label empty = UI.label("No songs yet. Add some with ⋮ → Add songs.", 14, Theme.TEXT_FAINT);
            empty.setPadding(new Insets(10, 12, 10, 12));
            empty.setMaxWidth(Double.MAX_VALUE);
            empty.setStyle(Theme.TRACK_ROW_STYLE);
            list.getChildren().add(empty);
        }
        for (int i = 0; i < tracks.size(); i++) {
            list.getChildren().add(createTrackRow(playlist, i));
        }
        return list;
    }

    private HBox createTrackRow(Playlist playlist, int index) {
        AudioTrack track = playlist.getTracks().get(index);

        CoverView cover = new CoverView(TRACK_COVER_SIZE).withPlaceholderIcon(Icon.MUSIC_NOTE);
        cover.setImage(track.getCover());
        cover.setOnPlay(() -> play(playlist, index));

        VBox texts = new VBox(1,
                UI.label(track.getTitle(), 15, Theme.TEXT),
                UI.label(track.getArtist(), 13, Theme.TEXT_FAINT));
        texts.setMinWidth(0);

        HBox row = new HBox(12, cover, texts);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(6, 12, 6, 8));
        row.setStyle(Theme.TRACK_ROW_STYLE);
        // Double click plays the song
        row.setOnMouseClicked(e -> {
            e.consume();
            if (e.getClickCount() == 2) play(playlist, index);
        });
        return row;
    }

    // ---------- Right column: info ----------

    private VBox createRightColumn() {
        VBox right = new VBox(10);
        right.setPrefWidth(300);
        right.setMinWidth(240);
        right.setPadding(new Insets(20));
        right.setStyle(Theme.PANEL_STYLE + Theme.DIVIDER_STYLE + "-fx-border-width: 0 0 0 1px;");

        right.getChildren().addAll(UI.header("Info"), infoContent);
        return right;
    }

    private void selectAndRefresh(Playlist playlist) {
        select(playlist);
        refresh();
    }

    private void select(Playlist playlist) {
        selected = playlist;
    }

    public void refresh() {
        refreshList();
        refreshInfo();
    }

    /** Rebuilds the playlist list, e.g. after changes made in another view. */
    private void refreshList() {
        playlistEntries.getChildren().clear();
        for (Playlist playlist : getPlaylists()) {
            playlistEntries.getChildren().add(createPlaylistBlock(playlist));
        }
    }

    private void refreshInfo() {
        infoContent.getChildren().clear();

        int infoSize = 14;
        Color infoColor = Color.rgb(255, 255, 255, 0.75);

        if (selected == null) {
            infoContent.getChildren().add(UI.wrapLabel("No playlist selected.", infoSize, infoColor));
            return;
        }

        Label name = UI.boldLabel(selected.getName(), 20);
        name.setWrapText(true);

        infoContent.getChildren().addAll(
                name,
                UI.wrapLabel("ID: " + selected.getId(), infoSize, infoColor),
                UI.wrapLabel("Created: " + Formats.date(selected.getCreatedAt()), infoSize, infoColor)
        );
    }

    private void addSongs(Playlist playlist) {
        // Show the new songs right away
        expanded.add(playlist);
        AddTracksDialog.show(window(), playlist, this::refresh);
    }

    private void changeCover(Playlist playlist) {
        Image image = FileDialogs.chooseImage(window());
        if (image != null) {
            playlist.setCover(image);
            refresh();
        }
    }

    private void play(Playlist playlist, int index) {
        Client.getClient().getAudioPlayer().play(playlist.getTracks(), index);
    }

    // ---------- Helpers ----------

    private List<Playlist> getPlaylists() {
        return Client.getClient().getPlaylistManager().getPlayaDenBossa();
    }

    private Window window() {
        return root.getScene().getWindow();
    }

    public HBox getRoot() {
        return root;
    }
}
