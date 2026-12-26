package tr.alperendemir.headDatabase.gui;

import tr.alperendemir.headDatabase.database.HeadIndex;
import tr.alperendemir.headDatabase.model.Head;

import java.util.List;
import java.util.Optional;

/** Pure pagination / icon logic for the head menus (45 heads per page). */
public final class MenuModel {

    public static final int PAGE_SIZE = 45;

    private MenuModel() {
    }

    public static int pageCount(int total) {
        return total == 0 ? 1 : (total + PAGE_SIZE - 1) / PAGE_SIZE;
    }

    public static <T> List<T> pageItems(List<T> items, int page) {
        int from = page * PAGE_SIZE;
        if (from >= items.size()) {
            return List.of();
        }
        return List.copyOf(items.subList(from, Math.min(from + PAGE_SIZE, items.size())));
    }

    /** Slot in the 54-slot inventory for the nth head on its page (slots 0..44). */
    public static int slotFor(int indexInPage) {
        return Math.floorMod(indexInPage, PAGE_SIZE);
    }

    public static boolean hasPrevious(int page) {
        return page > 0;
    }

    public static boolean hasNext(int page, int pageCount) {
        return page + 1 < pageCount;
    }

    /** Configured icon head, falling back to the first head of the category. */
    public static Optional<Head> iconHead(HeadIndex index, String categoryKey, int iconId) {
        if (iconId > 0) {
            Optional<Head> configured = index.byId(iconId);
            if (configured.isPresent() && configured.get().category().equals(categoryKey)) {
                return configured;
            }
        }
        List<Head> heads = index.byCategory(categoryKey);
        return heads.isEmpty() ? Optional.empty() : Optional.of(heads.get(0));
    }
}
