package tech.jarno.popoff.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * The config file, {@code config/popoff.toml}. Only the server (or the host of a singleplayer world) uses it, so nothing
 * has to be sent to players.
 *
 * <p>Mobs are named by their entity ID. IDs without a namespace are vanilla's: {@code cow} is {@code minecraft:cow}.
 */
public final class PopOffConfig {

    private static final String VANILLA = "minecraft:";
    private static final String GENERAL = "general";
    private static final String MOBS = "mobs";

    private final Path file;
    /** The settings every mob starts out with, by entity ID, including the mobs of supported mods that aren't installed. */
    private final Map<String, MobSettings> known;
    /** The part of those that is in the game now. */
    private final Map<String, MobSettings> defaults;

    /** The settings that aren't about one mob, named like in the file, with what they start out as. */
    public enum General {
        enabled(true), requirePlayerKill(true), lootingBonus(1.0), chargedCreepers(true);

        public final Object initial;

        General(Object initial) {
            this.initial = initial;
        }
    }

    private final Map<General, Object> general = new EnumMap<>(General.class);
    /** Everything in the file, including mobs this Minecraft version doesn't have, so sharing a file loses nothing. */
    private Map<String, MobSettings> mobs;
    /** What the file looked like when it was last read or written, to notice that someone changed it. */
    private byte[] seen;
    /** Whether the file has mistakes, so saving would lose what the player wrote there. */
    private boolean mistakes;

    /**
     * @param known     the settings every mob with a head starts out with, by entity ID
     * @param installed which of those mobs are in the game
     */
    public PopOffConfig(Path file, Map<String, MobSettings> known, Predicate<String> installed) {
        this.file = file;
        this.known = Map.copyOf(known);
        this.defaults = known.entrySet().stream().filter(mob -> installed.test(mob.getKey())).collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
        reset();
    }

    /**
     * Reads the file, and creates it when there is none. Settings the file doesn't have yet (after an update of the mod)
     * are added to it.
     *
     * @return what is wrong with the file, one message per problem; those settings keep their default and the file is
     * left alone, so the player can fix it
     */
    public synchronized List<String> load() throws IOException {
        if (Files.notExists(file)) {
            reset();
            save();
            return List.of();
        }
        // Also when it can't even be read
        mistakes = true;
        byte[] content = Files.readAllBytes(file);
        TomlFile toml = TomlFile.parse(Files.readAllLines(file, StandardCharsets.UTF_8));
        reset();
        seen = content;
        List<String> problems = new ArrayList<>(toml.problems);
        for (General setting : General.values()) {
            Object value = read(toml.section(GENERAL), setting.name(), setting.initial.getClass(), setting.initial, GENERAL, problems);
            general.put(setting, value instanceof Double number ? percent(number, GENERAL + "." + setting, problems) : value);
        }

        toml.section(MOBS).forEach((key, value) -> {
            String mob = entityId(key);
            MobSettings settings = known.getOrDefault(mob, new MobSettings(true, 0));
            if (value instanceof Boolean on) {
                // Short form: cow = false
                settings = settings.withEnabled(on);
            } else if (value instanceof Double chance) {
                // Short form: cow = 25
                settings = settings.withChance(percent(chance, key, problems));
            } else if (value instanceof Map<?, ?> table) {
                settings = new MobSettings(
                        read(table, "enabled", Boolean.class, settings.enabled(), key, problems),
                        percent(read(table, "chance", Double.class, settings.chance(), key, problems), key, problems));
            } else {
                problems.add(key + ": expected something like { enabled = true, chance = 5.0 }");
            }
            mobs.put(mob, settings);
        });
        mistakes = !problems.isEmpty();

        if (problems.isEmpty() && !toml.section(MOBS).keySet().stream().map(PopOffConfig::entityId).toList().containsAll(defaults.keySet())) {
            save();
        }
        return problems;
    }

    /**
     * Reads the file again if it changed since the last time, so {@link #save()} doesn't undo what someone wrote in it.
     *
     * @return what is wrong with the file, like {@link #load()}
     */
    public synchronized List<String> refresh() throws IOException {
        return Files.notExists(file) || Arrays.equals(Files.readAllBytes(file), seen) ? List.of() : load();
    }

