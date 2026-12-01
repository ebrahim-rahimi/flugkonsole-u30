package orbitdesk;

import model.Direction;
import model.LogEntry;
import model.MissionState;
import model.MissionStatus;
import model.Position;
import service.MissionService;

import java.util.List;

public final class MissionServiceAdapter implements MissionPort {

    private final MissionService service;
    private final String configErrorMessage;

    public MissionServiceAdapter(MissionService service) {
        this.service = service;
        this.configErrorMessage = null;
    }

    public static MissionServiceAdapter configError(String errorMessage) {
        return new MissionServiceAdapter(null, errorMessage);
    }

    private MissionServiceAdapter(MissionService service, String configErrorMessage) {
        this.service = service;
        this.configErrorMessage = configErrorMessage;
    }

    public MissionState getMissionState() {
        return service != null ? service.getState() : null;
    }

    @Override
    public Snapshot snapshot() {
        if (service == null) {
            List<String> errorLog = configErrorMessage != null
                    ? List.of("[ERROR] " + configErrorMessage)
                    : List.of("[ERROR] Invalid mission configuration.");
            return new Snapshot(0, 1, 2, 8, 2, 0, 0, false, Status.CONFIG_ERROR, errorLog);
        }

        MissionState state = service.getState();
        Position current = state.getCurrentPosition();
        Position target = state.getTargetPosition();

        List<String> formattedLog = state.getFlightLog().stream()
                .map(LogEntry::toString)
                .toList();

        return new Snapshot(
                state.getElapsedSeconds(),
                current.getX(),
                current.getY(),
                target.getX(),
                target.getY(),
                state.getEnergy(),
                state.getOxygen(),
                state.isEmergencyReserveUsed(),
                mapStatus(state.getStatus()),
                formattedLog
        );
    }

    @Override
    public void start() {
        if (service != null) {
            service.startMission();
        }
    }

    @Override
    public void pause() {
        if (service != null) {
            service.togglePause();
        }
    }

    @Override
    public void resume() {
        if (service != null) {
            service.togglePause();
        }
    }

    @Override
    public void reset() {
        if (service != null) {
            service.resetMission();
        }
    }

    @Override
    public void tick() {
        if (service != null) {
            service.tick();
        }
    }

    @Override
    public void move(Direction direction) {
        if (service == null || direction == null) {
            return;
        }
        model.Direction mapped = switch (direction) {
            case UP -> model.Direction.UP;
            case DOWN -> model.Direction.DOWN;
            case LEFT -> model.Direction.LEFT;
            case RIGHT -> model.Direction.RIGHT;
        };
        service.moveShip(mapped);
    }

    @Override
    public void useReserve() {
        if (service != null) {
            service.useEmergencyReserve();
        }
    }

    @Override
    public void dock() {
        if (service != null) {
            service.attemptDock();
        }
    }

    private Status mapStatus(MissionStatus status) {
        return switch (status) {
            case LOCKED -> Status.CONFIG_ERROR;
            case READY -> Status.READY;
            case RUNNING -> Status.RUNNING;
            case PAUSED -> Status.PAUSED;
            case DOCKED -> Status.SUCCESS;
            case FAILED -> Status.FAILED;
        };
    }
}