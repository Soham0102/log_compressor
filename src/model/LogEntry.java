package model;

import java.time.LocalDateTime;

/**
 * Represents a single log entry
 */
public class LogEntry {
    private String timestamp;
    private String level;
    private String message;
    private int lineNumber;

    public LogEntry(String timestamp, String level, String message, int lineNumber) {
        this.timestamp = timestamp;
        this.level = level;
        this.message = message;
        this.lineNumber = lineNumber;
    }

    public static LogEntry parse(String rawLine, int lineNumber) {
        // Parse format: [HH:MM] LEVEL: message
        String timestamp = "";
        String level = "INFO";
        String message = rawLine;

        if (rawLine.startsWith("[")) {
            int end = rawLine.indexOf("]");
            if (end > 0) {
                timestamp = rawLine.substring(1, end);
                String rest = rawLine.substring(end + 2).trim();
                int colonPos = rest.indexOf(":");
                if (colonPos > 0) {
                    level = rest.substring(0, colonPos).trim();
                    message = rest.substring(colonPos + 1).trim();
                }
            }
        }

        return new LogEntry(timestamp, level, message, lineNumber);
    }

    public String getTimestamp() { return timestamp; }
    public String getLevel() { return level; }
    public String getMessage() { return message; }
    public int getLineNumber() { return lineNumber; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + level + ": " + message;
    }
}
