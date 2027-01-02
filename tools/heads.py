"""The hand-written table of every head in Pop Off!.

generate.py turns it into one resolved heads.json per Minecraft version. Names that changed between
versions are written as "new|old", and the first one that exists in a version is used there.

    parts     model parts that make up the head; "?" marks one that not every version has
    texture   the same for a texture: without it, that layer is left out
    hide      parts inside those that are left out
    overhang  parts that are drawn, but don't count for the size of the block
    tilt      degrees to tip the head forward, for models that have their face on top
    squash    how much lower than its model the mob is drawn, like 0.5 for half as high
    note      the sound for note blocks, for mobs whose sounds aren't named entity.<mob>.<sound>
    late      drops the head a moment after the mob died, for mobs whose own explosion would destroy it
    size      the longest side of the head in pixels (default: as in the game, but 6 to 13)

Everything without a namespace is vanilla's. Mobs of other mods are at the end, one block per mod: there a namespace is
put in front of the mob, models, textures and sounds, unless they already have one (so "minecraft:" for vanilla's).
"""

HEADS = []

# Living things that don't drop a head
NO_HEAD = {
    "minecraft:armor_stand": "not a mob",
    "minecraft:mannequin": "looks like a player",
    "minecraft:player": "no player heads",
}


def layer(model, texture, parts="head", hide="", type="cutout", tint=None, glow=False):
    return dict(model=model if model == "cross" else named(model), texture=named(texture), parts=parts.split(), hide=hide.split(), type=type, tint=tint, glow=glow)


MOD = ""


def mod(name):
    """The heads below this are for the mobs of this mod."""
    global MOD
    MOD = name


def named(options):
    return "|".join(o if ":" in o or not MOD else f"{MOD}:{o}" for o in options.split("|"))


def entity_sound(name):
    space, _, sound = named(name).rpartition(":")
    return (space + ":" if space else "") + "entity." + sound


def head(mob, texture=None, parts="head", *more, model=None, chance=5, sound="ambient", hide="", type="cutout",
         tint=None, glow=False, overhang="", size=None, turn=0, tilt=0, squash=0, vanilla=None, skull=False, particle=None, note=None, late=False):
    layers = [] if vanilla else [layer(model or f"{mob}#main", texture, parts, hide, type, tint, glow), *more]
    name = mob.removesuffix("_skeleton") + "_skull" if skull else mob + "_head"
    HEADS.append(dict(mob=named(mob), id=None if vanilla else f"{MOD}_{name}" if MOD else name,
                      vanilla=vanilla and named(vanilla), chance=chance,
                      sound=named(note) if note else entity_sound(sound if "." in sound else f"{mob}.{sound}"), layers=layers,
                      overhang=overhang.split(), size=size, turn=turn, tilt=tilt, squash=squash, particle=particle, late=late))


def eyes(model, texture, parts="head", hide="", type="eyes"):
    return layer(model, texture, parts, hide, type)


HUMAN = "head hat?"
HORSE = "head upper_mouth"

head("allay", "allay/allay", type="translucent", glow=True, chance=10, sound="ambient_without_item")
head("armadillo", "armadillo/armadillo|armadillo", chance=10)
head("axolotl", "axolotl/axolotl_lucy", chance=10, sound="idle_air", overhang="top_gills left_gills right_gills", size=8)
head("bat", "bat/bat|bat", chance=10, overhang="right_ear left_ear")
head("bee", "bee/bee", "body", hide="stinger", chance=10, sound="loop", size=9)
head("blaze", "blaze/blaze|blaze", glow=True)
head("bogged", "skeleton/bogged", HUMAN, layer("bogged#outer", "skeleton/bogged_overlay", HUMAN), skull=True,
     overhang="mushrooms")
head("breeze", "breeze/breeze", "head", eyes("breeze#eyes|breeze#main", "breeze/breeze_eyes", "eyes", type="emissive"), type="translucent",
     hide="eyes", chance=10, sound="idle_ground")
head("camel", "camel/camel", hide="bridle? reins?", chance=10)
head("camel_husk", "camel/camel_husk", model="camel_husk#main|camel#main", chance=10)
head("cat", "cat/cat_tabby|cat/tabby", chance=10)
head("cave_spider", "spider/cave_spider", "head", eyes("spider#main", "spider/spider_eyes|spider_eyes"),
     model="cave_spider#main|spider#main", sound="spider.ambient", size=7)
