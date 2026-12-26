package tr.alperendemir.headDatabase.api;

import org.bukkit.inventory.ItemStack;
import tr.alperendemir.headDatabase.database.HeadIndex;
import tr.alperendemir.headDatabase.head.HeadFactory;
import tr.alperendemir.headDatabase.model.Head;

import java.util.List;
import java.util.Optional;

/** Public API for other plugins (single-jar, no separate artifact in v1). */
public class HeadDatabaseAPI {

    private final HeadIndex index;
    private final HeadFactory factory;

    public HeadDatabaseAPI(HeadIndex index, HeadFactory factory) {
        this.index = index;
        this.factory = factory;
    }

    public Optional<Head> getHeadById(int id) {
        return index.byId(id);
    }

    public List<Head> getHeadsByCategory(String category) {
        return index.byCategory(category);
    }

    public List<Head> searchHeads(String query) {
        return index.search(query);
    }

    public ItemStack createHeadItemStack(Head head) {
        return factory.create(head);
    }

    public int getHeadCount() {
        return index.size();
    }
}
