package main;

import compressor.*;
import decompressor.HybridDecompressor;
import analytics.PerformanceAnalyzer;
import realtime.StreamingCompressor;
import utils.FileUtils;
import model.CompressionResult;

import java.util.Scanner;

/**
 * Main entry point for the Hybrid Log Compression System
 * Provides CLI interface for compression operations
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final HybridCompressor hybridCompressor = new HybridCompressor();
    private static final HybridDecompressor decompressor = new HybridDecompressor();
    private static final PerformanceAnalyzer analyzer = new PerformanceAnalyzer();
    private static final StreamingCompressor streamingCompressor = new StreamingCompressor();

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   HYBRID LOG COMPRESSION SYSTEM                        ║");
        System.out.println("║   Using Advanced String Algorithms                     ║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");

        while (true) {
            displayMenu();
            int choice = getChoice();

            switch (choice) {
                case 1 -> compressLogs();
                case 2 -> decompressLogs();
                case 3 -> showAnalytics();
                case 4 -> runBenchmark();
                case 5 -> streamingCompression();
                case 6 -> {
                    System.out.println("\n✓ Exiting system. Goodbye!");
                    return;
                }
                default -> System.out.println("\n✗ Invalid choice. Try again.");
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│         MAIN MENU                   │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│ 1. Compress Logs                    │");
        System.out.println("│ 2. Decompress Logs                  │");
        System.out.println("│ 3. Show Analytics                   │");
        System.out.println("│ 4. Run Performance Benchmark        │");
        System.out.println("│ 5. Real-Time Streaming Compression  │");
        System.out.println("│ 6. Exit                             │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.print("\nEnter choice: ");
    }

    private static int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void compressLogs() {
        System.out.println("\n═══ LOG COMPRESSION ═══");
        System.out.print("Enter input file path (default: resources/sample_logs.txt): ");
        String inputPath = scanner.nextLine().trim();
        if (inputPath.isEmpty()) inputPath = "resources/sample_logs.txt";

        System.out.print("Enter output file path (default: resources/compressed_logs.txt): ");
        String outputPath = scanner.nextLine().trim();
        if (outputPath.isEmpty()) outputPath = "resources/compressed_logs.txt";

        try {
            String content = FileUtils.readFile(inputPath);
            long startTime = System.nanoTime();
            CompressionResult result = hybridCompressor.compress(content);
            long endTime = System.nanoTime();

            FileUtils.writeFile(outputPath, result.getCompressedData());
            FileUtils.writeFile("resources/dictionary.txt", result.getDictionary());

            displayCompressionStats(content, result, (endTime - startTime) / 1_000_000.0);
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void decompressLogs() {
        System.out.println("\n═══ LOG DECOMPRESSION ═══");
        System.out.print("Enter compressed file path: ");
        String compressedPath = scanner.nextLine().trim();
        System.out.print("Enter dictionary file path: ");
        String dictPath = scanner.nextLine().trim();
        System.out.print("Enter output file path: ");
        String outputPath = scanner.nextLine().trim();

        try {
            String compressed = FileUtils.readFile(compressedPath);
            String dictionary = FileUtils.readFile(dictPath);
            
            long startTime = System.nanoTime();
            String decompressed = decompressor.decompress(compressed, dictionary);
            long endTime = System.nanoTime();

            FileUtils.writeFile(outputPath, decompressed);

            System.out.println("\n✓ Decompression successful!");
            System.out.println("  Time taken: " + String.format("%.2f", (endTime - startTime) / 1_000_000.0) + " ms");
            System.out.println("  Output saved to: " + outputPath);
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void showAnalytics() {
        System.out.println("\n═══ LOG ANALYTICS ═══");
        System.out.print("Enter log file path: ");
        String path = scanner.nextLine().trim();

        try {
            String content = FileUtils.readFile(path);
            analyzer.analyzePatterns(content);
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void runBenchmark() {
        System.out.println("\n═══ PERFORMANCE BENCHMARK ═══");
        System.out.print("Enter log file path: ");
        String path = scanner.nextLine().trim();

        try {
            String content = FileUtils.readFile(path);
            analyzer.runBenchmark(content);
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void streamingCompression() {
        System.out.println("\n═══ REAL-TIME STREAMING COMPRESSION ═══");
        System.out.print("Enter number of log entries to simulate: ");
        try {
            int count = Integer.parseInt(scanner.nextLine().trim());
            streamingCompressor.simulateStreaming(count);
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void displayCompressionStats(String original, CompressionResult result, double timeMs) {
        int originalSize = original.length();
        int compressedSize = result.getCompressedData().length();
        double ratio = 100.0 * (originalSize - compressedSize) / originalSize;

        System.out.println("\n┌─────────────────────────────────────────┐");
        System.out.println("│      COMPRESSION STATISTICS             │");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.println("│ Original Size:      " + String.format("%,10d", originalSize) + " bytes │");
        System.out.println("│ Compressed Size:    " + String.format("%,10d", compressedSize) + " bytes │");
        System.out.println("│ Compression Ratio:  " + String.format("%10.2f", ratio) + " %     │");
        System.out.println("│ Execution Time:     " + String.format("%10.2f", timeMs) + " ms    │");
        System.out.println("│ Algorithm Used:     " + String.format("%-15s", result.getAlgorithmUsed()) + "  │");
        System.out.println("└─────────────────────────────────────────┘");
    }
}