head("chicken", "chicken/chicken_temperate|chicken", "head beak? red_thing?")
head("cod", "fish/cod", "head nose", sound="flop")
head("copper_golem", "copper_golem/copper_golem", "head", eyes("copper_golem#main", "copper_golem/copper_golem_eyes"),
     chance=10, sound="hurt")
head("cow", "cow/cow_temperate|cow/cow")
head("creaking", "creaking/creaking", "head", eyes("creaking#eyes|creaking#main", "creaking/creaking_eyes"), chance=100)
head("creeper", vanilla="creeper_head", sound="primed")
head("dolphin", "dolphin/dolphin|dolphin", chance=10)
head("donkey", "horse/donkey", HORSE, chance=10)
head("drowned", "zombie/drowned", HUMAN, layer("drowned#outer", "zombie/drowned_outer_layer", HUMAN))
head("elder_guardian", "guardian/guardian_elder|guardian_elder", "head", hide="tail0 tail? tail1? tail2?", chance=25,
     overhang=" ".join(f"spike{i}" for i in range(12)), size=13)
head("ender_dragon", vanilla="dragon_head", chance=100)
head("enderman", "enderman/enderman", HUMAN, eyes("enderman#main", "enderman/enderman_eyes", HUMAN))
head("endermite", "endermite/endermite|endermite", "segment0 segment1", chance=10)
head("evoker", "illager/evoker", hide="hat? left_shoulder?", chance=10)
head("fox", "fox/fox", chance=10)
head("frog", "frog/frog_temperate|frog/temperate_frog", chance=10)
head("frostbite", "zombie/frostbite", HUMAN, layer("frostbite#outer", "zombie/frostbite_outer_layer", HUMAN))
head("ghast", "ghast/ghast", "body", chance=10)
head("giant", vanilla="zombie_head", chance=25, sound="zombie.ambient")
head("glow_squid", "squid/glow_squid", "body", glow=True, model="glow_squid#main|squid#main")
head("goat", "goat/goat", chance=10, overhang="right_horn left_horn")
head("guardian", "guardian/guardian|guardian", "head", hide="tail0 tail? tail1? tail2?", size=10,
     overhang=" ".join(f"spike{i}" for i in range(12)))
head("happy_ghast", "ghast/happy_ghast", "body", chance=10)
head("hoglin", "hoglin/hoglin", overhang="right_ear left_ear")
head("horse", "horse/horse_brown", HORSE, chance=10)
head("husk", "zombie/husk", HUMAN)
head("illusioner", "illager/illusioner", chance=25, hide="left_shoulder?")
head("iron_golem", "iron_golem/iron_golem", sound="hurt")
head("llama", "llama/llama_creamy|llama/creamy", chance=10)
head("magma_cube", "slime/magmacube", "cube0 cube1 cube2 cube3 cube4 cube5 cube6 cube7 inside_cube", glow=True, chance=1,
     sound="squish")
head("mooshroom", "cow/mooshroom_red|cow/red_mooshroom", "head", layer("cross", "block/red_mushroom", "0,0,-11"),
     chance=10, sound="cow.ambient")
head("mule", "horse/mule", HORSE, chance=10)
head("nautilus", "nautilus/nautilus", "shell body", chance=10, turn=180)
head("ocelot", "cat/ocelot", chance=10)
head("panda", "panda/panda", chance=10)
head("parched", "skeleton/parched", HUMAN, skull=True)
head("parrot", "parrot/parrot_red_blue", chance=10, overhang="feather")
head("phantom", "phantom/phantom|phantom", "head", eyes("phantom#main", "phantom/phantom_eyes|phantom_eyes"))
head("pig", "pig/pig_temperate|pig/pig")
head("piglin", vanilla="piglin_head")
head("piglin_brute", "piglin/piglin_brute", HUMAN, chance=10)
head("pillager", "illager/pillager", hide="hat? left_shoulder?")
head("polar_bear", "bear/polarbear", chance=10)
head("pufferfish", "fish/pufferfish", " ".join(f"{a}_{b}_fin" for a in ("top", "bottom") for b in ("front", "middle", "back"))
     + " " + " ".join(f"{a}_{b}_fin" for a in ("left", "right") for b in ("front", "back", "blue")) + " body",
     model="pufferfish_big#main", sound="blow_out")
