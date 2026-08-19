package net.eventum.api;

public interface EventumEvent {

    String getId();

    String getName();

    EventState getState();

    /**
     * Lädt das Event und bereitet dessen Komponenten vor.
     */
    void load();

    /**
     * Startet das Event.
     */
    void start();

    /**
     * Stoppt das Event und deaktiviert dessen Komponenten.
     */
    void stop();
}
