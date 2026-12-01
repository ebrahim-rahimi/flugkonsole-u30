package service;

import model.EventType;
import model.FlightEvent;
import model.LogEntry;
import model.MissionState;
import model.MissionStatus;
import model.Position;

/** Applies each scheduled event once. Call it after normal tick consumption and its first failure check. */
public class EventProcessor {

    /**
     * Processes events whose configured second has been reached.
     * The caller must perform the second failure check after this method returns,
     * because a Power Surge can reduce energy to zero.
     */
    public void processDueEvents(MissionState state) {
        if (state == null) {
            throw new IllegalArgumentException("Mission state must not be null.");
        }
        if (state.getStatus() != MissionStatus.RUNNING) {
            return;
        }

        for (FlightEvent event : state.getScheduledEvents()) {
            if (event == null || event.isTriggered()
                    || event.getTriggerSecond() > state.getElapsedSeconds()) {
                continue;
            }

            String message = apply(event, state);
            event.setTriggered(true);
            state.addLogEntry(new LogEntry(state.getElapsedSeconds(), message));
        }
    }

    private String apply(FlightEvent event, MissionState state) {
        if (event.getType() == EventType.SOLAR_GUST) {
            Position before = state.getCurrentPosition();
            if (before.getY() < MissionState.GRID_ROWS - 1) {
                Position after = before.translate(0, 1); // Positive y points down.
                state.setCurrentPosition(after);
                return eventText(event) + " Result: ship drifted from " + before + " to " + after + ".";
            }
            return eventText(event) + " Result: ship remained at the lower map edge " + before + ".";
        }

        if (event.getType() == EventType.POWER_SURGE) {
            int energyBefore = state.getEnergy();
            state.setEnergy(energyBefore - 12); // MissionState clamps the result to 0..100.
            return "WARNING: " + eventText(event) + " Energy decreased by 12 (" + energyBefore
                    + " -> " + state.getEnergy() + ").";
        }

        // The configuration loader rejects unsupported values before mission start.
        throw new IllegalStateException("Unsupported event type: " + event.getType());
    }

    private String eventText(FlightEvent event) {
        String description = event.getDescription();
        if (description == null || description.isBlank()) {
            return event.getType().name().replace('_', ' ');
        }
        return description;
    }
}
