# Package 4 – Integration notes

## Files added

- `model.EventType` and `model.FlightEvent`: typed events, including the `triggered` flag.
- `model.MissionConfig`: maps the existing `config/mission.json` structure to model objects.
- `persistence.MissionConfigLoader`: reads UTF-8 JSON and validates positions, resources, event types, event seconds, and descriptions.
- `service.EventProcessor`: applies configured events once and writes timestamped entries to `MissionState`'s flight log.
- `model.LogEntry`: small shared log-entry value object already referenced by `MissionState`; Package 5 can use it for the text report.
- `docs/MissionState-import-fix.patch`: removes the incorrect `javax.swing.text.Position` import from the existing P1 model without replacing P1's file.

## Before compiling

Apply the one-line import correction from the repository root with `git apply docs/MissionState-import-fix.patch`. It is deliberately a small patch rather than a replacement `MissionState.java`, so later P1 changes are preserved.

## Startup

```java
MissionConfig config = new MissionConfigLoader().loadDefault();
MissionState state = new MissionState(
        config.getStartPosition(),
        config.getTargetPosition(),
        config.getInitialEnergy(),
        config.getInitialOxygen(),
        config.getEvents()
);
EventProcessor eventProcessor = new EventProcessor();
```

On an `IOException`, show the English error message and keep the Start button disabled.

## Tick order (important)

```java
state.setElapsedSeconds(state.getElapsedSeconds() + 1);
state.setEnergy(state.getEnergy() - 2);
state.setOxygen(state.getOxygen() - 3);

// First failure check: if energy or oxygen is zero, mark FAILED and stop this tick.
if (state.getEnergy() == 0 || state.getOxygen() == 0) {
    state.setStatus(MissionStatus.FAILED);
    return;
}

// Only after normal consumption and the first failure check:
eventProcessor.processDueEvents(state);

// Second failure check: Power Surge may have reduced energy to zero.
if (state.getEnergy() == 0 || state.getOxygen() == 0) {
    state.setStatus(MissionStatus.FAILED);
}
```

Pause must not call the tick method. `MissionState.resetToInitial()` resets each event's `triggered` flag.

## Event effects

- `SOLAR_GUST`: moves the ship down by one cell (`y + 1`), capped at the bottom row (`y = 5`); no extra energy cost.
- `POWER_SURGE`: subtracts 12 energy; `MissionState.setEnergy` clamps the result to `0..100`.
- Each applied event is written to the shared flight log with the current mission second.

## Build

The project retains its `src/...` directory layout. With Maven installed, compile from the repository root using `mvn compile`. Gson is declared in the root `pom.xml`.
