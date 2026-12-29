<img src="logo.gif" alt="Pop Off!" width="420">

# Branding

The logo, banners, section headers and badges of Pop Off! They are all drawn in code, from the HTML pages in
[`src/`](src), and rendered to GIF and PNG with Chromium, so they stay crisp and are easy to change. The mob faces are drawn by
hand as small pixel maps in [`src/lib/pixel.js`](src/lib/pixel.js); nothing here comes from the game's files. The only
exception are the screenshots, which are taken in Minecraft.

| File | Used for |
| --- | --- |
| [`icon.gif`](icon.gif) | Project avatar on CurseForge |
| [`logo.gif`](logo.gif) | Icon and wordmark on a transparent background |
| [`banner.gif`](banner.gif), [`footer.gif`](footer.gif) | Top and bottom of the README and the CurseForge page |
| [`headers/`](headers) | Section headers |
| [`badges/`](badges) | Download, loader and LTS badges, rendered at twice their size: show them at `height="40"` |
| [`screenshots/`](screenshots) | The heads in the game, also for the gallery on CurseForge |
| [`../shared/src/main/resources/popoff.png`](../shared/src/main/resources/popoff.png) | The mod's icon in the game |

Every GIF has a PNG of the same name next to it: its first frame, for places that don't show GIFs. Don't delete those,
because older versions of the CurseForge page load them.

[`README.md`](../README.md) uses relative paths. [`curseforge.html`](../curseforge.html) loads the images from this
repository's default branch, so they show up on CurseForge once this folder is on that branch. Paste the file into the
source view (`<>`) of CurseForge's description editor.

## Rendering

```bash
cd branding
npm install
npx playwright install chromium
npm run render
```

`node render.js header` renders only the files with "header" in their path, and `node render.js .gif` only what moves.

## Movement

A page that moves hands its drawing to `show` in [`pixel.js`](src/lib/pixel.js), which draws one frame at a time.
`clock` holds the current frame, and everything that moves reads it, mostly through `hop`, `blink`, `part` and `sway`.
A frame takes 80 ms.

- The first frame has to be the picture without any movement, because it's also the PNG.
- Use a multiple of 24 frames, so that everything is back in its place at the end of the loop.
- To add movement to a page, list it with `moving` in [`render.js`](render.js).

## Colours and fonts

| Colour | Used for |
| --- | --- |
| `#57182c` | The walls of the trophy hall |
| `#1c070d` | Outlines and shadows |
| `#ff5747` | "Pop" |
| `#ffc83d` | "Off!" and headings |
| `#5cc24c` | The creeper, and the LTS badges |
| `#fff2de` | Text |

Fonts: [Jersey 10](https://fonts.google.com/specimen/Jersey+10) for titles,
[Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans) for text and
[Silkscreen](https://fonts.google.com/specimen/Silkscreen) for small capitals, all under the SIL Open Font License
([`src/fonts/OFL.txt`](src/fonts/OFL.txt)). The CurseForge and GitHub glyphs are from
[Simple Icons](https://simpleicons.org/) (CC0).
