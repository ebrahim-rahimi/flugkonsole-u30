package orbitdesk;

import java.util.List;

public interface MissionPort {

    enum Status {
        READY, RUNNING, PAUSED, SUCCESS, FAILED, CONFIG_ERROR
    }

    enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    record Snapshot(
            int seconds,
            int x,
            int y,
            int targetX,
            int targetY,
            int energy,
            int oxygen,
            boolean reserveUsed,
            Status status,
            List<String> log
    ) {
        public Snapshot {
            log = List.copyOf(log);
        }
    }

    Snapshot snapshot();

    void start();

    void pause();

    void resume();

    void reset();

    void tick();

    void move(Direction direction);

    void useReserve();

    void dock();
}