package tr.alperendemir.headDatabase.gui;

import org.junit.jupiter.api.Test;
import tr.alperendemir.headDatabase.database.HeadIndex;
import tr.alperendemir.headDatabase.model.Head;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MenuModelTest {

    private static HeadIndex indexOf(int count) {
        return new HeadIndex(IntStream.rangeClosed(1, count)
                .mapToObj(id -> new Head(id, "custom", "blocks", "Head " + id, "uuid-" + id, "eyJh", null, List.of()))
                .toList());
    }

    @Test
    void pagesAre45WithLastPageRemainder() {
        HeadIndex index = indexOf(100);
        assertEquals(3, MenuModel.pageCount(100));
        assertEquals(45, MenuModel.pageItems(index.byCategory("blocks"), 0).size());
        assertEquals(45, MenuModel.pageItems(index.byCategory("blocks"), 1).size());
        assertEquals(10, MenuModel.pageItems(index.byCategory("blocks"), 2).size());
    }

    @Test
    void slotMapsToHeadIndexWithinPage() {
        assertEquals(0, MenuModel.slotFor(0));
        assertEquals(10, MenuModel.slotFor(10));
        assertEquals(44, MenuModel.slotFor(44));
        assertEquals(0, MenuModel.slotFor(45)); // wraps to first slot of next page
    }

    @Test
    void navStateAtFirstAndLastPage() {
        assertFalse(MenuModel.hasPrevious(0));
        assertTrue(MenuModel.hasPrevious(1));
        assertFalse(MenuModel.hasNext(2, 3));
        assertTrue(MenuModel.hasNext(1, 3));
    }

    @Test
    void iconFallsBackToFirstHeadWhenIdMissingOrZero() {
        HeadIndex index = indexOf(10);
        assertEquals(1, MenuModel.iconHead(index, "blocks", 0).orElseThrow().id());
        assertEquals(1, MenuModel.iconHead(index, "blocks", 999).orElseThrow().id());
        assertEquals(5, MenuModel.iconHead(index, "blocks", 5).orElseThrow().id());
    }

    @Test
    void iconFallsBackWhenCategoryEmpty() {
        HeadIndex index = indexOf(3);
        assertTrue(MenuModel.iconHead(index, "plants", 0).isEmpty());
    }
}