head("rabbit", "rabbit/rabbit_brown|rabbit/brown", "head right_ear? left_ear? nose?")
head("ravager", "illager/ravager", chance=10, overhang="right_horn left_horn")
head("salmon", "fish/salmon", "head", sound="flop")
head("sheep", "sheep/sheep", "head", layer("sheep#wool|sheep#fur", "sheep/sheep_wool|sheep/sheep_fur"))
head("shulker", "shulker/shulker", chance=5)
head("silverfish", "silverfish/silverfish|silverfish", "segment0 segment1 segment2 layer2")
head("skeleton", vanilla="skeleton_skull")
head("skeleton_horse", "horse/horse_skeleton", HORSE, chance=10)
HEADS[-1]["id"] = "skeleton_horse_skull"
head("slime", "slime/slime", "cube left_eye right_eye mouth", layer("slime#outer", "slime/slime", "cube", type="translucent"),
     chance=1, sound="squish")
head("sniffer", "sniffer/sniffer", chance=10, sound="idle", overhang="right_ear left_ear")
head("snow_golem", "snow_golem/snow_golem|snow_golem")
head("spider", "spider/spider", "head", eyes("spider#main", "spider/spider_eyes|spider_eyes"))
head("squid", "squid/squid", "body")
head("stray", "skeleton/stray", HUMAN, layer("stray#outer", "skeleton/stray_overlay", HUMAN), skull=True)
head("strider", "strider/strider", "body", overhang=" ".join(f"{a}_{b}_bristle" for a in ("left", "right") for b in ("top", "middle", "bottom")))
head("sulfur_cube", "sulfur_cube/sulfur_cube_inner", "cube",
     layer("sulfur_cube#main", "sulfur_cube/sulfur_cube_outer", "cube", type="translucent"), model="sulfur_cube#inner",
     type="translucent", sound="squish", size=9)
head("tadpole", "tadpole/tadpole", "body", sound="flop")
head("trader_llama", "llama/llama_creamy|llama/creamy", "head",
     layer("llama#decor", "equipment/llama_body/trader_llama|llama/decor/trader_llama"), model="llama#main", chance=10,
     sound="llama.ambient")
head("tropical_fish", "fish/tropical_a", "body top_fin left_fin right_fin",
     layer("tropical_fish_small#pattern", "fish/tropical_a_pattern_1", "body top_fin left_fin right_fin", tint="F9FFFE"),
     model="tropical_fish_small#main", tint="F9801D", sound="flop", particle="orange_concrete")
head("turtle", "turtle/turtle|turtle/big_sea_turtle", chance=10, sound="ambient_land")
head("vex", "illager/vex", type="translucent", glow=True)
head("villager", "villager/villager", hide="hat", chance=10)
head("vindicator", "illager/vindicator", hide="hat? left_shoulder?")
head("wandering_trader", "wandering_trader/wandering_trader|wandering_trader", hide="hat_rim", chance=10)
head("warden", "warden/warden", "head", eyes("warden#main", "warden/warden_bioluminescent_layer", type="emissive"),
     chance=100, overhang="right_tendril left_tendril", size=11)
head("witch", "witch/witch|witch", overhang="hat_rim? hat2")
head("wither", "wither/wither", "center_head", chance=100)
head("wither_skeleton", vanilla="wither_skeleton_skull", chance=0)
head("wolf", "wolf/wolf", "real_head", chance=10)
head("zoglin", "hoglin/zoglin", overhang="right_ear left_ear")
head("zombie", vanilla="zombie_head")
head("zombie_horse", "horse/horse_zombie", HORSE, chance=10)
head("zombie_nautilus", "nautilus/zombie_nautilus", "shell body", turn=180)
head("zombie_villager", "zombie_villager/zombie_villager", "head hat?", hide="hat_rim?")
head("zombified_piglin", "piglin/zombified_piglin", HUMAN)

