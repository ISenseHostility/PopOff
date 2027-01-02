<div align="center">

<img src="branding/banner.gif" alt="Pop Off! Who needs loot when you can have heads? Pop Off! and collect 'em all!" width="100%">

[![Download on CurseForge](https://img.shields.io/badge/CurseForge-Download-f16436?style=for-the-badge&logo=curseforge&logoColor=white&labelColor=441222)](https://www.curseforge.com/minecraft/mc-mods/pop-off)
[![Version](https://img.shields.io/badge/dynamic/regex?url=https%3A%2F%2Fraw.githubusercontent.com%2FISenseHostility%2FPopOff%2FHEAD%2Fmod.properties&search=mod_version%3D%28%5CS%2B%29&replace=%241&label=Version&style=for-the-badge&labelColor=441222&color=ff5747)](CHANGELOG.md)
[![Minecraft LTS: 1.20.1, 1.21.1, 26.x](https://img.shields.io/badge/Minecraft%20LTS-1.20.1%20%7C%201.21.1%20%7C%2026.x-5cc24c?style=for-the-badge&labelColor=441222)](#supported-versions)
[![License: MIT](https://img.shields.io/badge/License-MIT-ffc83d?style=for-the-badge&labelColor=441222)](LICENSE)

<a href="https://www.curseforge.com/minecraft/mc-mods/pop-off"><img src="branding/badges/curseforge.png" alt="Download on CurseForge" height="40"></a>
<a href="https://fabricmc.net/use/"><img src="branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<br>
<a href="#supported-versions"><img src="branding/badges/lts-1.20.1.png" alt="Long-term support: Minecraft 1.20.1" height="40"></a>
<a href="#supported-versions"><img src="branding/badges/lts-1.21.1.png" alt="Long-term support: Minecraft 1.21.1" height="40"></a>
<a href="#supported-versions"><img src="branding/badges/lts-26.x.png" alt="Long-term support: Minecraft 26.x" height="40"></a>

[Features](#features) · [The heads](#the-heads) · [How it works](#how-it-works) · [Installation](#installation) · [Supported versions](#supported-versions) · [Configuration](#configuration) · [FAQ](#faq) · [Building](#building-from-source) · [Support](#support)

</div>

<a name="about"></a>
<img src="branding/headers/about.gif" alt="About" width="100%">

**Who needs loot when you can have heads?** With **Pop Off!** every mob in Minecraft can drop its head, from the chicken in your backyard to the warden you should have left alone. Put them on the floor, hang them on the wall, or wear them yourself.

You control the rules: rare pops, guaranteed pops or no pops at all, for every mob separately. Build a wall of victories, show off your trophies, and turn every battle into a prize hunt. The real loot is the heads you claim!

<img src="branding/screenshots/trophy-hall.png" alt="A trophy hall in Minecraft, with mob heads on the walls and the floor" width="100%">

<a name="features"></a>
<img src="branding/headers/features.gif" alt="Features" width="100%">

- **💀 Every vanilla mob:** all of them, from allay to zombified piglin, bosses included. That's 84 new heads on Minecraft 26.4, next to the ones the game already has.
- **🧩 Other mods too:** mobs from [Friends & Foes](https://modrinth.com/mod/friends-and-foes), [Mutant Monsters](https://modrinth.com/mod/mutant-monsters), [Illager Invasion](https://modrinth.com/mod/illager-invasion), [Promenade](https://modrinth.com/mod/promenade), [BetterEnd](https://modrinth.com/mod/betterend), [BetterNether](https://modrinth.com/mod/betternether), [Ender Zoology](https://modrinth.com/mod/ender-zoology), [Variants & Ventures](https://modrinth.com/mod/variants-and-ventures), [Underground Worlds](https://modrinth.com/mod/underground-worlds) and [Fish of Thieves](https://modrinth.com/mod/fish-of-thieves) drop their heads as well. You don't need those mods to use Pop Off!.
- **🎨 Straight from the mob:** every head is cut out of the mob's own model and uses its own texture. It looks exactly like the real thing, with your resource pack too.
- **⚙️ Your rules:** set the drop chance per mob from 0% to 100%, or switch a mob off completely.
- **🧱 Real blocks:** place heads on the floor in 16 directions, or hang them on a wall, just like vanilla heads.
- **🎩 Wear them:** put a head on, and that mob notices you from half as far. Dispensers can put heads on for you.
- **🎵 Note blocks:** put a head on a note block and it plays that mob's sound.
- **⚡ Charged creepers:** they make any mob's head pop off, not only the ones vanilla knows. One per creeper.
- **🍀 Looting helps:** every level adds a bit to the chance.
- **🛡️ No grinder spam:** heads only drop when a player (or their wolf) made the kill, unless you decide otherwise.
- **💬 Commands:** change chances and every other setting without leaving the game.
- **🌐 Translated:** head names use the game's own mob names, with translations for 15 languages.
- **🪶 No library needed:** just the mod, plus Fabric API if you play on Fabric.

<a name="the-heads"></a>
<img src="branding/headers/the-heads.gif" alt="The heads" width="100%">

<img src="branding/screenshots/all-heads.png" alt="The heads Pop Off! adds" width="100%">

Creepers, zombies, skeletons, wither skeletons, piglins and the ender dragon drop the heads Minecraft already has. Every other mob gets a new one. You find them all in their own creative tab.

These are the chances the mod starts out with. You can change every one of them.

| Chance | Mobs |
| ---: | --- |
| **100%** | Creaking, ender dragon, warden, wither |
| **25%** | Elder guardian, giant, illusioner |
| **10%** | Allay, armadillo, axolotl, bat, bee, breeze, camel, camel husk, cat, copper golem, dolphin, donkey, endermite, evoker, fox, frog, ghast, goat, happy ghast, horse, llama, mooshroom, mule, nautilus, ocelot, panda, parrot, piglin brute, polar bear, ravager, skeleton horse, sniffer, trader llama, turtle, villager, wandering trader, wolf, zombie horse |
| **5%** | Blaze, bogged, cave spider, chicken, cod, cow, creeper, drowned, enderman, frostbite, glow squid, guardian, hoglin, husk, iron golem, parched, phantom, pig, piglin, pillager, pufferfish, rabbit, salmon, sheep, shulker, silverfish, skeleton, snow golem, spider, squid, stray, strider, sulfur cube, tadpole, tropical fish, vex, vindicator, witch, zoglin, zombie, zombie nautilus, zombie villager, zombified piglin |
| **1%** | Magma cube, slime |
| **0%** | Wither skeleton, because it already drops its skull 2.5% of the time in vanilla |

And these are for the mobs of [other mods](#compatibility), if you have them:

| Chance | Friends & Foes | Mutant Monsters | Illager Invasion | Promenade | BetterEnd | BetterNether | Ender Zoology | Variants & Ventures | Underground Worlds | Fish of Thieves |
| ---: | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| **100%** | | | Invoker | | | | | | | |
| **25%** | Wildfire | Mutant creeper, mutant enderman, mutant snow golem, mutant zombie | | | | | | | | |
| **10%** | Barnacle, copper golem, crab, glare, iceologer, illusioner, mauler, moobloom, penguin, rascal, tuff golem | Spider pig | Alchemist, archivist, firecaller, inquisitor, necromancer, sorcerer | Capybara | Cubozoa, dragonfly, silk moth | Firefly, flying pig, hydrogen jellyfish | Dire wolf, fallen mount, owl, wither cat, wither witch | | Abyssal guardian, jungle bee | Battlegill, devilfish, stormfish, wrecker |
| **5%** | | Creeper minion, endersoul clone | Basher, marauder, provoker, surrendered | Duck, lush creeper, sunken | End fish, shadow walker | Jungle skeleton, naga, skull | Concussion creeper, enderminy, fallen knight, infested zombie | Gelid, murk, thicket, verdant | Ashan, black recluse, frozen zombie, glow bogged, icy creeper, jungle zombie, spider hatchling, wrapped | Ancientscale, islehopper, plentifin, pondie, splashtail, wildsplash |
| **1%** | | | | | End slime | | | | | |
| **0%** | | Mutant skeleton, because it always leaves its skull behind when it falls apart | | | | | | | | |

Not every Minecraft version has every mob: the armadillo, bogged and breeze came in 1.21, the camel husk, copper golem, creaking, happy ghast, nautilus, parched and zombie nautilus are in 26.1 and up, the sulfur cube in 26.2 and the frostbite in 26.4. The copper golem of Friends & Foes is there up to 1.21.1, and the sunken of Promenade is called sunken skeleton on 1.20.1. The gelid of Variants & Ventures is there up to 26.3: on 26.4 that mod uses the frostbite instead. The abyssal guardian and glow bogged of Underground Worlds are in 26.1 and up, and its ashan is only in 1.20.1 and 1.21.1.

<a name="how-it-works"></a>
<img src="branding/headers/how-it-works.gif" alt="How it works" width="100%">

When a mob dies, the mod rolls the dice: the chance from the config, plus one percentage point for every level of Looting on your weapon. If you're lucky, the head drops with the rest of the loot.

A few mobs are special:

- **Ender dragon:** its head appears at the feet of the nearest player, so it can't fall into the portal.
- **Slimes, magma cubes and end slimes:** every one you kill can drop a head, small ones too. That's why their chance is low.
- **Charged creepers:** a mob they blow up always drops its head, even with a chance of 0%. Each creeper makes one head pop off, like in vanilla.
- **Babies** don't drop heads, just like they don't drop other loot.
- **Colours and types:** every mob has one head. A black sheep and a jungle villager drop the same heads as a white sheep and a plains villager.

The `doMobLoot` game rule (`mob_drops` in 26.x) also works for heads: no loot, no heads.

> [!TIP]
> Want a head for sure? Lead the mob to a creeper in a thunderstorm, and wait for the lightning.

<a name="installation"></a>
<img src="branding/headers/installation.gif" alt="Installation" width="100%">

1. Install [Fabric](https://fabricmc.net/use/), [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) for your Minecraft version.
2. Download Pop Off! for that version and loader from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/pop-off) and put it in your `mods` folder.
3. On Fabric you also need [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api). Forge and NeoForge need nothing else.

Playing multiplayer? The server and all players need the mod, because it adds blocks. The server's config decides about the drops.

<a name="supported-versions"></a>
<img src="branding/headers/supported-versions.gif" alt="Supported versions" width="100%">

These Minecraft versions have long-term support (**LTS**): they all get new features and bug fixes.

| Minecraft | Fabric | Forge | NeoForge | Java | Support |
| --- | :---: | :---: | :---: | :---: | --- |
| **26.x** (26.1 to 26.4.1) | ✅ | ✅ | ✅ | 25 | **LTS** |
| **1.21.1** | ✅ | ✅ | ✅ | 21 | **LTS** |
| **1.20.1** | ✅ | ✅ | ✅ ¹ | 17 | **LTS** |

¹ NeoForge for 1.20.1 runs Forge mods, so use the Forge file.

<a name="configuration"></a>
<img src="branding/headers/configuration.gif" alt="Configuration" width="100%">

The config is `config/popoff.toml`. It's created the first time you start the game with the mod. Save your changes and run `/popoff reload`, or restart.

```toml
[general]
# Set this to false to stop every head drop of this mod at once.
enabled = true
# Only drop heads when a player or their tamed wolf killed the mob, so mob grinders don't fill up with heads.
requirePlayerKill = true
# How much every level of Looting adds to the chance, in percentage points.
lootingBonus = 1.0
# Mobs blown up by a charged creeper always drop their head, one per creeper.
chargedCreepers = true

[mobs]
# enabled: set this to false and the mob never drops its head.
# chance: how often the mob drops its head, in percent (0 to 100).
chicken = { enabled = true, chance = 5.0 }
villager = { enabled = false, chance = 10.0 }
warden = { enabled = true, chance = 100.0 }
# ... and so on, for every mob
"friendsandfoes:crab" = { enabled = true, chance = 10.0 }
# ... and the mobs of supported mods that you have
```

In a hurry? `villager = false` and `chicken = 25` work too.

Operators can do the same in the game. For mobs of other mods, use the full name, like `friendsandfoes:crab`:

| Command | What it does |
| --- | --- |
| `/popoff mob <mob>` | Shows the settings of a mob |
| `/popoff mob <mob> enabled <true\|false>` | Switches the head of a mob on or off |
| `/popoff mob <mob> chance <0-100>` | Changes how often a mob drops its head |
| `/popoff mob <mob> reset` | Gives a mob the settings it started out with |
| `/popoff mod <mod> enabled <true\|false>` | Switches the heads of all mobs of a mod on or off |
| `/popoff mod <mod> chance <0-100>` | Changes how often every mob of a mod drops its head |
| `/popoff mod <mod> reset` | Gives every mob of a mod the settings it started out with |
| `/popoff all enabled <true\|false>` | Switches the heads of all mobs on or off |
| `/popoff all chance <0-100>` | Changes how often every mob drops its head |
| `/popoff all reset` | Gives every mob the settings it started out with |
| `/popoff general` | Shows the general settings |
| `/popoff general enabled <true\|false>` | Switches all head drops of this mod on or off at once |
| `/popoff general requirePlayerKill <true\|false>` | Changes whether a player or their wolf has to make the kill |
| `/popoff general lootingBonus <0-100>` | Changes how much every level of Looting adds to the chance |
| `/popoff general chargedCreepers <true\|false>` | Changes whether charged creepers make heads pop off |
| `/popoff general reset` | Gives the general settings what they started out with |
| `/popoff reload` | Reads the config file again |

For `<mod>` you can choose `minecraft`, for the mobs of the game itself, or a supported mod that you have, like `enderzoology`.

These commands save to the same file, and keep what you changed there. If the file has a mistake in it, a copy of it stays behind as `config/popoff.toml.bak`.

<a name="compatibility"></a>
<img src="branding/headers/compatibility.gif" alt="Compatibility" width="100%">

Mobs from these mods drop their own heads. This is what we tested it on:

| Mod | Heads | 1.20.1 | 1.21.1 | 26.1.2 | 26.2 | 26.3 | 26.4.1 |
| --- | ---: | --- | --- | --- | --- | --- | --- |
| Friends & Foes ([Fabric](https://modrinth.com/mod/friends-and-foes), [Forge and NeoForge](https://modrinth.com/mod/friends-and-foes-forge)) | 12, or 11 on 26.x | Fabric, Forge, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge |
| [Mutant Monsters](https://modrinth.com/mod/mutant-monsters) | 7, and the mutant skeleton's own skull | Fabric, Forge, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge |
| [Illager Invasion](https://modrinth.com/mod/illager-invasion) | 11 | Fabric, Forge, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | – | – |
| [Promenade](https://modrinth.com/mod/promenade) | 4 | Fabric | Fabric, NeoForge | Fabric, NeoForge | Fabric | Fabric, NeoForge | – |
| [BetterEnd](https://modrinth.com/mod/betterend) | 6 | Fabric | Fabric | Fabric | Fabric | Fabric, NeoForge | Fabric |
| [BetterNether](https://modrinth.com/mod/betternether) | 6 | Fabric | Fabric | Fabric | Fabric | Fabric, NeoForge | Fabric |
| [Ender Zoology](https://modrinth.com/mod/ender-zoology) | 9 | Fabric, Forge, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge |
| [Variants & Ventures](https://modrinth.com/mod/variants-and-ventures) | 4, or 3 on 26.4 | Fabric, Forge, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge |
| [Underground Worlds](https://modrinth.com/mod/underground-worlds) | 9, or 8 up to 1.21.1 | Fabric, Forge | Fabric, Forge, NeoForge | Fabric, Forge, NeoForge | Fabric, Forge, NeoForge | Fabric, Forge, NeoForge | – |
| [Fish of Thieves](https://modrinth.com/mod/fish-of-thieves) | 10 | Fabric, Forge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | Fabric, NeoForge | – |

A – means that the mod isn't out for that Minecraft version yet.

You don't need any of them. When you add one, its heads show up in the creative tab and its mobs in the config. Illusions of players in Friends & Foes don't drop heads, because there are no player heads in this mod. If you take a mod away, its heads disappear from your world, but your settings stay in the config.

Mobs from any other mod don't drop heads yet. Which one should be next? Tell us in an [issue](https://github.com/ISenseHostility/PopOff/issues).

Otherwise it gets along with other mods. It doesn't change loot tables, so data packs and mods that do keep working. Resource packs that change how a mob looks change its head as well.

For pack makers: all heads are in the item tag `minecraft:skulls` on Minecraft 1.21.1 and up, and in `minecraft:noteblock_top_instruments`.

<a name="faq"></a>
<img src="branding/headers/faq.gif" alt="FAQ" width="100%">

**Can I turn it off for one mob?**
Yes. Set `enabled = false` behind the mob in the config, or run `/popoff mob <mob> enabled false`.

**What happens to heads I already have when I turn a mob off?**
Nothing. You keep them, the mob just doesn't drop new ones.

**Why doesn't my mob farm give me heads?**
Heads only drop when a player makes the kill. Set `requirePlayerKill = false` if you do want them from grinders.

**Can I get player heads?**
Not with this mod. It's all about mobs.

**Can I add it to an existing world?**
Yes. There's no world generation, so nothing in your world changes. If you ever remove the mod, the heads you placed disappear.

**A translation is wrong or missing. Can I help?**
Please do! The texts are in [`shared/src/main/resources/assets/popoff/lang`](shared/src/main/resources/assets/popoff/lang). Open an issue or a pull request with your changes.

<a name="building-from-source"></a>
<img src="branding/headers/building.gif" alt="Building from source" width="100%">

Every Minecraft line has its own Gradle build in this repository, and they share as much code as they can:

| Folder | What's in it |
| --- | --- |
| [`shared/`](shared) | Code, translations and tests for every version |
| [`1.20.1/`](1.20.1), [`1.21.1/`](1.21.1), [`26.x/`](26.x) | One build per Minecraft line, with `common`, `fabric`, `forge` and `neoforge` projects |
| [`mod.properties`](mod.properties) | The mod's version, name and description |
| [`test/`](test) | A test that runs the built jars on real servers, for every version and loader |
| [`tools/`](tools) | The table of heads, and the scripts that work out their size and position |
| [`branding/`](branding) | Everything pixelated on this page |

You need JDK 21 for 1.20.1 and 1.21.1, and JDK 25 for 26.x. The jars end up in `<loader>/build/libs`.

```bash
cd 1.21.1 && ./gradlew build
```

The `26.x` build makes jars for the newest Minecraft version. Choose another one with `-Pmc`:

```bash
cd 26.x && ./gradlew build -Pmc=26.1
```

Once the jars are built, test them on real servers. This accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA) for those servers, and needs Python and Java 17, 21 and 25:

```bash
python3 test/servertest.py --accept-eula
```

Add `--mod friendsandfoes` to test the heads of that mod. The others are `mutantmonsters`, `illagerinvasion`, `promenade`, `betterend`, `betternether`, `enderzoology`, `variantsandventures`, `undergroundworlds` and `fishofthieves`.

<details>
<summary><b>Publishing a release</b></summary>

<br>

The [`Publish to CurseForge`](.github/workflows/publish-curseforge.yml) workflow builds the mod for every version and loader, and uploads the jars with the notes from [`CHANGELOG.md`](CHANGELOG.md).

One-time setup, in the repository's **Settings → Secrets and variables → Actions**:

1. Add the **secret** `CURSEFORGE_TOKEN`: an API token from [your CurseForge account](https://legacy.curseforge.com/account/api-tokens).
2. Add the **variable** `CURSEFORGE_PROJECT_ID`: the number under *About Project* on the CurseForge page.

For every release:

1. Change `mod_version` in [`mod.properties`](mod.properties) and add a section for it to [`CHANGELOG.md`](CHANGELOG.md).
2. Push a tag like `v1.0.0`, or start the workflow by hand from the **Actions** tab. By hand you can also pick the versions and loaders, and try it without uploading anything.

</details>

<a name="support"></a>
<img src="branding/headers/support.gif" alt="Support" width="100%">

Found a bug, or have an idea? Open an [issue](https://github.com/ISenseHostility/PopOff/issues). Please include your Minecraft version, your mod loader and a log if something crashed.

Pop Off! is available under the [MIT License](LICENSE). It isn't an official Minecraft product, and it isn't approved by or associated with Mojang or Microsoft.

<img src="branding/footer.gif" alt="Heads will roll" width="100%">
