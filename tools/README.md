# Tools

The table of heads, and what turns it into the `heads.json` file of every Minecraft version. You only need this to change
how a head looks, or to add a mob or a Minecraft version. A normal build uses the `heads.json` files as they are.

- **[`heads.py`](heads.py)** is the table, written by hand: which parts of a mob's model make up its head, its texture,
  chance and sound.
- **[`DumpModels.java`](DumpModels.java)** writes the models of a Minecraft version to a JSON file. Run it with the
  unobfuscated game and its libraries on the classpath.
- **[`generate.py`](generate.py)** combines the two: it looks up the parts, measures the head, centres and scales it, and
  picks a colour for the particles when it breaks. Needs Python 3 and [Pillow](https://pypi.org/project/pillow/).
- **[`generate-all.sh`](generate-all.sh)** does that for every version.

At build time, [`../gradle/heads.gradle`](../gradle/heads.gradle) makes the block states, item models, loot tables and tags
from `heads.json`.

The files only hold names, sizes and paths. The mod takes the models and textures from the player's own game.

## A new Minecraft version

1. Add `26.x/versions/<version>.properties`, and the version to the matrix in
   [`build.yml`](../.github/workflows/build.yml) and to [`curseforge.json`](../.github/curseforge.json).
2. Dump its models, add it to `generate-all.sh` and run that. It stops at parts or textures that got another name.
3. Add new mobs to `heads.py`.
