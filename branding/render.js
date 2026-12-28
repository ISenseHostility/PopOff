#!/usr/bin/env node
/*
 * Renders every branding image from the HTML sources in ./src.
 *
 *   node render.js            render everything
 *   node render.js header     render only outputs whose path contains "header"
 *
 * Needs Playwright with Chromium: npm install && npx playwright install chromium
 */
const path = require('path');
const fs = require('fs');
const { chromium } = require('playwright');

const ROOT = __dirname;
const REPO = path.resolve(ROOT, '..');

const headers = [
  ['about', 'About', 'cup', 'creeper,pig'],
  ['features', 'Features', 'star', 'zombie,cow'],
  ['the-heads', 'The heads', 'head', 'enderman,sheep'],
  ['how-it-works', 'How it works', 'sword', 'skeleton,slime'],
  ['installation', 'Installation', 'arrow', 'fox,villager'],
  ['supported-versions', 'Supported versions', 'shield', 'blaze,bee'],
  ['configuration', 'Configuration', 'gear', 'spider,ghast'],
  ['compatibility', 'Compatibility', 'puzzle', 'axolotl,wither'],
  ['faq', 'FAQ', 'question', 'villager,pig'],
  ['building', 'Building from source', 'hammer', 'creeper,slime'],
  ['support', 'Support', 'bubble', 'bee,fox'],
];

const badges = [
  ['curseforge', 'platform', { platform: 'curseforge' }],
  ['github', 'platform', { platform: 'github' }],
  ['fabric', 'loader', { loader: 'fabric' }],
  ['forge', 'loader', { loader: 'forge' }],
  ['neoforge', 'loader', { loader: 'neoforge' }],
  ['requires-fabric-api', 'requires', { name: 'Fabric API' }],
  ['lts-1.20.1', 'lts', { name: 'Minecraft 1.20.1' }],
  ['lts-1.21.1', 'lts', { name: 'Minecraft 1.21.1' }],
  ['lts-26.x', 'lts', { name: 'Minecraft 26.x' }],
];

const jobs = [
  { page: 'icon.html', query: { scale: 16 }, out: 'icon.png' },
  { page: 'icon.html', query: { scale: 8 }, out: '../shared/src/main/resources/popoff.png' },
  { page: 'logo.html', out: 'logo.png' },
  { page: 'banner.html', out: 'banner.png' },
  { page: 'footer.html', out: 'footer.png' },
  ...headers.map(([file, title, icon, mobs]) => ({ page: 'header.html', query: { title, icon, mobs }, out: `headers/${file}.png` })),
  ...badges.map(([file, kind, q]) => ({ page: 'badge.html', query: { kind, ...q }, out: `badges/${file}.png` })),
];

(async () => {
  const filter = process.argv[2];
  const todo = jobs.filter((j) => !filter || j.out.includes(filter));
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 2000, height: 1200 }, deviceScaleFactor: 1 });
  page.on('pageerror', (e) => console.error('page error:', e.message));
  page.on('console', (m) => m.type() === 'error' && console.error('console:', m.text()));
  for (const job of todo) {
    const url = new URL('file://' + path.join(ROOT, 'src', job.page));
    for (const [k, v] of Object.entries(job.query || {})) url.searchParams.set(k, v);
    await page.goto(url.href);
    await page.waitForSelector('body[data-ready="1"]', { timeout: 15000 });
    const out = path.resolve(ROOT, job.out);
    fs.mkdirSync(path.dirname(out), { recursive: true });
    await page.locator('#art').screenshot({ path: out, omitBackground: true });
    console.log('rendered', path.relative(REPO, out));
  }
  await browser.close();
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
