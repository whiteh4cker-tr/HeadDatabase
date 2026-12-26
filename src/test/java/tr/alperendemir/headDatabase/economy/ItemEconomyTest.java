package tr.alperendemir.headDatabase.economy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemEconomyTest {

    private static ItemEconomy.ItemRule rule(String material, String name, boolean noNamed, String lore, int cmd) {
        return new ItemEconomy.ItemRule(material, name, noNamed, lore, cmd);
    }

    @Test
    void matchesMaterialAndName() {
        ItemEconomy.ItemRule r = rule("GOLD_INGOT", "Coin", false, "", -1);
        assertTrue(r.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", "Coin", "", -1)));
        assertFalse(r.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", "Other", "", -1)));
        assertFalse(r.matches(new ItemEconomy.ItemDescriptor("DIAMOND", "Coin", "", -1)));
    }

    @Test
    void emptyNameIgnoresNameAndLoreFirstLineOnly() {
        ItemEconomy.ItemRule r = rule("GOLD_INGOT", "", false, "Shiny", -1);
        assertTrue(r.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", "Anything", "Shiny", -1)));
        assertFalse(r.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", "Anything", "Dull", -1)));
        assertFalse(r.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", "Anything", "", -1)));
    }

    @Test
    void noNamedItemsSkipsNameCheck() {
        ItemEconomy.ItemRule r = rule("GOLD_INGOT", "Coin", true, "", -1);
        assertTrue(r.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", null, "", -1)));
    }

    @Test
    void customModelDataMinusOneIgnores() {
        ItemEconomy.ItemRule r = rule("GOLD_INGOT", "", false, "", -1);
        assertTrue(r.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", null, "", 42)));
        ItemEconomy.ItemRule strict = rule("GOLD_INGOT", "", false, "", 42);
        assertTrue(strict.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", null, "", 42)));
        assertFalse(strict.matches(new ItemEconomy.ItemDescriptor("GOLD_INGOT", null, "", 43)));
    }
}
