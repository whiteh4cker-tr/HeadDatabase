package tr.alperendemir.headDatabase.command;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import tr.alperendemir.headDatabase.HeadDatabase;
import tr.alperendemir.headDatabase.model.Head;

/** Restores display name/lore on pickup when return-name-on-pickup is enabled. */
public class HeadPickupListener implements Listener {

    private final HeadDatabase plugin;

    public HeadPickupListener(HeadDatabase plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPickup(PlayerPickupItemEvent event) {
        if (!plugin.getHeadConfig().getBoolean("return-name-on-pickup", true)) {
            return;
        }
        ItemStack item = event.getItem().getItemStack();
        if (item.getType() != Material.PLAYER_HEAD || item.hasItemMeta()) {
            return;
        }
        ResolvableProfile profile = item.getData(DataComponentTypes.PROFILE);
        if (profile == null) {
            return;
        }
        for (ProfileProperty property : profile.properties()) {
            if (!property.getName().equals("textures")) {
                continue;
            }
            for (Head head : plugin.getHeadIndex().all()) {
                if (property.getValue().equals(head.value())) {
                    ItemStack restored = plugin.getHeadFactory().create(head, event.getPlayer());
                    restored.setAmount(item.getAmount());
                    event.getItem().setItemStack(restored);
                    return;
                }
            }
        }
    }
}
