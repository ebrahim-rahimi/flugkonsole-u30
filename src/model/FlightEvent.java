package model;

public class FlightEvent {
    private boolean triggered;

        this.triggerSecond = triggerSecond;
        this.type = type;
        this.description = description;
    }

    public int getTriggerSecond() {
        return triggerSecond;
    }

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