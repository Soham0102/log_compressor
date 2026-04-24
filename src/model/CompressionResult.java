package model;

/**
 * Holds the result of a compression operation
 */
public class CompressionResult {
    private String compressedData;
    private String dictionary;
    private String algorithmUsed;
    private long compressionTimeMs;

    public CompressionResult(String compressedData, String dictionary, String algorithmUsed) {
        this.compressedData = compressedData;
        this.dictionary = dictionary;
        this.algorithmUsed = algorithmUsed;
    }

    public String getCompressedData() { return compressedData; }
    public void setCompressedData(String data) { this.compressedData = data; }

    public String getDictionary() { return dictionary; }
    public void setDictionary(String dictionary) { this.dictionary = dictionary; }

    public String getAlgorithmUsed() { return algorithmUsed; }
    public void setAlgorithmUsed(String algorithm) { this.algorithmUsed = algorithm; }

    public long getCompressionTimeMs() { return compressionTimeMs; }
    public void setCompressionTimeMs(long time) { this.compressionTimeMs = time; }

    public double getCompressionRatio(int originalSize) {
        if (originalSize == 0) return 0;
        return 100.0 * (originalSize - compressedData.length()) / originalSize;
    }
}
