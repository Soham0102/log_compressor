package compressor;

import model.CompressionResult;
import java.util.*;

/**
 * Dictionary-Based Compression
 * Replaces repeated lines/patterns with dictionary IDs
 */
public class DictionaryCompressor {
    
    public CompressionResult compress(String data) {
        if (data == null || data.isEmpty()) {
            return new CompressionResult("", "", "DICT");
        }

        String[] lines = data.split("\n");
        Map<String, Integer> dictionary = new HashMap<>();
        StringBuilder compressed = new StringBuilder();
        StringBuilder dictString = new StringBuilder();
        int dictId = 0;

        for (String line : lines) {
            if (!dictionary.containsKey(line)) {
                dictionary.put(line, dictId);
                dictString.append(dictId).append(":").append(line).append("\n");
                dictId++;
            }
            compressed.append("@").append(dictionary.get(line)).append("\n");
        }

        return new CompressionResult(compressed.toString(), dictString.toString(), "DICT");
    }

    public String decompress(String compressed, String dictionary) {
        // Parse dictionary
        Map<Integer, String> dict = new HashMap<>();
        String[] dictLines = dictionary.split("\n");
        
        for (String line : dictLines) {
            if (line.trim().isEmpty()) continue;
            int colonPos = line.indexOf(':');
            if (colonPos > 0) {
                int id = Integer.parseInt(line.substring(0, colonPos));
                String value = line.substring(colonPos + 1);
                dict.put(id, value);
            }
        }

        // Decompress using dictionary
        StringBuilder result = new StringBuilder();
        String[] compressedLines = compressed.split("\n");
        
        for (String line : compressedLines) {
            if (line.startsWith("@")) {
                int id = Integer.parseInt(line.substring(1));
                result.append(dict.get(id)).append("\n");
            }
        }

        return result.toString();
    }
}
