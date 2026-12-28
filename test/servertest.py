#!/usr/bin/env python3
"""Tests the built jars on real dedicated servers, for every supported Minecraft version and loader.

    servertest.py --accept-eula [--minecraft 26.4.x 1.21.1] [--loader fabric] [--jars <folder>] [--jobs 3]

Which jars there have to be comes from .github/curseforge.json, and the versions of the loaders come from the
properties files of the builds. Servers go in build/servertest/<version>-<loader>, where log.txt has their output.
--accept-eula means that you agree to the Minecraft EULA (https://aka.ms/MinecraftEULA). Needs Python 3.9 and Java 17,
21 and 25 in /usr/lib/jvm (or JAVA_17_HOME, JAVA_21_HOME and JAVA_25_HOME). Ends with "Everything passed." or a list
of what failed.
"""
import argparse
import glob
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
FABRIC_INSTALLER = '1.1.0'
# The last NeoForge for 1.20.1 that is still a drop-in for Forge. It runs the Forge jar.
NEOFORGE_1_20_1 = '1.20.1-47.1.106'
# Warnings that servers without mods print as well
HARMLESS = re.compile(
    r'online|offline|authent|insecure|Ambiguity|eula|log4j|deprecat|sun.misc|java.lang.*(System|Unsafe)|Mismatch|'
    r'native access|enable-native|allowed to call|will be blocked|No key layers|Correcting|was corrected|'
    r'Configuration conflict|not defined|No data fixer|hackers|username|WARNING: |keep up|Reference map|Assets URL|'
    r'advanced terminal|Unable to parse Bootstrap|missing mods.toml|SystemReport|Appender DebugFile|Only supported on OSX|'
    r"FORGE_NEXUS|'maybe'|'many'", re.I)


def properties(path):
    lines = (line.strip() for line in path.read_text().splitlines())
    return dict(line.split('=', 1) for line in lines if '=' in line and not line.startswith('#'))


def java(version):
    homes = [os.environ.get(f'JAVA_{version}_HOME')] + sorted(glob.glob(f'/usr/lib/jvm/*{version}*'))
    for home in filter(None, homes):
        if re.search(rf'(?<!\d){version}(?!\d)', home) and os.path.exists(f'{home}/bin/java'):
            return home
    sys.exit(f'Java {version} not found: install it, or set JAVA_{version}_HOME')


def download(url, target):
    if not target.exists():
        target.parent.mkdir(parents=True, exist_ok=True)
        part = target.with_name(target.name + '.part')
        request = urllib.request.Request(url, headers={'User-Agent': 'servertest/1.0'})
        with urllib.request.urlopen(request, timeout=120) as response, open(part, 'wb') as file:
            shutil.copyfileobj(response, file)
        part.rename(target)
    return target


class Target:
    """One Minecraft version on one loader."""

    def __init__(self, label, loader, spec, jars, port):
        self.name, self.loader, self.port = f'{label}-{loader}', loader, port
        short = label.removesuffix('.x')
        self.line = '26.x' if label.startswith('26') else label
        project = ROOT / self.line
        self.settings = properties(project / 'versions' / f'{short}.properties' if self.line == '26.x' else project / 'gradle.properties')
        self.heads = json.loads((project / (f'heads/{short}.json' if self.line == '26.x' else 'heads.json')).read_text())
        self.java = java(re.search(r'\d+', spec['java'][0]).group())
        version = properties(ROOT / 'mod.properties')['mod_version']
        # NeoForge for 1.20.1 has no jar of its own
        file = f'popoff-{loader if loader in spec["loaders"] else "forge"}-{label}-{version}.jar'
        self.jar = next((path for path in jars if path.name == file), None)
        self.missing = None if self.jar else f'{file} is missing: build it first'
        self.folder = WORK / self.name

    def install(self):
        s, mc = self.settings, self.settings['minecraft_version']
        self.folder.mkdir(parents=True, exist_ok=True)
        for old in ('mods', 'config', 'world', 'logs'):
            shutil.rmtree(self.folder / old, ignore_errors=True)
        (self.folder / 'mods').mkdir()
        shutil.copy(self.jar, self.folder / 'mods')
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

    def start(self):
        (self.folder / 'eula.txt').write_text('eula=true\n')
        (self.folder / 'server.properties').write_text('\n'.join([
            'online-mode=false', f'server-port={self.port}', 'level-type=minecraft\\:flat', 'generate-structures=false', 'spawn-protection=0',
            'difficulty=hard', 'view-distance=5', 'simulation-distance=5', 'max-tick-time=-1', 'sync-chunk-writes=false', 'pause-when-empty-seconds=-1']) + '\n')
        if self.loader == 'fabric':
            command = [f'{self.java}/bin/java', '-Xmx1500M', '-jar', 'server.jar', 'nogui']
        else:
            (self.folder / 'user_jvm_args.txt').write_text('-Xmx1500M\n')
            command = ['bash', 'run.sh', 'nogui']
        return Server(command, self.folder, dict(os.environ, JAVA_HOME=self.java, PATH=f'{self.java}/bin:{os.environ["PATH"]}'))


class Server:
    def __init__(self, command, folder, env):
        self.process = subprocess.Popen(command, cwd=folder, env=env, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors='replace')
        self.lines, self.count = [], 0
        self.log = open(folder / 'log.txt', 'w')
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


