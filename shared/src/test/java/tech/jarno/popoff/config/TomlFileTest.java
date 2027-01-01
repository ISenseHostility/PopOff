package tech.jarno.popoff.config;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TomlFileTest {

    private static TomlFile parse(String text) {
        return TomlFile.parse(text.lines().toList());
    }

    @Test
    void readsEveryKindOfValue() {
        TomlFile file = parse("""
                # comment
                [mobs] # another one
                on = true
                off=false
                whole = 5
                half = 0.5
                text = "a # b"
                "mod:mob" = { enabled = true, chance = 12.5 } # last one
                empty = {}
                """);
        assertEquals(List.of(), file.problems);
        assertEquals(Map.of("on", true, "off", false, "whole", 5.0, "half", 0.5, "text", "a # b",
                "mod:mob", Map.of("enabled", true, "chance", 12.5), "empty", Map.of()), file.section("mobs"));
    }

    @Test
    void skipsOnlyTheLinesItCannotRead() {
        TomlFile file = parse("""
                good = 1
                bad
                worse = {
                [open
                good = 2
                also good = 3
                fine = 4
                """);
        assertEquals(Map.of("good", 1.0, "fine", 4.0), file.section(""));
        assertEquals(List.of("line 2", "line 3", "line 4", "line 5", "line 6"), file.problems.stream().map(problem -> problem.substring(0, 6)).toList());
    }

    @Test
    void readsFilesOfEditorsThatMarkThemAsUtf8() {
        for (String first : List.of("# comment", "[mobs]")) {
            TomlFile file = parse("\uFEFF" + first + "\n[mobs]\non = true\n");
            assertEquals(List.of(), file.problems);
            assertEquals(Map.of("on", true), file.section("mobs"));
        }
    }

    @Test
    void quotesKeysThatNeedIt() {
        assertEquals("cow", TomlFile.writeKey("cow"));
        assertEquals("\"mod:mob\"", TomlFile.writeKey("mod:mob"));
    }
}
