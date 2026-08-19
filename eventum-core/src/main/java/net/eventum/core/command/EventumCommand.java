package net.eventum.core.command;

import net.eventum.api.EventState;
import net.eventum.core.event.ManagedEvent;
import net.eventum.core.event.manager.EventManager;
import net.eventum.core.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public final class EventumCommand implements CommandExecutor, TabCompleter {

    private final EventManager eventManager;

    public EventumCommand(EventManager eventManager) {
        this.eventManager = eventManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "create" -> handleCreate(sender, label, args);
            case "list"   -> handleList(sender);
            case "info"   -> handleInfo(sender, label, args);
            case "start"  -> handleStart(sender, label, args);
            case "stop"   -> handleStop(sender, label, args);
            case "reload" -> handleReload(sender, label, args);
            default       -> sendHelp(sender, label);
        }

        return true;
    }

    // -------------------------------------------------------------------------
    // Subcommands
    // -------------------------------------------------------------------------

    private void handleCreate(CommandSender sender, String label, String[] args) {
        if (!hasPermission(sender, "eventum.create")) {
            noPermission(sender);
            return;
        }

        if (args.length < 3) {
            MessageUtil.send(sender,
                    "<red>Verwendung: <white>/" + label + " create <id> <name>");
            return;
        }

        String id = args[1];
        String name = String.join(" ", Arrays.copyOfRange(args, 2, args.length));

        try {
            ManagedEvent event = eventManager.createEvent(id, name);
            MessageUtil.send(sender,
                    "Event <white>" + event.getName() + " <gray>wurde erstellt.");
        } catch (IllegalArgumentException | IOException e) {
            MessageUtil.send(sender, "<red>" + e.getMessage());
        }
    }

    private void handleList(CommandSender sender) {
        if (!hasPermission(sender, "eventum.list")) {
            noPermission(sender);
            return;
        }

        Collection<ManagedEvent> events = eventManager.getEvents();

        if (events.isEmpty()) {
            MessageUtil.send(sender, "Keine Events vorhanden.");
            return;
        }

        MessageUtil.send(sender, "Events <dark_gray>(" + events.size() + ")");

        for (ManagedEvent event : events) {
            String worldInfo = "";

            if (event.getConfiguration().getWorld() != null
                    && event.getConfiguration().getWorld().getName() != null) {
                worldInfo = " <dark_gray>| <aqua>⬡ "
                        + event.getConfiguration().getWorld().getName();
            }

            MessageUtil.sendRaw(sender,
                    "  <dark_gray>› <#fc037b>" + event.getId()
                            + " <dark_gray>| <white>" + event.getName()
                            + " <dark_gray>| " + MessageUtil.stateTag(event.getState())
                            + worldInfo);
        }
    }

    private void handleInfo(CommandSender sender, String label, String[] args) {
        if (!hasPermission(sender, "eventum.info")) {
            noPermission(sender);
            return;
        }

        ManagedEvent event = resolveEvent(sender, label, args, "info");
        if (event == null) return;

        MessageUtil.send(sender, "Event-Informationen");
        infoLine(sender, "ID",           "<#fc037b>" + event.getId());
        infoLine(sender, "Name",         "<white>" + event.getName());
        infoLine(sender, "Version",      "<white>" + event.getConfiguration().getVersion());

        String desc = event.getConfiguration().getDescription();
        infoLine(sender, "Beschreibung",
                desc.isBlank() ? "<dark_gray><italic>keine" : "<white>" + desc);

        infoLine(sender, "Status", MessageUtil.stateTag(event.getState()));
        infoLine(sender, "Ordner",
                "<dark_gray>" + event.getDirectory().toAbsolutePath());

        var worldConfig = event.getConfiguration().getWorld();

        if (worldConfig != null && worldConfig.getName() != null) {
            infoLine(sender, "Welt",                "<aqua>" + worldConfig.getName());
            infoLine(sender, "Umgebung",             "<white>" + worldConfig.getEnvironment());
            infoLine(sender, "Entladen beim Stopp",
                    worldConfig.isUnloadOnStop() ? "<green>ja" : "<red>nein");
            infoLine(sender, "Speichern beim Stopp",
                    worldConfig.isSaveOnStop() ? "<green>ja" : "<red>nein");
            infoLine(sender, "Fallback-Welt",        "<white>" + worldConfig.getFallbackWorld());

            if (worldConfig.getGenerator() != null && !worldConfig.getGenerator().isBlank()) {
                infoLine(sender, "Generator", "<white>" + worldConfig.getGenerator());
            }
        }
    }

    private void handleStart(CommandSender sender, String label, String[] args) {
        if (!hasPermission(sender, "eventum.start")) {
            noPermission(sender);
            return;
        }

        ManagedEvent event = resolveEvent(sender, label, args, "start");
        if (event == null) return;

        if (event.getState() == EventState.RUNNING) {
            MessageUtil.send(sender,
                    "Das Event <white>" + event.getName() + " <gray>läuft bereits.");
            return;
        }

        try {
            eventManager.startEvent(event);
            MessageUtil.send(sender,
                    "Event <white>" + event.getName() + " <gray>wurde gestartet.");
        } catch (IllegalStateException e) {
            MessageUtil.send(sender, "<red>" + e.getMessage());
        }
    }

    private void handleStop(CommandSender sender, String label, String[] args) {
        if (!hasPermission(sender, "eventum.stop")) {
            noPermission(sender);
            return;
        }

        ManagedEvent event = resolveEvent(sender, label, args, "stop");
        if (event == null) return;

        if (event.getState() != EventState.RUNNING) {
            MessageUtil.send(sender,
                    "Das Event <white>" + event.getName()
                            + " <gray>läuft derzeit nicht.");
            return;
        }

        try {
            eventManager.stopEvent(event);
            MessageUtil.send(sender,
                    "Event <white>" + event.getName() + " <gray>wurde gestoppt.");
        } catch (IllegalStateException e) {
            MessageUtil.send(sender, "<red>" + e.getMessage());
        }
    }

    private void handleReload(CommandSender sender, String label, String[] args) {
        if (!hasPermission(sender, "eventum.reload")) {
            noPermission(sender);
            return;
        }

        if (args.length >= 2) {
            try {
                ManagedEvent event = eventManager.reloadEvent(args[1]);
                MessageUtil.send(sender,
                        "Event <white>" + event.getName()
                                + " <gray>wurde neu geladen.");
            } catch (IllegalArgumentException | IOException e) {
                MessageUtil.send(sender, "<red>" + e.getMessage());
            }
        } else {
            eventManager.reloadAll();
            MessageUtil.send(sender, "Alle Events wurden neu geladen.");
        }
    }

    // -------------------------------------------------------------------------
    // Hilfsmethoden
    // -------------------------------------------------------------------------

    private ManagedEvent resolveEvent(CommandSender sender, String label,
                                      String[] args, String action) {
        if (args.length < 2) {
            MessageUtil.send(sender,
                    "<red>Verwendung: <white>/" + label + " " + action + " <id>");
            return null;
        }

        Optional<ManagedEvent> opt = eventManager.getEvent(args[1]);

        if (opt.isEmpty()) {
            MessageUtil.send(sender,
                    "Event <white>" + args[1] + " <gray>wurde nicht gefunden.");
            return null;
        }

        return opt.get();
    }

    private void infoLine(CommandSender sender, String key, String value) {
        MessageUtil.sendRaw(sender,
                "  <dark_gray>› <gray>" + key + ": " + value);
    }

    private void sendHelp(CommandSender sender, String label) {
        MessageUtil.send(sender, "Befehle");

        String[][] cmds = {
                {"create <id> <name>", "Event erstellen"},
                {"list",               "Events auflisten"},
                {"info <id>",          "Event-Details anzeigen"},
                {"start <id>",         "Event starten"},
                {"stop <id>",          "Event stoppen"},
                {"reload [id]",        "Events neu laden"}
        };

        for (String[] cmd : cmds) {
            MessageUtil.sendRaw(sender,
                    "  <dark_gray>› <#fc037b>/" + label
                            + " <white>" + cmd[0]
                            + " <dark_gray>— <gray>" + cmd[1]);
        }
    }

    private boolean hasPermission(CommandSender sender, String permission) {
        return sender.hasPermission("eventum.admin")
                || sender.hasPermission(permission);
    }

    private void noPermission(CommandSender sender) {
        MessageUtil.send(sender, "<red>Dafür hast du keine Berechtigung.");
    }

    // -------------------------------------------------------------------------
    // Tab Completion
    // -------------------------------------------------------------------------

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (args.length == 1) {
            return filter(args[0],
                    List.of("create", "list", "info", "start", "stop", "reload"));
        }

        if (args.length == 2) {
            return switch (args[0].toLowerCase(Locale.ROOT)) {
                case "info", "reload" -> allEventIds(args[1]);
                case "start"          -> eventIdsByStateNot(args[1], EventState.RUNNING);
                case "stop"           -> eventIdsByState(args[1], EventState.RUNNING);
                default               -> Collections.emptyList();
            };
        }

        return Collections.emptyList();
    }

    private List<String> allEventIds(String input) {
        return eventManager.getEvents().stream()
                .map(ManagedEvent::getId)
                .filter(id -> id.startsWith(input.toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    private List<String> eventIdsByState(String input, EventState state) {
        return eventManager.getEvents().stream()
                .filter(e -> e.getState() == state)
                .map(ManagedEvent::getId)
                .filter(id -> id.startsWith(input.toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    private List<String> eventIdsByStateNot(String input, EventState state) {
        return eventManager.getEvents().stream()
                .filter(e -> e.getState() != state)
                .map(ManagedEvent::getId)
                .filter(id -> id.startsWith(input.toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    private List<String> filter(String input, List<String> suggestions) {
        String lower = input.toLowerCase(Locale.ROOT);
        return suggestions.stream()
                .filter(s -> s.startsWith(lower))
                .collect(Collectors.toList());
    }
}