mod("friendsandfoes")
head("barnacle", "barnacle/barnacle", "head", chance=10)
head("copper_golem", "copper_golem/copper_golem", chance=10, sound="hurt", overhang="rod")
head("crab", "crab/crab", "body", hide="leftClaw rightClaw", chance=10, sound="hurt")
head("glare", "glare/glare", "head", chance=10)
head("iceologer", "illager/iceologer", "head", chance=10)
head("illusioner", "illusioner/illusioner", "head", chance=10, sound="minecraft:illusioner.ambient")
head("mauler", "mauler/mauler_badlands", "head", chance=10, sound="growl")
head("moobloom", "moobloom/moobloom_buttercup", "head", layer("cross", "friendsandfoes:block/buttercup", "0,0,-11"),
     chance=10, sound="minecraft:cow.ambient")
head("penguin", "penguin/penguin", "head", chance=10)
head("rascal", "rascal/rascal", "head", chance=10)
head("tuff_golem", "tuff_golem/tuff_golem", "body", hide="leftArm rightArm", chance=10, sound="hurt")
head("wildfire", "wildfire/wildfire", "head", model="wildfire_crown#main", chance=25, glow=True)
NO_HEAD["friendsandfoes:player_illusion"] = "looks like a player"

mod("mutantmonsters")
# Not "eyes" for things that glow: up to 1.21.1 those ignore the transparency of the texture
head("creeper_minion", "minecraft:creeper/creeper", size=6)
head("endersoul_clone", "endersoul", HUMAN, type="emissive", tint="E64DFF", sound="endersoul_clone.death")
head("mutant_creeper", "mutant_creeper", chance=25, tilt=90)
head("mutant_enderman", "mutant_enderman/mutant_enderman", "head",
     eyes("mutant_enderman#main", "mutant_enderman/mutant_enderman_eyes|mutant_enderman/eyes", type="emissive"),
     chance=25)
# Falls apart when it dies, and its skull can always be picked up from the remains
head("mutant_skeleton", vanilla="mutant_skeleton_skull", chance=0)
head("mutant_snow_golem", "mutant_snow_golem/mutant_snow_golem", "head", chance=25, sound="hurt")
head("mutant_zombie", "mutant_zombie", chance=25, size=10)
head("spider_pig", "spider_pig|spider_pig/spider_pig", chance=10, size=11)

mod("illagerinvasion")
# Up to 1.21.1 most of these use a model of vanilla, or share one with each other. The hats that the mod itself hides are left out.
head("alchemist", "alchemist", model="alchemist#main|brim_hat_illager#main", chance=10, sound="minecraft:illusioner.ambient",
     overhang="brim?")
# "book" is the archivist, and "main" the book it reads: the mod mixed up the names
head("archivist", "archivist", model="archivist#book|minecraft:evoker#main", chance=10)
head("basher", "basher", model="basher#main|minecraft:vindicator#main", hide="hat?", sound="idle")
head("firecaller", "firecaller", model="firecaller#main|staff_illager#main", chance=10, sound="idle")
head("inquisitor", "inquisitor", model="inquisitor#main|armored_illager#main", hide="hat?", chance=10,
     sound="illager_brute.ambient")
head("invoker", "invoker", "head", eyes("invoker#main|caped_illager#main", "invoker_gold", type="emissive"),
     model="invoker#main|caped_illager#main", chance=100)
head("marauder", "marauder|savager", model="marauder#main|minecraft:vindicator#main", hide="hat?",
     sound="minecraft:pillager.ambient")
head("necromancer", "necromancer", model="necromancer#main|minecraft:evoker#main", hide="hat?", chance=10,
     sound="minecraft:illusioner.ambient")
head("provoker", "provoker", model="provoker#main|minecraft:illusioner#main", sound="idle")
head("sorcerer", "sorcerer", model="sorcerer#main|hat_illager#main", chance=10, sound="idle",
     overhang="lower_hat? middle_hat? upper_hat?")
head("surrendered", "surrendered", HUMAN, model="surrendered#main|minecraft:skeleton#main")

mod("promenade")
# On 1.20.1 its eyes have a texture of their own
head("capybara", "capybara/brown/normal|capybara/brown", "head", layer("capybara#main", "capybara/brown/eyes/regular/open?"),
     chance=10, overhang="right_ear left_ear")
head("duck", "duck/pekin", "head beak?")
head("lush_creeper", "lush_creeper/base", "head", layer("lush_creeper#outer", "lush_creeper/overlay", "head"),
     sound="minecraft:creeper.primed")
