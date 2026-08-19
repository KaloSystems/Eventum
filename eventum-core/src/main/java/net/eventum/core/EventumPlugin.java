package net.eventum.core;

import net.eventum.api.EventumAPI;
import net.eventum.core.api.EventumApiImpl;
import net.eventum.core.command.EventumCommand;
import net.eventum.core.event.manager.EventManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class EventumPlugin extends JavaPlugin {

    private EventManager eventManager;
    private EventumAPI eventumAPI;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.eventManager = new EventManager(this);
        this.eventManager.loadAll();

        this.eventumAPI = new EventumApiImpl(eventManager);

        getServer().getServicesManager().register(
                EventumAPI.class,
                eventumAPI,
                this,
                ServicePriority.Normal
        );

        EventumCommand handler = new EventumCommand(eventManager);
        PluginCommand command = Objects.requireNonNull(
                getCommand("eventum"),
                "Befehl 'eventum' fehlt in der plugin.yml."
        );

        command.setExecutor(handler);
        command.setTabCompleter(handler);

        getLogger().info("Eventum Core wurde aktiviert.");
    }

    @Override
    public void onDisable() {
        if (eventManager != null) {
            eventManager.shutdown();
        }

        getServer().getServicesManager().unregisterAll(this);

        getLogger().info("Eventum Core wurde deaktiviert.");
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public EventumAPI getEventumAPI() {
        return eventumAPI;
    }
}
