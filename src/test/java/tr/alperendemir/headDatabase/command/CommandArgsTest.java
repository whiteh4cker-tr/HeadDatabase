package tr.alperendemir.headDatabase.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandArgsTest {

    @Test
    void giveDefaultsAmountAndSelf() {
        CommandArgs.GiveArgs args = CommandArgs.parseGive(new String[]{"4982"});
        assertEquals(4982, args.id());
        assertEquals(1, args.amount());
        assertNull(args.target());
    }

    @Test
    void giveParsesAmountAndTarget() {
        CommandArgs.GiveArgs args = CommandArgs.parseGive(new String[]{"4982", "10", "Peter"});
        assertEquals(4982, args.id());
        assertEquals(10, args.amount());
        assertEquals("Peter", args.target());
    }

    @Test
    void giveRejectsNonNumericId() {
        assertThrows(IllegalArgumentException.class, () -> CommandArgs.parseGive(new String[]{"apple"}));
        assertThrows(IllegalArgumentException.class, () -> CommandArgs.parseGive(new String[]{}));
    }
}
