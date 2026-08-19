package net.eventum.core.event.configuration;

import java.util.ArrayList;
import java.util.List;

public final class EventConfiguration {

    private String id;
    private String name;
    private String version = "1.0.0";
    private String description = "";
    private EventWorldConfiguration world;
    private List<String> modules = new ArrayList<>();

    public EventConfiguration() {}

    public EventConfiguration(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }

    public String getName() { return name; }

    public String getVersion() {
        return version != null ? version : "1.0.0";
    }

    public String getDescription() {
        return description != null ? description : "";
    }

    public EventWorldConfiguration getWorld() { return world; }

    public List<String> getModules() {
        return modules != null ? modules : new ArrayList<>();
    }
}
