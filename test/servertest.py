#!/usr/bin/env python3
"""Tests the built jars on real dedicated servers, for every supported Minecraft version and loader.

    servertest.py --accept-eula [--minecraft 26.4.x 1.21.1] [--loader fabric] [--jars <folder>] [--jobs 3]
                  [--mod friendsandfoes]

With --mod it installs that mod and what it needs on every version and loader it's out for, and also tests that mod's
mobs and heads. mods.json has the supported mods: for every version and loader the Modrinth IDs of the files to install.

Which jars there have to be comes from .github/curseforge.json, and the versions of the loaders come from the
properties files of the builds. Servers go in build/servertest/<version>-<loader>, where log.txt has their output.
--accept-eula means that you agree to the Minecraft EULA (https://aka.ms/MinecraftEULA). Needs Python 3.9 and Java 17,
21 and 25 in /usr/lib/jvm (or JAVA_17_HOME, JAVA_21_HOME and JAVA_25_HOME). Ends with "Everything passed." or a list
of what failed.
"""
import argparse
import glob
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import threading
import time
import urllib.request
from collections import Counter
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
WORK = ROOT / 'build' / 'servertest'
MODS = json.loads((ROOT / 'test' / 'mods.json').read_text())
FABRIC_INSTALLER = '1.1.0'
# The last NeoForge for 1.20.1 that is still a drop-in for Forge. It runs the Forge jar.
NEOFORGE_1_20_1 = '1.20.1-47.1.106'
# Warnings that servers without mods print as well
HARMLESS = re.compile(
    r'online|offline|authent|insecure|Ambiguity|eula|log4j|deprecat|sun.misc|java.lang.*(System|Unsafe)|Mismatch|'
    r'native access|enable-native|allowed to call|will be blocked|No key layers|Correcting|was corrected|'
    r'Configuration conflict|not defined|No data fixer|hackers|username|WARNING: |keep up|Reference map|Assets URL|'
    r'advanced terminal|Unable to parse Bootstrap|missing mods.toml|SystemReport|Appender DebugFile|Only supported on OSX|'
    r"FORGE_NEXUS|'maybe'|'many'|"
    # The guardian of Underground Worlds sometimes drops one of these, and then wants to cook it. That's up to chance.
    r"Couldn't smelt \d+ minecraft:(tropical_fish|pufferfish) ", re.I)


def properties(path):
    lines = (line.strip() for line in path.read_text().splitlines())
    return dict(line.split('=', 1) for line in lines if '=' in line and not line.startswith('#'))


def java(version):
    homes = [os.environ.get(f'JAVA_{version}_HOME')] + sorted(glob.glob(f'/usr/lib/jvm/*{version}*'))
    for home in filter(None, homes):
        if re.search(rf'(?<!\d){version}(?!\d)', home) and os.path.exists(f'{home}/bin/java'):
            return home
    sys.exit(f'Java {version} not found: install it, or set JAVA_{version}_HOME')


DOWNLOADING = threading.Lock()


def download(url, target):
    with DOWNLOADING:  # Two servers can need the same file
        if not target.exists():
            target.parent.mkdir(parents=True, exist_ok=True)
            part = target.with_name(target.name + '.part')
            request = urllib.request.Request(url, headers={'User-Agent': 'servertest/1.0'})
            with urllib.request.urlopen(request, timeout=120) as response, open(part, 'wb') as file:
                shutil.copyfileobj(response, file)
            part.rename(target)
    return target


def modrinth(version):
    """A file from Modrinth, by the ID of its version."""
    details = json.loads(download(f'https://api.modrinth.com/v2/version/{version}', WORK / 'downloads' / f'{version}.json').read_text())
    file = next((file for file in details['files'] if file['primary']), details['files'][0])
    path = download(file['url'], WORK / 'downloads' / version / file['filename'])
    if hashlib.sha512(path.read_bytes()).hexdigest() != file['hashes']['sha512']:
        path.unlink()
        raise RuntimeError(f'{path.name} is damaged: download it again')
    return path


