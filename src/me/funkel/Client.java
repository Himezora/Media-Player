package me.funkel;

import me.funkel.filesystem.DataManager;
import me.funkel.filesystem.FileManager;
import me.funkel.media.AudioPlayer;
import me.funkel.playlists.PlaylistManager;
import me.funkel.utilities.Helper;

import java.io.IOException;
import java.util.ArrayList;

public class Client {

    private static final Client client = new Client();

    private String clientName, programName, companyName;

    private Helper helper;

    private PlaylistManager playlistManager;
    private FileManager fileManager;
    private DataManager dataManager;

    private AudioPlayer audioPlayer;

    public void initializeClient() throws IOException {
        clientName = "Ramu Music";
        programName = "Ramu Music";
        companyName = "Nocturne Media";

        helper = new Helper();

        fileManager = new FileManager();
        dataManager = new DataManager(fileManager);

        playlistManager = new PlaylistManager(
                dataManager.loadPlaylists()
        );
//        playlistManager = new PlaylistManager();


        audioPlayer = new AudioPlayer();
    }

    public void shutdown() throws IOException {
        dataManager.savePlaylists(playlistManager.playlists());
    }

    public static Client getInstance() {
        return client;
    }

    public String getClientName() {
        return clientName;
    }

    public String getProgramName() {
        return programName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public Helper getHelper() {
        return helper;
    }

    public PlaylistManager getPlaylistManager() {
        return playlistManager;
    }

    public FileManager getFileManager() {
        return fileManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public AudioPlayer getAudioPlayer() {
        return audioPlayer;
    }
}
