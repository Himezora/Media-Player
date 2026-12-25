package me.funkel.views;

import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import me.funkel.playlists.Playlist;

import java.util.List;

public class ViewManager {

    private final Scene scene;

    // Views
    private MainMenuView mainMenuView;
    private AccountView accountView;
    private PlaylistView playlistView;
    private PlaylistDetailView playlistDetailView;
    private SettingsView settingsView;

    public ViewManager(Scene scene) {
        this.scene = scene;

        initViews();
    }

    // Initialize views
    private void initViews() {
        this.mainMenuView = new MainMenuView(this);
        this.accountView = new AccountView(this);
        this.playlistView = new PlaylistView(this);
        this.playlistDetailView = new PlaylistDetailView(this);
        this.settingsView = new SettingsView(this);
    }

    // Preload views
    public void preloadViews() {
//        Parent originalRoot = scene.getRoot();
//        for (Parent root : new Parent[]{
//                mainMenuView.getRoot(),
//                accountView.getRoot(),
//                playlistView.getRoot(),
//                playlistDetailView.getRoot(),
//                settingsView.getRoot()
//        }) {
//            scene.setRoot(root);
//            root.applyCss();
//            root.layout();
//        }
//
//        // View on program start
//        scene.setRoot(originalRoot);

        Parent[] roots = new Parent[]{
                mainMenuView.getRoot(),
                accountView.getRoot(),
                playlistView.getRoot(),
                playlistDetailView.getRoot(),
                settingsView.getRoot()
        };

        AnimationTimer timer = new AnimationTimer() {
            private int index = 0;
//            final Parent originalRoot = scene.getRoot();

            @Override
            public void handle(long now) {
                if (index >= roots.length) {
                    stop();
//                    scene.setRoot(originalRoot);
                    return;
                }

                Parent originalRoot = scene.getRoot();
                Parent root = roots[index++];

                scene.setRoot(root);
                root.applyCss();
                root.layout();

                scene.setRoot(originalRoot);
            }
        };
        timer.start();
    }

    // Navigation

    private void setRoot(ViewController controller) {
//        scene.setRoot(root);
        long start = System.nanoTime();

        scene.setRoot(controller.getRoot());

        long end = System.nanoTime();

        System.out.println(
                controller.getClass().getSimpleName() + " switch took " +
                        ((end - start) / 1_000_000.0) + " ms"
        );
    }

    public void showMainMenuView() {
        setRoot(mainMenuView);
    }

    public void showAccountView() {
        setRoot(accountView);
    }

    public void showPlaylistView() {
        // Changes made in the detail view (rename, cover, songs) must show up in the list
        playlistView.refresh();
        setRoot(playlistView);
    }

    public void showPlaylistDetailView(Playlist playlist) {
        playlistDetailView.setCurrentPlaylist(playlist);
        setRoot(playlistDetailView);
    }

    public void showSettingsView() {
        setRoot(settingsView);
    }

    public Scene getScene() {
        return scene;
    }
}
