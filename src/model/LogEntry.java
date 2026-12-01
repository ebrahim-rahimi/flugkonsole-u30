package model;

/** A timestamped line in the mission log, shared with the report package. */
public final class LogEntry {
    private final int elapsedSeconds;
    private final String message;

    public LogEntry(int elapsedSeconds, String message) {
        if (elapsedSeconds < 0) {
            throw new IllegalArgumentException("Elapsed seconds must not be negative.");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Log message must not be blank.");
        }
        this.elapsedSeconds = elapsedSeconds;
        this.message = message;
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "T+" + elapsedSeconds + "s | " + message;
    }
}
