# Tools

The table of heads, and what turns it into the `heads.json` file of every Minecraft version. You only need this to change
how a head looks, or to add a mob, another mod or a Minecraft version. A normal build uses the `heads.json` files as they are.

- **[`heads.py`](heads.py)** is the table, written by hand: which parts of a mob's model make up its head, its texture,
  chance and sound. Vanilla's mobs come first, and then those of every supported mod.
- **[`dump/`](dump)** writes the models of a Minecraft version and the mods you give it to a JSON file, and a list of all
  living things.
- **[`generate.py`](generate.py)** combines the two: it looks up the parts, measures the head, centres and scales it, and
  picks a colour for the particles when it breaks. Needs Python 3 and [Pillow](https://pypi.org/project/pillow/).
- **[`generate-all.sh`](generate-all.sh)** does that for every version.

At build time, [`../gradle/heads.gradle`](../gradle/heads.gradle) makes the block states, item models, loot tables and tags
from `heads.json`.

The files only hold names, sizes and paths. The mod takes the models and textures from the player's own game and mods.

## Making the files

You need one folder, outside of this repository, with three things for every Minecraft version in
[`generate-all.sh`](generate-all.sh):

- `<version>.jar`: the client of the game.
- `mods/<version>/`: the Fabric jars of all supported mods, and of the libraries they need (not Fabric API).
  [`../test/mods.json`](../test/mods.json) has the Modrinth IDs of the ones we test with.
- `dumps/<version>.json`: the models. An init script for Gradle makes this, with the Fabric build of that version. It
  starts a client that closes itself, so it needs a screen, or Xvfb (from Minecraft 26.3 on with
  `SDL_VIDEO_FORCE_EGL=1`):

  ```bash
  cd 1.21.1 && xvfb-run ./gradlew -I ../tools/dump/dump.gradle :fabric:runDump -Pmods=<folder>/mods/1.21.1 -Pdump=<folder>/dumps/1.21.1.json
  ```

Some mods don't work together, like Promenade and Fish of Thieves on 1.20.1 and 26.2. Then make two dumps, each with a part of the
mods in a folder of its own, and call the second one something like `dumps/1.20.1-fishofthieves.json`. `mods/1.20.1/`
still has to have all of them.

Then run `generate-all.sh <folder>`, and look at what changed in the `heads.json` files.

## Another mod

It has to draw its mobs with Minecraft's own model layers. Pop Off! never uses the mod's code: `heads.json` names its
layers, textures and sounds, and the heads only exist in the game when the mod is installed.

1. Add the mod to [`../test/mods.json`](../test/mods.json), for every version and loader it's out for. The name is its mod
   ID, which has to be the namespace of its mobs too.
2. Add its mobs at the end of `heads.py`, below a line with `mod("<mod id>")`. Every mob needs a head, or a line in
   `NO_HEAD` that says why not: `generate.py` stops when one is missing.
3. Make the files, build, and run `python3 test/servertest.py --accept-eula --mod <mod id>`.
4. Look at the heads in the game, next to the real mobs.

## A new Minecraft version

1. Add `26.x/versions/<version>.properties`, and the version to the matrix in
   [`build.yml`](../.github/workflows/build.yml) and to [`curseforge.json`](../.github/curseforge.json).
2. Dump its models, add it to `generate-all.sh` and run that. It stops at parts or textures that got another name.
3. Add new mobs to `heads.py`.
