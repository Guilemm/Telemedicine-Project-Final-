package server.storage;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Centralizes the configuration of the server storage directories.
 *
 * Supports a configurable data directory and locates the default
 * storage directory independently of the current working directory.
 */
public final class StorageConfig {

    private StorageConfig() {
    }

    /**
     * Returns the directory used to store persistent server data.
     *
     * Uses the configured data directory when specified.
     * Otherwise, locates the Server project directory from the
     * application location. For standalone distributions, uses
     * a data directory next to the application.
     *
     * @return absolute path of the server data directory
     */
    public static Path getDataDirectory() {

        String configuredDirectory =
                System.getProperty("telemedicine.data.directory");

        if (configuredDirectory != null) {
            return Path.of(configuredDirectory)
                    .toAbsolutePath().normalize();
        }

        try {
            Path location = Path.of(StorageConfig.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());

            Path directory = Files.isDirectory(location)
                    ? location : location.getParent();

            Path current = directory;

            while (current != null) {

                if (current.getFileName() != null
                        && current.getFileName().toString().equals("Server")
                        && Files.exists(current.resolve("pom.xml"))) {

                    return current.resolve("data");
                }

                Path serverDirectory = current.resolve("Server");

                if (Files.exists(serverDirectory.resolve("pom.xml"))) {
                    return serverDirectory.resolve("data");
                }

                current = current.getParent();
            }

            return directory.resolve("data");

        } catch (URISyntaxException e) {
            throw new IllegalStateException(
                    "Could not determine server storage directory", e);
        }
    }

    /**
     * Returns the default SQLite database file path.
     *
     * @return path of the SQLite database
     */
    public static Path getDatabasePath() {
        return getDataDirectory().resolve("telemedicine.db");
    }

    /**
     * Returns the default physiological recordings directory.
     *
     * @return path of the acquisitions directory
     */
    public static Path getAcquisitionsDirectory() {
        return getDataDirectory().resolve("acquisitions");
    }
}
