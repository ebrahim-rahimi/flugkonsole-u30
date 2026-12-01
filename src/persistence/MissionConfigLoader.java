package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import model.EventType;
import model.FlightEvent;
import model.MissionConfig;
import model.Position;
import model.MissionState;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** Loads mission.json as UTF-8 and validates it before the UI enables Start. */
public class MissionConfigLoader {
    private final Gson gson = new GsonBuilder().create();

    /** Loads the repository's config/mission.json (or the packaged resource). */
    public MissionConfig loadDefault() throws IOException {
        Path externalFile = Path.of("config", "mission.json");
        if (Files.isRegularFile(externalFile)) {
            return load(externalFile);
        }

        try (InputStream stream = MissionConfigLoader.class.getResourceAsStream("/config/mission.json")) {
            if (stream == null) {
                throw new IOException("Mission configuration not found: config/mission.json");
            }
            return readAndValidate(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
    }

    public MissionConfig load(Path file) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("Configuration path must not be null.");
        }
        if (!Files.isRegularFile(file)) {
            throw new IOException("Mission configuration not found: " + file.toAbsolutePath());
        }

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return readAndValidate(reader);
        }
    }

    private MissionConfig readAndValidate(Reader reader) throws IOException {
        try {
            MissionConfig config = gson.fromJson(reader, MissionConfig.class);
            validate(config);
            return config;
        } catch (JsonParseException | IllegalStateException ex) {
            throw new IOException("Invalid mission.json: " + ex.getMessage(), ex);
        }
    }

    private void validate(MissionConfig config) throws IOException {
        if (config == null) {
            throw new IOException("Invalid mission.json: the file is empty.");
        }

        Position start = config.getStartPosition();
        Position target = config.getTargetPosition();
        validatePosition("startPosition", start);
        validatePosition("targetPosition", target);
        validateResource("initialEnergy", config.getInitialEnergy());
        validateResource("initialOxygen", config.getInitialOxygen());

        FlightEvent[] events = config.getEvents();
        if (events == null) {
            throw new IOException("Invalid mission.json: 'events' is missing.");
        }

        Set<Integer> usedSeconds = new HashSet<>();
        for (int i = 0; i < events.length; i++) {
            FlightEvent event = events[i];
            if (event == null) {
                throw new IOException("Invalid mission.json: event at index " + i + " is empty.");
            }
            if (event.getTriggerSecond() < 1) {
                throw new IOException("Invalid mission.json: triggerSecond must be at least 1 (event " + i + ").");
            }
            if (!usedSeconds.add(event.getTriggerSecond())) {
                throw new IOException("Invalid mission.json: more than one event uses second "
                        + event.getTriggerSecond() + ".");
            }
            EventType type = event.getType();
            if (type != EventType.SOLAR_GUST && type != EventType.POWER_SURGE) {
                throw new IOException("Invalid mission.json: unsupported event type at index " + i + ".");
            }
            if (event.getDescription() == null || event.getDescription().isBlank()) {
                throw new IOException("Invalid mission.json: description is missing for event " + i + ".");
            }
        }
    }

    private void validatePosition(String name, Position position) throws IOException {
        if (position == null || position.getX() < 0 || position.getX() >= MissionState.GRID_COLS
                || position.getY() < 0 || position.getY() >= MissionState.GRID_ROWS) {
            throw new IOException("Invalid mission.json: " + name
                    + " must be inside the map (x: 0-9, y: 0-5).");
        }
    }

    private void validateResource(String name, int value) throws IOException {
        if (value < 0 || value > 100) {
            throw new IOException("Invalid mission.json: " + name + " must be between 0 and 100.");
        }
    }
}
