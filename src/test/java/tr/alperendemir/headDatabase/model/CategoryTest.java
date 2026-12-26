package tr.alperendemir.headDatabase.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CategoryTest {

    @Test
    void fromApiMapsFoodDrinksHyphenToUnderscore() {
        assertEquals(Category.FOOD_DRINKS, Category.fromApi("food-drinks"));
    }

    @Test
    void fromApiMapsPlainCategories() {
        assertEquals(Category.BLOCKS, Category.fromApi("blocks"));
        assertEquals(Category.ALPHABET, Category.fromApi("alphabet"));
        assertEquals(Category.HUMANOID, Category.fromApi("humanoid"));
    }

    @Test
    void fromApiRejectsHelmetsAndUnknown() {
        assertNull(Category.fromApi("helmets"));
        assertNull(Category.fromApi("bogus"));
        assertNull(Category.fromApi(null));
    }
}
