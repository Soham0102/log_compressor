package compressor;

import model.CompressionResult;

/**
 * Run-Length Encoding Compressor
 * Encodes consecutive repeated characters as count+character
 */
public class RLECompressor {
    
    public CompressionResult compress(String data) {
        if (data == null || data.isEmpty()) {
            return new CompressionResult("", "", "RLE");
        }

        StringBuilder compressed = new StringBuilder();
        int count = 1;

        for (int i = 1; i < data.length(); i++) {
            if (data.charAt(i) == data.charAt(i - 1)) {
                count++;
            } else {
                appendEncoded(compressed, data.charAt(i - 1), count);
                count = 1;
            }
        }
        // Append last character
        appendEncoded(compressed, data.charAt(data.length() - 1), count);

        return new CompressionResult(compressed.toString(), "", "RLE");
    }

    private void appendEncoded(StringBuilder sb, char ch, int count) {
        if (count > 3) {
            // Only encode if count > 3 for efficiency
            sb.append("~").append(count).append(ch);
        } else {
            // Repeat character if count <= 3
            for (int i = 0; i < count; i++) {
                sb.append(ch);
            }
        }
    }

    public String decompress(String data) {
        StringBuilder decompressed = new StringBuilder();
        int i = 0;

        while (i < data.length()) {
            if (data.charAt(i) == '~') {
                // Extract count
                i++;
                StringBuilder countStr = new StringBuilder();
                while (i < data.length() && Character.isDigit(data.charAt(i))) {
                    countStr.append(data.charAt(i));
                    i++;
                }
                int count = Integer.parseInt(countStr.toString());
                char ch = data.charAt(i);
                for (int j = 0; j < count; j++) {
                    decompressed.append(ch);
                }
                i++;
            } else {
                decompressed.append(data.charAt(i));
                i++;
            }
        }

        return decompressed.toString();
    }
}
