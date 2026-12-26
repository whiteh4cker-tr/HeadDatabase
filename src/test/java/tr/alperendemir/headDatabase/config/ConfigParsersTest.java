package tr.alperendemir.headDatabase.config;

import org.junit.jupiter.api.Test;
import tr.alperendemir.headDatabase.model.Head;
import tr.alperendemir.headDatabase.config.FeaturedTags.FeaturedTag;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigParsersTest {

    @Test
    void customCategoryParsesAllFiveFormats() {
        Map<String, Object> entries = new LinkedHashMap<>();
        entries.put("Base64 Head", "eyJ0ZXh0dXJlcyI6e30=");
        entries.put("Arcaniax", "uuid:4d3c1f2f71264d9b93ec01208a57188c");
        entries.put("Creeper;200", "vanilla:creeper");
        entries.put("Player Head", "personal_head");
        entries.put("By Id", "id:20360");

        List<CustomHead> parsed = CustomCategoryParser.parse(entries, 100);

        assertEquals(5, parsed.size());
        assertEquals(new CustomHead("Base64 Head", CustomHead.Kind.BASE64, "eyJ0ZXh0dXJlcyI6e30=", 100), parsed.get(0));
        assertEquals(new CustomHead("Arcaniax", CustomHead.Kind.UUID, "4d3c1f2f71264d9b93ec01208a57188c", 100), parsed.get(1));
        assertEquals(new CustomHead("Creeper", CustomHead.Kind.VANILLA, "creeper", 200), parsed.get(2));
        assertEquals(new CustomHead("Player Head", CustomHead.Kind.PERSONAL, "personal_head", 100), parsed.get(3));
        assertEquals(new CustomHead("By Id", CustomHead.Kind.ID, "20360", 100), parsed.get(4));
    }

    @Test
    void customCategoryIgnoresBadEntries() {
        Map<String, Object> entries = new LinkedHashMap<>();
        entries.put("Broken", "not-a-head-format");
        entries.put("Number", 42);
        assertTrue(CustomCategoryParser.parse(entries, 100).isEmpty());
    }

    @Test
    void featuredTagWindowIsInclusive() {
        FeaturedTag tag = FeaturedTags.parse("event.christmas:1594,3158:Christmas:11-24:12-31");
        assertEquals("event.christmas", tag.title());
        assertEquals(List.of(1594, 3158), tag.ids());
        assertEquals("Christmas", tag.search());
        assertTrue(tag.isActive(LocalDate.of(2026, 11, 24)));
        assertTrue(tag.isActive(LocalDate.of(2026, 12, 31)));
        assertFalse(tag.isActive(LocalDate.of(2026, 11, 23)));
        assertFalse(tag.isActive(LocalDate.of(2027, 1, 1)));
    }

    @Test
    void featuredTagWrapAroundWindow() {
        FeaturedTag tag = FeaturedTags.parse("event.winter:3295:Winter:12-20:1-10");
        assertTrue(tag.isActive(LocalDate.of(2026, 12, 25)));
        assertTrue(tag.isActive(LocalDate.of(2027, 1, 5)));
        assertFalse(tag.isActive(LocalDate.of(2027, 2, 1)));
    }

    @Test
    void disabledHeadMatchesIdTagAndName() {
        Head head = new Head(7302, "custom", "food_drinks", "Chorus Plant", "uuid-1", "eyJh", null, List.of("Alcohol", "Plant"));
        assertTrue(DisabledHeads.matches("ID:7302", head));
        assertTrue(DisabledHeads.matches("TAG:Alcohol", head));
        assertTrue(DisabledHeads.matches("Chorus Plant", head));
        assertFalse(DisabledHeads.matches("ID:7303", head));
        assertFalse(DisabledHeads.matches("TAG:Food", head));
        assertFalse(DisabledHeads.matches("Chorus", head));
    }

    @Test
    void slotListParsesAndSkipsBlanks() {
        assertEquals(List.of(10, 11, 12), PluginConfig.parseSlots("10, 11,,12"));
        assertTrue(PluginConfig.parseSlots("").isEmpty());
    }

    @Test
    void messagesColorizeAmpersandCodes() {
        assertEquals("§6HeadDB> §r", Messages.colorize("&6HeadDB> &r"));
        assertEquals("plain", Messages.colorize("plain"));
    }
}
