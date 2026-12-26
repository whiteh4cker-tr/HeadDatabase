package tr.alperendemir.headDatabase.database;

import tr.alperendemir.headDatabase.model.Head;

import java.util.*;

/** In-memory index over the H2 seed; built once per load/reload. */
public class HeadIndex {

    private final Map<Integer, Head> byId = new HashMap<>();
    private final Map<String, List<Head>> byCategory = new HashMap<>();
    private final List<Head> all = new ArrayList<>();
    private final Map<Integer, String> searchText = new HashMap<>();

    public HeadIndex(List<Head> heads) {
        List<Head> sorted = new ArrayList<>(heads);
        sorted.sort(Comparator.comparingInt(Head::id));
        for (Head head : sorted) {
            byId.put(head.id(), head);
            byCategory.computeIfAbsent(head.category(), k -> new ArrayList<>()).add(head);
            all.add(head);
            String text = (head.name() + " " + String.join(" ", head.tags())).toLowerCase(Locale.ROOT);
            searchText.put(head.id(), text);
        }
    }

    public Optional<Head> byId(int id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<Head> byCategory(String category) {
        return List.copyOf(byCategory.getOrDefault(category, List.of()));
    }

    public List<Head> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String needle = query.toLowerCase(Locale.ROOT);
        List<Head> result = new ArrayList<>();
        for (Head head : all) {
            if (searchText.get(head.id()).contains(needle)) {
                result.add(head);
            }
        }
        return List.copyOf(result);
    }

    public int size() {
        return all.size();
    }

    public List<Head> all() {
        return List.copyOf(all);
    }
}
