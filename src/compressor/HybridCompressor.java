package compressor;

import algorithms.KMP;
import algorithms.ZAlgorithm;
import model.CompressionResult;
import utils.Metrics;

/**
 * Hybrid Compressor - Intelligently selects best compression algorithm
 * Uses heuristics based on pattern analysis
 */
public class HybridCompressor {
    private final RLECompressor rleCompressor;
    private final LZCompressor lzCompressor;
    private final DictionaryCompressor dictCompressor;
    private final KMP kmp;
    private final ZAlgorithm zAlgo;

    public HybridCompressor() {
        this.rleCompressor = new RLECompressor();
        this.lzCompressor = new LZCompressor();
        this.dictCompressor = new DictionaryCompressor();
        this.kmp = new KMP();
        this.zAlgo = new ZAlgorithm();
    }

    /**
     * Compress data using hybrid approach
     * Analyzes input and selects optimal algorithm combination
     */
    public CompressionResult compress(String data) {
        // Analyze input characteristics
        Metrics metrics = analyzeInput(data);
        
        // Decision engine: select best algorithm
        String algorithm = selectAlgorithm(metrics);
        
        CompressionResult result;
        
        switch (algorithm) {
            case "RLE" -> result = rleCompressor.compress(data);
            case "LZ77" -> result = lzCompressor.compress(data);
            case "DICT" -> result = dictCompressor.compress(data);
            case "HYBRID" -> result = compressHybrid(data);
            default -> result = dictCompressor.compress(data);
        }
        
        result.setAlgorithmUsed(algorithm);
        return result;
    }

    /**
     * Analyze input to determine best compression strategy
     */
    private Metrics analyzeInput(String data) {
        Metrics metrics = new Metrics();
        
        // Calculate repetition score using Z-Algorithm
        int[] zArray = zAlgo.computeZArray(data);
        int repetitionScore = 0;
        for (int z : zArray) {
            if (z > 5) repetitionScore++;
        }
        metrics.setRepetitionScore(repetitionScore);
        
        // Calculate line repetition
        String[] lines = data.split("\n");
        long uniqueLines = java.util.Arrays.stream(lines).distinct().count();
        metrics.setLineRepetitionRatio((double) (lines.length - uniqueLines) / lines.length);
        
        // Calculate character repetition
        int consecutiveCount = 0;
        for (int i = 1; i < data.length(); i++) {
            if (data.charAt(i) == data.charAt(i - 1)) consecutiveCount++;
        }
        metrics.setConsecutiveCharRatio((double) consecutiveCount / data.length());
        
        return metrics;
    }

    /**
     * Decision engine for algorithm selection
     */
    private String selectAlgorithm(Metrics metrics) {
        // High consecutive character repetition -> RLE
        if (metrics.getConsecutiveCharRatio() > 0.3) {
            return "RLE";
        }
        
        // High line repetition -> Dictionary
        if (metrics.getLineRepetitionRatio() > 0.5) {
            return "DICT";
        }
        
        // High substring repetition -> LZ77
        if (metrics.getRepetitionScore() > 100) {
            return "LZ77";
        }
        
        // Mixed patterns -> Hybrid
        return "HYBRID";
    }

    /**
     * Hybrid compression: combines multiple techniques
     */
    private CompressionResult compressHybrid(String data) {
        // Stage 1: Dictionary compression for repeated lines
        CompressionResult stage1 = dictCompressor.compress(data);
        
        // Stage 2: LZ77 on dictionary-compressed data
        CompressionResult stage2 = lzCompressor.compress(stage1.getCompressedData());
        
        // Stage 3: RLE on final output
        CompressionResult stage3 = rleCompressor.compress(stage2.getCompressedData());
        
        // Combine metadata
        stage3.setDictionary(stage1.getDictionary());
        return stage3;
    }
}
