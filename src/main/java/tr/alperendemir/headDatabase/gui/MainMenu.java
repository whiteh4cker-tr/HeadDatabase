package tr.alperendemir.headDatabase.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import tr.alperendemir.headDatabase.HeadDatabase;
import tr.alperendemir.headDatabase.config.FeaturedTags;
import tr.alperendemir.headDatabase.config.PluginConfig;
import tr.alperendemir.headDatabase.database.HeadIndex;
import tr.alperendemir.headDatabase.model.Category;
import tr.alperendemir.headDatabase.model.Head;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The main menu: category icons, featured tags, info / suggest / search / command. */
public class MainMenu extends HeadMenu {

    private static final List<String> CATEGORY_ORDER = List.of(
            "alphabet", "animals", "blocks", "decoration", "food_drinks", "humans",
            "humanoid", "miscellaneous", "monsters", "plants",
            "online_players", "custom", "custom2", "custom3", "custom4", "custom5");

    public MainMenu(HeadDatabase plugin, Player player) {
        super(plugin, player, Type.MAIN);
    }

    @Override
    public Component title() {
        return plugin.getMessages().component("messages.database", "&4HeadDB&8 %count% heads",
                "%count%", String.valueOf(plugin.getHeadIndex().size()));
    }

    @Override
    public void render(Inventory inventory) {
        PluginConfig config = plugin.getHeadConfig();
        HeadIndex index = plugin.getHeadIndex();
        List<Integer> slots = config.categorySlots();
        for (int i = 0; i < CATEGORY_ORDER.size() && i < slots.size(); i++) {
            String key = CATEGORY_ORDER.get(i);
            if (config.isDisabledCategory(key) && !player.hasPermission("headdb.admin.disabled")) {
                continue;
            }
            inventory.setItem(slots.get(i), categoryIcon(key, index, config));
        }
        if (config.getBoolean("info-enabled", true)) {
            inventory.setItem(config.getInt("main-menu-info-slot", 41),
                    named(material(config.getString("info-item", "oak_sign")),
                            plugin.getMessages().component("messages.pluginInfo", "&cPlugin info"),
                            List.of(plugin.getMessages().component("messages.database", "&4HeadDB&8 %count% heads",
                                    "%count%", String.valueOf(index.size())))));
        }
        if (config.getBoolean("suggest-enabled", true)) {
            inventory.setItem(config.getInt("main-menu-suggest-slot", 42),
                    named(material(config.getString("suggest-item", "writable_book")),
                            plugin.getMessages().component("messages.pluginSuggest", "&cYou can suggest heads here"),
                            List.of(plugin.getMessages().component("messages.pluginSuggestLore", "&7Please check the database first!"))));
        }
        if (config.getBoolean("search-enabled", true)) {
            inventory.setItem(config.getInt("main-menu-search-slot", 43),
                    named(material(config.getString("search-item", "compass")),
                            plugin.getMessages().component("messages.searchForHeads", "&cSearch for heads"),
                            List.of(plugin.getMessages().component("messages.clickToSearch", "&a&n&lClick here&b to search for heads"))));
        }
        if (config.getBoolean("command-enabled", false)) {
            inventory.setItem(config.getInt("main-menu-command-slot", 49),
                    named(material(config.getString("command-item", "barrier")),
                            plugin.getMessages().component("messages.customCommandItemName", "&cBack to main menu"), List.of()));
        }
        if (config.getBoolean("featured-tags-enabled", true)) {
            renderFeaturedTags(inventory, config);
        }
    }

    private ItemStack categoryIcon(String key, HeadIndex index, PluginConfig config) {
        Component name = plugin.getMessages().component("category." + key, key);
        ItemStack item;
        if (Category.fromKey(key).isDataCategory()) {
            Optional<Head> icon = MenuModel.iconHead(index, key, config.categoryIconId(key));
            // The icon head only supplies the texture; its own display name
            // (set by HeadFactory) must be replaced by the category name.
            item = icon.map(h -> plugin.getHeadFactory().create(h, player))
                    .orElseGet(() -> new ItemStack(Material.PLAYER_HEAD));
        } else {
            item = new ItemStack(Material.PLAYER_HEAD);
        }
        var meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(plugin.getMessages().component("messages.categoryColor", "&c&l").append(name));
            meta.lore(List.of(plugin.getMessages().component("messages.categoryLoreColor", "&e")
                    .append(Component.text(index.byCategory(key).size() + " heads"))));
            item.setItemMeta(meta);
        }
        return item;
    }

    private void renderFeaturedTags(Inventory inventory, PluginConfig config) {
        List<Integer> slots = config.featuredTagSlots();
        List<FeaturedTags.FeaturedTag> active = new ArrayList<>();
        for (String spec : config.getStringList("featured-tags")) {
            FeaturedTags.FeaturedTag tag = FeaturedTags.parse(spec);
            if (tag.isActive(LocalDate.now())) {
                active.add(tag);
            }
        }
        for (int i = 0; i < active.size() && i < slots.size(); i++) {
            FeaturedTags.FeaturedTag tag = active.get(i);
            HeadIndex index = plugin.getHeadIndex();
            Optional<Head> icon = tag.ids().stream()
                    .map(index::byId).filter(Optional::isPresent).map(Optional::get).findFirst();
            ItemStack item = icon.map(h -> plugin.getHeadFactory().create(h, player))
                    .orElseGet(() -> new ItemStack(Material.PLAYER_HEAD));
            var meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(plugin.getMessages().component(tag.title(), tag.title()));
                item.setItemMeta(meta);
            }
            inventory.setItem(slots.get(i), item);
        }
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int slot = event.getSlot();
        PluginConfig config = plugin.getHeadConfig();
        if (slot == config.getInt("main-menu-search-slot", 43)) {
            plugin.markPendingChatSearch(player.getUniqueId());
            player.closeInventory();
            player.sendMessage(plugin.getMessages().component("messages.chatSearch", "&bType in your search input"));
            return;
        }
        List<Integer> slots = config.categorySlots();
        for (int i = 0; i < CATEGORY_ORDER.size() && i < slots.size(); i++) {
            if (slots.get(i) == slot) {
                String key = CATEGORY_ORDER.get(i);
                if (hasCategoryPermission(key) || key.startsWith("custom")) {
                    new CategoryMenu(plugin, player, key).open();
                } else {
                    player.sendMessage(plugin.getMessages().component("messages.noPermission", "&cYou are not allowed to do that!"));
                }
                return;
            }
        }
        // Featured tag slots open a search for that slot's own tag term.
        // (Must mirror renderFeaturedTags: active[i] -> featured slot i.)
        List<Integer> featured = config.featuredTagSlots();
        int featuredIndex = featured.indexOf(slot);
        if (featuredIndex >= 0) {
            List<FeaturedTags.FeaturedTag> active = new ArrayList<>();
            for (String spec : config.getStringList("featured-tags")) {
                FeaturedTags.FeaturedTag tag = FeaturedTags.parse(spec);
                if (tag.isActive(LocalDate.now())) {
                    active.add(tag);
                }
            }
            if (featuredIndex < active.size()) {
                new SearchMenu(plugin, player, active.get(featuredIndex).search()).open();
            }
        }
    }

    @Override
    protected void onHeadClick(int slot) {
        // MainMenu overrides handleClick entirely.
    }
}
