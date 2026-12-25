package me.funkel.playlists;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javafx.scene.image.Image;
import javafx.util.Duration;
import me.funkel.Client;
import me.funkel.media.AudioTrack;
import me.funkel.ui.Formats;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.NONE,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE,
        creatorVisibility = JsonAutoDetect.Visibility.ANY
)
public class Playlist {

    @JsonProperty
    private String name;

    @JsonProperty
    private final int id;

    @JsonProperty
    private final LocalDateTime createdAt;

    private final List<AudioTrack> tracks = new ArrayList<>();

    @JsonProperty
    private List<String> trackPaths = new ArrayList<>();

    /** {@code null} means no cover was chosen yet (shown as a blank tile). */
    private Image cover;

    @JsonProperty
    private String coverPath;

    public Playlist(String name, int id) {
        this(name, id, LocalDateTime.now(), null, null);
    }

    @JsonCreator
    public Playlist(
            @JsonProperty("name") String name,
            @JsonProperty("id") int id,
            @JsonProperty("createdAt") LocalDateTime createdAt,
            @JsonProperty("trackPaths") List<String> trackPaths,
            @JsonProperty("coverPath") String coverPath) {
        this.name = name;
        this.id = id;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        if (trackPaths != null) {
            for (String path : trackPaths) {
                try {
                    if (Files.exists(Path.of(path))) {
                        this.trackPaths.add(path);
                        this.tracks.add(new AudioTrack(new File(path)));
                    }
                } catch (InvalidPathException e) {
                    System.err.println("Invalid track path: " + path);
                }
            }
        }
        this.coverPath = coverPath;
        if (coverPath != null && !coverPath.isBlank()) {
            try {
                Path coverFile = Path.of(URI.create(coverPath));

                if (Files.exists(coverFile)) {
                    this.cover = new Image(coverPath);
                }
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid cover path: " + coverPath);
            }
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<AudioTrack> getTracks() {
        return tracks;
    }

    public void addTracks(List<AudioTrack> newTracks, List<String> paths) throws IOException {
        this.tracks.addAll(newTracks);
        this.trackPaths.addAll(paths);

        Client.getInstance()
                .getDataManager()
                .savePlaylists(Client.getInstance().getPlaylistManager().playlists());
    }

    public Image getCover() {
        return cover;
    }

    public void setCover(Image cover) throws IOException {
        this.coverPath = cover.getUrl();
        Client.getInstance().getDataManager().savePlaylists(Client.getInstance().getPlaylistManager().playlists());
        this.cover = cover;
    }

//    public void loadCover() {
//        if (coverPath != null) {
//            cover = new Image(coverPath);
//            System.out.println("Loaded cover for playlist: " + name);
//        }
//    }

    /** Sum of all known track lengths. */
    public Duration getTotalLength() {
        Duration total = Duration.ZERO;
        for (AudioTrack track : tracks) {
            if (Formats.isKnown(track.getLength())) {
                total = total.add(track.getLength());
            }
        }
        return total;
    }

//    public void initialize() {
//        loadCover();
//
//    }
}
