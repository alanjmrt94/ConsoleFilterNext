package com.alanjmrt94.consolefilternext;

public class LogMessage {
    private final String timestamp;
    private final String thread;
    private final String level;
    private final String source;
    private final String message;
    private final boolean stackTraceAttached;

    public LogMessage(String timestamp, String thread, String level, String source, String message) {
        this(timestamp, thread, level, source, message, false);
    }

    public LogMessage(
            String timestamp,
            String thread,
            String level,
            String source,
            String message,
            boolean stackTraceAttached) {
        this.timestamp = timestamp == null ? "" : timestamp;
        this.thread = thread == null ? "" : thread;
        this.level = level == null ? "" : level;
        this.source = source == null ? "" : source;
        this.message = message == null ? "" : message;
        this.stackTraceAttached = stackTraceAttached;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getThread() {
        return thread;
    }

    public String getLevel() {
        return level;
    }

    public String getSource() {
        return source;
    }

    public String getMessage() {
        return message;
    }

    public String getFullMessage() {
        return String.format("[%s] [%s/%s] [%s]: %s",
            timestamp, thread, level, source, message);
    }

    public boolean hasStackTraceHint() {
        return stackTraceAttached || StackTraceDetector.looksLikeStackTrace(message);
    }
}