# The hat is the coral on their head
head("sunken", "sunken/fire", HUMAN, overhang="hat")
# Its name in 1.20.1
head("sunken_skeleton", "sunken_skeleton/fire", HUMAN, overhang="hat")

mod("betterend")
# The bell, without the tentacles
head("cubozoa", "cubozoa/cubozoa", "body", eyes("cubozoa#main", "cubozoa/cubozoa_glow", "body", " ".join(f"tentacle_center_{i}" for i in range(1, 5))),
     hide=" ".join(f"tentacle_center_{i}" for i in range(1, 5)), type="translucent", chance=10, sound="minecraft:salmon.flop")
head("dragonfly", "dragonfly", "head", eyes("dragonfly#main", "dragonfly_glow"), chance=10, note="betterend.entity.dragonfly")
head("end_fish", "end_fish/end_fish_0", "body", eyes("endfish#main", "end_fish/end_fish_0_glow", "body", "tail_fin"), model="endfish#main",
     hide="tail_fin", overhang="top_fin bottom_fin right_fin left_fin", sound="minecraft:tropical_fish.flop", size=8)
head("end_slime", "end_slime/end_slime", "body right_eye left_eye mouth crop",
     eyes("endslime#main", "end_slime/end_slime_glow", "right_eye left_eye mouth"),
     layer("endslime_shell#main", "end_slime/end_slime", "body", type="translucent", tint="A0FFFFFF"),
     model="endslime#main", chance=1, sound="minecraft:slime.squish", overhang="crop")
head("shadow_walker", "shadow_walker", HUMAN, model="minecraft:player#main", note="betterend.entity.shadow_walker")
# Only makes a sound when it goes into its hive
head("silk_moth", "silk_moth", "head", model="silkmoth#main", chance=10, note="minecraft:block.beehive.enter",
     overhang="tendril_r_r1 tendril_r_r2")

mod("betternether")
# Every firefly has its own bright colour, and the mod draws its glow twice
head("firefly", "firefly", "body", *[layer("firefly#main", "firefly", "glow", type="translucent", tint="FFE640", glow=True)] * 2,
     hide="tail", chance=10, note="betternether.mob.firefly.fly", glow=True)
head("flying_pig", "flying_pig", "head", chance=10, sound="minecraft:pig.ambient", overhang="right_ear left_ear")
head("hydrogen_jellyfish", "jellyfish", "body", model="hydrogen_jelly#main", hide=" ".join(f"leg_1_{i} wing_{i}" for i in range(8)),
     chance=10, note="betternether.mob.jellyfish", glow=True, late=True)
head("jungle_skeleton", "jungle_skeleton", HUMAN, sound="minecraft:skeleton.ambient", overhang=" ".join(f"leave_{i}" for i in range(4)))
head("naga", "naga", "head", note="betternether.mob.naga_idle")
head("skull", "skull", "head", layer("skull#main", "skull_glow", type="translucent", glow=True), sound="minecraft:skeleton.ambient")
NO_HEAD["betternether:naga_projectile"] = "what a naga shoots"

mod("enderzoology")
# The infested zombie, its eye and the goo on it all use the same model. It doesn't make a sound until it gets hurt,
# and neither does the fallen knight.
INFESTED = "infested_zombie#main|ender_infested_zombie#main"
head("concussion_creeper", "creeper/concussion_creeper", "head", sound="minecraft:creeper.primed")
head("dire_wolf", "wolf/dire_wolf", "real_head", chance=10, sound="howl")
# The mod squashes the model of an enderman
head("enderminy", "enderminy/enderminy", HUMAN, eyes("enderminy#main", "enderminy/enderminy_eyes", HUMAN),
     sound="minecraft:enderman.ambient", squash=0.5)
head("fallen_knight", "skeleton/fallen_knight", HUMAN, sound="minecraft:skeleton.hurt", particle="green_terracotta")
head("fallen_mount", "horse/fallen_mount|minecraft:horse/horse_zombie", HORSE, chance=10, sound="minecraft:zombie_horse.ambient")
head("infested_zombie", "zombie/infested_zombie|zombie/ender_infested_zombie", HUMAN,
     layer(INFESTED, "zombie/infested_zombie_outer_layer|zombie/ender_infested_zombie_outer_layer", HUMAN),
     eyes(INFESTED, "zombie/infested_zombie_eye|zombie/ender_infested_zombie_eye", HUMAN), model=INFESTED,
     sound="minecraft:zombie.hurt", particle="green_terracotta")
