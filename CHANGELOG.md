# Changelog

Every version of the mod is for all supported Minecraft versions and loaders.

## 1.0.5

Heads from Underground Worlds and Fish of Thieves, and commands for the general settings.

- 🕸️ **Underground Worlds:** 9 new heads on Minecraft 26.1.2, 26.2 and 26.3, for the abyssal guardian, black recluse, frozen zombie, glow bogged, icy creeper, jungle bee, jungle zombie, spider hatchling and wrapped. On 1.20.1 and 1.21.1 there are 8: that version of the mod has the ashan, but not the abyssal guardian and the glow bogged.
- 🐟 **Fish of Thieves:** 10 new heads on Minecraft 1.20.1, 1.21.1, 26.1.2, 26.2 and 26.3, for the ancientscale, battlegill, devilfish, islehopper, plentifin, pondie, splashtail, stormfish, wildsplash and wrecker. The wrecker keeps its light.
- 🧩 Both work on Fabric, on Forge for Minecraft 1.20.1, and on NeoForge for the other versions. Underground Worlds also works on Forge for those. Like with the other mods, their heads only show up when you have the mod.
- 💬 `/popoff general` shows and changes the settings that count for every mob, which you could only change in the config file before: `enabled`, `requirePlayerKill`, `lootingBonus` and `chargedCreepers`. For example, `/popoff general requirePlayerKill false` lets mob grinders drop heads. `/popoff general reset` brings back the settings the mod started out with.

## 1.0.4

Heads from Ender Zoology and Variants & Ventures, and commands for all mobs of one mod.

- 🦉 **Ender Zoology:** 9 new heads, for the concussion creeper, dire wolf, enderminy, fallen knight, fallen mount, infested zombie, owl, wither cat and wither witch.
- 🧊 **Variants & Ventures:** 4 new heads, for the gelid, murk, thicket and verdant. On 26.4 there are 3, because that mod uses the vanilla frostbite instead of the gelid there.
- 🧩 Both work on every Minecraft version Pop Off! supports: on Fabric and NeoForge, and on Forge for Minecraft 1.20.1. Like with the other mods, their heads only show up when you have the mod.
- 💬 `/popoff mod <mod>` changes the chance of all mobs of one mod, switches them on or off, or resets them. Use `minecraft` for the mobs of the game itself.
- 🐛 Fixed: some editors, like older versions of Notepad, put an invisible mark at the start of a file. `config/popoff.toml` then seemed to have a mistake in line 1. Now it just works.

## 1.0.3

Heads from the End and the Nether, and commands that respect your config file.

- 🌌 **BetterEnd:** 6 new heads, for the cubozoa, dragonfly, end fish, end slime, shadow walker and silk moth.
- 🔥 **BetterNether:** 6 new heads, for the firefly, flying pig, hydrogen jellyfish, jungle skeleton, naga and skull.
- 🧩 Both work on every Minecraft version Pop Off! supports: on Fabric, and on NeoForge for Minecraft 26.3. Like with the other mods, their heads only show up when you have the mod.
- 🐛 Fixed: `/popoff mob` and `/popoff all` threw away changes you had saved in `config/popoff.toml` but not reloaded yet. Now they read the file first.
- 🐛 Fixed: the same commands also threw away lines with a mistake in them. Now your old file is kept as `config/popoff.toml.bak`, so you can still fix them.

## 1.0.2

More heads from other mods, and commands to change every mob at once.

- 🏹 **Illager Invasion:** 11 new heads on Minecraft 1.20.1, 1.21.1, 26.1.2 and 26.2, for the alchemist, archivist, basher, firecaller, inquisitor, invoker, marauder, necromancer, provoker, sorcerer and surrendered. The invoker is a boss, so it always drops its head.
- 🦆 **Promenade:** 4 new heads on Minecraft 1.20.1, 1.21.1, 26.1.2, 26.2 and 26.3, for the capybara, duck, lush creeper and sunken (the sunken skeleton on 1.20.1).
- 💬 `/popoff all` changes the chance of every mob in one go, or switches all of them on or off.
- ↩️ `/popoff mob <mob> reset` and `/popoff all reset` bring back the settings the mod started out with.
- 🐛 Fixed: if you had only written `"friendsandfoes:crab" = false` in the config, and didn't have that mod, its chance became 0% the next time the mod saved the file. Now it keeps its normal chance.

## 1.0.1

Heads for the mobs of other mods, starting with two of them.

- 🧩 **Friends & Foes:** 12 new heads on Minecraft 1.20.1 and 1.21.1, for the barnacle, copper golem, crab, glare, iceologer, illusioner, mauler, moobloom, penguin, rascal, tuff golem and wildfire. On 26.1 and up there are 11, because the copper golem is a vanilla mob there.
- 🧟 **Mutant Monsters:** 7 new heads, for the mutant creeper, mutant enderman, mutant snow golem, mutant zombie, creeper minion, endersoul clone and spider pig. The mutant skeleton uses the skull that mod already has. It always leaves that behind when it falls apart, so its extra chance starts at 0%.
- ⚙️ Every one of those mobs has its own switch and chance in `config/popoff.toml`, and works with `/popoff mob`. Your current settings stay as they are.
- 🪶 The other mods are optional. Their heads only show up in the game when you have the mod.

## 1.0.0

The first release: every mob in Minecraft can lose its head.

- 💀 Heads for every vanilla mob that didn't have one yet, made from the mob's own model and texture. Creepers, zombies, skeletons, piglins and the ender dragon drop the heads the game already has.
- ⚙️ A drop chance for every mob in `config/popoff.toml`, and a switch to turn a mob off.
- 🧱 Place heads on the floor or on a wall, wear them, put them on a note block, or let a dispenser put them on.
- ⚡ Charged creepers make any mob's head pop off.
- 💬 `/popoff mob` changes a mob's settings in the game, and `/popoff reload` reads the config again.
- 🌐 Translated into 15 languages.
- 🧩 For Fabric, Forge and NeoForge on Minecraft 1.20.1 (LTS), 1.21.1 (LTS) and 26.1 to 26.4.1 (LTS).
