package tr.alperendemir.headDatabase.command;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import tr.alperendemir.headDatabase.HeadDatabase;
import tr.alperendemir.headDatabase.gui.SearchMenu;

/** One-shot chat input for /hdb search when use-chat-search is enabled. */
public class ChatSearchListener implements Listener {

    private final HeadDatabase plugin;

    public ChatSearchListener(HeadDatabase plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        if (!plugin.consumePendingChatSearch(event.getPlayer().getUniqueId())) {
            return;
        }
        event.setCancelled(true);
        String query = PlainTextComponentSerializer.plainText().serialize(event.message());
        // AsyncChatEvent fires on an async thread; open the GUI on the
        // player's entity scheduler (works on Paper and Folia).
        org.bukkit.entity.Player player = event.getPlayer();
        player.getScheduler().run(plugin, scheduled -> new SearchMenu(plugin, player, query).open(), null);
    }
}
