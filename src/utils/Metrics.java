package utils;

/**
 * Metrics for analyzing input data characteristics
 */
public class Metrics {
    private int repetitionScore;
    private double lineRepetitionRatio;
    private double consecutiveCharRatio;
    private int uniquePatternCount;
    private int totalLines;

    public Metrics() {}

    public int getRepetitionScore() { return repetitionScore; }
    public void setRepetitionScore(int score) { this.repetitionScore = score; }

    public double getLineRepetitionRatio() { return lineRepetitionRatio; }
    public void setLineRepetitionRatio(double ratio) { this.lineRepetitionRatio = ratio; }

    public double getConsecutiveCharRatio() { return consecutiveCharRatio; }
    public void setConsecutiveCharRatio(double ratio) { this.consecutiveCharRatio = ratio; }

    public int getUniquePatternCount() { return uniquePatternCount; }
    public void setUniquePatternCount(int count) { this.uniquePatternCount = count; }

    public int getTotalLines() { return totalLines; }
    public void setTotalLines(int lines) { this.totalLines = lines; }

    @Override
    public String toString() {
        return String.format(
            "Metrics{repetitionScore=%d, lineRepetitionRatio=%.2f, consecutiveCharRatio=%.2f}",
            repetitionScore, lineRepetitionRatio, consecutiveCharRatio
        );
    }
}
