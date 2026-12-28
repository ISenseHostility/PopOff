package tech.jarno.popoff.head;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * One mob and the head it drops, as written in {@code heads.json}. That file is made by {@code tools/generate.py}, with
 * the model parts and textures of exactly the Minecraft version the jar is for.
 *
 * @param mob      the mob, without {@code minecraft:}
 * @param chance   the default drop chance in percent
 * @param sound    what a note block under the head plays
 * @param vanilla  the vanilla item the mob drops, or null when Pop Off! has its own head for it
 * @param id       the ID of Pop Off!'s head, without {@code popoff:}
 * @param size     width, height and depth in pixels
 * @param scale    how much smaller or bigger than the mob the head is
 * @param offset   moves the head to the middle of the block, in pixels
 * @param turn     degrees to turn the model, for models that face backwards
 * @param layers   what to draw, from back to front
 */
public record HeadDefinition(String mob, double chance, String sound, String vanilla, String id, float[] size, float scale,
                             float[] offset, float turn, List<Layer> layers) {

    /**
     * Parts of one entity model, drawn with one entity texture.
     *
     * @param model   the model layer, like {@code cow#main}, or null for a {@code cross}
     * @param parts   paths to the parts to draw, like {@code body/head}
     * @param hidden  paths to parts inside those that are left out, or null
     * @param type    how to draw it, or null for {@link Type#cutout}
     * @param tint    a hex colour, or null
     * @param glow    whether it is always fully lit
     * @param cross   where to put two crossed planes with the whole texture, like a mushroom block, or null
     */
    public record Layer(String model, String texture, List<String> parts, List<String> hidden, Type type, String tint, boolean glow,
                        float[] cross) {

        public Type renderAs() {
            return type == null ? Type.cutout : type;
        }

        public int colour() {
            return tint == null ? -1 : 0xFF000000 | Integer.parseInt(tint, 16);
        }
    }

    /** Named like in the file. */
    public enum Type {
        cutout, translucent, eyes, emissive
    }

    public String entityId() {
        return "minecraft:" + mob;
    }

    /** The item that drops. */
    public String itemId() {
        return vanilla != null ? "minecraft:" + vanilla : "popoff:" + id;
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
