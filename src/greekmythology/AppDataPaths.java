/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package greekmythology;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class AppDataPaths {
    private AppDataPaths() {}

    public static Path dataFile(String fileName) {
        String appData = System.getenv("APPDATA");
        Path directory = appData == null || appData.trim().isEmpty()
                ? Paths.get(System.getProperty("user.home"), "AppData", "Roaming", "GreekMythology")
                : Paths.get(appData, "GreekMythology");

        try {
            Files.createDirectories(directory);
            Path destination = directory.resolve(fileName);

            // One-time migration from the current working directory.
            Path oldFile = Paths.get(fileName).toAbsolutePath();
            if (!Files.exists(destination) && Files.isRegularFile(oldFile)) {
                Files.copy(oldFile, destination);
            }
            return destination;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to prepare application data folder.", e);
        }
    }
}
