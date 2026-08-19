package net.eventum.core.api;

import net.eventum.api.EventState;
import net.eventum.api.EventumAPI;
import net.eventum.api.EventumEvent;
import net.eventum.core.event.manager.EventManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

public final class EventumApiImpl implements EventumAPI {

    private final EventManager eventManager;

    public EventumApiImpl(EventManager eventManager) {
        this.eventManager = eventManager;
    }

    @Override
    public Optional<EventumEvent> getEvent(String id) {
        return eventManager.getEvent(id).map(event -> event);
    }

    @Override
    public Collection<EventumEvent> getEvents() {
        return new ArrayList<>(eventManager.getEvents());
    }

    @Override
    public boolean isRunning(String id) {
        return getEvent(id)
                .map(event -> event.getState() == EventState.RUNNING)
                .orElse(false);
    }
}
