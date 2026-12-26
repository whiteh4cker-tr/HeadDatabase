package tr.alperendemir.headDatabase.economy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FreeEconomyTest {

    @Test
    void defaultSymbolIsDollar() {
        assertEquals("$", new FreeEconomy().currencySymbol());
    }

    @Test
    void configuredSymbolIsUsedAndBlankFallsBack() {
        assertEquals("Coins", new FreeEconomy("Coins").currencySymbol());
        assertEquals("$", new FreeEconomy("  ").currencySymbol());
        assertEquals("$", new FreeEconomy(null).currencySymbol());
    }

    @Test
    void alwaysHasAndCharges() {
        FreeEconomy economy = new FreeEconomy();
        assertTrue(economy.has(null, 1_000_000));
        assertTrue(economy.charge(null, 1_000_000));
    }
}
