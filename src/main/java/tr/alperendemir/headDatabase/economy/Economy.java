package tr.alperendemir.headDatabase.economy;

import org.bukkit.entity.Player;

public interface Economy {
    boolean has(Player player, int amount);

    boolean charge(Player player, int amount);

    String currencySymbol();
}
