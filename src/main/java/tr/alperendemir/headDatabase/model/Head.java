package tr.alperendemir.headDatabase.model;

import java.util.List;

/** One head row from the H2 seed. {@code value} is the Mojang {@code textures} base64. */
public record Head(
        int id,
        String source,      // "custom" | "player"
        String category,    // one of the 10 data categories
        String name,
        String uuid,
        String value,       // nullable for unresolved player heads
        String playerName,  // player heads only, else null
        List<String> tags) {

    public Head {
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}
