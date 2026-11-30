package model;

import javax.swing.text.Position;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MissionState {
    public static final int GRID_COLS = 10; // x = 0..9
    public static final int GRID_ROWS = 6;  // y = 0..5

    private final Position startPosition;
    private final Position targetPosition;
    private Position currentPosition;

    private final int initialEnergy;
    private final int initialOxygen;
    private int energy;
    private int oxygen;
    private int elapsedSeconds;

    private boolean emergencyReserveUsed;
    private MissionStatus status;
    private final FlightEvent[] scheduledEvents;
    private final List<LogEntry> flightLog = new ArrayList<>();

    public MissionState(Position startPosition, Position targetPosition, int initialEnergy, int initialOxygen, FlightEvent[] events) {
        this.startPosition = startPosition;
        this.targetPosition = targetPosition;
        this.initialEnergy = clamp(initialEnergy);
        this.initialOxygen = clamp(initialOxygen);
        this.scheduledEvents = events != null ? events : new FlightEvent[0];
        resetToInitial();
    }

    public void resetToInitial() {
        this.currentPosition = startPosition;
        this.energy = initialEnergy;
        this.oxygen = initialOxygen;
        this.elapsedSeconds = 0;
        this.emergencyReserveUsed = false;
        this.status = MissionStatus.READY;
        this.flightLog.clear();
        for (FlightEvent event : scheduledEvents) {
            if (event != null) {
                event.setTriggered(false);
            }
        }
    }

    public static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    public Position getStartPosition() {
        return startPosition;
    }

    public Position getTargetPosition() {
        return targetPosition;
    }

    public Position getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(Position currentPosition) {
        this.currentPosition = currentPosition;
    }

    public int getInitialEnergy() {
        return initialEnergy;
    }

    public int getInitialOxygen() {
        return initialOxygen;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = clamp(energy);
    }

    public int getOxygen() {
        return oxygen;
    }

    public void setOxygen(int oxygen) {
        this.oxygen = clamp(oxygen);
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public void setElapsedSeconds(int elapsedSeconds) {
        this.elapsedSeconds = Math.max(0, elapsedSeconds);
    }

    public boolean isEmergencyReserveUsed() {
        return emergencyReserveUsed;
    }

    public void setEmergencyReserveUsed(boolean emergencyReserveUsed) {
        this.emergencyReserveUsed = emergencyReserveUsed;
    }

    public MissionStatus getStatus() {
        return status;
    }

    public void setStatus(MissionStatus status) {
        this.status = status;
    }

    public FlightEvent[] getScheduledEvents() {
        return scheduledEvents;
    }

    public void addLogEntry(LogEntry entry) {
        if (entry != null) {
            this.flightLog.add(entry);
        }
    }

    public List<LogEntry> getFlightLog() {
        return Collections.unmodifiableList(flightLog);
    }
}