class Target:
    """One Minecraft version on one loader."""

    def __init__(self, label, loader, spec, jars, port, mod=None):
        self.name, self.loader, self.port = f'{label}-{loader}', loader, port
        short = label.removesuffix('.x')
        self.line = '26.x' if label.startswith('26') else label
        project = ROOT / self.line
        self.settings = properties(project / 'versions' / f'{short}.properties' if self.line == '26.x' else project / 'gradle.properties')
        self.mod, self.mod_files = mod, MODS['mods'][mod][label][loader] if mod else []
        if mod:
            self.name += f'-{mod}'
            self.settings |= MODS['settings'].get(label, {})
        heads = json.loads((project / (f'heads/{short}.json' if self.line == '26.x' else 'heads.json')).read_text())
        self.heads = [head for head in heads if ':' not in head['mob'] or head['mob'].split(':')[0] == mod]
        self.java = java(re.search(r'\d+', spec['java'][0]).group())
        version = properties(ROOT / 'mod.properties')['mod_version']
        # NeoForge for 1.20.1 has no jar of its own
        file = f'popoff-{loader if loader in spec["loaders"] else "forge"}-{label}-{version}.jar'
        self.jar = next((path for path in jars if path.name == file), None)
        self.missing = None if self.jar else f'{file} is missing: build it first'
        self.folder = WORK / self.name

    def install(self, pop_off=True):
        s, mc = self.settings, self.settings['minecraft_version']
        self.folder.mkdir(parents=True, exist_ok=True)
        for old in ('mods', 'config', 'world', 'logs'):
            shutil.rmtree(self.folder / old, ignore_errors=True)
        (self.folder / 'mods').mkdir()
        for jar in ([self.jar] if pop_off else []) + [modrinth(file) for file in self.mod_files]:
            shutil.copy(jar, self.folder / 'mods')
        if self.loader == 'fabric':
            loader, api = s['fabric_loader_version'], s['fabric_api_version']
            shutil.copy(download(f'https://meta.fabricmc.net/v2/versions/loader/{mc}/{loader}/{FABRIC_INSTALLER}/server/jar', WORK / 'downloads' / f'fabric-{mc}-{loader}.jar'), self.folder / 'server.jar')
            shutil.copy(download(f'https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{api}/fabric-api-{api}.jar', WORK / 'downloads' / f'fabric-api-{api}.jar'), self.folder / 'mods')
            return
        if self.loader == 'forge':
            path = f'https://maven.minecraftforge.net/net/minecraftforge/forge/{mc}-{s["forge_version"]}/forge-{mc}-{s["forge_version"]}-installer.jar'
        elif self.line == '1.20.1':
            path = f'https://maven.neoforged.net/releases/net/neoforged/forge/{NEOFORGE_1_20_1}/forge-{NEOFORGE_1_20_1}-installer.jar'
        else:
            path = f'https://maven.neoforged.net/releases/net/neoforged/neoforge/{s["neoforge_version"]}/neoforge-{s["neoforge_version"]}-installer.jar'
        installer = download(path, WORK / 'downloads' / f'{self.loader}-{path.rsplit("/", 1)[1]}')
        done = self.folder / 'installed.txt'
        if not done.exists() or done.read_text() != installer.name:
            result = subprocess.run([f'{self.java}/bin/java', '-jar', str(installer), '--installServer', '.'], cwd=self.folder, capture_output=True, text=True, timeout=600)
            if result.returncode:
                raise RuntimeError(f'the installer of {self.loader} failed: {(result.stdout + result.stderr)[-600:]}')
            done.write_text(installer.name)

    def start(self, log='log.txt'):
        (self.folder / 'eula.txt').write_text('eula=true\n')
        (self.folder / 'server.properties').write_text('\n'.join([
            'online-mode=false', f'server-port={self.port}', 'level-type=minecraft\\:flat', 'generate-structures=false', 'spawn-protection=0',
            'difficulty=hard', 'view-distance=5', 'simulation-distance=5', 'max-tick-time=-1', 'sync-chunk-writes=false', 'pause-when-empty-seconds=-1']) + '\n')
        if self.loader == 'fabric':
            command = [f'{self.java}/bin/java', '-Xmx1500M', '-jar', 'server.jar', 'nogui']
        else:
            (self.folder / 'user_jvm_args.txt').write_text('-Xmx1500M\n')
            command = ['bash', 'run.sh', 'nogui']
        return Server(command, self.folder, dict(os.environ, JAVA_HOME=self.java, PATH=f'{self.java}/bin:{os.environ["PATH"]}'), log)


