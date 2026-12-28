#!/usr/bin/env python3
"""Resolves the table in heads.py for one Minecraft version and writes its heads.json.

    generate.py <models.json> <client.jar> <output.json>

models.json comes from DumpModels.java. Only names, sizes and texture paths end up in the output:
the models and textures themselves are always the ones from the player's own game.
"""
import io
import json
import math
import sys
import zipfile

from PIL import Image

from heads import HEADS

PARTICLES = [f"{c}_{m}" for m in ("terracotta", "concrete", "wool") for c in
             ("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan",
              "purple", "blue", "brown", "green", "red", "black")] + ["bone_block_side", "soul_sand", "snow", "terracotta"]


def matmul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def rotation(x, y, z):
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return matmul(matmul([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]], [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]),
                  [[1, 0, 0], [0, cx, -sx], [0, sx, cx]])


def find(part, name, path=()):
    """All paths to parts with this name."""
    found = []
    for child, value in part["children"].items():
        if child == name:
            found.append(path + (child,))
        found += find(value, name, path + (child,))
    return found


def resolve(root, names, what, within=None):
    paths = []
    for name in names:
        optional, name = name.endswith("?"), name.rstrip("?")
        hits = [p for p in find(root, name) if within is None or any(p[:len(w)] == w for w in within)]
        if not hits and not optional:
            raise SystemExit(f"{what}: no part '{name}'")
        paths += hits
    # A part inside another chosen part is already covered by it.
    return [p for p in dict.fromkeys(paths) if not any(p != q and p[:len(q)] == q for q in paths)]


def boxes(root, paths, hidden):
    """The corners of every cube that is drawn, with the rotations of the parents removed."""
    corners = []

    def walk(part, path, rot, pos):
        for x1, y1, z1, x2, y2, z2 in part["cubes"]:
            for c in ((x, y, z) for x in (x1, x2) for y in (y1, y2) for z in (z1, z2)):
                corners.append(tuple(pos[i] + sum(rot[i][k] * c[k] for k in range(3)) for i in range(3)))
        for name, child in part["children"].items():
            if path + (name,) not in hidden:
                enter(child, path + (name,), rot, pos, False)

    def enter(part, path, rot, pos, chosen):
        x, y, z, xr, yr, zr, scale = part["pose"]
        pos = tuple(pos[i] + sum(rot[i][k] * (x, y, z)[k] for k in range(3)) for i in range(3))
        rot = matmul(rot, rotation(0 if chosen else xr, yr, zr))
        walk(part, path, [[v * scale for v in row] for row in rot], pos)

    for path in paths:
        part, pos = root, [0.0, 0.0, 0.0]
        for name in path[:-1]:
            part = part["children"][name]
            pos = [pos[i] + part["pose"][i] for i in range(3)]
        enter(part["children"][path[-1]], path, [[1, 0, 0], [0, 1, 0], [0, 0, 1]], tuple(pos), True)
    return corners


def bounds(corners):
    return [min(c[i] for c in corners) for i in range(3)] + [max(c[i] for c in corners) for i in range(3)]


def average(image):
    pixels = [p for p in zip(*[iter(image.convert("RGBA").tobytes())] * 4) if p[3] > 128]
    return [sum(p[i] for p in pixels) / len(pixels) for i in range(3)] if pixels else [128, 128, 128]


