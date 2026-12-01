package model;

public class LogEntry {
    private final int missionSecond;
    private final String category;
    private final String message;

    public LogEntry(int missionSecond, String category, String message) {
        this.missionSecond = missionSecond;
        this.category = category;
        this.message = message;
    }

    public int getMissionSecond() {
        return missionSecond;
    }

    public String getCategory() {
        return category;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return String.format("[%03ds] [%s] %s", missionSecond, category, message);
    }
}