    /**
     * Writes the current settings to the file, with comments.
     *
     * @return the copy of the old file, when that had mistakes the player may still want to fix, or null
     */
    public synchronized Path save() throws IOException {
        List<String> lines = new ArrayList<>(List.of(
                "# Pop Off! config. Save the file and run /popoff reload in the game, or restart, to use your changes.",
                "",
                "[" + GENERAL + "]",
                "# Set this to false to stop every head drop of this mod at once.",
                line(General.enabled),
                "# Only drop heads when a player or their tamed wolf killed the mob, so mob grinders don't fill up with heads.",
                line(General.requirePlayerKill),
                "# How much every level of Looting adds to the chance, in percentage points.",
                line(General.lootingBonus),
                "# Mobs blown up by a charged creeper always drop their head, one per creeper. Vanilla does this for the mobs that",
                "# already had one. The mob has to be enabled below, and requirePlayerKill doesn't count for this.",
                line(General.chargedCreepers),
                "",
                "[" + MOBS + "]",
                "# enabled: set this to false and the mob never drops its head.",
                "# chance: how often the mob drops its head, in percent (0 to 100).",
                "# Wither skeletons also have vanilla's own 2.5% chance to drop their skull, which this file doesn't change."));
        mobs.forEach((mob, settings) -> lines.add(TomlFile.writeKey(shortId(mob)) + " = { enabled = " + settings.enabled() + ", chance = " + settings.chance() + " }"));

        Files.createDirectories(file.toAbsolutePath().getParent());
        // Write next to the file first, so a crash halfway never leaves a broken config behind
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temporary, lines, StandardCharsets.UTF_8);
        byte[] content = Files.readAllBytes(temporary);
        Path backup = null;
        if (mistakes && Files.exists(file)) {
            backup = file.resolveSibling(file.getFileName() + ".bak");
            Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
        }
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        seen = content;
        mistakes = false;
        return backup;
    }

    /**
     * The chance that a mob drops its head, from 0 to 1.
     *
     * @param mob             the mob's entity ID
     * @param looting         the killer's level of Looting
     * @param killedByPlayer  whether a player gets credit for the kill
     */
    public synchronized double dropChance(String mob, int looting, boolean killedByPlayer) {
        if (!canDrop(mob) || is(General.requirePlayerKill) && !killedByPlayer) {
            return 0;
        }
        double chance = mobs.get(mob).chance();
        // Looting makes a head more likely, but a chance of 0 stays 0
        return chance <= 0 ? 0 : Math.min(100, chance + Math.max(0, looting) * (Double) general.get(General.lootingBonus)) / 100;
    }

    /** Whether a charged creeper's explosion makes the mob drop its head. */
    public synchronized boolean dropsForChargedCreeper(String mob) {
        return is(General.chargedCreepers) && canDrop(mob);
    }

    private boolean canDrop(String mob) {
        MobSettings settings = mobs.get(mob);
        return is(General.enabled) && settings != null && settings.enabled();
    }

    /** The settings of a mob, or null when it has no head. */
    public synchronized MobSettings mob(String mob) {
        return mobs.get(mob);
    }

    /** The settings a mob starts out with, or null when it has no head. */
    public MobSettings defaults(String mob) {
        return known.get(mob);
    }

    /** Changes the settings of a mob. Call {@link #save()} to keep them. */
    public synchronized void setMob(String mob, MobSettings settings) {
        mobs.put(mob, settings);
    }

    /** A general setting: a Boolean or a Double, like what it starts out as. */
    public synchronized Object general(General setting) {
        return general.get(setting);
    }

    /** Changes a general setting. Call {@link #save()} to keep it. */
    public synchronized void setGeneral(General setting, Object value) {
        general.put(setting, setting.initial.getClass().cast(value));
    }

    private boolean is(General setting) {
        return (Boolean) general.get(setting);
    }

    private String line(General setting) {
        return setting + " = " + general.get(setting);
    }

    private void reset() {
        for (General setting : General.values()) {
            general.put(setting, setting.initial);
        }
        mobs = sortedDefaults();
    }

    private Map<String, MobSettings> sortedDefaults() {
        Map<String, MobSettings> sorted = new LinkedHashMap<>();
        defaults.keySet().stream().sorted(Comparator.comparing((String mob) -> !mob.startsWith(VANILLA)).thenComparing(Comparator.naturalOrder())).forEach(mob -> sorted.put(mob, defaults.get(mob)));
        return sorted;
    }

    private static <T> T read(Map<?, ?> values, String key, Class<? extends T> type, T fallback, String where, List<String> problems) {
        Object value = values.get(key);
        if (value == null) {
            return fallback;
        }
        if (!type.isInstance(value)) {
            problems.add(where + "." + key + ": '" + value + "' is not " + (type == Boolean.class ? "true or false" : "a number"));
            return fallback;
        }
        return type.cast(value);
    }

    private static double percent(double value, String where, List<String> problems) {
        if (value < 0 || value > 100) {
            problems.add(where + ": " + value + " is not between 0 and 100");
        }
        return Math.max(0, Math.min(100, value));
    }

    private static String entityId(String key) {
        return key.indexOf(':') < 0 ? VANILLA + key : key;
    }

    private static String shortId(String mob) {
        return mob.startsWith(VANILLA) ? mob.substring(VANILLA.length()) : mob;
    }
}
