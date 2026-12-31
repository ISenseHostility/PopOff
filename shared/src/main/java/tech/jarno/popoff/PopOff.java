package tech.jarno.popoff;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.jarno.popoff.config.MobSettings;
import tech.jarno.popoff.config.PopOffConfig;
import tech.jarno.popoff.head.HeadDefinition;
import tech.jarno.popoff.platform.Platform;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class PopOff {

    public static final String MOD_ID = "popoff";
    public static final Logger LOGGER = LoggerFactory.getLogger("Pop Off!");

    /** Every mob of this Minecraft version and of the supported mods that are installed, by entity ID. */
    private static Map<String, HeadDefinition> heads = Map.of();
    private static Platform platform;
    private static PopOffConfig config;

    private PopOff() {
    }

    /** Called first by every loader. */
    public static void init(Platform platform) {
        PopOff.platform = platform;
        List<HeadDefinition> all = HeadDefinition.load();
        heads = all.stream().filter(head -> head.isVanillaMob() || platform.isModLoaded(head.namespace()))
                .collect(Collectors.toUnmodifiableMap(HeadDefinition::entityId, Function.identity()));
        config = new PopOffConfig(platform.configFolder().resolve(MOD_ID + ".toml"), all.stream()
                .collect(Collectors.toMap(HeadDefinition::entityId, head -> new MobSettings(true, head.chance()))), heads::containsKey);
        loadConfig();
    }

    /** Reads the config file again and logs what is wrong with it. */
    public static List<String> loadConfig() {
        return read(config::load);
    }

    /** The same, but only if the file changed since the last time. */
    public static List<String> refreshConfig() {
        return read(config::refresh);
    }

    private interface Reader {
        List<String> read() throws IOException;
    }

    private static List<String> read(Reader reader) {
        List<String> problems;
        try {
            problems = reader.read();
        } catch (IOException e) {
            LOGGER.error("Can't read the config file", e);
            return List.of(e.toString());
        }
        problems.forEach(problem -> LOGGER.warn("config/{}.toml: {}", MOD_ID, problem));
        return problems;
    }

    public static Platform platform() {
        return platform;
    }

    public static PopOffConfig config() {
        return config;
    }

    public static Map<String, HeadDefinition> heads() {
        return heads;
    }
}
