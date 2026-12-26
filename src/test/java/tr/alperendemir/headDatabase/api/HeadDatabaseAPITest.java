package tr.alperendemir.headDatabase.api;

import org.junit.jupiter.api.Test;
import tr.alperendemir.headDatabase.database.HeadIndex;
import tr.alperendemir.headDatabase.model.Head;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HeadDatabaseAPITest {

    private HeadDatabaseAPI api() {
        HeadIndex index = new HeadIndex(List.of(
                new Head(1, "custom", "blocks", "Apple", "uuid-1", "eyJh", null, List.of("Fruit")),
                new Head(2, "custom", "animals", "Cow", "uuid-2", "eyJk", null, List.of("Animal"))));
        return new HeadDatabaseAPI(index, null);
    }

    @Test
    void getHeadByIdAndCount() {
        HeadDatabaseAPI api = api();
        assertEquals("Apple", api.getHeadById(1).orElseThrow().name());
        assertTrue(api.getHeadById(99).isEmpty());
        assertEquals(2, api.getHeadCount());
    }

    @Test
    void categoryAndSearchDelegateToIndex() {
        HeadDatabaseAPI api = api();
        assertEquals(List.of(1), api.getHeadsByCategory("blocks").stream().map(Head::id).toList());
        assertTrue(api.getHeadsByCategory("plants").isEmpty());
        assertEquals(List.of(2), api.searchHeads("animal").stream().map(Head::id).toList());
    }
}
