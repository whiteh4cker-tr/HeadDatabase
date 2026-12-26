package tr.alperendemir.headDatabase.database;

import org.junit.jupiter.api.Test;
import tr.alperendemir.headDatabase.model.Head;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HeadIndexTest {

    private HeadIndex indexFromFixture() throws Exception {
        Path dir = Files.createTempDirectory("hdb-test");
        try (InputStream seed = getClass().getClassLoader().getResourceAsStream("seed-fixture.sql")) {
            assertNotNull(seed);
            try (HeadStore store = new HeadStore(dir.toFile(), seed)) {
                return new HeadIndex(store.loadAll());
            }
        }
    }

    @Test
    void storeImportsSeedAndLoadsAll() throws Exception {
        HeadIndex index = indexFromFixture();
        assertEquals(6, index.size());
        assertEquals("Apple", index.byId(1).orElseThrow().name());
    }

    @Test
    void byCategoryReturnsIdOrder() throws Exception {
        HeadIndex index = indexFromFixture();
        List<Head> blocks = index.byCategory("blocks");
        assertEquals(List.of(1, 2, 6), blocks.stream().map(Head::id).toList());
    }

    @Test
    void searchMatchesNameCaseInsensitively() throws Exception {
        HeadIndex index = indexFromFixture();
        assertEquals(List.of(1, 2, 3), index.search("apple").stream().map(Head::id).toList());
        assertEquals(List.of(1, 2, 3), index.search("APPLE").stream().map(Head::id).toList());
    }

    @Test
    void searchMatchesTagOnly() throws Exception {
        HeadIndex index = indexFromFixture();
        assertEquals(List.of(2), index.search("dessert").stream().map(Head::id).toList());
        assertEquals(List.of(4), index.search("mammal").stream().map(Head::id).toList());
    }

    @Test
    void unknownIdAndEmptySearch() throws Exception {
        HeadIndex index = indexFromFixture();
        assertEquals(Optional.empty(), index.byId(999));
        assertTrue(index.search("zzz-no-match").isEmpty());
        assertTrue(index.search("").isEmpty());
    }
}
