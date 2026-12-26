package tr.alperendemir.headDatabase.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import tr.alperendemir.headDatabase.HeadDatabase;
import tr.alperendemir.headDatabase.config.CustomCategoryParser;
import tr.alperendemir.headDatabase.config.CustomHead;
import tr.alperendemir.headDatabase.config.PluginConfig;
import tr.alperendemir.headDatabase.model.Category;
import tr.alperendemir.headDatabase.model.Head;

import java.util.ArrayList;
import java.util.List;

/** Paginated heads of one category: 45 per page, nav on the bottom row. */
public class CategoryMenu extends HeadMenu {

    public CategoryMenu(HeadDatabase plugin, Player player, String categoryKey) {
        super(plugin, player, Type.CATEGORY);
        this.categoryKey = categoryKey;
        loadItems();
    }

    private void loadItems() {
        PluginConfig config = plugin.getHeadConfig();
        Category category = Category.fromKey(categoryKey);
        if (category == Category.ONLINE_PLAYERS) {
            onlinePlayers = new ArrayList<>(Bukkit.getOnlinePlayers().stream()
                    .filter(p -> !p.hasPermission("headdb.online.hide") || p.equals(player))
                    .toList());
        } else if (category != null && category.key().startsWith("custom")) {
            customItems = CustomCategoryParser.parse(config.customSection(categoryKey),
                    config.priceFor(categoryKey));
        } else {
            items = plugin.getHeadIndex().byCategory(categoryKey).stream()
                    .filter(h -> !config.isDisabledHead("ID:" + h.id(), h))
                    .filter(h -> !config.getStringList("disabled-heads").stream()
                            .anyMatch(spec -> tr.alperendemir.headDatabase.config.DisabledHeads.matches(spec, h)))
                    .toList();
        }
    }

    @Override
    public Component title() {
        return plugin.getMessages().component("category." + categoryKey, categoryKey);
    }

    @Override
    public void render(Inventory inventory) {
        PluginConfig config = plugin.getHeadConfig();
        if (categoryKey.equals("online_players")) {
            int pageCount = MenuModel.pageCount(onlinePlayers.size());
            List<Player> pageItems = MenuModel.pageItems(onlinePlayers, this.page);
            for (int i = 0; i < pageItems.size(); i++) {
                inventory.setItem(MenuModel.slotFor(i), plugin.getHeadFactory().createPlayerHead(pageItems.get(i).getName()));
            }
            navRow(inventory, pageCount);
            return;
        }
        if (!customItems.isEmpty() || categoryKey.startsWith("custom")) {
            int pageCount = MenuModel.pageCount(customItems.size());
            List<CustomHead> pageItems = MenuModel.pageItems(customItems, this.page);
            for (int i = 0; i < pageItems.size(); i++) {
                inventory.setItem(MenuModel.slotFor(i), plugin.getHeadFactory().createCustom(pageItems.get(i)));
            }
            navRow(inventory, pageCount);
            return;
        }
        int pageCount = MenuModel.pageCount(items.size());
        List<Head> pageItems = MenuModel.pageItems(items, this.page);
        for (int i = 0; i < pageItems.size(); i++) {
            inventory.setItem(MenuModel.slotFor(i), plugin.getHeadFactory().create(pageItems.get(i), player));
        }
        navRow(inventory, pageCount);
    }

    @Override
    protected void onHeadClick(int slot) {
        if (slot >= MenuModel.PAGE_SIZE) {
            return;
        }
        if (categoryKey.equals("online_players")) {
            List<Player> pageItems = MenuModel.pageItems(onlinePlayers, this.page);
            if (slot < pageItems.size()) {
                giveHead(new Head(0, "player", "online_players", pageItems.get(slot).getName(),
                        pageItems.get(slot).getUniqueId().toString(), null, pageItems.get(slot).getName(), List.of()), 1);
            }
            return;
        }
        if (!customItems.isEmpty() || categoryKey.startsWith("custom")) {
            List<CustomHead> pageItems = MenuModel.pageItems(customItems, this.page);
            if (slot < pageItems.size()) {
                giveCustom(pageItems.get(slot), categoryKey);
            }
            return;
        }
        List<Head> pageItems = MenuModel.pageItems(items, this.page);
        if (slot < pageItems.size()) {
            giveHead(pageItems.get(slot), 1);
        }
    }
}
