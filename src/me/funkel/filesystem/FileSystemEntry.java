package me.funkel.filesystem;

import java.nio.file.Path;

public interface FileSystemEntry {

    String name();
    Path path();

}
