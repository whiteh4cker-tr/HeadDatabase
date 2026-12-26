package tr.alperendemir.headDatabase.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import tr.alperendemir.headDatabase.HeadDatabase;
import tr.alperendemir.headDatabase.config.CustomHead;
import tr.alperendemir.headDatabase.config.PluginConfig;
import tr.alperendemir.headDatabase.model.Head;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Base inventory holder for all Head Database menus (54 slots, 45-head pages). */
public abstract class HeadMenu implements InventoryHolder {

    public enum Type { MAIN, CATEGORY, SEARCH }

    protected final HeadDatabase plugin;
    protected final Player player;
    protected final Type type;
    protected int page;
    protected String categoryKey;
    protected String searchQuery;
    protected List<Head> items = List.of();
    protected List<CustomHead> customItems = List.of();
    protected List<Player> onlinePlayers = List.of();

    private static final Map<UUID, Long> LAST_GIVE = new ConcurrentHashMap<>();

    protected HeadMenu(HeadDatabase plugin, Player player, Type type) {
        this.plugin = plugin;
        this.player = player;
        this.type = type;
    }

    public abstract Component title();

    public abstract void render(Inventory inventory);

    public final void open() {
        Inventory inventory = Bukkit.createInventory(this, 54, title());
        fillBackground(inventory);
        player.openInventory(inventory);
        render(inventory);
    }

    public final void openPage(int page) {
        this.page = page;
        open();
    }

    protected void fillBackground(Inventory inventory) {
        PluginConfig config = plugin.getHeadConfig();
        Material border = material(config.getString("background-border-item", "gray_stained_glass_pane"));
        Material fill = material(config.getString("background-item", "light_gray_stained_glass_pane"));
        for (int slot = 0; slot < 54; slot++) {
            boolean edge = slot < 9 || slot >= 45 || slot % 9 == 0 || slot % 9 == 8;
            inventory.setItem(slot, pane(edge ? border : fill));
        }
    }

