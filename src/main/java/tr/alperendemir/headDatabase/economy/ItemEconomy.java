package tr.alperendemir.headDatabase.economy;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import tr.alperendemir.headDatabase.config.PluginConfig;

import java.util.List;

/** Charges heads in a configured item (material + name / first lore line / CMD). */
public class ItemEconomy implements Economy {

    private final ItemRule rule;

    public ItemEconomy(PluginConfig config) {
        this.rule = new ItemRule(
                config.getString("Economy-Item", "gold_ingot"),
                config.getString("Economy-ItemName", ""),
                config.getBoolean("Economy-NoNamedItems", false),
                config.getString("Economy-ItemLore", ""),
                config.getInt("Economy-CustomModelData", -1));
    }

    @Override
    public boolean has(Player player, int amount) {
        return countMatching(player.getInventory()) >= amount;
    }

    @Override
    public boolean charge(Player player, int amount) {
        if (!has(player, amount)) {
            return false;
        }
        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getStorageContents();
        int remaining = amount;
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack stack = contents[i];
            if (stack == null || !rule.matches(describe(stack))) {
                continue;
            }
            int take = Math.min(remaining, stack.getAmount());
            remaining -= take;
            if (stack.getAmount() - take <= 0) {
                // Clear the slot: a 0-amount stack left in the array would
                // still occupy the slot (getStorageContents returns a copy).
                inventory.setItem(i, null);
            } else {
                stack.setAmount(stack.getAmount() - take);
            }
        }
        player.updateInventory();
        return true; // has() above guarantees `amount` matching items existed
    }

    @Override
    public String currencySymbol() {
        return "";
    }

    private int countMatching(PlayerInventory inventory) {
        int count = 0;
        for (ItemStack stack : inventory.getStorageContents()) {
            if (stack != null && rule.matches(describe(stack))) {
                count += stack.getAmount();
            }
        }
        return count;
    }

    static ItemDescriptor describe(ItemStack stack) {
        ItemMeta meta = stack.getItemMeta();
        String name = null;
        String firstLore = "";
        int cmd = -1;
        if (meta != null) {
            if (meta.hasDisplayName()) {
                name = PlainTextComponentSerializer.plainText().serialize(meta.displayName());
            }
            List<net.kyori.adventure.text.Component> lore = meta.lore();
            if (lore != null && !lore.isEmpty()) {
                firstLore = PlainTextComponentSerializer.plainText().serialize(lore.get(0));
            }
            // getCustomModelData() throws IllegalStateException when unset (Paper 26.x).
            cmd = meta.hasCustomModelData() ? meta.getCustomModelData() : -1;
        }
        return new ItemDescriptor(stack.getType().name(), name, firstLore, cmd);
    }

    public record ItemDescriptor(String material, String displayName, String firstLore, int customModelData) {
    }

    public record ItemRule(String material, String name, boolean noNamedItems, String lore, int customModelData) {

        public boolean matches(ItemDescriptor item) {
            if (!material.equalsIgnoreCase(item.material())) {
                return false;
            }
            if (customModelData >= 0 && customModelData != item.customModelData()) {
                return false;
            }
            if (name != null && !name.isBlank() && !noNamedItems) {
                if (item.displayName() == null || !name.equalsIgnoreCase(item.displayName())) {
                    return false;
                }
            }
            if (lore != null && !lore.isBlank()) {
                if (!lore.equalsIgnoreCase(item.firstLore())) {
                    return false;
                }
            }
            return true;
        }
    }
}
