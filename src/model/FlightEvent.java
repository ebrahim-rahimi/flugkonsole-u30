package model;

/** One configured mission event. The triggered flag is reset with the mission. */
public class FlightEvent {
    private int triggerSecond = -1;
    private EventType type;
    private String description;
    private boolean triggered;

    /** Required by Gson. */
    public FlightEvent() {
    }

    public FlightEvent(int triggerSecond, EventType type, String description) {
        this.triggerSecond = triggerSecond;
        this.type = type;
        this.description = description;
    }

    public int getTriggerSecond() {
        return triggerSecond;
    }

    public void setTriggerSecond(int triggerSecond) {
        this.triggerSecond = triggerSecond;
    }

    public EventType getType() {
        return type;
    }

    public void setType(EventType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }
}
