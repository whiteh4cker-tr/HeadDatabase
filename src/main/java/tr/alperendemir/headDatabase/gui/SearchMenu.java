package tr.alperendemir.headDatabase.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import tr.alperendemir.headDatabase.HeadDatabase;
import tr.alperendemir.headDatabase.model.Head;

import java.util.List;

/** Paginated search results (name + tags), same 45-per-page layout as categories. */
public class SearchMenu extends HeadMenu {

    public SearchMenu(HeadDatabase plugin, Player player, String query) {
        super(plugin, player, Type.SEARCH);
        this.searchQuery = query;
        this.items = plugin.getHeadIndex().search(query);
    }

    @Override
    public Component title() {
        return plugin.getMessages().component("messages.search", "&4Head Search&8 %count% heads",
                "%count%", String.valueOf(items.size()));
    }

    @Override
    public void render(Inventory inventory) {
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
        List<Head> pageItems = MenuModel.pageItems(items, this.page);
        if (slot < pageItems.size()) {
            giveHead(pageItems.get(slot), 1);
        }
    }
}
