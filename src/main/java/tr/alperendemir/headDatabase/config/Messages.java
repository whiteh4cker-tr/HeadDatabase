package tr.alperendemir.headDatabase.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;

/** en_US messages from messages.yml, with {@code &}-code colouring. */
public class Messages {

    private static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.builder().character('&').hexColors().build();

    private final FileConfiguration raw;

    public Messages(FileConfiguration raw) {
        this.raw = raw;
    }

    public static String colorize(String text) {
        if (text == null) {
            return "";
        }
        return text.replace('&', '§');
    }

    public String get(String path, String def) {
        return raw.getString(path, def);
    }

    public Component component(String path, String def, String... placeholders) {
        String text = get(path, def);
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            text = text.replace(placeholders[i], placeholders[i + 1]);
        }
        return LEGACY.deserialize(text);
    }

    public Component prefix() {
        return component("messages.prefix", "&6HeadDB> &r");
    }
}
