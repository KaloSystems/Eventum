package net.eventum.core.event.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.eventum.api.EventState;
import net.eventum.core.event.ManagedEvent;
import net.eventum.core.event.configuration.EventConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class EventManager {

    private static final Pattern VALID_ID =
            Pattern.compile("^[a-z0-9][a-z0-9_-]{0,31}$");

    private final JavaPlugin plugin;
    private final Logger logger;
    private final Path eventsDirectory;
    private final Gson gson;
    private final EventWorldManager worldManager;

    private final Map<String, ManagedEvent> events = new LinkedHashMap<>();

    public EventManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.eventsDirectory = plugin.getDataFolder().toPath().resolve("events");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.worldManager = new EventWorldManager(plugin);
    }

    // -------------------------------------------------------------------------
    // Initialisierung
    // -------------------------------------------------------------------------

    public void loadAll() {
        try {
            Files.createDirectories(eventsDirectory);
        } catch (IOException e) {
            logger.severe("Events-Ordner konnte nicht erstellt werden: "
                    + e.getMessage());
            return;
        }

        try (Stream<Path> stream = Files.list(eventsDirectory)) {
            stream.filter(Files::isDirectory)
                    .sorted(Comparator.comparing(
                            path -> path.getFileName().toString()))
                    .forEach(this::loadEventFromDirectory);
        } catch (IOException e) {
            logger.severe("Events konnten nicht geladen werden: "
                    + e.getMessage());
        }
    }

    private void loadEventFromDirectory(Path directory) {
        Path configFile = directory.resolve("event.json");

        if (!Files.exists(configFile)) {
            logger.warning("Überspringe Ordner ohne event.json: "
                    + directory.getFileName());
            return;
        }

        try (Reader reader = Files.newBufferedReader(
                configFile, StandardCharsets.UTF_8)) {
            EventConfiguration config =
                    gson.fromJson(reader, EventConfiguration.class);

            if (config == null || config.getId() == null
                    || config.getName() == null) {
                logger.warning("Ungültige event.json in: "
                        + directory.getFileName());
                return;
            }

            String id = config.getId().toLowerCase();

            if (!isValidId(id)) {
                logger.warning("Ungültige Event-ID '" + id + "' in: "
                        + directory.getFileName());
                return;
            }

            if (events.containsKey(id)) {
                logger.warning("Doppelte Event-ID übersprungen: " + id);
                return;
            }

            ManagedEvent event = new ManagedEvent(config, directory);
            event.load();
            events.put(id, event);

            logger.info("Event geladen: " + id + " (" + config.getName() + ")");

        } catch (Exception e) {
            logger.warning("Event '" + directory.getFileName()
                    + "' konnte nicht geladen werden: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Erstellen
    // -------------------------------------------------------------------------

    public ManagedEvent createEvent(String id, String name) throws IOException {
        String normalizedId = id.toLowerCase();

        if (!isValidId(normalizedId)) {
            throw new IllegalArgumentException(
                    "Ungültige Event-ID. Erlaubt: a–z, 0–9, '-' und '_'."
            );
        }

        if (events.containsKey(normalizedId)) {
            throw new IllegalArgumentException(
                    "Ein Event mit der ID '" + normalizedId + "' existiert bereits."
            );
        }

        Path eventDirectory = eventsDirectory.resolve(normalizedId);

        if (Files.exists(eventDirectory)) {
            throw new IllegalArgumentException(
                    "Der Ordner '" + normalizedId + "' existiert bereits."
            );
        }

        Files.createDirectories(eventDirectory.resolve("plugins"));

        EventConfiguration config = new EventConfiguration(normalizedId, name);

        try (Writer writer = Files.newBufferedWriter(
                eventDirectory.resolve("event.json"),
                StandardCharsets.UTF_8)) {
            gson.toJson(config, writer);
        }

        ManagedEvent event = new ManagedEvent(config, eventDirectory);
        event.load();
        events.put(normalizedId, event);

        logger.info("Event erstellt: " + normalizedId + " (" + name + ")");
        return event;
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    public void startEvent(ManagedEvent event) {
        if (event.getState() == EventState.RUNNING) {
            throw new IllegalStateException(
                    "Das Event '" + event.getId() + "' läuft bereits."
            );
        }

        event.start();
        worldManager.loadWorld(event);

        logger.info("Event gestartet: " + event.getId());
    }

    public void stopEvent(ManagedEvent event) {
        if (event.getState() != EventState.RUNNING) {
            throw new IllegalStateException(
                    "Das Event '" + event.getId() + "' läuft derzeit nicht."
            );
        }

        worldManager.unloadWorld(event);
        event.stop();

        logger.info("Event gestoppt: " + event.getId());
    }

    // -------------------------------------------------------------------------
    // Reload
    // -------------------------------------------------------------------------

    public ManagedEvent reloadEvent(String id) throws IOException {
        String normalizedId = id.toLowerCase();
        ManagedEvent existing = events.get(normalizedId);

        if (existing == null) {
            throw new IllegalArgumentException(
                    "Event nicht gefunden: " + normalizedId);
        }

        if (existing.getState() == EventState.RUNNING) {
            worldManager.unloadWorld(existing);
            existing.stop();
        }

        Path configFile = existing.getDirectory().resolve("event.json");

        if (!Files.exists(configFile)) {
            throw new IOException(
                    "event.json nicht gefunden für: " + normalizedId);
        }

        try (Reader reader = Files.newBufferedReader(
                configFile, StandardCharsets.UTF_8)) {
            EventConfiguration config =
                    gson.fromJson(reader, EventConfiguration.class);

            if (config == null) {
                throw new IOException(
                        "event.json konnte nicht gelesen werden.");
            }

            existing.setConfiguration(config);
        }

        existing.load();

        logger.info("Event neu geladen: " + normalizedId);
        return existing;
    }

    public void reloadAll() {
        new ArrayList<>(events.values()).forEach(event -> {
            if (event.getState() == EventState.RUNNING) {
                try {
                    worldManager.unloadWorld(event);
                    event.stop();
                } catch (Exception e) {
                    logger.warning("Event '" + event.getId()
                            + "' konnte beim Reload nicht gestoppt werden: "
                            + e.getMessage());
                }
            }
        });

        events.clear();
        loadAll();
    }

    // -------------------------------------------------------------------------
    // Shutdown
    // -------------------------------------------------------------------------

    public void shutdown() {
        new ArrayList<>(events.values()).forEach(event -> {
            if (event.getState() == EventState.RUNNING) {
                try {
                    worldManager.unloadWorld(event);
                    event.stop();
                } catch (Exception ignored) {}
            }
        });
    }

    // -------------------------------------------------------------------------
    // Abfragen
    // -------------------------------------------------------------------------

    public Optional<ManagedEvent> getEvent(String id) {
        return Optional.ofNullable(events.get(id.toLowerCase()));
    }

    public Collection<ManagedEvent> getEvents() {
        return Collections.unmodifiableCollection(events.values());
    }

    public EventWorldManager getWorldManager() {
        return worldManager;
    }

    private boolean isValidId(String id) {
        return id != null && VALID_ID.matcher(id).matches();
    }
}
