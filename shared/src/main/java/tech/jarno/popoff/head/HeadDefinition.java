package tech.jarno.popoff.head;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

/**
 * One mob and the head it drops, as written in {@code heads.json}. Names without a namespace are vanilla's there. That
 * file is made by {@code tools/generate.py}, with the model parts and textures of exactly the Minecraft version the jar is for.
 *
 * @param mob      the mob, like {@code cow} or {@code somemod:crab}
 * @param chance   the default drop chance in percent
 * @param sound    what a note block under the head plays
 * @param vanilla  the item the game (or the mob's own mod) already has for this head, or null when Pop Off! has its own
 * @param id       the ID of Pop Off!'s head, without {@code popoff:}
 * @param size     width, height and depth in pixels
 * @param scale    how much smaller or bigger than the mob the head is
 * @param squash   how much lower than its model the mob is drawn, like 0.5 for half as high, or 0 when it isn't
 * @param offset   moves the head to the middle of the block, in pixels
 * @param turn     degrees to turn the model, for models that face backwards
 * @param tilt     degrees to tip the head forward, for models that have their face on top
 * @param late     whether the mob explodes when it dies, so its head has to drop a moment later to survive that
 * @param layers   what to draw, from back to front
 */
public record HeadDefinition(String mob, double chance, String sound, String vanilla, String id, float[] size, float scale,
                             float squash, float[] offset, float turn, float tilt, boolean late, List<Layer> layers) {

    /**
     * Parts of one entity model, drawn with one entity texture.
     *
     * @param model   the model layer, like {@code cow#main} or {@code somemod:crab#main}, or null for a {@code cross}
     * @param parts   paths to the parts to draw, like {@code body/head}
     * @param hidden  paths to parts inside those that are left out, or null
     * @param type    how to draw it, or null for {@link Type#cutout}
     * @param tint    a hex colour, with how opaque it is in front if that isn't completely (like {@code A0FFFFFF}), or null
     * @param glow    whether it is always fully lit
     * @param cross   where to put two crossed planes with the whole texture, like a mushroom block, or null
     */
    public record Layer(String model, String texture, List<String> parts, List<String> hidden, Type type, String tint, boolean glow,
                        float[] cross) {

        public Type renderAs() {
            return type == null ? Type.cutout : type;
        }

        public int colour() {
            return tint == null ? -1 : (tint.length() > 6 ? 0 : 0xFF000000) | Integer.parseUnsignedInt(tint, 16);
        }
    }

    /** Named like in the file. */
    public enum Type {
        cutout, translucent, eyes, emissive
    }

    private static final String VANILLA = "minecraft";
    /** Vanilla in alphabetical order, and then the other mods. */
    public static final Comparator<HeadDefinition> ORDER = Comparator.comparing((HeadDefinition head) -> !head.isVanillaMob()).thenComparing(HeadDefinition::mob);

    public String entityId() {
        return withNamespace(mob);
    }

    /** The mod the mob is from. For the mods Pop Off! knows about, that's also their mod ID. */
    public String namespace() {
        return entityId().substring(0, entityId().indexOf(':'));
    }

    public boolean isVanillaMob() {
        return namespace().equals(VANILLA);
    }

    private static String withNamespace(String name) {
        return name.indexOf(':') < 0 ? VANILLA + ":" + name : name;
    }

    /** The item that drops. */
    public String itemId() {
        return vanilla != null ? withNamespace(vanilla) : "popoff:" + id;
    }

    public boolean isSkull() {
        return id.endsWith("_skull");
    }

    public static List<HeadDefinition> load() {
        try (InputStream file = HeadDefinition.class.getResourceAsStream("/popoff/heads.json")) {
            return List.copyOf(new Gson().fromJson(new InputStreamReader(file, StandardCharsets.UTF_8), new TypeToken<List<HeadDefinition>>() {
            }));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
