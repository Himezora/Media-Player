package me.funkel.filesystem;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import me.funkel.playlists.Playlist;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataManager {

    private final FileManager fileManager;
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public DataManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public List<Playlist> loadPlaylists() throws IOException {
        Path path = fileManager.getDataPath("playlists.json");

        if (!Files.exists(path) || Files.size(path) == 0) {
            return new ArrayList<>();
        }

        try {
            List<Playlist> playlists = mapper.readValue(
                    path.toFile(),
                    new TypeReference<List<Playlist>>() {}
            );

//            playlists.forEach(Playlist::initialize);

            return playlists;
        } catch (JsonProcessingException e) {
            System.err.println("Playlist JSON is corrupted: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void savePlaylists(List<Playlist> playlists) throws IOException {
        Path path = fileManager.getDataPath("playlists.json");

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(path.toFile(), playlists);
    }
}
