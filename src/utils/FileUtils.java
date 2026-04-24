package utils;

import java.io.*;
import java.nio.file.*;

/**
 * File utility methods for reading and writing log files
 */
public class FileUtils {

    public static String readFile(String path) throws IOException {
        return Files.readString(Path.of(path));
    }

    public static void writeFile(String path, String content) throws IOException {
        Path filePath = Path.of(path);
        Files.createDirectories(filePath.getParent());
        Files.writeString(filePath, content);
    }

    public static long getFileSize(String path) {
        try {
            return Files.size(Path.of(path));
        } catch (IOException e) {
            return 0;
        }
    }

    public static boolean fileExists(String path) {
        return Files.exists(Path.of(path));
    }
}
