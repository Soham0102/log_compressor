package analytics;

import algorithms.KMP;
import algorithms.ZAlgorithm;
import compressor.*;
import model.CompressionResult;
import model.LogEntry;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Performance Analyzer
 * Benchmarks compression algorithms and detects error patterns
 */
public class PerformanceAnalyzer {
    private final KMP kmp;
    private final ZAlgorithm zAlgo;
    private final RLECompressor rle;
    private final LZCompressor lz;
    private final DictionaryCompressor dict;
    private final HybridCompressor hybrid;

    public PerformanceAnalyzer() {
        this.kmp = new KMP();
        this.zAlgo = new ZAlgorithm();
        this.rle = new RLECompressor();
        this.lz = new LZCompressor();
        this.dict = new DictionaryCompressor();
        this.hybrid = new HybridCompressor();
    }

    /**
     * Analyze patterns in log data
     */
    public void analyzePatterns(String data) {
        System.out.println("\n┌─────────────────────────────────────────────────────┐");
        System.out.println("│              LOG PATTERN ANALYSIS                   │");
        System.out.println("└─────────────────────────────────────────────────────┘");

        String[] lines = data.split("\n");
        Map<String, Integer> frequency = new HashMap<>();

        for (String line : lines) {
            frequency.merge(line.trim(), 1, Integer::sum);
        }

        // Sort by frequency
        List<Map.Entry<String, Integer>> sorted = frequency.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(10)
            .collect(Collectors.toList());

        System.out.println("\nTop 10 Most Frequent Log Patterns:");
        System.out.println("─────────────────────────────────────────────────────");
        int rank = 1;
        for (Map.Entry<String, Integer> entry : sorted) {
            System.out.printf("  %2d. [%4d×] %s%n", rank++, entry.getValue(),
                entry.getKey().length() > 60 ? entry.getKey().substring(0, 60) + "..." : entry.getKey());
        }

        // Error pattern detection
        System.out.println("\nError Pattern Detection (KMP):");
        System.out.println("─────────────────────────────────────────────────────");
        String[] errorPatterns = {"ERROR", "WARN", "FATAL", "EXCEPTION", "FAILED"};
        for (String pattern : errorPatterns) {
            int count = kmp.countOccurrences(data, pattern);
            if (count > 0) {
                System.out.printf("  %-12s: %d occurrences%n", pattern, count);
            }
        }

        // Z-Algorithm repetition analysis
        System.out.println("\nSubstring Repetition Score (Z-Algorithm):");
        System.out.println("─────────────────────────────────────────────────────");
        int score = zAlgo.calculateRepetitionScore(data.substring(0, Math.min(data.length(), 1000)));
        System.out.printf("  Repetition Score: %d (higher = more compressible)%n", score);

        System.out.println("\nTotal Lines: " + lines.length);
        System.out.println("Unique Lines: " + frequency.size());
        System.out.printf("Duplication Rate: %.1f%%%n",
            100.0 * (lines.length - frequency.size()) / lines.length);
    }

    /**
     * Run benchmark comparing all algorithms
     */
    public void runBenchmark(String data) {
        System.out.println("\n┌─────────────────────────────────────────────────────────────────┐");
        System.out.println("│                  PERFORMANCE BENCHMARK                          │");
        System.out.println("└─────────────────────────────────────────────────────────────────┘");

        int originalSize = data.length();
        System.out.printf("%nOriginal Size: %,d bytes%n%n", originalSize);

        System.out.printf("%-15s %-15s %-15s %-15s %-15s%n",
            "Algorithm", "Compressed", "Ratio (%)", "Time (ms)", "Memory (KB)");
        System.out.println("─".repeat(75));

        benchmarkAlgorithm("RLE", () -> rle.compress(data), originalSize);
        benchmarkAlgorithm("LZ77", () -> lz.compress(data), originalSize);
        benchmarkAlgorithm("Dictionary", () -> dict.compress(data), originalSize);
        benchmarkAlgorithm("Hybrid", () -> hybrid.compress(data), originalSize);

        System.out.println("─".repeat(75));
        System.out.println("\n✓ Benchmark complete.");
    }

    private void benchmarkAlgorithm(String name, java.util.function.Supplier<CompressionResult> fn, int originalSize) {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        long memBefore = runtime.totalMemory() - runtime.freeMemory();

        long start = System.nanoTime();
        CompressionResult result = fn.get();
        long end = System.nanoTime();

        long memAfter = runtime.totalMemory() - runtime.freeMemory();
        double timeMs = (end - start) / 1_000_000.0;
        double ratio = 100.0 * (originalSize - result.getCompressedData().length()) / originalSize;
        long memUsed = Math.max(0, (memAfter - memBefore) / 1024);

        System.out.printf("%-15s %-15d %-15.2f %-15.2f %-15d%n",
            name, result.getCompressedData().length(), ratio, timeMs, memUsed);
    }
}
