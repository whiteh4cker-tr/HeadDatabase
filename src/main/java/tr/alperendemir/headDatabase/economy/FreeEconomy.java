package tr.alperendemir.headDatabase.economy;

import org.bukkit.entity.Player;

/** Used when Economy-Enabled is false or no economy plugin is present. */
public class FreeEconomy implements Economy {

    @Override
    public boolean has(Player player, int amount) {
        return true;
    }

    @Override
    public boolean charge(Player player, int amount) {
        return true;
    }

    @Override
    public String currencySymbol() {
        return "$";
    }
}