class Server:
    def __init__(self, command, folder, env, log):
        self.process = subprocess.Popen(command, cwd=folder, env=env, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors='replace')
        self.lines, self.count = [], 0
        self.log = open(folder / log, 'w')
        threading.Thread(target=self.read, daemon=True).start()

    def read(self):
        for line in self.process.stdout:
            self.lines.append(line.rstrip())
            self.log.write(line)
            self.log.flush()

    def wait(self, pattern, start=0, timeout=60):
        """The index of the first line with this pattern, or None."""
        end, i = time.time() + timeout, start
        while time.time() < end:
            while i < len(self.lines):
                if re.search(pattern, self.lines[i]):
                    return i
                i += 1
            if self.process.poll() is not None:
                return None
            time.sleep(0.05)
        return None

    def wait_for_start(self):
        if self.wait(r'Done \(', timeout=300) is None:
            raise RuntimeError('the server did not start:\n  ' + '\n  '.join(line[:250] for line in self.lines[-25:]))

    def run(self, *commands):
        """Runs commands and returns the lines they printed."""
        start = len(self.lines)
        self.count += 1
        for command in (*commands, f'say done{self.count}'):
            self.process.stdin.write(command + '\n')
        self.process.stdin.flush()
        end = self.wait(rf'done{self.count}\b', start)
        if end is None:
            raise RuntimeError(f'the server stopped answering at: {commands[0]}')
        return self.lines[start:end]

    def stop(self):
        try:
            self.process.stdin.write('stop\n')
            self.process.stdin.flush()
            self.process.wait(60)
        except (OSError, subprocess.TimeoutExpired):
            self.process.kill()


def full(name):
    return name if ':' in name else 'minecraft:' + name


def noise(server):
    """The warnings and errors in the log."""
    return [line[:250] for line in server.lines if re.search(r'ERROR|Exception|WARN|FATAL', line) and not HARMLESS.search(line)]


def without_numbers(line):
    return re.sub(r'\d+', '#', re.sub(r'^\[.*?\]', '', line))


