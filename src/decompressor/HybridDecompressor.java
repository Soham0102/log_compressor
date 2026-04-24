package decompressor;

import compressor.RLECompressor;
import compressor.LZCompressor;
import compressor.DictionaryCompressor;

/**
 * Hybrid Decompressor
 * Reverses the compression process
 */
public class HybridDecompressor {
    private final RLECompressor rleCompressor;
    private final LZCompressor lzCompressor;
    private final DictionaryCompressor dictCompressor;

    public HybridDecompressor() {
        this.rleCompressor = new RLECompressor();
        this.lzCompressor = new LZCompressor();
        this.dictCompressor = new DictionaryCompressor();
    }

    /**
     * Decompress data based on algorithm used
     */
    public String decompress(String compressed, String dictionary) {
        // Detect compression type from data format
        String algorithm = detectAlgorithm(compressed, dictionary);
        
        return switch (algorithm) {
            case "RLE" -> rleCompressor.decompress(compressed);
            case "LZ77" -> lzCompressor.decompress(compressed);
            case "DICT" -> dictCompressor.decompress(compressed, dictionary);
            case "HYBRID" -> decompressHybrid(compressed, dictionary);
            default -> compressed;
        };
    }

    /**
     * Detect which algorithm was used for compression
     */
    private String detectAlgorithm(String compressed, String dictionary) {
        if (!dictionary.isEmpty() && compressed.contains("@")) {
            if (compressed.contains("<") && compressed.contains("~")) {
                return "HYBRID";
            }
            return "DICT";
        }
        if (compressed.contains("<") && compressed.contains(",")) {
            return "LZ77";
        }
        if (compressed.contains("~")) {
            return "RLE";
        }
        return "DICT";
    }

    /**
     * Decompress hybrid-compressed data
     * Reverse order: RLE -> LZ77 -> Dictionary
     */
    private String decompressHybrid(String compressed, String dictionary) {
        // Stage 1: Reverse RLE
        String stage1 = rleCompressor.decompress(compressed);
        
        // Stage 2: Reverse LZ77
        String stage2 = lzCompressor.decompress(stage1);
        
        // Stage 3: Reverse Dictionary
        String stage3 = dictCompressor.decompress(stage2, dictionary);
        
        return stage3;
    }
}
