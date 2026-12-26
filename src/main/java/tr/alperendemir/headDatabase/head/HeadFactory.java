package tr.alperendemir.headDatabase.head;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import tr.alperendemir.headDatabase.config.CustomHead;
import tr.alperendemir.headDatabase.config.Messages;
import tr.alperendemir.headDatabase.config.PluginConfig;
import tr.alperendemir.headDatabase.model.Head;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Builds PLAYER_HEAD ItemStacks via the Paper ResolvableProfile data component. */
public class HeadFactory {

    private static final Map<String, Material> VANILLA_HEADS = Map.of(
            "creeper", Material.CREEPER_HEAD,
            "skeleton", Material.SKELETON_SKULL,
            "wither_skeleton", Material.WITHER_SKELETON_SKULL,
            "zombie", Material.ZOMBIE_HEAD,
            "ender_dragon", Material.DRAGON_HEAD,
            "player", Material.PLAYER_HEAD,
            "steve", Material.PLAYER_HEAD
    );

    private final PluginConfig config;
    private final Messages messages;
    private final Map<Integer, String> renames;

    public HeadFactory(PluginConfig config, Messages messages) {
        this.config = config;
        this.messages = messages;
        this.renames = config.renameHeads();
    }

    public ItemStack create(Head head) {
        return create(head, null);
    }

    public ItemStack create(Head head, Player viewer) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ResolvableProfile.Builder builder = ResolvableProfile.resolvableProfile();
        if (head.value() != null) {
            builder.addProperty(new ProfileProperty("textures", head.value()));
        } else if (head.playerName() != null) {
            builder.name(head.playerName());
        } else if (head.uuid() != null) {
            try {
                builder.uuid(UUID.fromString(head.uuid()));
            } catch (IllegalArgumentException ignored) {
                // fall back to a plain head
            }
        }
        item.setData(DataComponentTypes.PROFILE, builder.build());

        String display = renames.getOrDefault(head.id(), head.name());
        List<Component> lore = new ArrayList<>();
        if (config.getBoolean("keep-category", false)) {
            lore.add(messages.component("category." + head.category(), head.category()));
        }
        if (viewer != null && viewer.hasPermission("headdb.admin.showid")) {
            lore.add(messages.component("messages.loreColor", "&8").append(Component.text("ID: " + head.id())));
        }
        applyMeta(item, display, lore);
        return item;
    }

    public ItemStack createPlayerHead(String name) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        item.setData(DataComponentTypes.PROFILE, ResolvableProfile.resolvableProfile().name(name).build());
        applyMeta(item, name, List.of());
        return item;
    }

    public ItemStack createCustom(CustomHead custom) {
        ItemStack item;
        switch (custom.kind()) {
            case BASE64 -> {
                item = new ItemStack(Material.PLAYER_HEAD);
                item.setData(DataComponentTypes.PROFILE,
                        ResolvableProfile.resolvableProfile()
                                .addProperty(new ProfileProperty("textures", custom.ref())).build());
            }
            case UUID -> {
                item = new ItemStack(Material.PLAYER_HEAD);
                try {
                    item.setData(DataComponentTypes.PROFILE,
                            ResolvableProfile.resolvableProfile().uuid(UUID.fromString(custom.ref())).build());
                } catch (IllegalArgumentException ignored) {
                    // keep plain head
                }
            }
            case PERSONAL -> {
                item = new ItemStack(Material.PLAYER_HEAD);
                item.setData(DataComponentTypes.PROFILE, ResolvableProfile.resolvableProfile().build());
            }
            case VANILLA -> {
                Material material = VANILLA_HEADS.getOrDefault(custom.ref().toLowerCase(), Material.PLAYER_HEAD);
                item = new ItemStack(material);
                if (custom.ref().equalsIgnoreCase("steve")) {
                    item.setData(DataComponentTypes.PROFILE, ResolvableProfile.resolvableProfile().name("Steve").build());
                }
            }
            case ID -> {
                item = new ItemStack(Material.PLAYER_HEAD);
                try {
                    int id = Integer.parseInt(custom.ref());
                    item.setData(DataComponentTypes.PROFILE,
                            ResolvableProfile.resolvableProfile().uuid(new UUID(0L, id)).build());
                } catch (NumberFormatException ignored) {
                    // keep plain head
                }
            }
            default -> item = new ItemStack(Material.PLAYER_HEAD);
        }
        applyMeta(item, custom.displayName(), List.of());
        return item;
    }

    private void applyMeta(ItemStack item, String displayName, List<Component> lore) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(messages.component("messages.headItemColor", "&9").append(Component.text(displayName)));
            if (!lore.isEmpty()) {
                meta.lore(lore);
            }
            item.setItemMeta(meta);
        }
    }

    public NamespacedKey key(String name) {
        return new NamespacedKey("headdatabase", name);
    }
}
