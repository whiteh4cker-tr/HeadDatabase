package tr.alperendemir.headDatabase.model;

/** The 10 data categories of the original Head Database, plus its dynamic ones. */
public enum Category {
    ALPHABET("alphabet"),
    ANIMALS("animals"),
    BLOCKS("blocks"),
    DECORATION("decoration"),
    FOOD_DRINKS("food_drinks"),
    HUMANS("humans"),
    HUMANOID("humanoid"),
    MISCELLANEOUS("miscellaneous"),
    MONSTERS("monsters"),
    PLANTS("plants"),
    ONLINE_PLAYERS("online_players"),
    CUSTOM("custom"),
    CUSTOM2("custom2"),
    CUSTOM3("custom3"),
    CUSTOM4("custom4"),
    CUSTOM5("custom5");

    private final String key;

    Category(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    /** API v1 category name -> plugin category. {@code helmets} is v2-only: no match. */
    public static Category fromApi(String apiName) {
        if (apiName == null) {
            return null;
        }
        return switch (apiName) {
            case "alphabet" -> ALPHABET;
            case "animals" -> ANIMALS;
            case "blocks" -> BLOCKS;
            case "decoration" -> DECORATION;
            case "food-drinks" -> FOOD_DRINKS;
            case "humans" -> HUMANS;
            case "humanoid" -> HUMANOID;
            case "miscellaneous" -> MISCELLANEOUS;
            case "monsters" -> MONSTERS;
            case "plants" -> PLANTS;
            default -> null;
        };
    }

    public static Category fromKey(String key) {
        if (key == null) {
            return null;
        }
        for (Category c : values()) {
            if (c.key.equalsIgnoreCase(key)) {
                return c;
            }
        }
        return null;
    }

    public boolean isDataCategory() {
        return ordinal() < ONLINE_PLAYERS.ordinal();
    }
}
