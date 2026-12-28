/*
 * Uploads the jars in a folder to CurseForge. Used by the "Publish to CurseForge" workflow.
 *
 *   node publish-curseforge.mjs <folder with jars>
 *
 * Reads the mod's name and version from mod.properties, the notes from CHANGELOG.md, and which Minecraft versions and
 * loaders every jar is for from curseforge.json. Settings come from the environment variables below.
 */
import { appendFileSync, readFileSync, readdirSync } from 'node:fs';
import { basename, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const API = process.env.CURSEFORGE_API ?? 'https://minecraft.curseforge.com/api';
const { CURSEFORGE_TOKEN: token, CURSEFORGE_PROJECT_ID: project, GITHUB_REF_TYPE, GITHUB_REF_NAME, GITHUB_STEP_SUMMARY } = process.env;
const dryRun = process.env.DRY_RUN === 'true';
const releaseType = process.env.RELEASE_TYPE || 'release';
const root = fileURLToPath(new URL('../../', import.meta.url));

function fail(message) {
  console.error(`::error::${message}`);
  process.exit(1);
}

/** 'all', or a list separated by commas or spaces, as a test. */
function filter(name, options) {
  const wanted = (process.env[name] || 'all').split(/[\s,]+/).filter(Boolean);
  const unknown = wanted.filter((item) => item !== 'all' && !options.includes(item));
  if (unknown.length) fail(`${name}: unknown ${unknown.join(', ')}. Choose from all, ${options.join(', ')}`);
  return (item) => wanted.includes('all') || wanted.includes(item);
}

async function request(path, options = {}) {
  const response = await fetch(API + path, { ...options, headers: { 'X-Api-Token': token } });
  const text = await response.text();
  if (!response.ok) throw new Error(`CurseForge answered ${response.status} to ${path}: ${text.slice(0, 500)}`);
  return JSON.parse(text);
}

const properties = Object.fromEntries(readFileSync(join(root, 'mod.properties'), 'utf8').split(/\r?\n/)
  .filter((line) => /^\w+=/.test(line))
  .map((line) => [line.slice(0, line.indexOf('=')), line.slice(line.indexOf('=') + 1).trim()]));
const { mod_id: id, mod_name: name, mod_version: version } = properties;
if (GITHUB_REF_TYPE === 'tag' && GITHUB_REF_NAME !== `v${version}`) {
  fail(`The tag is ${GITHUB_REF_NAME}, but mod_version in mod.properties is ${version}`);
}

// The notes of this version: everything between its heading and the next one
const changelog = readFileSync(join(root, 'CHANGELOG.md'), 'utf8').split(/^## /m)
  .find((section) => section.split(/\s/, 1)[0] === version)?.replace(/^.*\r?\n/, '').trim();
if (!changelog) fail(`CHANGELOG.md has no notes for ${version}: add a "## ${version}" section`);

const targets = JSON.parse(readFileSync(join(root, '.github/curseforge.json'), 'utf8'));
const wantsMinecraft = filter('MINECRAFT', Object.keys(targets));
const wantsLoader = filter('LOADERS', [...new Set(Object.values(targets).flatMap((target) => Object.keys(target.loaders)))]);

// Every jar that has to be there, oldest Minecraft version first, so the newest ends up on top of the list
const folder = process.argv[2] ?? 'jars';
const found = new Set(readdirSync(folder, { recursive: true }).map(String).filter((file) => file.endsWith('.jar')).map((file) => basename(file)));
const uploads = Object.entries(targets).filter(([label]) => wantsMinecraft(label)).flatMap(([label, target]) =>
  Object.entries(target.loaders).filter(([loader]) => wantsLoader(loader)).map(([loader, loaders]) => ({
    file: `${id}-${loader}-${label}-${version}.jar`, label, loader, loaders, versions: target.versions, java: target.java,
  })));
const missing = uploads.filter(({ file }) => !found.has(file));
if (!uploads.length) fail('Nothing to upload');
if (missing.length) fail(`Missing in ${folder}: ${missing.map(({ file }) => file).join(', ')}`);

if (!token) fail('The secret CURSEFORGE_TOKEN is not set (Settings > Secrets and variables > Actions)');
if (!/^\d+$/.test(project ?? '')) {
  if (!dryRun) fail('The variable CURSEFORGE_PROJECT_ID is not set to the number of the project (Settings > Secrets and variables > Actions)');
  console.log('::warning::The variable CURSEFORGE_PROJECT_ID is not set. Uploading needs it.');
}

// CurseForge wants the IDs of versions. Names aren't unique: 1.21.1 is also an addon version, for example.
const [versionTypes, versions] = await Promise.all([request('/game/version-types'), request('/game/versions')])
  .catch((error) => fail(`${error.message}. Is the secret CURSEFORGE_TOKEN a valid API token?`));
const types = new Map(versionTypes.map((type) => [type.id, type.slug]));
function versionId(wanted, type) {
  const match = versions.find((candidate) => candidate.name === wanted && type.test(types.get(candidate.gameVersionTypeID) ?? ''));
  return match?.id ?? fail(`CurseForge doesn't know ${wanted}`);
}

const report = [`## ${name} ${version}${dryRun ? ' (dry run)' : ''}`, '', '| File | Minecraft | Loader | Result |', '| --- | --- | --- | --- |'];
let failed = 0;
for (const { file, label, loader, loaders, versions: minecraft, java } of uploads) {
  const metadata = {
    changelog,
    changelogType: 'markdown',
    displayName: `${name} ${version} (${loaders.join('/')} ${label})`,
    gameVersions: [
      ...minecraft.map((item) => versionId(item, /^minecraft-\d/)),
      ...loaders.map((item) => versionId(item, /^modloader$/)),
      ...java.map((item) => versionId(item, /^java$/)),
      ...['Client', 'Server'].map((item) => versionId(item, /^environment$/)),
    ],
    releaseType,
    ...(loader === 'fabric' && { relations: { projects: [{ slug: 'fabric-api', type: 'requiredDependency' }] } }),
  };
  let result;
  if (dryRun) {
    result = `would upload ${JSON.stringify({ ...metadata, changelog: `${changelog.length} characters` })}`;
  } else {
    const path = join(folder, readdirSync(folder, { recursive: true }).map(String).find((item) => basename(item) === file));
    const form = new FormData();
    form.append('metadata', JSON.stringify(metadata));
    form.append('file', new Blob([readFileSync(path)], { type: 'application/java-archive' }), file);
    try {
      result = `uploaded as file ${(await request(`/projects/${project}/upload-file`, { method: 'POST', body: form })).id}`;
    } catch (error) {
      failed++;
      result = `failed: ${error.message}`;
      console.log(`::error::${file} ${result}`);
    }
  }
  console.log(`${file}: ${result}`);
  report.push(`| ${file} | ${minecraft.join(', ')} | ${loaders.join(', ')} | ${dryRun ? 'would be uploaded' : result.replaceAll('|', '\\|').replaceAll('\n', ' ')} |`);
}
if (GITHUB_STEP_SUMMARY) appendFileSync(GITHUB_STEP_SUMMARY, `${report.join('\n')}\n`);
if (failed) fail(`${failed} of ${uploads.length} files failed. Run the workflow by hand for just those versions and loaders to try again.`);
