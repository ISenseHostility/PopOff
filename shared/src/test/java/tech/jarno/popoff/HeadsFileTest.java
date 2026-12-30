package tech.jarno.popoff;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the table of heads of this Minecraft version, and the files that are made from it. */
class HeadsFileTest {

    private static JsonElement read(String path) throws IOException {
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(HeadsFileTest.class.getResourceAsStream(path), path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader);
        }
    }

    @Test
    void everyHeadIsComplete() throws IOException {
        Set<String> mobs = new HashSet<>();
        Set<String> ids = new HashSet<>();
        for (JsonElement element : read("/popoff/heads.json").getAsJsonArray()) {
            JsonObject head = element.getAsJsonObject();
            String mob = head.get("mob").getAsString();
            assertTrue(mobs.add(mob), () -> mob + " is in the table twice");
            double chance = head.get("chance").getAsDouble();
            assertTrue(chance >= 0 && chance <= 100, mob);
            if (head.has("vanilla")) {
                continue;
            }
            String id = head.get("id").getAsString();
            assertTrue(ids.add(id), () -> id + " is used twice");
            assertNotEquals(0, head.getAsJsonArray("layers").size(), mob);
            JsonObject variants = read("/assets/popoff/blockstates/" + id + ".json").getAsJsonObject();
            assertNotNull(variants, id);
            assertNotNull(read("/assets/popoff/models/item/" + id + ".json"), id);
            // The game complains about loot tables with items that don't exist, and these only exist when their mod is installed
            boolean vanilla = mob.indexOf(':') < 0;
            assertEquals(vanilla, Stream.of("loot_table", "loot_tables").anyMatch(folder ->
                    HeadsFileTest.class.getResource("/data/popoff/" + folder + "/blocks/" + id + ".json") != null), id);
            assertTrue(vanilla || id.startsWith(mob.replace(':', '_')), id);
        }
        assertTrue(mobs.size() > 75, "every mob of the game");
        assertTrue(mobs.contains("ender_dragon") && mobs.contains("warden") && mobs.contains("villager"));
    }

    @Test
    void headsOfOtherModsAreOptionalInTags() throws IOException {
        Set<String> others = new HashSet<>();
        for (JsonElement element : read("/popoff/heads.json").getAsJsonArray()) {
            JsonObject head = element.getAsJsonObject();
            if (head.has("id") && head.get("mob").getAsString().indexOf(':') >= 0) {
                others.add("popoff:" + head.get("id").getAsString());
            }
        }
        String folder = HeadsFileTest.class.getResource("/data/minecraft/tags/item/skulls.json") != null ? "item" : "items";
        for (JsonElement value : read("/data/minecraft/tags/" + folder + "/skulls.json").getAsJsonObject().getAsJsonArray("values")) {
            if (value.isJsonObject()) {
                assertFalse(value.getAsJsonObject().get("required").getAsBoolean());
                assertTrue(others.remove(value.getAsJsonObject().get("id").getAsString()), value.toString());
            } else {
                assertFalse(others.contains(value.getAsString()), value.getAsString());
            }
        }
        assertEquals(Set.of(), others, "every head is in the tag");
    }
}
