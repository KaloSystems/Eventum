package net.eventum.core.event.manager;

import net.eventum.core.event.ManagedEvent;
import net.eventum.core.event.configuration.EventWorldConfiguration;
import net.eventum.core.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.logging.Logger;

public final class EventWorldManager {

    private final JavaPlugin plugin;
    private final Logger logger;

    public EventWorldManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
    }

    public World loadWorld(ManagedEvent event) {
        EventWorldConfiguration config = event.getConfiguration().getWorld();

        if (config == null || config.getName() == null
                || config.getName().isBlank()) {
            return null;
        }

        String worldName = config.getName();

        World existing = Bukkit.getWorld(worldName);
        if (existing != null) {
            logger.info("[" + event.getId() + "] Welt '" + worldName
                    + "' ist bereits geladen.");
            return existing;
        }

        Path eventWorldSource = event.getDirectory().resolve("world");
        Path serverWorldTarget =
                Bukkit.getWorldContainer().toPath().resolve(worldName);

        if (Files.exists(eventWorldSource)
                && !Files.exists(serverWorldTarget)) {
            try {
                copyDirectory(eventWorldSource, serverWorldTarget);
                Files.deleteIfExists(
                        serverWorldTarget.resolve("session.lock"));
                logger.info("[" + event.getId()
                        + "] Weltdaten kopiert: " + worldName);
            } catch (IOException e) {
                logger.severe("[" + event.getId()
                        + "] Fehler beim Kopieren der Weltdaten: "
                        + e.getMessage());
                return null;
            }
        }

        WorldCreator creator = new WorldCreator(worldName);

        try {
            creator.environment(World.Environment.valueOf(
                    config.getEnvironment().toUpperCase()));
        } catch (IllegalArgumentException e) {
            logger.warning("[" + event.getId() + "] Unbekannte Umgebung '"
                    + config.getEnvironment() + "', verwende NORMAL.");
            creator.environment(World.Environment.NORMAL);
        }

        if (config.getGenerator() != null
                && !config.getGenerator().isBlank()) {
            creator.generator(config.getGenerator());
        }

        World world = creator.createWorld();

        if (world != null) {
            logger.info("[" + event.getId() + "] Welt '" + worldName
                    + "' erfolgreich geladen.");
        } else {
            logger.severe("[" + event.getId() + "] Welt '" + worldName
                    + "' konnte nicht geladen werden.");
        }

        return world;
    }

    public void unloadWorld(ManagedEvent event) {
        EventWorldConfiguration config = event.getConfiguration().getWorld();

        if (config == null || config.getName() == null
                || !config.isUnloadOnStop()) {
            return;
        }

        String worldName = config.getName();
        World world = Bukkit.getWorld(worldName);

        if (world == null) {
            return;
        }

        World fallback = resolveFallback(worldName, config.getFallbackWorld());

        if (fallback == null) {
            logger.severe("[" + event.getId()
                    + "] Keine Fallback-Welt gefunden. "
                    + "Welt wird nicht entladen.");
            return;
        }

        Location fallbackSpawn = fallback.getSpawnLocation();

        for (Player player : world.getPlayers()) {
            MessageUtil.send(player,
                    "Das Event <white>" + event.getName()
                            + " <gray>wurde gestoppt. Du wirst teleportiert.");
            player.teleport(fallbackSpawn);
        }

        boolean unloaded = Bukkit.unloadWorld(world, config.isSaveOnStop());

        if (unloaded) {
            logger.info("[" + event.getId() + "] Welt '" + worldName
                    + "' entladen (gespeichert: "
                    + config.isSaveOnStop() + ").");
        } else {
            logger.warning("[" + event.getId() + "] Welt '" + worldName
                    + "' konnte nicht entladen werden.");
        }
    }

    private World resolveFallback(String excludeName,
                                  String preferredFallback) {
        if (preferredFallback != null && !preferredFallback.isBlank()) {
            World preferred = Bukkit.getWorld(preferredFallback);
            if (preferred != null
                    && !preferred.getName().equals(excludeName)) {
                return preferred;
            }
        }

        return Bukkit.getWorlds().stream()
                .filter(w -> !w.getName().equals(excludeName))
                .findFirst()
                .orElse(null);
    }

    private void copyDirectory(Path source, Path target) throws IOException {
        Files.walkFileTree(source, new SimpleFileVisitor<>() {

            @Override
            public FileVisitResult preVisitDirectory(Path dir,
                                                     BasicFileAttributes attrs) throws IOException {
                Files.createDirectories(
                        target.resolve(source.relativize(dir)));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file,
                                             BasicFileAttributes attrs) throws IOException {
                Files.copy(file,
                        target.resolve(source.relativize(file)),
                        StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
