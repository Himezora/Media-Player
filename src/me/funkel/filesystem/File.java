package me.funkel.filesystem;

import java.io.IOException;
import java.nio.file.Path;

public record File(Path path) implements FileSystemEntry {

    @Override
    public String name() {
        return path.getFileName().toString();
    }

    public String read() throws IOException {
        return java.nio.file.Files.readString(path);
    }

    public void write(String content) throws IOException {
        java.nio.file.Files.writeString(path, content);
    }
}
