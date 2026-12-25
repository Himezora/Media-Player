package me.funkel.filesystem;

import java.nio.file.Path;

public record Directory(Path path) implements FileSystemEntry {

    @Override
    public String name() {
        return path.getFileName().toString();
    }
}
