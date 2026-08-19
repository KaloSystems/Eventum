package net.eventum.api;

import java.util.Collection;
import java.util.Optional;

public interface EventumAPI {

    /**
     * Gibt ein Event anhand seiner ID zurück.
     *
     * @param id die Event-ID (case-insensitive)
     * @return das Event, falls vorhanden
     */
    Optional<EventumEvent> getEvent(String id);

    /**
     * Gibt alle registrierten Events zurück.
     *
     * @return unveränderliche Collection aller Events
     */
    Collection<EventumEvent> getEvents();

    /**
     * Prüft, ob ein Event aktuell läuft.
     *
     * @param id die Event-ID (case-insensitive)
     * @return true, wenn das Event den Status RUNNING hat
     */
    boolean isRunning(String id);
}
