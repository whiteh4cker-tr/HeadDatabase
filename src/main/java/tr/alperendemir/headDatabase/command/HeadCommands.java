package tr.alperendemir.headDatabase.command;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import tr.alperendemir.headDatabase.HeadDatabase;
import tr.alperendemir.headDatabase.gui.CategoryMenu;
import tr.alperendemir.headDatabase.gui.MainMenu;
import tr.alperendemir.headDatabase.gui.SearchMenu;
import tr.alperendemir.headDatabase.model.Category;
import tr.alperendemir.headDatabase.model.Head;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/** Brigadier trees for /headdb|/hdb|/heads and /playerhead|/phead|/playerh. */
public class HeadCommands {

    private final HeadDatabase plugin;
    private final Random random = new Random();

    public HeadCommands(HeadDatabase plugin) {
        this.plugin = plugin;
    }

    /**
     * Run a task touching a player's inventory/GUI on that player's entity
     * scheduler (Folia: follows the player across regions; Paper: main thread).
     */
    private void runOnPlayer(Player player, Runnable task) {
        player.getScheduler().run(plugin, scheduled -> task.run(), null);
    }

    public void register(Commands commands) {
        LiteralCommandNode<CommandSourceStack> headdb = Commands.literal("headdb")
                .requires(src -> src.getSender().hasPermission("headdb.open"))
                .executes(ctx -> openMain(ctx.getSource()))
                .then(Commands.literal("info").executes(this::info))
                .then(Commands.literal("i").executes(this::info))
                .then(Commands.literal("search")
                        .executes(ctx -> search(ctx.getSource(), null))
                        .then(Commands.argument("input", StringArgumentType.word())
                                .executes(ctx -> search(ctx.getSource(), ctx.getArgument("input", String.class)))))
                .then(Commands.literal("s")
                        .executes(ctx -> search(ctx.getSource(), null))
                        .then(Commands.argument("input", StringArgumentType.word())
                                .executes(ctx -> search(ctx.getSource(), ctx.getArgument("input", String.class)))))
                .then(Commands.literal("reload").requires(src -> src.getSender().hasPermission("headdb.admin"))
                        .executes(ctx -> { plugin.reloadAll(); ctx.getSource().getSender().sendMessage("HeadDatabase reloaded."); return 1; }))
                .then(Commands.literal("r").requires(src -> src.getSender().hasPermission("headdb.admin"))
                        .executes(ctx -> { plugin.reloadAll(); ctx.getSource().getSender().sendMessage("HeadDatabase reloaded."); return 1; }))
                .then(Commands.literal("random").requires(src -> src.getSender().hasPermission("headdb.admin"))
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .then(Commands.argument("category", StringArgumentType.word())
                                        .suggests((ctx, builder) -> {
                                            for (Category c : Category.values()) builder.suggest(c.key());
                                            return builder.buildFuture();
                                        })
                                        .executes(this::randomHead))))
                .then(Commands.literal("open").requires(src -> src.getSender().hasPermission("headdb.admin"))
                        .then(Commands.argument("target", StringArgumentType.word())
                                .executes(ctx -> openTarget(ctx.getSource(), ctx.getSource().getSender(), ctx.getArgument("target", String.class))))
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .then(Commands.argument("target", StringArgumentType.word())
                                        .executes(ctx -> openTarget(ctx.getSource(),
                                                (Player) ctx.getArgument("player", org.bukkit.entity.Entity.class),
                                                ctx.getArgument("target", String.class))))))
                .then(Commands.literal("give").requires(src -> src.getSender().hasPermission("headdb.admin"))
                        .then(Commands.argument("id", IntegerArgumentType.integer(1))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(ctx -> give(ctx.getSource(), ctx.getArgument("id", Integer.class),
                                                ctx.getArgument("amount", Integer.class), ctx.getSource().getSender()))
                                        .then(Commands.argument("player", ArgumentTypes.player())
                                                .executes(ctx -> give(ctx.getSource(), ctx.getArgument("id", Integer.class),
                                                        ctx.getArgument("amount", Integer.class),
                                                        (Player) ctx.getArgument("player", org.bukkit.entity.Entity.class))))))
                        .executes(ctx -> give(ctx.getSource(), ctx.getArgument("id", Integer.class), 1, ctx.getSource().getSender())))
                .then(Commands.literal("g").requires(src -> src.getSender().hasPermission("headdb.admin"))
                        .then(Commands.argument("id", IntegerArgumentType.integer(1))
                                .executes(ctx -> give(ctx.getSource(), ctx.getArgument("id", Integer.class), 1, ctx.getSource().getSender()))))
                .then(Commands.literal("base64").requires(src -> src.getSender().hasPermission("headdb.admin"))
                        .executes(this::base64))
                .build();
        commands.register(headdb, "Head Database main menu", List.of("hdb", "heads"));

        LiteralCommandNode<CommandSourceStack> playerhead = Commands.literal("playerhead")
                .requires(src -> src.getSender().hasPermission("headdb.phead"))
                .then(Commands.argument("name", StringArgumentType.word())
                        .executes(this::givePlayerHead))
                .build();
        commands.register(playerhead, "Give a player's head", List.of("phead", "playerh"));
    }

    private int openMain(CommandSourceStack source) {
        if (source.getSender() instanceof Player player) {
            if (!plugin.isDatabaseReady()) {
                player.sendMessage(plugin.getMessages().component("messages.databaseStillLoading", "&cDatabase is still loading, try again in a second!"));
                return 0;
            }
            runOnPlayer(player, () -> new MainMenu(plugin, player).open());
            return 1;
        }
        source.getSender().sendMessage("Only players can open the head database.");
        return 0;
    }

    private int info(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        sender.sendMessage(plugin.getMessages().component("messages.database", "&4HeadDB&8 %count% heads",
                "%count%", String.valueOf(plugin.getHeadIndex().size())));
        return 1;
    }

    private int search(CommandSourceStack source, String input) {
        if (!(source.getSender() instanceof Player player)) {
            return 0;
        }
        if (input == null) {
            if (plugin.getHeadConfig().getBoolean("use-chat-search", false)) {
                plugin.markPendingChatSearch(player.getUniqueId());
                player.sendMessage(plugin.getMessages().component("messages.chatSearch", "&bType in your search input"));
            } else {
                player.sendMessage(plugin.getMessages().component("messages.searchCommand", "&7/hdb search [input]"));
            }
            return 1;
        }
        runOnPlayer(player, () -> new SearchMenu(plugin, player, input).open());
        return 1;
    }

    private int randomHead(CommandContext<CommandSourceStack> ctx) {
        Player target = (Player) ctx.getArgument("player", org.bukkit.entity.Entity.class);
        String category = ctx.getArgument("category", String.class);
        List<Head> heads = plugin.getHeadIndex().byCategory(category);
        if (heads.isEmpty()) {
            ctx.getSource().getSender().sendMessage("No heads in category " + category);
            return 0;
        }
        Head head = heads.get(random.nextInt(heads.size()));
        runOnPlayer(target, () -> target.getInventory().addItem(plugin.getHeadFactory().create(head, target)));
        return 1;
    }

    private int openTarget(CommandSourceStack source, CommandSender targetSender, String targetKey) {
        if (!(targetSender instanceof Player target)) {
            return 0;
        }
        Category category = Category.fromKey(targetKey);
        runOnPlayer(target, () -> {
            if (category != null) {
                new CategoryMenu(plugin, target, category.key()).open();
            } else {
                new SearchMenu(plugin, target, targetKey).open();
            }
        });
        return 1;
    }

    private int give(CommandSourceStack source, int id, int amount, CommandSender targetSender) {
        if (!(targetSender instanceof Player target)) {
            source.getSender().sendMessage("Target must be a player.");
            return 0;
        }
        Optional<Head> head = plugin.getHeadIndex().byId(id);
        if (head.isEmpty()) {
            source.getSender().sendMessage("No head with ID " + id);
            return 0;
        }
        runOnPlayer(target, () -> {
            for (int i = 0; i < amount; i++) {
                target.getInventory().addItem(plugin.getHeadFactory().create(head.get(), target));
            }
        });
        return 1;
    }

    private int base64(CommandContext<CommandSourceStack> ctx) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            return 0;
        }
        int[] result = {0};
        runOnPlayer(player, () -> {
            ItemStack held = player.getInventory().getItemInMainHand();
            if (held.getType() != Material.PLAYER_HEAD || !(held.getItemMeta() instanceof SkullMeta meta)) {
                player.sendMessage("Hold a player head first.");
                return;
            }
            com.destroystokyo.paper.profile.PlayerProfile profile = meta.getPlayerProfile();
            if (profile == null) {
                player.sendMessage("That head has no profile.");
                return;
            }
            for (ProfileProperty property : profile.getProperties()) {
                if (property.getName().equals("textures")) {
                    player.sendMessage(property.getValue());
                    result[0] = 1;
                    return;
                }
            }
            player.sendMessage("That head has no textures property.");
        });
        return result[0];
    }

    private int givePlayerHead(CommandContext<CommandSourceStack> ctx) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            return 0;
        }
        String name = ctx.getArgument("name", String.class);
        int price = plugin.getHeadConfig().getBoolean("Economy-Enabled", false)
                ? plugin.getHeadConfig().getInt("phead-price", 100) : 0;
        if (price > 0 && !plugin.getEconomy().has(player, price)) {
            player.sendMessage(plugin.getMessages().component("messages.notEnoughMoney", "&cYou don't have enough money to do this!"));
            return 0;
        }
        if (price > 0 && !plugin.getEconomy().charge(player, price)) {
            player.sendMessage(plugin.getMessages().component("messages.notEnoughMoney", "&cYou don't have enough money to do this!"));
            return 0;
        }
        runOnPlayer(player, () -> player.getInventory().addItem(plugin.getHeadFactory().createPlayerHead(name)));
        return 1;
    }
}
