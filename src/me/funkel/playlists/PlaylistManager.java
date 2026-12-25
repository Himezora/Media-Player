package me.funkel.playlists;

import me.funkel.Client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public record PlaylistManager(List<Playlist> playlists) {

    public PlaylistManager(List<Playlist> playlists) {
        this.playlists = new ArrayList<>(playlists);
    }

//    public void addPlaylist(Playlist playlist) {
//        playlists.add(playlist);
//    }

    public void addPlaylist(Playlist playlist) throws IOException {
        playlists.add(playlist);
        Client.getInstance().getDataManager().savePlaylists(playlists);
    }

    public void addPlaylist(String name, int id) throws IOException {
        addPlaylist(new Playlist(name, id));
    }
}
