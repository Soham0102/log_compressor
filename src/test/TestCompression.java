package test;

import algorithms.KMP;
import algorithms.ZAlgorithm;
import compressor.*;
import decompressor.HybridDecompressor;
import model.CompressionResult;

/**
 * Unit tests for all compression components
 */
public class TestCompression {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║     COMPRESSION SYSTEM TEST SUITE           ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        testKMP();
        testZAlgorithm();
        testRLE();
        testLZ77();
        testDictionary();
        testHybrid();
        testDecompressor();

        System.out.println("\n══════════════════════════════════════════════");
        System.out.printf("Results: %d passed, %d failed%n", passed, failed);
        System.out.println("══════════════════════════════════════════════");
    }

    private static void testKMP() {
        System.out.println("── KMP Algorithm Tests ──");
        KMP kmp = new KMP();

        // Test 1: Basic pattern match
        var result = kmp.search("AABAACAADAABAABA", "AABA");
        assertEqual("KMP: Find AABA in string", 3, result.size());

        // Test 2: No match
        var result2 = kmp.search("HELLO WORLD", "XYZ");
        assertEqual("KMP: No match", 0, result2.size());

        // Test 3: Count occurrences
        int count = kmp.countOccurrences("[10:01] ERROR: DB failed\n[10:02] ERROR: DB failed", "ERROR");
        assertEqual("KMP: Count ERROR occurrences", 2, count);
    }

    private static void testZAlgorithm() {
        System.out.println("\n── Z Algorithm Tests ──");
        ZAlgorithm z = new ZAlgorithm();

        // Test 1: Z-array computation
        int[] zArr = z.computeZArray("aabxaa");
        assertEqual("Z-Array: length", 6, zArr.length);
        assertEqual("Z-Array: z[0]", 6, zArr[0]);
        assertEqual("Z-Array: z[4]", 2, zArr[4]);

        // Test 2: Pattern finding
        int[] positions = z.findPattern("aabcaabxaaaz", "aab");
        assertEqual("Z: Find pattern positions", 2, positions.length);
    }

    private static void testRLE() {
        System.out.println("\n── RLE Compressor Tests ──");
        RLECompressor rle = new RLECompressor();

        // Test 1: Basic compression
        String input = "AAAAAABBBCC";
        CompressionResult result = rle.compress(input);
        String decompressed = rle.decompress(result.getCompressedData());
        assertEqual("RLE: Compress/Decompress roundtrip", true, input.equals(decompressed));

        // Test 2: No repetition
        String input2 = "ABCDE";
        CompressionResult result2 = rle.compress(input2);
        assertEqual("RLE: No repetition stays same", input2, result2.getCompressedData());
    }

    private static void testLZ77() {
        System.out.println("\n── LZ77 Compressor Tests ──");
        LZCompressor lz = new LZCompressor();

        String input = "[10:01] ERROR: DB failed\n[10:02] ERROR: DB failed\n[10:03] INFO: Retry";
        CompressionResult result = lz.compress(input);
        String decompressed = lz.decompress(result.getCompressedData());
        assertEqual("LZ77: Roundtrip", true, input.equals(decompressed));
    }

    private static void testDictionary() {
        System.out.println("\n── Dictionary Compressor Tests ──");
        DictionaryCompressor dict = new DictionaryCompressor();

        String input = "[10:01] ERROR: DB failed\n[10:02] ERROR: DB failed\n[10:03] INFO: Retry\n";
        CompressionResult result = dict.compress(input);
        String decompressed = dict.decompress(result.getCompressedData(), result.getDictionary());
        assertEqual("Dict: Roundtrip", true, input.equals(decompressed));
        assertEqual("Dict: Compressed smaller", true,
            result.getCompressedData().length() < input.length());
    }

    private static void testHybrid() {
        System.out.println("\n── Hybrid Compressor Tests ──");
        HybridCompressor hybrid = new HybridCompressor();

        String input = buildSampleLog();
        CompressionResult result = hybrid.compress(input);
        assertEqual("Hybrid: Produces output", true, !result.getCompressedData().isEmpty());
        assertEqual("Hybrid: Algorithm set", true, !result.getAlgorithmUsed().isEmpty());
        System.out.printf("  Algorithm selected: %s%n", result.getAlgorithmUsed());
        System.out.printf("  Compression ratio: %.2f%%%n", result.getCompressionRatio(input.length()));
    }

    private static void testDecompressor() {
        System.out.println("\n── Hybrid Decompressor Tests ──");
        DictionaryCompressor dict = new DictionaryCompressor();
        HybridDecompressor decompressor = new HybridDecompressor();

        String input = "[10:01] ERROR: DB failed\n[10:02] ERROR: DB failed\n[10:03] INFO: Retry\n";
        CompressionResult result = dict.compress(input);
        String decompressed = decompressor.decompress(result.getCompressedData(), result.getDictionary());
        assertEqual("Decompressor: Full roundtrip", true, input.equals(decompressed));
    }

    private static String buildSampleLog() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            sb.append("[10:0").append(i % 10).append("] ERROR: DB failed\n");
            sb.append("[10:0").append(i % 10).append("] INFO: Retry\n");
        }
        return sb.toString();
    }

    private static void assertEqual(String testName, Object expected, Object actual) {
        if (expected.equals(actual)) {
            System.out.printf("  ✓ %s%n", testName);
            passed++;
        } else {
            System.out.printf("  ✗ %s (expected: %s, got: %s)%n", testName, expected, actual);
            failed++;
        }
    }
}
