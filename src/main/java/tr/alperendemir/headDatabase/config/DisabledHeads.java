package tr.alperendemir.headDatabase.config;

import tr.alperendemir.headDatabase.model.Head;

/** {@code disabled-heads} entries: {@code ID:<n>}, {@code TAG:<tag>}, or exact name. */
public final class DisabledHeads {

    private DisabledHeads() {
    }

    public static boolean matches(String spec, Head head) {
        if (spec == null || spec.isBlank()) {
            return false;
        }
        if (spec.startsWith("ID:")) {
            try {
                return Integer.parseInt(spec.substring(3).trim()) == head.id();
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (spec.startsWith("TAG:")) {
            String tag = spec.substring(4).trim();
            return head.tags().stream().anyMatch(t -> t.equalsIgnoreCase(tag));
        }
        return spec.equals(head.name());
    }
}
