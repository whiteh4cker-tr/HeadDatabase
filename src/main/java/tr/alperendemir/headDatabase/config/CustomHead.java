package tr.alperendemir.headDatabase.config;

/** One entry from a {@code custom}…{@code custom5} config block. */
public record CustomHead(String displayName, Kind kind, String ref, int price) {

    public enum Kind {
        BASE64, UUID, VANILLA, PERSONAL, ID
    }
}
