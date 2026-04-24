package realtime;

import compressor.HybridCompressor;
import model.CompressionResult;

import java.util.*;
import java.util.concurrent.*;

/**
 * Real-Time Streaming Compressor
 * Simulates streaming log compression with a buffer
 */
public class StreamingCompressor {
    private static final int BUFFER_SIZE = 10;
    private final HybridCompressor compressor;
    private final List<String> buffer;
    private int totalOriginal;
    private int totalCompressed;

    private static final String[] LOG_TEMPLATES = {
        "[%s] ERROR: Database connection failed",
        "[%s] INFO: Request processed successfully",
        "[%s] WARN: High memory usage detected",
        "[%s] ERROR: Null pointer exception in module",
        "[%s] INFO: User login successful",
        "[%s] DEBUG: Cache miss for key",
        "[%s] ERROR: Timeout after 30 seconds",
        "[%s] INFO: Service started on port 8080",
        "[%s] WARN: Disk usage above 80%",
        "[%s] FATAL: Out of memory error"
    };

    public StreamingCompressor() {
        this.compressor = new HybridCompressor();
        this.buffer = new ArrayList<>();
    }

    /**
     * Simulate real-time log streaming and compression
     */
    public void simulateStreaming(int totalEntries) {
        System.out.println("\n┌─────────────────────────────────────────────────────┐");
        System.out.println("│         REAL-TIME STREAMING COMPRESSION             │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        System.out.printf("%nSimulating %d log entries with buffer size %d...%n%n", totalEntries, BUFFER_SIZE);

        totalOriginal = 0;
        totalCompressed = 0;
        int batchCount = 0;
        Random random = new Random();

        System.out.printf("%-8s %-12s %-12s %-12s %-10s%n",
            "Batch", "Orig (B)", "Comp (B)", "Ratio (%)", "Time (ms)");
        System.out.println("─".repeat(55));

        for (int i = 0; i < totalEntries; i++) {
            String logLine = generateLogEntry(i, random);
            buffer.add(logLine);

            if (buffer.size() >= BUFFER_SIZE) {
                batchCount++;
                flushBuffer(batchCount);
            }
        }

        // Flush remaining
        if (!buffer.isEmpty()) {
            batchCount++;
            flushBuffer(batchCount);
        }

        System.out.println("─".repeat(55));
        System.out.printf("%nTotal Original:    %,d bytes%n", totalOriginal);
        System.out.printf("Total Compressed:  %,d bytes%n", totalCompressed);
        System.out.printf("Overall Ratio:     %.2f%%%n",
            100.0 * (totalOriginal - totalCompressed) / totalOriginal);
        System.out.println("\n✓ Streaming simulation complete.");
    }

    private void flushBuffer(int batchNum) {
        String batchData = String.join("\n", buffer);
        int origSize = batchData.length();

        long start = System.nanoTime();
        CompressionResult result = compressor.compress(batchData);
        long end = System.nanoTime();

        int compSize = result.getCompressedData().length();
        double ratio = 100.0 * (origSize - compSize) / origSize;
        double timeMs = (end - start) / 1_000_000.0;

        totalOriginal += origSize;
        totalCompressed += compSize;

        System.out.printf("%-8d %-12d %-12d %-12.2f %-10.2f%n",
            batchNum, origSize, compSize, ratio, timeMs);

        buffer.clear();
    }

    private String generateLogEntry(int index, Random random) {
        String time = String.format("%02d:%02d", (index / 60) % 24, index % 60);
        String template = LOG_TEMPLATES[random.nextInt(LOG_TEMPLATES.length)];
        return String.format(template, time);
    }
}