head("owl", "owl/owl|owl", "head", eyes("owl#eyes", "owl/owl_eyes?"), chance=10, sound="hoot", overhang="right_ear left_ear",
     particle="brown_terracotta")
head("wither_cat", "cat/wither_cat", "head", chance=10, sound="minecraft:cat.ambient")
head("wither_witch", "wither_witch", chance=10, sound="minecraft:witch.ambient", overhang="hat_rim? hat2?")

mod("variantsandventures")
# Up to 26.3: after that the mod uses the frostbite of vanilla
head("gelid", "gelid/gelid", HUMAN, layer("gelid#outer", "gelid/gelid_overlay", HUMAN))
# The coral grows on top of its head
head("murk", "murk/murk_red", HUMAN, overhang="corals")
head("thicket", "thicket/thicket", HUMAN, layer("thicket#outer", "thicket/thicket_overlay", HUMAN), particle="green_terracotta")
head("verdant", "verdant/verdant", HUMAN)

mod("undergroundworlds")
# These all use a model of vanilla, except the jungle bee. The spiders don't have the same size as in vanilla.
# The guardian and the glow bogged are there from 26.1 on, and the ashan before that.
SPIDER_EYES = eyes("minecraft:spider#main", "minecraft:spider/spider_eyes|minecraft:spider_eyes")
head("abyssal_guardian", "abyssal_guardian", "head", model="minecraft:guardian#main", hide="tail0 tail? tail1? tail2?", size=10, chance=10,
     overhang=" ".join(f"spike{i}" for i in range(12)), sound="minecraft:guardian.ambient")
head("ashan", "ashan", HUMAN, model="minecraft:skeleton#main", sound="minecraft:skeleton.ambient")
head("black_recluse", "black_recluse", "head", SPIDER_EYES, model="minecraft:spider#main", sound="minecraft:spider.ambient", size=9)
head("frozen_zombie", "frozen_zombie", HUMAN, model="minecraft:zombie#main", sound="minecraft:zombie.ambient")
head("glow_bogged", "glow_bogged", HUMAN, layer("minecraft:bogged#outer", "glow_bogged_overlay", HUMAN, glow=True), model="minecraft:bogged#main",
     glow=True, overhang="mushrooms", sound="minecraft:bogged.ambient")
head("icy_creeper", "icy_creeper", "head", model="minecraft:creeper#main", sound="minecraft:creeper.primed")
# Only makes a sound when it gets hurt
head("jungle_bee", "jungle_bee", "body", hide="stinger", chance=10, sound="minecraft:bee.hurt", size=9)
head("jungle_zombie", "jungle_zombie", HUMAN, model="minecraft:zombie#main", sound="minecraft:zombie.ambient")
head("spider_hatchling", "minecraft:spider/spider", "head", SPIDER_EYES, model="minecraft:spider#main", sound="minecraft:spider.ambient", size=6)
head("wrapped", "wrapped", HUMAN, model="minecraft:zombie#main", sound="minecraft:husk.ambient")

mod("fishofthieves")
# Their snouts are loose, tilted boxes and some have their eyes on the body, so this is the front half: everything but the tail.
# Every fish has more colours. These are the first ones.
FISH = dict(parts="main", hide="body_back", sound="flop", overhang=" ".join(f"{a}{b}_fin_r1" for a in ("", "top_", "bottom_") for b in ("left", "right")))
head("ancientscale", "ancientscale/almond", **FISH)
head("battlegill", "battlegill/jade", chance=10, **FISH)
head("devilfish", "devilfish/ashen", chance=10, **FISH)
head("islehopper", "islehopper/stone", **FISH)
head("plentifin", "plentifin/olive", **FISH)
head("pondie", "pondie/charcoal", **FISH)
head("splashtail", "splashtail/ruby", **FISH)
head("stormfish", "stormfish/ancient", chance=10, **FISH)
head("wildsplash", "wildsplash/russet", **FISH)
# With the light it fishes with
head("wrecker", "wrecker/rose", "main", eyes("wrecker#main", "wrecker/rose_bulb", "main", "body_back"), chance=10,
     hide="body_back", sound="flop", overhang=FISH["overhang"] + " bulb")
