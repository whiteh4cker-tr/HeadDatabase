package tr.alperendemir.headDatabase.economy;

import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;

/**
 * Vault economy via reflection (VaultAPI is not on Maven Central).
 *
 * <p>Two Vault API facts this relies on:
 * <ul>
 *   <li>{@code net.milkbowl.vault.economy.Economy} declares {@code has} /
 *       {@code withdrawPlayer} on {@code OfflinePlayer}, not {@code Player}
 *       ({@code getMethod} matches signatures exactly, so {@code Player.class}
 *       finds nothing on any interface-conforming provider).</li>
 *   <li>Vault registers its economy service as soon as it enables, before the
 *       underlying economy plugin (e.g. Essentials) has enabled. The provider
 *       then only becomes usable once that plugin enables, so
 *       {@code currencyNamePlural()} must be resolved lazily, not in the
 *       constructor — calling it early throws / returns null.</li>
 * </ul>
 */
public class VaultEconomy implements Economy {

    private final Object economy;
    private final Class<?> economyInterface;
    private final Method hasMethod;
    private final Method withdrawMethod;
    private final Method transactionSuccessMethod;
    private final String fallbackSymbol;
    private volatile String symbol;

    public VaultEconomy(String fallbackSymbol) throws ReflectiveOperationException {
        this.fallbackSymbol = fallbackSymbol == null || fallbackSymbol.isBlank() ? "$" : fallbackSymbol;
        this.economyInterface = Class.forName("net.milkbowl.vault.economy.Economy");
        RegisteredServiceProvider<?> provider = org.bukkit.Bukkit.getServicesManager()
                .getRegistration(economyInterface);
        if (provider == null) {
            throw new IllegalStateException("Vault Economy service not registered");
        }
        this.economy = provider.getProvider();
        this.hasMethod = economyInterface.getMethod("has", org.bukkit.OfflinePlayer.class, double.class);
        this.withdrawMethod = economyInterface.getMethod("withdrawPlayer", org.bukkit.OfflinePlayer.class, double.class);
        Class<?> responseInterface = Class.forName("net.milkbowl.vault.economy.EconomyResponse");
        this.transactionSuccessMethod = responseInterface.getMethod("transactionSuccess");
    }

    @Override
    public boolean has(Player player, int amount) {
        try {
            return (boolean) hasMethod.invoke(economy, player, (double) amount);
        } catch (Exception e) {
            // Provider not ready yet / reflection failure: treat as insufficient
            // funds rather than letting an exception escape into a click handler.
            return false;
        }
    }

    @Override
    public boolean charge(Player player, int amount) {
        try {
            Object response = withdrawMethod.invoke(economy, player, (double) amount);
            if (response == null) {
                return false;
            }
            return (boolean) transactionSuccessMethod.invoke(response);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String currencySymbol() {
        String cached = symbol;
        if (cached != null) {
            return cached;
        }
        try {
            Object result = economyInterface.getMethod("currencyNamePlural").invoke(economy);
            if (result instanceof String name && !name.isBlank()) {
                symbol = name;
                return name;
            }
        } catch (Exception ignored) {
            // Economy plugin not enabled yet — use the configured fallback.
        }
        return fallbackSymbol;
    }
}
