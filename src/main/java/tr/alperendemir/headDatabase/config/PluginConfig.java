package tr.alperendemir.headDatabase.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

/** Typed view over config.yml (original Head Database defaults). */
public class PluginConfig {

    private final FileConfiguration raw;

    public PluginConfig(FileConfiguration raw) {
        this.raw = raw;
    }

    public static List<Integer> parseSlots(String value) {
        List<Integer> slots = new ArrayList<>();
        if (value == null || value.isBlank()) {
            return slots;
        }
        for (String part : value.split(",")) {
            part = part.trim();
            if (part.isEmpty()) {
                continue;
            }
            try {
                slots.add(Integer.parseInt(part));
            } catch (NumberFormatException ignored) {
                // skip malformed slot
            }
        }
        return List.copyOf(slots);
    }

    public boolean getBoolean(String path, boolean def) {
        return raw.getBoolean(path, def);
    }

    public int getInt(String path, int def) {
        return raw.getInt(path, def);
    }

    public double getDouble(String path, double def) {
        return raw.getDouble(path, def);
    }

    public String getString(String path, String def) {
        return raw.getString(path, def);
    }

    public List<String> getStringList(String path) {
        return raw.getStringList(path);
    }

    public int categoryIconId(String categoryKey) {
        return getInt(categoryKey + "-id", 0);
    }

    public int priceFor(String categoryKey) {
        return getInt(categoryKey + "-price", 100);
    }

    public List<Integer> categorySlots() {
        return parseSlots(getString("main-menu-category-slots", ""));
    }

    public List<Integer> featuredTagSlots() {
        return parseSlots(getString("main-menu-featured-tags-slots", ""));
    }

    public Map<String, Object> customSection(String categoryKey) {
        ConfigurationSection section = raw.getConfigurationSection(categoryKey);
        return section == null ? Map.of() : section.getValues(false);
    }

    public Map<Integer, String> renameHeads() {
        Map<Integer, String> renames = new HashMap<>();
        ConfigurationSection section = raw.getConfigurationSection("rename-heads");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try {
                    renames.put(Integer.parseInt(key), section.getString(key, key));
                } catch (NumberFormatException ignored) {
                    // skip
                }
            }
        }
        return renames;
    }

    public boolean isDisabledCategory(String categoryKey) {
        return getStringList("disabled-categories").contains(categoryKey);
    }

    public boolean isDisabledHead(String spec, tr.alperendemir.headDatabase.model.Head head) {
        for (String entry : getStringList("disabled-heads")) {
            if (DisabledHeads.matches(entry, head)) {
                return true;
            }
        }
        return false;
    }
}
