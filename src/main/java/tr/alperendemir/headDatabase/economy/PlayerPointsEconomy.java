package tr.alperendemir.headDatabase.economy;

import org.bukkit.entity.Player;

import java.lang.reflect.Method;

/** PlayerPoints economy via reflection (not on Maven Central). */
public class PlayerPointsEconomy implements Economy {

    private final Object api;
    private final Method lookMethod;
    private final Method takeMethod;

    public PlayerPointsEconomy() throws ReflectiveOperationException {
        Class<?> apiClass = Class.forName("me.clip.playerpoints.PlayerPoints");
        api = apiClass.getMethod("getInstance").invoke(null)
                .getClass().getMethod("getAPI").invoke(apiClass.getMethod("getInstance").invoke(null));
        lookMethod = api.getClass().getMethod("look", java.util.UUID.class);
        takeMethod = api.getClass().getMethod("take", java.util.UUID.class, int.class);
    }

    @Override
    public boolean has(Player player, int amount) {
        try {
            return ((Number) lookMethod.invoke(api, player.getUniqueId())).intValue() >= amount;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    @Override
    public boolean charge(Player player, int amount) {
        try {
            return (boolean) takeMethod.invoke(api, player.getUniqueId(), amount);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    @Override
    public String currencySymbol() {
        return "PP";
    }
}
