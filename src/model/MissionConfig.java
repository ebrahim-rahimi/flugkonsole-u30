package model;

/**
 * Configuration read from config/mission.json.
 * PositionConfig mirrors the nested { "x": ..., "y": ... } JSON objects and
 * is converted to the team's immutable model.Position after loading.
 */
public class MissionConfig {
    private PositionConfig startPosition;
    private PositionConfig targetPosition;
    private int initialEnergy = -1;
    private int initialOxygen = -1;
    private FlightEvent[] events;

    public MissionConfig() {
    }

    public Position getStartPosition() {
        return startPosition == null ? null : startPosition.toPosition();
    }

    public Position getTargetPosition() {
        return targetPosition == null ? null : targetPosition.toPosition();
    }

    public int getInitialEnergy() {
        return initialEnergy;
    }

    public int getInitialOxygen() {
        return initialOxygen;
    }

    /** Returns a copy of the array; the event instances remain mission-owned. */
    public FlightEvent[] getEvents() {
        return events == null ? null : events.clone();
    }

    public static class PositionConfig {
        private int x = -1;
        private int y = -1;

        public PositionConfig() {
        }

        public Position toPosition() {
            return new Position(x, y);
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }
    }
}
