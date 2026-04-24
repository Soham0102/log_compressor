package compressor;

import model.CompressionResult;
import java.util.ArrayList;
import java.util.List;

/**
 * LZ77 Compression Algorithm
 * Uses sliding window to find repeated patterns
 */
public class LZCompressor {
    private static final int WINDOW_SIZE = 4096;
    private static final int LOOKAHEAD_SIZE = 18;

    public CompressionResult compress(String data) {
        if (data == null || data.isEmpty()) {
            return new CompressionResult("", "", "LZ77");
        }

        List<Token> tokens = new ArrayList<>();
        int pos = 0;

        while (pos < data.length()) {
            Match match = findLongestMatch(data, pos);
            
            if (match.length > 2) {
                // Encode as (offset, length, next_char)
                char nextChar = (pos + match.length < data.length()) ? 
                               data.charAt(pos + match.length) : '\0';
                tokens.add(new Token(match.offset, match.length, nextChar));
                pos += match.length + 1;
            } else {
                // Literal character
                tokens.add(new Token(0, 0, data.charAt(pos)));
                pos++;
            }
        }

        return new CompressionResult(encodeTokens(tokens), "", "LZ77");
    }

    private Match findLongestMatch(String data, int pos) {
        int windowStart = Math.max(0, pos - WINDOW_SIZE);
        int maxLength = 0;
        int maxOffset = 0;

        for (int i = windowStart; i < pos; i++) {
            int length = 0;
            while (length < LOOKAHEAD_SIZE && 
                   pos + length < data.length() && 
                   data.charAt(i + length) == data.charAt(pos + length)) {
                length++;
            }

            if (length > maxLength) {
                maxLength = length;
                maxOffset = pos - i;
            }
        }

        return new Match(maxOffset, maxLength);
    }

    private String encodeTokens(List<Token> tokens) {
        StringBuilder sb = new StringBuilder();
        for (Token token : tokens) {
            sb.append("<").append(token.offset).append(",")
              .append(token.length).append(",")
              .append(token.nextChar).append(">");
        }
        return sb.toString();
    }

    public String decompress(String data) {
        StringBuilder result = new StringBuilder();
        int i = 0;

        while (i < data.length()) {
            if (data.charAt(i) == '<') {
                i++; // Skip '<'
                
                // Parse offset
                int offset = 0;
                while (data.charAt(i) != ',') {
                    offset = offset * 10 + (data.charAt(i) - '0');
                    i++;
                }
                i++; // Skip ','
                
                // Parse length
                int length = 0;
                while (data.charAt(i) != ',') {
                    length = length * 10 + (data.charAt(i) - '0');
                    i++;
                }
                i++; // Skip ','
                
                // Parse next char
                char nextChar = data.charAt(i);
                i += 2; // Skip char and '>'
                
                // Decode
                if (length > 0) {
                    int startPos = result.length() - offset;
                    for (int j = 0; j < length; j++) {
                        result.append(result.charAt(startPos + j));
                    }
                }
                if (nextChar != '\0') {
                    result.append(nextChar);
                }
            } else {
                i++;
            }
        }

        return result.toString();
    }

    private static class Token {
        int offset;
        int length;
        char nextChar;

        Token(int offset, int length, char nextChar) {
            this.offset = offset;
            this.length = length;
            this.nextChar = nextChar;
        }
    }

    private static class Match {
        int offset;
        int length;

        Match(int offset, int length) {
            this.offset = offset;
            this.length = length;
        }
    }
}
