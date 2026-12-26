package tr.alperendemir.headDatabase.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Parses {@code custom}…{@code custom5} blocks: {@code name;[price]: value}. */
public final class CustomCategoryParser {

    private CustomCategoryParser() {
    }

    public static List<CustomHead> parse(Map<?, ?> entries, int defaultPrice) {
        List<CustomHead> result = new ArrayList<>();
        if (entries == null) {
            return result;
        }
        for (Map.Entry<?, ?> entry : entries.entrySet()) {
            if (!(entry.getKey() instanceof String key) || !(entry.getValue() instanceof String value)) {
                continue;
            }
            String name = key;
            int price = defaultPrice;
            int semi = key.indexOf(';');
            if (semi >= 0) {
                name = key.substring(0, semi).trim();
                try {
                    price = Integer.parseInt(key.substring(semi + 1).trim());
                } catch (NumberFormatException ignored) {
                    // keep default price
                }
            }
            CustomHead head = switch (value) {
                case "personal_head" -> new CustomHead(name, CustomHead.Kind.PERSONAL, value, price);
                default -> {
                    if (value.startsWith("uuid:")) {
                        yield new CustomHead(name, CustomHead.Kind.UUID, value.substring(5), price);
                    } else if (value.startsWith("vanilla:")) {
                        yield new CustomHead(name, CustomHead.Kind.VANILLA, value.substring(8), price);
                    } else if (value.startsWith("id:")) {
                        yield new CustomHead(name, CustomHead.Kind.ID, value.substring(3), price);
                    } else if (value.startsWith("eyJ")) {
                        yield new CustomHead(name, CustomHead.Kind.BASE64, value, price);
                    }
                    yield null;
                }
            };
            if (head != null) {
                result.add(head);
            }
        }
        return result;
    }
}
