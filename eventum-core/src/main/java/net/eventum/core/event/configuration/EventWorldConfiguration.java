package net.eventum.core.event.configuration;

import com.google.gson.annotations.SerializedName;

public final class EventWorldConfiguration {

    private String name;
    private String environment = "NORMAL";
    private String generator;

    @SerializedName("unload_on_stop")
    private boolean unloadOnStop = true;

    @SerializedName("save_on_stop")
    private boolean saveOnStop = true;

    @SerializedName("fallback_world")
    private String fallbackWorld = "world";

    public String getName() { return name; }

    public String getEnvironment() {
        return environment != null ? environment : "NORMAL";
    }

    public String getGenerator() { return generator; }

    public boolean isUnloadOnStop() { return unloadOnStop; }

    public boolean isSaveOnStop() { return saveOnStop; }

    public String getFallbackWorld() {
        return fallbackWorld != null ? fallbackWorld : "world";
    }
}
