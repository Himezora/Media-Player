package me.funkel.filesystem;

import me.funkel.Client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FileManager {

    private final Path dataDirectory;

    public FileManager() throws IOException {
        String localAppData = System.getenv("LOCALAPPDATA");

        if (localAppData == null || localAppData.isBlank()) {
            throw new IllegalStateException(
                    "LOCALAPPDATA environment variable not found"
            );
        }

        dataDirectory = Path.of(
                localAppData,
                Client.getInstance().getProgramName()
        );

        Files.createDirectories(dataDirectory);
    }

    public Path getDataPath(String filename) {
        return dataDirectory.resolve(filename);
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public File createFile(String filename, String content)
            throws IOException {

        Path path = getDataPath(filename);

        Files.writeString(path, content);

        return new File(path);
    }

    public String readFile(String filename) throws IOException {
        return Files.readString(getDataPath(filename));
    }

    public void deleteFile(String filename) throws IOException {
        Files.deleteIfExists(getDataPath(filename));
    }

    public boolean exists(String filename) {
        return Files.exists(getDataPath(filename));
    }

    public boolean existsExternal(String path) {
        return Files.exists(Path.of(path).resolve(""));
    }

    public String getWorkingDirectory() {
        String workingDirectory;
        //here, we assign the name of the OS, according to Java, to a variable...
        String OS = (System.getProperty("os.name")).toUpperCase();
        //to determine what the workingDirectory is.
        //if it is some version of Windows
        if (OS.contains("WIN")) {
            //it is simply the location of the "AppData" folder
            workingDirectory = System.getenv("AppData");
        }
        //Otherwise, we assume Linux or Mac
        else {
            //in either case, we would start in the user's home directory
            workingDirectory = System.getProperty("user.home");
            //if we are on a Mac, we are not done, we look for "Application Support"
            workingDirectory += "/Library/Application Support";
        }
        //we are now free to set the workingDirectory to the subdirectory that is our
        //folder.
        return workingDirectory;
    }

}
