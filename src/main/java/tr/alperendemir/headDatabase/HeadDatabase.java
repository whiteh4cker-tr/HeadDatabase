package tr.alperendemir.headDatabase;

import org.bukkit.plugin.java.JavaPlugin;
import tr.alperendemir.headDatabase.config.Messages;
import tr.alperendemir.headDatabase.config.PluginConfig;
import tr.alperendemir.headDatabase.database.HeadIndex;
import tr.alperendemir.headDatabase.database.HeadStore;
import tr.alperendemir.headDatabase.economy.Economy;
import tr.alperendemir.headDatabase.economy.FreeEconomy;
import tr.alperendemir.headDatabase.gui.HeadMenuListener;
import tr.alperendemir.headDatabase.head.HeadFactory;

import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class HeadDatabase extends JavaPlugin {

    private PluginConfig config;
    private Messages messages;
    private HeadStore store;
    private HeadIndex headIndex;
    private HeadFactory headFactory;
    private Economy economy = new FreeEconomy();
    private final Set<java.util.UUID> pendingChatSearch = ConcurrentHashMap.newKeySet();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        // messages.yml is a bundled resource; copy it on first run.
        if (!new java.io.File(getDataFolder(), "messages.yml").exists()) {
            saveResource("messages.yml", false);
        }
        reloadAll();
        getServer().getPluginManager().registerEvents(new HeadMenuListener(), this);
        getServer().getPluginManager().registerEvents(new tr.alperendemir.headDatabase.command.ChatSearchListener(this), this);
        getServer().getPluginManager().registerEvents(new tr.alperendemir.headDatabase.command.HeadPickupListener(this), this);
        getLifecycleManager().registerEventHandler(io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS,
                event -> new tr.alperendemir.headDatabase.command.HeadCommands(this).register(event.registrar()));
        if (config.getBoolean("remove-invalid-heads", false)) {
            // Global scheduler: no single region owns the sweep; each
            // player's inventory is then touched on that player's entity
            // scheduler (Paper handles both the same as the main thread).
            getServer().getGlobalRegionScheduler().runAtFixedRate(this,
                    task -> scanInvalidHeads(), 1200L, 1200L);
        }
    }

    public void reloadAll() {
        reloadConfig();
        config = new PluginConfig(getConfig());
        messages = new Messages(loadMessages());
        selectEconomy();
        try {
            if (store != null) {
                store.close();
            }
            try (InputStream seed = getResource("heads-seed.sql")) {
                store = new HeadStore(getDataFolder(), seed);
            }
            headIndex = new HeadIndex(store.loadAll());
            headFactory = new HeadFactory(config, messages);
            getLogger().info("Loaded " + headIndex.size() + " heads from the offline database.");
        } catch (Exception e) {
            getLogger().warning("Database unavailable: " + e.getMessage());
            headIndex = new HeadIndex(java.util.List.of());
            headFactory = new HeadFactory(config, messages);
        }
    }

    private void selectEconomy() {
        String fallbackSymbol = config.getString("Economy-Currency", "$");
        economy = new FreeEconomy(fallbackSymbol);
        if (!config.getBoolean("Economy-Enabled", false)) {
            getLogger().info("Economy disabled (Economy-Enabled: false) — all heads are free.");
            return;
        }
        String type = config.getString("Economy-Type", "currency").toLowerCase();
        try {
            switch (type) {
                case "item" -> {
                    economy = new tr.alperendemir.headDatabase.economy.ItemEconomy(config);
                    getLogger().info("Economy enabled: item (" + config.getString("Economy-Item", "gold_ingot") + ").");
                }
                case "playerpoints" -> {
                    economy = new tr.alperendemir.headDatabase.economy.PlayerPointsEconomy();
                    getLogger().info("Economy enabled: PlayerPoints.");
                }
                default -> {
                    economy = new tr.alperendemir.headDatabase.economy.VaultEconomy(fallbackSymbol);
                    getLogger().info("Economy enabled: Vault (currency).");
                }
            }
        } catch (Exception e) {
            // e.getMessage() is null for e.g. NoSuchMethodException, so name the class too.
            getLogger().warning("Economy unavailable, heads are free: "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
            economy = new FreeEconomy(fallbackSymbol);
        }
    }

    private org.bukkit.configuration.file.YamlConfiguration loadMessages() {
        return org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(
                new java.io.File(getDataFolder(), "messages.yml"));
    }

    @Override
    public void onDisable() {
        try {
            if (store != null) {
                store.close();
            }
        } catch (Exception ignored) {
            // shutting down
        }
    }

    /** Removes PLAYER_HEAD items whose textures value is not in the seed (creative servers). */
    private void scanInvalidHeads() {
        if (headIndex == null) {
            return;
        }
        java.util.Set<String> known = new java.util.HashSet<>();
        for (tr.alperendemir.headDatabase.model.Head head : headIndex.all()) {
            if (head.value() != null) {
                known.add(head.value());
            }
        }
        for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
            player.getScheduler().run(this, scheduled -> scanPlayerInventory(player, known), null);
        }
    }

    /** Removes PLAYER_HEAD items whose textures value is not in the seed, for one player. */
    private void scanPlayerInventory(org.bukkit.entity.Player player, java.util.Set<String> known) {
        org.bukkit.inventory.ItemStack[] contents = player.getInventory().getStorageContents();
        boolean changed = false;
        for (int i = 0; i < contents.length; i++) {
            org.bukkit.inventory.ItemStack stack = contents[i];
            if (stack == null || stack.getType() != org.bukkit.Material.PLAYER_HEAD) {
                continue;
            }
            io.papermc.paper.datacomponent.item.ResolvableProfile profile =
                    stack.getData(io.papermc.paper.datacomponent.DataComponentTypes.PROFILE);
            if (profile == null) {
                continue;
            }
            for (com.destroystokyo.paper.profile.ProfileProperty property : profile.properties()) {
                if (property.getName().equals("textures") && !known.contains(property.getValue())) {
                    contents[i] = null;
                    changed = true;
                }
            }
        }
        if (changed) {
            player.getInventory().setStorageContents(contents);
        }
    }

    public PluginConfig getHeadConfig() {
        return config;
    }

    public Messages getMessages() {
        return messages;
    }

    public HeadIndex getHeadIndex() {
        return headIndex;
    }

    public HeadFactory getHeadFactory() {
        return headFactory;
    }

    public Economy getEconomy() {
        return economy;
    }

    public void setEconomy(Economy economy) {
        this.economy = economy;
    }

    public boolean isDatabaseReady() {
        return headIndex != null && !headIndex.all().isEmpty();
    }

    public void markPendingChatSearch(java.util.UUID playerId) {
        pendingChatSearch.add(playerId);
    }

    public boolean consumePendingChatSearch(java.util.UUID playerId) {
        return pendingChatSearch.remove(playerId);
    }
}
