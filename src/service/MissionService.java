package service;

import model.Direction;
import model.LogEntry;
import model.MissionState;
import model.MissionStatus;
import model.Position;

public class MissionService {
    private final MissionState state;
    private final EventProcessor eventProcessor;

    public MissionService(MissionState state) {
        this(state, new EventProcessor());
    }

    public MissionService(MissionState state, EventProcessor eventProcessor) {
        this.state = state;
        this.eventProcessor = eventProcessor;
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

        // 1. Advance clock and apply base resource consumption
        state.setElapsedSeconds(state.getElapsedSeconds() + 1);
        state.setEnergy(state.getEnergy() - 2);
        state.setOxygen(state.getOxygen() - 3);

        // 2. Check failure right after base consumption
        if (checkAndHandleFailure()) {
            return;
        }

        // 3. Process scheduled events via EventProcessor
        eventProcessor.processDueEvents(state);

        // 4. Check failure again after event effects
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
        String formatted = (category != null && !category.isBlank())
                ? "[" + category + "] " + message
                : message;
        state.addLogEntry(new LogEntry(state.getElapsedSeconds(), formatted));
    }
}