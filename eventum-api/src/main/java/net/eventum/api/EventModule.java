package net.eventum.api;

public interface EventModule {

    /**
     * Wird ausgeführt, wenn das übergeordnete Event geladen wird.
     *
     * @param event das zugehörige Event
     */
    void onLoad(EventumEvent event);

    /**
     * Wird ausgeführt, wenn das übergeordnete Event startet.
     *
     * @param event das zugehörige Event
     */
    void onEnable(EventumEvent event);

    /**
     * Wird ausgeführt, wenn das übergeordnete Event gestoppt wird.
     *
     * @param event das zugehörige Event
     */
    void onDisable(EventumEvent event);
}
