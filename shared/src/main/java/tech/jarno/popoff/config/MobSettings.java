package tech.jarno.popoff.config;

/**
 * What the config says about one mob.
 *
 * @param enabled whether the mob can drop its head at all
 * @param chance  how often it does, in percent (0 to 100)
 */
public record MobSettings(boolean enabled, double chance) {

    public MobSettings withEnabled(boolean enabled) {
        return new MobSettings(enabled, chance);
    }

    public MobSettings withChance(double chance) {
        return new MobSettings(enabled, chance);
    }
}
