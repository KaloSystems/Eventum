package net.eventum.core.util;

import net.eventum.api.EventState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

public final class MessageUtil {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    public static final String PREFIX =
            "<#fc037b>ᴇᴠᴇɴᴛᴜᴍ</#fc037b> <dark_gray>›</dark_gray> <gray>";

    private MessageUtil() {}

    public static void send(CommandSender sender, String message) {
        sender.sendMessage(MM.deserialize(PREFIX + message));
    }

    public static void sendRaw(CommandSender sender, String message) {
        sender.sendMessage(MM.deserialize(message));
    }

    public static Component parse(String message) {
        return MM.deserialize(PREFIX + message);
    }

    public static String stateTag(EventState state) {
        return switch (state) {
            case CREATED -> "<gray>CREATED</gray>";
            case LOADED  -> "<yellow>LOADED</yellow>";
            case RUNNING -> "<green>RUNNING</green>";
            case STOPPED -> "<red>STOPPED</red>";
        };
    }
}
