package tr.alperendemir.headDatabase.database;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.alperendemir.headDatabase.model.Head;

import java.io.File;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HeadStoreTest {

    @Test
    void importsSeedOnceAndLoadsAllHeads(@TempDir File dataFolder) throws Exception {
        List<Head> heads;
        try (InputStream seed = getClass().getResourceAsStream("/seed-fixture.sql");
             HeadStore store = new HeadStore(dataFolder, seed)) {
            assertNotNull(seed, "seed-fixture.sql on test classpath");
            heads = store.loadAll();
        }
        assertEquals(6, heads.size());
        assertEquals(1, heads.get(0).id());
        assertEquals("Apple", heads.get(0).name());
        assertEquals(List.of("Fruit", "Food"), heads.get(0).tags());
        assertEquals("Steve", heads.get(4).playerName());
        assertTrue(new File(dataFolder, "heads.mv.db").exists(), "H2 file created on disk");

        // Reopen without a seed: the existing DB must be reused, not re-imported.
        try (HeadStore store = new HeadStore(dataFolder, null)) {
            assertEquals(6, store.loadAll().size());
        }
    }
}
