package model;

public class FlightEvent {
    private final int triggerSecond;
    private final String type;
    private final String description;
    private boolean triggered;

    public FlightEvent(int triggerSecond, String type, String description) {
        this.triggerSecond = triggerSecond;
        this.type = type;
        this.description = description;
        this.triggered = false;
    }

    public int getTriggerSecond() {
        return triggerSecond;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }
}