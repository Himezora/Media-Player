package me.funkel;

import me.funkel.playlists.PlaylistManager;

public class Client {

    private static final Client client = new Client();

    private String clientName, programName, companyName;

    private final PlaylistManager playlistManager = new PlaylistManager();

    public void init() {
        this.clientName = "Quanta Media Player";
        this.programName = "Quanta";
        this.companyName = "Nocturne Media";
    }

    public static Client getClient() {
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

    public PlaylistManager getPlaylistManager() {
        return playlistManager;
    }
}
