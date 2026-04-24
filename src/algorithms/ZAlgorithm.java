package algorithms;

/**
 * Z Algorithm
 * Computes Z-array for substring repetition detection
 * Z[i] = length of longest substring starting from i which is also prefix
 */
public class ZAlgorithm {
    
    /**
     * Compute Z-array for given string
     */
    public int[] computeZArray(String str) {
        if (str == null || str.isEmpty()) {
            return new int[0];
        }

        int n = str.length();
        int[] z = new int[n];
        z[0] = n;

        int left = 0, right = 0;

        for (int i = 1; i < n; i++) {
            if (i > right) {
                left = right = i;
                while (right < n && str.charAt(right - left) == str.charAt(right)) {
                    right++;
                }
                z[i] = right - left;
                right--;
            } else {
                int k = i - left;
                if (z[k] < right - i + 1) {
                    z[i] = z[k];
                } else {
                    left = i;
                    while (right < n && str.charAt(right - left) == str.charAt(right)) {
                        right++;
                    }
                    z[i] = right - left;
                    right--;
                }
            }
        }

        return z;
    }

    /**
     * Find all occurrences of pattern in text using Z-algorithm
     */
    public int[] findPattern(String text, String pattern) {
        String combined = pattern + "$" + text;
        int[] z = computeZArray(combined);
        
        int patternLen = pattern.length();
        int count = 0;
        
        // Count occurrences
        for (int i = patternLen + 1; i < z.length; i++) {
            if (z[i] == patternLen) {
                count++;
            }
        }
        
        // Store positions
        int[] positions = new int[count];
        int idx = 0;
        for (int i = patternLen + 1; i < z.length; i++) {
            if (z[i] == patternLen) {
                positions[idx++] = i - patternLen - 1;
            }
        }
        
        return positions;
    }

    /**
     * Calculate repetition score based on Z-array
     */
    public int calculateRepetitionScore(String str) {
        int[] z = computeZArray(str);
        int score = 0;
        
        for (int value : z) {
            if (value > 5) { // Significant repetition
                score += value;
            }
        }
        
        return score;
    }
}