def main(models, jar, output):
    models = json.load(open(models))
    jar = zipfile.ZipFile(jar)
    names = set(jar.namelist())
    entities = {k.split(".")[2] for k in json.load(jar.open("assets/minecraft/lang/en_us.json")) if k.startswith("entity.minecraft.")}

    def texture(options, folder="entity/"):
        for option in options.split("|"):
            path = f"textures/{folder}{option}.png"
            if f"assets/minecraft/{path}" in names:
                return path
        raise SystemExit(f"no texture {options}")

    def image(path):
        return Image.open(io.BytesIO(jar.read(f"assets/minecraft/{path}")))

    colours = {p: average(image(f"textures/block/{p}.png")) for p in PARTICLES if f"assets/minecraft/textures/block/{p}.png" in names}
    lines = []
    for h in HEADS:
        if h["mob"] not in entities:
            continue
        out = {"mob": h["mob"], "chance": h["chance"], "sound": "entity." + h["sound"]}
        if h["vanilla"]:
            lines.append(json.dumps(out | {"vanilla": h["vanilla"]}))
            continue
        layers, solid, full = [], [], []
        for l in h["layers"]:
            if l["model"] == "cross":
                x, y, z = map(float, "".join(l["parts"]).split(","))
                layers.append({"texture": texture(l["texture"], ""), "cross": [x, y, z]})
                box = [(x + a, y - b, z + c) for a in (-4, 4) for b in (0, 8) for c in (-4, 4)]
                full += box
                continue
            model = next((m for m in l["model"].split("|") if "minecraft:" + m in models), None)
            if not model:
                raise SystemExit(f"{h['mob']}: no model {l['model']}")
            root = models["minecraft:" + model]
            paths = resolve(root, l["parts"], h["mob"])
            hidden = resolve(root, l["hide"], h["mob"], paths) if l["hide"] else []
            overhang = [p for n in h["overhang"] for p in find(root, n.rstrip("?")) if any(p[:len(w)] == w for w in paths)]
            solid += boxes(root, [p for p in paths if p not in overhang], hidden + overhang)
            full += boxes(root, paths, hidden)
            entry = {"model": model, "texture": texture(l["texture"]), "parts": ["/".join(p) for p in paths]}
            if hidden:
                entry["hidden"] = ["/".join(p) for p in hidden]
            if l["type"] != "cutout":
                entry["type"] = l["type"]
            if l["tint"]:
                entry["tint"] = l["tint"]
            if l["glow"]:
                entry["glow"] = True
            layers.append(entry)
        b, f = bounds(solid), bounds(full)
        size = [b[i + 3] - b[i] for i in range(3)]
        longest = max(size)
        scale = h["size"] / longest if h["size"] else 13 / longest if longest > 13 else 6 / longest if longest < 6 else 1
        w, y, d = (s * scale for s in size)
        # How the head fits in an inventory slot, seen from the corner like every other block.
        fw, fh, fd = ((f[i + 3] - f[i]) * scale for i in range(3))
        # Parts that stick out may reach the edge of the slot, but shouldn't shrink the head to nothing.
        fw, fh, fd = min(fw, w * 1.7), min(fh, y * 1.7), min(fd, d * 1.7)
        wide, high = (fw + fd) * math.sqrt(0.5), fh * math.cos(math.radians(30)) + (fw + fd) * math.sqrt(0.5) * 0.5
        gui = min(15 / wide, 15 / high, 1.6)
        particle = h["particle"]
        if not particle:
            colour = average(image(layers[0]["texture"]))
            particle = min(colours, key=lambda p: sum((a - b) ** 2 for a, b in zip(colours[p], colour)))
        r = lambda v: round(v, 3) + 0.0
        out |= {"id": h["id"], "size": [r(w), r(y), r(d)], "scale": r(scale),
                "offset": [r(-(b[0] + b[3]) / 2 * scale), r(-b[4] * scale), r(-(b[2] + b[5]) / 2 * scale)]}
        if h["turn"]:
            out["turn"] = h["turn"]
        out |= {"gui": [r(gui), r((8 - fh / 2) * math.cos(math.radians(30)) * gui)], "particle": particle, "layers": layers}
        lines.append(json.dumps(out))
    open(output, "w").write("[\n" + ",\n".join("  " + l for l in lines) + "\n]\n")
    print(f"{output}: {len(lines)} mobs, {sum('layers' in l for l in lines)} new heads")


main(*sys.argv[1:4])
