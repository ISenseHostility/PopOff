package tech.jarno.popoff.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads the small part of TOML the config file uses: sections, comments, and keys with a boolean, number, string or
 * inline table as value. A line it can't read is reported and skipped, so one typo doesn't reset the whole file.
 */
final class TomlFile {

    /** Section name to its keys; values are Boolean, Double, String or a Map of those for an inline table. */
    final Map<String, Map<String, Object>> sections = new LinkedHashMap<>();
    /** One readable message for every line that was skipped. */
    final List<String> problems = new ArrayList<>();

    private TomlFile() {
    }

    static TomlFile parse(List<String> lines) {
        TomlFile file = new TomlFile();
        Map<String, Object> section = file.section("");
        for (int i = 0; i < lines.size(); i++) {
            // Some editors, like older versions of Notepad, start a file with an invisible mark
            String line = i == 0 && lines.get(i).startsWith("\uFEFF") ? lines.get(i).substring(1) : lines.get(i);
            try {
                Reader reader = new Reader(line);
                if (reader.atEnd()) {
                    continue;
                }
                if (reader.tryRead('[')) {
                    String name = reader.readKey();
                    reader.expect(']');
                    reader.expectEnd();
                    section = file.section(name);
                } else {
                    String key = reader.readKey();
                    reader.expect('=');
                    Object value = reader.readValue();
                    reader.expectEnd();
                    if (section.putIfAbsent(key, value) != null) {
                        throw new IllegalArgumentException("'" + key + "' is already set further up");
                    }
                }
            } catch (IllegalArgumentException e) {
                file.problems.add("line " + (i + 1) + ": " + e.getMessage());
            }
        }
        return file;
    }

    Map<String, Object> section(String name) {
        return sections.computeIfAbsent(name, key -> new LinkedHashMap<>());
    }

    /** A key as it has to be written in the file: bare when TOML allows it, quoted otherwise (like {@code "mod:mob"}). */
    static String writeKey(String key) {
        return !key.isEmpty() && key.chars().allMatch(TomlFile::isBareKeyChar) ? key : '"' + key + '"';
    }

    private static boolean isBareKeyChar(int c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_' || c == '-';
    }

    /** Walks over one line. */
    private static final class Reader {

        private final String line;
        private int pos;

        Reader(String line) {
            this.line = line;
        }

        /** Skips whitespace, and returns whether only a comment or nothing is left. */
        boolean atEnd() {
            while (pos < line.length() && Character.isWhitespace(line.charAt(pos))) {
                pos++;
            }
            return pos == line.length() || line.charAt(pos) == '#';
        }

        boolean tryRead(char c) {
            if (!atEnd() && line.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        void expect(char c) {
            if (!tryRead(c)) {
                throw new IllegalArgumentException("expected '" + c + "'" + (atEnd() ? " at the end" : " before '" + line.substring(pos) + "'"));
            }
        }

        void expectEnd() {
            if (!atEnd()) {
                throw new IllegalArgumentException("didn't expect '" + line.substring(pos) + "'");
            }
        }

        String readKey() {
            if (!atEnd() && isQuote(line.charAt(pos))) {
                return readString();
            }
            String key = readBare();
            if (key.isEmpty()) {
                throw new IllegalArgumentException("expected a name");
            }
            return key;
        }

        Object readValue() {
            if (atEnd()) {
                throw new IllegalArgumentException("a value is missing");
            }
            if (isQuote(line.charAt(pos))) {
                return readString();
            }
            if (tryRead('{')) {
                return readTable();
            }
            int start = pos;
            while (pos < line.length() && " \t,}#".indexOf(line.charAt(pos)) < 0) {
                pos++;
            }
            String word = line.substring(start, pos);
            if (word.equals("true") || word.equals("false")) {
                return Boolean.valueOf(word);
            }
            try {
                double number = Double.parseDouble(word.replace("_", ""));
                if (Double.isFinite(number)) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // Reported below
            }
            throw new IllegalArgumentException("'" + word + "' is not true, false or a number");
        }

        private Map<String, Object> readTable() {
            Map<String, Object> table = new LinkedHashMap<>();
            if (tryRead('}')) {
                return table;
            }
            do {
                String key = readKey();
                expect('=');
                table.put(key, readValue());
            } while (tryRead(','));
            expect('}');
            return table;
        }

        private String readBare() {
            int start = pos;
            while (pos < line.length() && isBareKeyChar(line.charAt(pos))) {
                pos++;
            }
            return line.substring(start, pos);
        }

        private String readString() {
            char quote = line.charAt(pos);
            int end = line.indexOf(quote, pos + 1);
            if (end < 0) {
                throw new IllegalArgumentException("a closing " + quote + " is missing");
            }
            String text = line.substring(pos + 1, end);
            pos = end + 1;
            return text;
        }

        private static boolean isQuote(char c) {
            return c == '"' || c == '\'';
        }
    }
}
