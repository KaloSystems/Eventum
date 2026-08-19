package net.eventum.core.event;


import net.eventum.api.EventState;
import net.eventum.api.EventumEvent;
import net.eventum.core.event.configuration.EventConfiguration;

import java.nio.file.Path;

public final class ManagedEvent implements EventumEvent {

    private final Path directory;
    private EventConfiguration configuration;
    private EventState state = EventState.CREATED;

    public ManagedEvent(EventConfiguration configuration, Path directory) {
        this.configuration = configuration;
        this.directory = directory;
    }

    @Override
    public String getId() { return configuration.getId(); }

    @Override
    public String getName() { return configuration.getName(); }

    @Override
    public EventState getState() { return state; }

    public Path getDirectory() { return directory; }

    public EventConfiguration getConfiguration() { return configuration; }

    public void setConfiguration(EventConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public void load() {
        if (state == EventState.RUNNING) {
            throw new IllegalStateException(
                    "Event '" + getId()
                            + "' kann nicht geladen werden, während es läuft."
            );
        }

        if (state == EventState.LOADED) {
            return;
        }

        state = EventState.LOADED;
    }

    @Override
    public void start() {
        if (state == EventState.CREATED || state == EventState.STOPPED) {
            load();
        }

        if (state != EventState.LOADED) {
            throw new IllegalStateException(
                    "Event '" + getId() + "' kann im Status "
                            + state + " nicht gestartet werden."
            );
        }

        state = EventState.RUNNING;
    }

    @Override
    public void stop() {
        if (state != EventState.RUNNING) {
            throw new IllegalStateException(
                    "Event '" + getId()
                            + "' läuft derzeit nicht (Status: " + state + ")."
            );
        }

        state = EventState.STOPPED;
    }
}
