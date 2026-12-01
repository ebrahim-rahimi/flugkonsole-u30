package service;

import model.Direction;
import model.FlightEvent;
import model.LogEntry;
import model.MissionState;
import model.MissionStatus;
import model.Position;

public class MissionService {
    private final MissionState state;

    public MissionService(MissionState state) {
        this.state = state;
    }

    public MissionState getState() {
        return state;
    }

    public void startMission() {
        if (state.getStatus() == MissionStatus.READY || state.getStatus() == MissionStatus.PAUSED) {
            state.setStatus(MissionStatus.RUNNING);
            log("SYSTEM", "Mission started.");
        }
    }

    public void togglePause() {
        if (state.getStatus() == MissionStatus.RUNNING) {
            state.setStatus(MissionStatus.PAUSED);
            log("SYSTEM", "Mission paused.");
        } else if (state.getStatus() == MissionStatus.PAUSED) {
            state.setStatus(MissionStatus.RUNNING);
            log("SYSTEM", "Mission resumed.");
        }
    }

    public void resetMission() {
        if (state.getStatus() == MissionStatus.LOCKED) {
            return;
        }
        state.resetToInitial();
        log("SYSTEM", "Mission reset. Ready for launch.");
    }

    public void tick() {
        if (state.getStatus() != MissionStatus.RUNNING) {
            return;
        }

        // Step 1: Advance mission time and apply per-second base consumption
        state.setElapsedSeconds(state.getElapsedSeconds() + 1);
        state.setEnergy(state.getEnergy() - 2);
        state.setOxygen(state.getOxygen() - 3);

        // Step 2: Check failure right after base consumption
        if (checkAndHandleFailure()) {
            return;
        }

        // Step 3: Process due events for current elapsed second
        processEventsForCurrentSecond();

        // Step 4: Check failure again after event effects
        checkAndHandleFailure();
    }

    public boolean moveShip(Direction dir) {
        if (dir == null || state.getStatus() != MissionStatus.RUNNING) {
            return false;
        }

        Position next = state.getCurrentPosition().translate(dir.getDx(), dir.getDy());
        if (!isWithinBounds(next)) {
            log("WARNING", "Move rejected: grid boundary reached.");
            return false;
        }

        state.setCurrentPosition(next);
        state.setEnergy(state.getEnergy() - 2);
        log("COMMAND", "Moved " + dir.name() + " to " + next);
        checkAndHandleFailure();
        return true;
    }

    public boolean useEmergencyReserve() {
        if (state.getStatus() != MissionStatus.RUNNING || state.isEmergencyReserveUsed()) {
            return false;
        }

        state.setEmergencyReserveUsed(true);
        state.setEnergy(state.getEnergy() + 15);
        state.setOxygen(state.getOxygen() + 20);
        log("SYSTEM", "Emergency reserve used (+15 Energy, +20 Oxygen).");
        return true;
    }

    public boolean attemptDock() {
        if (state.getStatus() != MissionStatus.RUNNING) {
            return false;
        }

        if (state.getCurrentPosition().equals(state.getTargetPosition())) {
            state.setStatus(MissionStatus.DOCKED);
            log("SYSTEM", "Docking successful at " + state.getTargetPosition() + ".");
            return true;
        }

        log("WARNING", "Docking denied: Kestrel-7 is not on the docking zone.");
        return false;
    }

    public boolean isWithinBounds(Position p) {
        return p != null
                && p.getX() >= 0 && p.getX() < MissionState.GRID_COLS
                && p.getY() >= 0 && p.getY() < MissionState.GRID_ROWS;
    }

    private void processEventsForCurrentSecond() {
        int currentSecond = state.getElapsedSeconds();
        for (FlightEvent event : state.getScheduledEvents()) {
            if (event != null && !event.isTriggered() && event.getTriggerSecond() == currentSecond) {
                event.setTriggered(true);
                if ("SOLAR_GUST".equalsIgnoreCase(event.getType())) {
                    Position drifted = state.getCurrentPosition().translate(0, 1);
                    if (isWithinBounds(drifted)) {
                        state.setCurrentPosition(drifted);
                    }
                    log("EVENT", "Solar gust! Ship drifted to " + state.getCurrentPosition());
                } else if ("POWER_SURGE".equalsIgnoreCase(event.getType())) {
                    state.setEnergy(state.getEnergy() - 12);
                    log("WARNING", "Power surge! Lost 12 extra energy.");
                } else {
                    log("EVENT", event.getDescription());
                }
            }
        }
    }

    private boolean checkAndHandleFailure() {
        if (state.getEnergy() <= 0 || state.getOxygen() <= 0) {
            state.setStatus(MissionStatus.FAILED);
            if (state.getEnergy() <= 0 && state.getOxygen() <= 0) {
                log("WARNING", "Mission failed: energy and oxygen depleted.");
            } else if (state.getEnergy() <= 0) {
                log("WARNING", "Mission failed: energy depleted.");
            } else {
                log("WARNING", "Mission failed: oxygen depleted.");
            }
            return true;
        }
        return false;
    }

    private void log(String category, String message) {
        state.addLogEntry(new LogEntry(state.getElapsedSeconds(), category, message));
    }
}