class Checks:
    def __init__(self, target, server):
        self.target, self.server, self.run = target, server, server.run
        self.config_file = target.folder / 'config' / 'popoff.toml'
        self.heads = {head['mob']: 'popoff:' + head['id'] if 'id' in head else 'minecraft:' + head['vanilla'] for head in target.heads}
        self.blocks = sorted(head['id'] for head in target.heads if 'id' in head)
        self.new = target.line == '26.x'
        self.passed, self.failed = 0, []

    def check(self, ok, what, details=''):
        if ok:
            self.passed += 1
        else:
            self.failed.append(f'{what}: {details}'[:900])

    def configure(self, text=None, off=(), **values):
        """Changes the default config and reloads it."""
        text = text or self.default
        for key, value in values.items():
            if key == 'chance':
                text = re.sub(r'chance = [\d.]+', f'chance = {value}', text)
            else:
                text = re.sub(rf'^{key} = .*$', f'{key} = {value}', text, count=1, flags=re.M)
        for mob in off:
            text = re.sub(rf'^{mob} = \{{ enabled = true', f'{mob} = {{ enabled = false', text, flags=re.M)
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
            commands.append(f'summon minecraft:{mob} {x} -59 {z} {{NoAI:1b,Tags:["t"],Silent:1b,PersistenceRequired:1b,NoGravity:1b,Invulnerable:0b{size}}}')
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
        run('forceload add -16 -16 31 31', *[f'gamerule {rule} false' for rule in ('doMobSpawning', 'spawn_mobs', 'mobGriefing', 'mob_griefing')],
            *[f'gamerule {rule} 0' for rule in ('maxEntityCramming', 'max_entity_cramming')])
        mobs = sorted(self.heads)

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
        heads, wanted = self.kill(), Counter(self.heads.values())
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
        answers = self.configure(requirePlayerKill='maybe', lootingBonus='many')
        check(sum("'maybe'" in line or "'many'" in line for line in answers) >= 2, 'mistakes in the config are reported', answers)

        self.configure()
        run('setblock 0 -59 0 minecraft:dispenser[facing=up]', 'setblock 0 -57 0 minecraft:barrier', 'item replace block 0 -59 0 container.0 with popoff:cow_head',
            'summon minecraft:zombie 0 -58 0 {NoAI:1b,Tags:["d"],Silent:1b,CanPickUpLoot:1b}', 'setblock 1 -59 0 minecraft:redstone_block')
        time.sleep(1)
        worn = run('data get entity @e[tag=d,limit=1] ' + ('equipment.head.id' if self.new else 'ArmorItems[3].id'))
        check(any('popoff:cow_head' in line for line in worn), 'a dispenser puts a head on', worn)

        noise = [line[:250] for line in self.server.lines if re.search(r'ERROR|Exception|WARN|FATAL', line) and not HARMLESS.search(line)]
        check(not noise, 'no warnings or errors in the log', noise[:6])


def test(target):
    """Runs every check, and returns how many passed and which failed."""
    started = time.time()
    server, checks = None, None
    try:
        if target.missing:
            raise RuntimeError(target.missing)
        target.install()
        server = target.start()
        if server.wait(r'Done \(', timeout=300) is None:
            raise RuntimeError('the server did not start:\n  ' + '\n  '.join(line[:250] for line in server.lines[-25:]))
        checks = Checks(target, server)
        checks.everything()
    except Exception as error:  # One broken server must not stop the others
        failed = (checks.failed if checks else []) + [f'{type(error).__name__}: {error}']
    else:
        failed = checks.failed
    finally:
        if server:
            server.stop()
    passed = checks.passed if checks else 0
    print(f'{"FAIL" if failed else "ok  "} {target.name}: {passed} checks passed, {len(failed)} failed ({time.time() - started:.0f}s)', *[f'\n     {line}' for line in failed], sep='', flush=True)
    return not failed


def main():
    supported = json.loads((ROOT / '.github' / 'curseforge.json').read_text())
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--accept-eula', action='store_true', help='you agree to the Minecraft EULA')
    parser.add_argument('--minecraft', nargs='+', choices=supported, default=list(supported))
    parser.add_argument('--loader', nargs='+', choices=['fabric', 'forge', 'neoforge'], default=['fabric', 'forge', 'neoforge'])
    parser.add_argument('--jars', type=Path, help='folder with the jars (default: the build folders)')
    parser.add_argument('--jobs', type=int, default=3, help='servers at the same time; each needs about 2 GB of memory')
    options = parser.parse_args()
    if not options.accept_eula:
        parser.error('running a server needs --accept-eula')
    jars = list(options.jars.rglob('popoff-*.jar') if options.jars else ROOT.glob('*/*/build/libs/popoff-*.jar'))
    wanted = [(label, loader) for label in options.minecraft for loader in options.loader]
    targets = [Target(label, loader, supported[label], jars, 25600 + i) for i, (label, loader) in enumerate(wanted)]
    with ThreadPoolExecutor(options.jobs) as pool:
        results = list(pool.map(test, targets))
    left_out = len(supported) * 3 - len(targets)
    if not all(results):
        sys.exit(f'{results.count(False)} of {len(results)} servers failed.')
    print('Everything passed.' + (f' ({left_out} servers were left out.)' if left_out else ''))


if __name__ == '__main__':
    main()
