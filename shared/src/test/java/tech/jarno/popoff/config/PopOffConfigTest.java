package tech.jarno.popoff.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tech.jarno.popoff.config.PopOffConfig.General;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PopOffConfigTest {

    private static final double EXACT = 1e-9;

    @TempDir
    Path folder;
    private Path file;

    @BeforeEach
    void setUp() {
        file = folder.resolve("config/popoff.toml");
    }

    private PopOffConfig config() {
        return new PopOffConfig(file, Map.of(
                "minecraft:cow", new MobSettings(true, 5),
                "minecraft:warden", new MobSettings(true, 100),
                "minecraft:wither_skeleton", new MobSettings(true, 0)), mob -> true);
    }

    /** Loads a config with these lines, and expects no problems. */
    private PopOffConfig config(String... lines) throws IOException {
        PopOffConfig config = config();
        assertEquals(List.of(), load(config, lines));
        return config;
    }

    private List<String> load(PopOffConfig config, String... lines) throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, List.of(lines));
        return config.load();
    }

    @Test
    void createsAFileWithEveryMob() throws IOException {
        assertEquals(List.of(), config().load());
        List<String> lines = Files.readAllLines(file);
        assertTrue(lines.contains("cow = { enabled = true, chance = 5.0 }"));
        assertTrue(lines.contains("warden = { enabled = true, chance = 100.0 }"));
        assertEquals(List.of(), config().load(), "reads back what it wrote");
        assertEquals(lines, Files.readAllLines(file));
    }

    @Test
    void needsAPlayerByDefault() throws IOException {
        PopOffConfig config = config("");
        assertEquals(0.05, config.dropChance("minecraft:cow", 0, true), EXACT);
        assertEquals(0, config.dropChance("minecraft:cow", 0, false), EXACT);
        assertEquals(0.05, config("[general]", "requirePlayerKill = false").dropChance("minecraft:cow", 0, false), EXACT);
    }

    @Test
    void lootingAddsPercentagePoints() throws IOException {
        assertEquals(0.08, config("").dropChance("minecraft:cow", 3, true), EXACT);
        assertEquals(0.125, config("[general]", "lootingBonus = 2.5").dropChance("minecraft:cow", 3, true), EXACT);
        assertEquals(1, config("").dropChance("minecraft:warden", 3, true), EXACT, "never more than 100%");
        assertEquals(0, config("").dropChance("minecraft:wither_skeleton", 3, true), EXACT, "a chance of 0 stays 0");
    }

    @Test
    void switchesOffOneMobOrEverything() throws IOException {
        for (String line : List.of("cow = { enabled = false, chance = 100 }", "cow = false", "\"minecraft:cow\" = { enabled = false }")) {
            PopOffConfig config = config("[mobs]", line);
            assertEquals(0, config.dropChance("minecraft:cow", 3, true), EXACT, line);
            assertFalse(config.dropsForChargedCreeper("minecraft:cow"), line);
            assertEquals(1, config.dropChance("minecraft:warden", 0, true), EXACT, line);
        }
        PopOffConfig config = config("[general]", "enabled = false");
        assertEquals(0, config.dropChance("minecraft:warden", 0, true), EXACT);
        assertFalse(config.dropsForChargedCreeper("minecraft:warden"));
    }

    @Test
    void chargedCreepersWorkAtAChanceOfZero() throws IOException {
        assertTrue(config("").dropsForChargedCreeper("minecraft:wither_skeleton"));
        assertFalse(config("[general]", "chargedCreepers = false").dropsForChargedCreeper("minecraft:wither_skeleton"));
    }

    @Test
    void mobsWithoutAHeadNeverDropOne() throws IOException {
        PopOffConfig config = config("");
        assertEquals(0, config.dropChance("minecraft:item", 3, true), EXACT);
        assertFalse(config.dropsForChargedCreeper("minecraft:item"));
    }

    @Test
    void addsMissingMobsAndKeepsUnknownOnes() throws IOException {
        config("[mobs]", "cow = 25", "\"othermod:troll\" = { enabled = true, chance = 7.5 }", "axolotl = 1");
        List<String> lines = Files.readAllLines(file);
        assertTrue(lines.contains("cow = { enabled = true, chance = 25.0 }"));
        assertTrue(lines.contains("warden = { enabled = true, chance = 100.0 }"));
        assertTrue(lines.contains("\"othermod:troll\" = { enabled = true, chance = 7.5 }"));
        assertTrue(lines.contains("axolotl = { enabled = true, chance = 1.0 }"));
    }

    @Test
    void reportsMistakesAndLeavesTheFileAlone() throws IOException {
        String[] lines = {"[general]", "enabled = perhaps", "lootingBonus = true", "[mobs]", "cow = { enabled = true, chance = 250 }", "warden = { chance = \"often\" }", "warden"};
        PopOffConfig config = config();
        List<String> problems = load(config, lines);
        assertEquals(5, problems.size(), problems::toString);
        assertEquals(List.of(lines), Files.readAllLines(file));
        assertEquals(1, config.dropChance("minecraft:cow", 0, true), EXACT, "250 counts as 100");
        assertEquals(1, config.dropChance("minecraft:warden", 0, true), EXACT, "keeps its default");
    }

    @Test
    void savesChanges() throws IOException {
        PopOffConfig config = config("");
        config.setMob("minecraft:cow", config.mob("minecraft:cow").withChance(42.5).withEnabled(false));
        config.save();
        PopOffConfig again = config();
        again.load();
        assertEquals(new MobSettings(false, 42.5), again.mob("minecraft:cow"));
    }

    @Test
    void savesGeneralSettings() throws IOException {
        PopOffConfig config = config("[mobs]", "cow = 30");
        for (General setting : General.values()) {
            assertEquals(setting.initial, config.general(setting), setting.name());
        }
        config.setGeneral(General.requirePlayerKill, false);
        config.setGeneral(General.lootingBonus, 2.5);
        config.save();
        PopOffConfig again = config();
        assertEquals(List.of(), again.load());
        assertEquals(false, again.general(General.requirePlayerKill));
        assertEquals(true, again.general(General.enabled));
        assertEquals(0.35, again.dropChance("minecraft:cow", 2, false), EXACT);
        assertThrows(ClassCastException.class, () -> again.setGeneral(General.enabled, 1.0));
    }

    @Test
    void noticesThatTheFileChanged() throws IOException {
        PopOffConfig config = config("[mobs]", "cow = 30");
        config.setMob("minecraft:warden", new MobSettings(true, 50));
        assertEquals(List.of(), config.refresh());
        assertEquals(50, config.mob("minecraft:warden").chance(), EXACT, "nothing changed in the file");
        config.save();

        Files.write(file, Files.readAllLines(file).stream().map(line -> line.startsWith("cow") ? "cow = 75" : line).toList());
        assertEquals(List.of(), config.refresh());
        assertEquals(75, config.mob("minecraft:cow").chance(), EXACT);
        assertEquals(50, config.mob("minecraft:warden").chance(), EXACT);
        Files.delete(file);
        assertEquals(List.of(), config.refresh());
        assertEquals(75, config.mob("minecraft:cow").chance(), EXACT, "saving makes a new file");
    }

    @Test
    void keepsAFileWithMistakesWhenItSaves() throws IOException {
        String[] lines = {"[mobs]", "cow = 30", "warden = { chance = \"often\" }"};
        PopOffConfig config = config();
        assertEquals(1, load(config, lines).size());
        Path backup = config.save();
        assertEquals(List.of(lines), Files.readAllLines(backup));
        assertEquals(List.of(), config.load());
        assertEquals(30, config.mob("minecraft:cow").chance(), EXACT);
        assertNull(config.save(), "there is nothing wrong anymore");

        byte[] unreadable = {'#', (byte) 0xE9, '\n'};
        Files.write(file, unreadable);
        assertThrows(IOException.class, config::refresh);
        assertArrayEquals(unreadable, Files.readAllBytes(config.save()));
    }

    @Test
    void keepsTheSettingsOfAModThatIsNotInstalled() throws IOException {
        Map<String, MobSettings> known = Map.of("minecraft:cow", new MobSettings(true, 5), "amod:crab", new MobSettings(true, 10));
        PopOffConfig config = new PopOffConfig(file, known, mob -> !mob.startsWith("amod:"));
        assertEquals(List.of(), load(config, "[mobs]", "cow = 30"));

        config = new PopOffConfig(file, known, mob -> true);
        assertEquals(List.of(), config.load());
        assertEquals(new MobSettings(true, 30), config.mob("minecraft:cow"), "adding a mod changes nothing else");
        List<String> lines = Files.readAllLines(file);
        assertTrue(lines.contains("\"amod:crab\" = { enabled = true, chance = 10.0 }"));
        assertTrue(lines.indexOf("cow = { enabled = true, chance = 30.0 }") < lines.indexOf("\"amod:crab\" = { enabled = true, chance = 10.0 }"), "vanilla first");
        config.setMob("amod:crab", new MobSettings(false, 42));
        config.save();

        config = new PopOffConfig(file, known, mob -> !mob.startsWith("amod:"));
        assertEquals(List.of(), config.load());
        config.save();
        config = new PopOffConfig(file, known, mob -> true);
        assertEquals(List.of(), config.load());
        assertEquals(new MobSettings(false, 42), config.mob("amod:crab"));
    }

    @Test
    void shortSettingsOfAModThatIsNotInstalledKeepTheChance() throws IOException {
        Map<String, MobSettings> known = Map.of("minecraft:cow", new MobSettings(true, 5), "amod:crab", new MobSettings(true, 10), "amod:eel", new MobSettings(true, 25));
        PopOffConfig config = new PopOffConfig(file, known, mob -> !mob.startsWith("amod:"));
        assertEquals(List.of(), load(config, "[mobs]", "\"amod:crab\" = false", "\"amod:eel\" = { enabled = true }"));
        config.save();

        config = new PopOffConfig(file, known, mob -> true);
        assertEquals(List.of(), config.load());
        assertEquals(new MobSettings(false, 10), config.mob("amod:crab"));
        assertEquals(new MobSettings(true, 25), config.mob("amod:eel"));
    }

    @Test
    void remembersWhatMobsStartOutWith() throws IOException {
        PopOffConfig config = config("[mobs]", "cow = 30");
        assertEquals(new MobSettings(true, 5), config.defaults("minecraft:cow"));
        assertNull(config.defaults("minecraft:item"));
    }
}