class Checks:
    BY_WOLF = 'execute as @e[tag=w] run damage @e[tag=t,limit=1] 1000 minecraft:mob_attack by @s'

    def __init__(self, target, server, known_noise=(), afraid_of_wolves=()):
        self.known_noise = known_noise
        self.afraid_of_wolves = afraid_of_wolves
        self.target, self.server, self.run = target, server, server.run
        self.config_file = target.folder / 'config' / 'popoff.toml'
        self.heads = {head['mob']: 'popoff:' + head['id'] if 'id' in head else full(head['vanilla']) for head in target.heads}
        self.mod_mobs = sorted(mob for mob in self.heads if ':' in mob)
        self.blocks = sorted(head['id'] for head in target.heads if 'id' in head)
        self.new = target.line == '26.x'
        self.passed, self.failed = 0, []

    def check(self, ok, what, details=''):
        if ok:
            self.passed += 1
        else:
            self.failed.append(f'{what}: {details}'[:900])

    def prepare(self):
        # Without a forced chunk, a server without players stops everything after a while
        self.run('forceload add -16 -16 31 31', *[f'gamerule {rule} false' for rule in ('doMobSpawning', 'spawn_mobs', 'mobGriefing', 'mob_griefing')],
                 *[f'gamerule {rule} 0' for rule in ('maxEntityCramming', 'max_entity_cramming')])
        if self.target.mod:
            self.make_room()

    def make_room(self):
        """Some mods don't allow a flat world. Then everything would be inside the ground, so this makes an empty room there."""
        boxes = [f'fill {x1} {y1} {z1} {x2} {y2} {z2} minecraft:{block}' for block, y1, y2, z1, z2, sides in (
            ('barrier', -61, -44, -16, 31, ((-16, 7), (8, 31))), ('air', -60, -45, -15, 30, ((-15, 7), (8, 30)))) for x1, x2 in sides]
        end = time.time() + 90
        # It takes a while before the chunks are there
        while any('not loaded' in line for line in self.run(*boxes)):
            if time.time() > end:
                raise RuntimeError('the chunks for the test did not load')
            time.sleep(1)
        # A block changes every time, unless there was a room already
        room = self.run('setblock 0 -61 0 minecraft:stone', 'setblock 0 -60 0 minecraft:stone', 'setblock 0 -60 0 minecraft:air')
        if sum('hanged the block' in line for line in room) != 3:
            raise RuntimeError(f'there is no room for the test: {room}')
        self.clear()

    def configure(self, text=None, off=(), **values):
        """Changes the default config and reloads it."""
        text = text or self.default
        for key, value in values.items():
            if key == 'chance':
                text = re.sub(r'chance = [\d.]+', f'chance = {value}', text)
            else:
                text = re.sub(rf'^{key} = .*$', f'{key} = {value}', text, count=1, flags=re.M)
        for mob in off:
            text = re.sub(rf'^("?{mob}"?) = \{{ enabled = true', r'\1 = { enabled = false', text, flags=re.M)
        self.config_file.write_text(text)
        return self.run('popoff reload')

    def dropped(self):
        """The heads that lie on the ground, and how many."""
        heads = Counter()
        for line in self.run('execute as @e[type=item] run data get entity @s Item'):
            item, count = re.search(r'id: "([\w:]+)"', line), re.search(r'[Cc]ount: (\d+)', line)
            if item and (item[1].startswith('popoff:') or item[1] in self.heads.values()):
                heads[item[1]] += int(count[1]) if count else 1
        return heads

    def clear(self):
        self.run('kill @e[type=!player,type=!item]', 'kill @e[type=item]')

    def summon(self, mobs):
        commands = []
        for i, mob in enumerate(mobs):
            x, z = (8, 24) if mob == 'ender_dragon' else (i % 10 * 3 - 14, i // 10 * 3 - 14)
            size = ',Size:0' if mob in ('slime', 'magma_cube') else ''
            commands.append(f'summon {full(mob)} {x} -59 {z} {{NoAI:1b,Tags:["t"],Silent:1b,PersistenceRequired:1b,NoGravity:1b,Invulnerable:0b{size}}}')
        return self.run(*commands)

    def kill(self, wait=1.5):
        self.run('kill @e[tag=t,type=!ender_dragon]', 'data merge entity @e[type=ender_dragon,limit=1] {Health:0f}')
        time.sleep(wait)
        return self.dropped()

    def everything(self):
        run, check = self.run, self.check
        self.default = self.config_file.read_text()
        listed = set(re.findall(r'^"?([\w:]+)"? = \{', self.default, re.M))
        check(listed == set(self.heads), 'the config lists every mob', listed ^ set(self.heads))
        self.prepare()
        mobs = sorted(mob for mob in self.heads if ':' not in mob)

        # Wither skeletons also drop their skull in vanilla, so that one never counts as too many.
        skull = 'minecraft:wither_skeleton_skull'
        self.configure(chance='100.0')
        spawned = self.summon(mobs)
        check(sum('ummoned' in line for line in spawned) == len(mobs), 'every mob spawns', [line[-150:] for line in spawned if 'ummoned' not in line][:5])
        heads = self.kill()
        del heads[skull]
        check(not heads, 'no heads without a player', dict(heads))
        self.clear()

        self.configure(chance='100.0', requirePlayerKill='false')
        self.summon(mobs)
        heads, wanted = self.kill(), Counter(self.heads[mob] for mob in mobs)
        check(not wanted - heads, 'every mob drops its head at 100%', f'missing {dict(wanted - heads)}')
        extra = heads - wanted
        del extra[skull]
        check(not extra, 'every mob drops one head', f'too many {dict(extra)}')
        self.clear()

        self.configure(chance='100.0', requirePlayerKill='false', off=('cow', 'pig'))
        self.summon(['cow', 'pig', 'sheep'])
        heads = self.kill()
        check(heads == {'popoff:sheep_head': 1}, 'a mob can be switched off', dict(heads))
        self.clear()
        self.configure(chance='100.0', requirePlayerKill='false', enabled='false')
        self.summon(['cow', 'sheep'])
        heads = self.kill()
        check(not heads, 'the whole mod can be switched off', dict(heads))
        self.clear()

        # 80 heads on average. The limits are 4 standard deviations away.
        self.configure(chance='20.0', requirePlayerKill='false')
        run(*['summon minecraft:chicken 0 -59 0 {NoAI:1b,Tags:["t"],Silent:1b}'] * 400)
        heads = self.kill()['popoff:chicken_head']
        check(48 <= heads <= 112, '400 chickens at 20% drop about 80 heads', heads)
        self.clear()

        # Everything a tamed wolf kills counts as killed by a player, whether its owner is there or not.
        self.configure(chance='100.0')
        run('summon minecraft:wolf 4 -60 4 {NoAI:1b,Tags:["w"],Tame:1b,Owner:[I;1,2,3,4]}', 'summon minecraft:sheep 6 -60 6 {NoAI:1b,Tags:["t"]}',
            'execute as @e[tag=w] run damage @e[tag=t,limit=1] 1000 minecraft:mob_attack by @s')
        time.sleep(1.2)
        heads = self.dropped()
        check(heads == {'popoff:sheep_head': 1}, 'a kill of a player\'s wolf drops the head', dict(heads))
        self.clear()

        self.configure(chance='0.0')
        run(*[f'summon minecraft:{mob} {x} -60 1 {{NoAI:1b,Silent:1b,Health:1f}}' for x, mob in enumerate(('cow', 'zombie', 'pig'))],
            'summon minecraft:creeper 1 -60 0 {powered:1b,ignited:1b,Fuse:1s}')
        time.sleep(1.5)
        heads = self.dropped()
        check(sum(heads.values()) == 1, 'a charged creeper makes one head pop off', dict(heads))
        self.clear()

        places = {block: (i % 12 * 2 - 14, -58, i // 12 * 2 - 14) for i, block in enumerate(self.blocks)}
        placed = run(*[f'setblock {x} {y} {z} popoff:{block}[rotation={i % 16},wall={"false" if i % 3 else "true"}]' for i, (block, (x, y, z)) in enumerate(places.items())])
        check(sum('hanged the block' in line for line in placed) == len(self.blocks), 'every head can be placed', placed[:3])
        run(*[f'setblock {x} {y} {z} minecraft:air destroy' for x, y, z in places.values()])
        time.sleep(0.6)
        heads = self.dropped()
        check(heads == {f'popoff:{block}': 1 for block in self.blocks}, 'every head drops itself', set(heads) ^ {f'popoff:{block}' for block in self.blocks})
        self.clear()

        self.configure()
        answers = run('popoff mob cow', 'popoff mob cow chance 42.5', 'popoff mob pig enabled false')
        saved = self.config_file.read_text()
        check(len(answers) == 3 and 'cow = { enabled = true, chance = 42.5 }' in saved and re.search(r'^pig = \{ enabled = false', saved, re.M), 'commands change the config', answers)
        answers = run('popoff mob cow reset', 'popoff mob pig reset')
        check(self.config_file.read_text() == self.default, 'a command puts a mob back to how it started', answers)
        answers = run('popoff all chance 12.5', 'popoff all enabled false')
        settings = re.findall(r'^"?([\w:]+)"? = \{ (.*) \}', self.config_file.read_text(), re.M)
        check(len(settings) == len(self.heads) and all(value == 'enabled = false, chance = 12.5' for _, value in settings), 'a command changes every mob', answers)
        answers = run('popoff all reset')
        check(self.config_file.read_text() == self.default, 'a command puts every mob back to how it started', answers)
        answers = run('popoff mod minecraft chance 12.5')
        settings = re.findall(r'^"?([\w:]+)"? = \{ .*chance = (.*) \}', self.config_file.read_text(), re.M)
        check(len(settings) == len(self.heads) and all(chance == '12.5' for mob, chance in settings if ':' not in mob)
              and all(chance != '12.5' for mob, chance in settings if ':' in mob), 'a command changes only the mobs of the game', answers)
        answers = run('popoff mod minecraft reset')
        check(self.config_file.read_text() == self.default, 'a command puts the mobs of the game back to how they started', answers)
        answers = run('popoff general requirePlayerKill false', 'popoff general lootingBonus 2.5', 'popoff general chargedCreepers')
        saved = self.config_file.read_text()
        check(saved == self.default.replace('requirePlayerKill = true', 'requirePlayerKill = false').replace('lootingBonus = 1.0', 'lootingBonus = 2.5')
              and saved != self.default and any('chargedCreepers = true' in line for line in answers), 'commands change the general settings', answers)
        self.summon(['cow'])
        run('popoff mob cow chance 100')
        heads = self.kill()
        check(heads == {'popoff:cow_head': 1}, 'general settings work right after the command', dict(heads))
        self.clear()
        answers = run('popoff mob cow reset', 'popoff general reset')
        check(self.config_file.read_text() == self.default, 'a command puts the general settings back to how they started', answers)
        self.config_file.write_text('\ufeff' + self.default, encoding='utf-8')
        answers = run('popoff reload')
        check(any('Reloaded' in line for line in answers), 'a config with a byte order mark is fine', answers)
        self.configure()
        self.config_file.write_text(self.default.replace('sheep = { enabled = true, chance = 5.0 }', 'sheep = { enabled = true, chance = 77.0 }'))
        answers = run('popoff mob cow chance 42.5')
        saved = self.config_file.read_text()
        check('sheep = { enabled = true, chance = 77.0 }' in saved and 'cow = { enabled = true, chance = 42.5 }' in saved, 'commands keep what was changed in the file', answers)
        self.configure(requirePlayerKill='maybe')
        mistaken = self.config_file.read_text()
        answers = run('popoff mob cow chance 42.5')
        backup = self.config_file.with_name('popoff.toml.bak')
        check(backup.exists() and backup.read_text() == mistaken and 'cow = { enabled = true, chance = 42.5 }' in self.config_file.read_text(), 'commands keep a copy of a file with mistakes', answers)
        answers = self.configure(requirePlayerKill='maybe', lootingBonus='many')
        check(sum("'maybe'" in line or "'many'" in line for line in answers) >= 2, 'mistakes in the config are reported', answers)

        self.configure()
        run('setblock 0 -59 0 minecraft:dispenser[facing=up]', 'setblock 0 -57 0 minecraft:barrier', 'item replace block 0 -59 0 container.0 with popoff:cow_head',
            'summon minecraft:zombie 0 -58 0 {NoAI:1b,Tags:["d"],Silent:1b,CanPickUpLoot:1b}', 'setblock 1 -59 0 minecraft:redstone_block')
        time.sleep(1)
        worn = run('data get entity @e[tag=d,limit=1] ' + ('equipment.head.id' if self.new else 'ArmorItems[3].id'))
        check(any('popoff:cow_head' in line for line in worn), 'a dispenser puts a head on', worn)

        if self.mod_mobs:
            self.everything_of_the_mod()
        new = [line for line in noise(self.server) if without_numbers(line) not in self.known_noise]
        check(not new, 'no warnings or errors in the log', new[:6])

    def kill_slowly(self, mob, *commands, seconds=90):
        """Kills one mob until it's really gone, and returns its heads. Some mobs take their time, or stand up again."""
        self.clear()
        # The game goes faster, from Minecraft 1.20.3 on. The wolf is far away, because some mobs explode.
        self.run('tick rate 60', 'summon minecraft:wolf 28 -60 28 {NoAI:1b,Tags:["w"],Tame:1b,Owner:[I;1,2,3,4],Invulnerable:1b}')
        # Selectors skip mobs that are dying, but not when they ask for one by its ID
        self.run(f'summon {mob} 8 -59 8 {{NoAI:1b,Tags:["t"],Silent:1b,PersistenceRequired:1b,NoGravity:1b,UUID:[I;0,0,0,1]}}')
        end = time.time() + seconds
        while time.time() < end:
            time.sleep(0.6)
            if not any('t is here' in line for line in self.run(*commands, 'execute if entity 00000000-0000-0000-0000-000000000001 run say t is here')):
                time.sleep(0.6)
                return self.dropped()
        raise RuntimeError(f'{mob} does not die')

    def everything_of_the_mod(self):
        """The same checks for the mobs of another mod, one by one."""
        run, check = self.run, self.check
        for mob in self.mod_mobs:
            head = self.heads[mob]
            # When the mod itself can't handle the wolf, any kill has to count
            wolf = mob not in self.afraid_of_wolves
            kill, anyone = (self.BY_WOLF, {}) if wolf else ('kill @e[tag=t]', {'requirePlayerKill': 'false'})
            self.configure(chance='100.0', **anyone)
            heads = self.kill_slowly(mob, kill)
            check(heads == {head: 1}, f'{mob} drops its head for ' + ('a player\'s wolf' if wolf else 'anyone'), dict(heads))
            self.configure(chance='100.0')
            heads = self.kill_slowly(mob, 'kill @e[tag=t]')
            check(not heads, f'{mob} drops no head without a player', dict(heads))
            self.configure(chance='100.0', off=(mob,), **anyone)
            heads = self.kill_slowly(mob, kill)
            check(not heads, f'{mob} can be switched off', dict(heads))
        self.configure()
        mob = self.mod_mobs[0]
        answers = run(f'popoff mob {mob} chance 42.5')
        check(f'"{mob}" = {{ enabled = true, chance = 42.5 }}' in self.config_file.read_text(), 'commands change the config of a mod\'s mob', answers)
        self.configure()
        mod = mob.split(':')[0]
        answers = run(f'popoff mod {mod} enabled false')
        off = set(re.findall(r'^"?([\w:]+)"? = \{ enabled = false', self.config_file.read_text(), re.M))
        check(off == set(self.mod_mobs), 'a command switches off all mobs of the mod', answers)
        answers = run(f'popoff mod {mod} reset')
        check(self.config_file.read_text() == self.default, 'a command puts the mobs of the mod back to how they started', answers)
        self.clear()


def test(target):
    """Runs every check, and returns how many passed and which failed."""
    started = time.time()
    server, checks = None, None
    try:
        if target.missing:
            raise RuntimeError(target.missing)
        known_noise, afraid_of_wolves = set(), set()
        if target.mod:
            # What the other mod warns about without Pop Off! doesn't count
            target.install(pop_off=False)
            server = target.start('log-without-popoff.txt')
            server.wait_for_start()
            checks = Checks(target, server)
            checks.prepare()
            for mob in checks.mod_mobs:
                checks.kill_slowly(mob, 'kill @e[tag=t]')
                before = len(server.lines)
                checks.kill_slowly(mob, checks.BY_WOLF)
                if any('unexpected error' in line for line in server.lines[before:]):
                    afraid_of_wolves.add(mob)
            server.stop()
            known_noise, checks = {without_numbers(line) for line in noise(server)}, None
        target.install()
        server = target.start()
        server.wait_for_start()
        checks = Checks(target, server, known_noise, afraid_of_wolves)
        checks.everything()
    except Exception as error:  # One broken server must not stop the others
        failed = (checks.failed if checks else []) + [f'{type(error).__name__}: {error}']
    else:
        failed = checks.failed
    finally:
        if server:
            server.stop()
    passed = checks.passed if checks else 0
    print(f'{"FAIL" if failed else "ok  "} {target.name}: {passed} checks passed, {len(failed)} failed ({time.time() - started:.0f}s)',
          *[f'\n     {mob}: the mod has an error when a wolf kills it, also without Pop Off!' for mob in sorted(checks.afraid_of_wolves if checks else ())], *[f'\n     {line}' for line in failed], sep='', flush=True)
    return not failed


def main():
    supported = json.loads((ROOT / '.github' / 'curseforge.json').read_text())
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--accept-eula', action='store_true', help='you agree to the Minecraft EULA')
    parser.add_argument('--minecraft', nargs='+', choices=supported, default=list(supported))
    parser.add_argument('--loader', nargs='+', choices=['fabric', 'forge', 'neoforge'], default=['fabric', 'forge', 'neoforge'])
    parser.add_argument('--mod', choices=MODS['mods'], help='also install this mod, and test its mobs')
    parser.add_argument('--jars', type=Path, help='folder with the jars (default: the build folders)')
    parser.add_argument('--jobs', type=int, default=3, help='servers at the same time; each needs about 2 GB of memory')
    options = parser.parse_args()
    if not options.accept_eula:
        parser.error('running a server needs --accept-eula')
    jars = list(options.jars.rglob('popoff-*.jar') if options.jars else ROOT.glob('*/*/build/libs/popoff-*.jar'))
    out = {label: ['fabric', 'forge', 'neoforge'] for label in supported}
    if options.mod:
        out = {label: list(files) for label, files in MODS['mods'][options.mod].items()}
    wanted = [(label, loader) for label in options.minecraft for loader in options.loader if loader in out.get(label, ())]
    # So tests with different mods can run at the same time
    first_port = 25600 + 50 * ([None, *MODS['mods']].index(options.mod))
    targets = [Target(label, loader, supported[label], jars, first_port + i, options.mod) for i, (label, loader) in enumerate(wanted)]
    if not targets:
        parser.error('there is nothing to test')
    with ThreadPoolExecutor(options.jobs) as pool:
        results = list(pool.map(test, targets))
    left_out = sum(map(len, out.values())) - len(targets)
    if not all(results):
        sys.exit(f'{results.count(False)} of {len(results)} servers failed.')
    print('Everything passed.' + (f' ({left_out} servers were left out.)' if left_out else ''))


if __name__ == '__main__':
    main()