    protected ItemStack pane(Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(" "));
            item.setItemMeta(meta);
        }
        return item;
    }

    protected ItemStack named(Material material, Component name, List<Component> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(name);
            if (lore != null && !lore.isEmpty()) {
                meta.lore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    protected Material material(String name) {
        Material material = Material.matchMaterial(name);
        return material == null ? Material.BARRIER : material;
    }

    protected void navRow(Inventory inventory, int pageCount) {
        PluginConfig config = plugin.getHeadConfig();
        boolean arrow = config.getBoolean("arrow-menu-nav-enabled", false);
        inventory.setItem(45, named(material(config.getString("back-to-menu-item", "book")),
                plugin.getMessages().component("messages.backToMenu", "&cBack to menu"), List.of()));
        inventory.setItem(49, named(material(config.getString("current-page-item", "empty_map")),
                plugin.getMessages().component("messages.page", "Page")
                        .append(Component.text(" " + (page + 1) + "/" + pageCount)), List.of()));
        if (MenuModel.hasNext(page, pageCount)) {
            inventory.setItem(53, named(material(arrow ? config.getString("arrow-item", "arrow")
                            : config.getString("paper-page-item", "paper")),
                    Component.text("Next"), List.of()));
        }
        if (MenuModel.hasPrevious(page)) {
            inventory.setItem(47, named(material(arrow ? config.getString("arrow-item", "arrow")
                            : config.getString("paper-page-item", "paper")),
                    Component.text("Previous"), List.of()));
        }
    }

    public void handleClick(InventoryClickEvent event) {
        int slot = event.getSlot();
        if (slot == 45) {
            new MainMenu(plugin, player).open();
            return;
        }
        if (slot == 53 && MenuModel.hasNext(page, MenuModel.pageCount(items.size()))) {
            openPage(page + 1);
            return;
        }
        if (slot == 47 && MenuModel.hasPrevious(page)) {
            openPage(page - 1);
            return;
        }
        onHeadClick(slot);
    }

    protected void onHeadClick(int slot) {
        // overridden by subclasses
    }

    /** Give a head to the viewer, honouring permissions, price, cooldown, overflow. */
    public boolean giveHead(Head head, int amount) {
        PluginConfig config = plugin.getHeadConfig();
        if (!hasCategoryPermission(head.category())) {
            player.sendMessage(plugin.getMessages().component("messages.noPermission", "&cYou are not allowed to do that!"));
            return false;
        }
        if (!cooldownOk()) {
            player.sendMessage(plugin.getMessages().component("messages.patience", "&cPlease wait a moment before getting another head!"));
            return false;
        }
        int price = priceFor(head);
        if (price > 0 && !plugin.getEconomy().has(player, price)) {
            player.sendMessage(plugin.getMessages().component("messages.notEnoughMoney", "&cYou don't have enough money to do this!"));
            if (config.getBoolean("close-inventory-on-failed-purchase", false)) {
                player.closeInventory();
            }
            return false;
        }
        int empty = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack == null || stack.getType() == Material.AIR) {
                empty++;
            }
        }
        ItemStack item = plugin.getHeadFactory().create(head, player);
        int toGive = Math.min(amount, empty);
        if (toGive < amount && !config.getBoolean("drop-overflow-heads", false)) {
            player.sendMessage(plugin.getMessages().component("messages.notEnoughSpace", "&cYou don't have enough space in your inventory!"));
            return false;
        }
        if (price > 0 && !plugin.getEconomy().charge(player, price)) {
            // Payment failed between has() and charge() — do not give the head.
            player.sendMessage(plugin.getMessages().component("messages.notEnoughMoney", "&cYou don't have enough money to do this!"));
            if (config.getBoolean("close-inventory-on-failed-purchase", false)) {
                player.closeInventory();
            }
            return false;
        }
        LAST_GIVE.put(player.getUniqueId(), System.currentTimeMillis());
        for (int i = 0; i < toGive; i++) {
            ItemStack copy = item.clone();
            copy.setAmount(1);
            player.getInventory().addItem(copy);
        }
        for (int i = toGive; i < amount; i++) {
            ItemStack copy = item.clone();
            copy.setAmount(1);
            player.getWorld().dropItemNaturally(player.getLocation(), copy);
        }
        if (toGive < amount && config.getBoolean("drop-overflow-heads-message", false)) {
            player.sendMessage(plugin.getMessages().component("messages.overflow", "&eThe head you were given was dropped on the ground since your inventory is full!"));
        }
        if (price > 0) {
            player.sendMessage(plugin.getMessages().component("messages.buyMessage", "&aYou bought %item% &afor &2%price%",
                    "%item%", head.name(), "%price%", plugin.getEconomy().currencySymbol() + price));
        }
        if (config.getBoolean("close-inventory-on-successful-purchase", false)) {
            player.closeInventory();
        }
        return true;
    }

    public boolean giveCustom(CustomHead custom, String categoryKey) {
        PluginConfig config = plugin.getHeadConfig();
        if (!hasCategoryPermission(categoryKey)) {
            player.sendMessage(plugin.getMessages().component("messages.noPermission", "&cYou are not allowed to do that!"));
            return false;
        }
        if (!cooldownOk()) {
            player.sendMessage(plugin.getMessages().component("messages.patience", "&cPlease wait a moment before getting another head!"));
            return false;
        }
        int price = config.getBoolean("Economy-Enabled", false) ? custom.price() : 0;
        if (price > 0 && !plugin.getEconomy().has(player, price)) {
            player.sendMessage(plugin.getMessages().component("messages.notEnoughMoney", "&cYou don't have enough money to do this!"));
            return false;
        }
        if (price > 0 && !plugin.getEconomy().charge(player, price)) {
            player.sendMessage(plugin.getMessages().component("messages.notEnoughMoney", "&cYou don't have enough money to do this!"));
            return false;
        }
        LAST_GIVE.put(player.getUniqueId(), System.currentTimeMillis());
        player.getInventory().addItem(plugin.getHeadFactory().createCustom(custom));
        return true;
    }

    protected boolean hasCategoryPermission(String categoryKey) {
        return player.hasPermission("headdb.category." + categoryKey)
                || player.hasPermission("headdb.category.*")
                || player.isOp();
    }

    protected boolean cooldownOk() {
        PluginConfig config = plugin.getHeadConfig();
        if (!config.getBoolean("cooldown-heads", false) || player.hasPermission("headdb.admin.nocooldown")) {
            return true;
        }
        long last = LAST_GIVE.getOrDefault(player.getUniqueId(), 0L);
        return System.currentTimeMillis() - last >= config.getInt("cooldown-time", 3) * 1000L;
    }

    protected int priceFor(Head head) {
        PluginConfig config = plugin.getHeadConfig();
        if (!config.getBoolean("Economy-Enabled", false)) {
            return 0;
        }
        if (player.hasPermission("headdb.free." + head.category()) || player.hasPermission("headdb.free.*")) {
            return 0;
        }
        if (!player.hasPermission("headdb.allow.buy." + head.category())
                && !player.hasPermission("headdb.allow.buy.*")) {
            return config.priceFor(head.category());
        }
        return config.priceFor(head.category());
    }

    @Override
    public Inventory getInventory() {
        return player.getOpenInventory().getTopInventory();
    }
}
