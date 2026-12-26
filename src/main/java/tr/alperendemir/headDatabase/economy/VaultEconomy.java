package tr.alperendemir.headDatabase.economy;

import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;

/** Vault economy via reflection (VaultAPI is not on Maven Central). */
public class VaultEconomy implements Economy {

    private final Object economy;
    private final Method hasMethod;
    private final Method withdrawMethod;
    private final String symbol;

    public VaultEconomy(org.bukkit.plugin.PluginManager plugins) throws ReflectiveOperationException {
        RegisteredServiceProvider<?> provider = org.bukkit.Bukkit.getServicesManager()
                .getRegistration(Class.forName("net.milkbowl.vault.economy.Economy"));
        if (provider == null) {
            throw new IllegalStateException("Vault Economy service not registered");
        }
        economy = provider.getProvider();
        hasMethod = economy.getClass().getMethod("has", Player.class, double.class);
        withdrawMethod = economy.getClass().getMethod("withdrawPlayer", Player.class, double.class);
        symbol = (String) economy.getClass().getMethod("currencyNamePlural").invoke(economy);
    }

    @Override
    public boolean has(Player player, int amount) {
        try {
            return (boolean) hasMethod.invoke(economy, player, (double) amount);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    @Override
    public boolean charge(Player player, int amount) {
        try {
            Object response = withdrawMethod.invoke(economy, player, (double) amount);
            return (boolean) response.getClass().getMethod("transactionSuccess").invoke(response);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    @Override
    public String currencySymbol() {
        return symbol;
    }
}
