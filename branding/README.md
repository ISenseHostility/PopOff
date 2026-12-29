<img src="logo.png" alt="Pop Off!" width="420">

# Branding

The logo, banners, section headers and badges of Pop Off! They are all drawn in code, from the HTML pages in
[`src/`](src), and rendered to PNG with Chromium, so they stay crisp and are easy to change. The mob faces are drawn by
hand as small pixel maps in [`src/lib/pixel.js`](src/lib/pixel.js); nothing here comes from the game's files. The only
exception are the screenshots, which are taken in Minecraft.

| File | Used for |
| --- | --- |
| [`icon.png`](icon.png) | Project avatar on CurseForge |
| [`icon.gif`](icon.gif) | The same icon, animated. Its first frame is `icon.png` |
| [`logo.png`](logo.png) | Icon and wordmark on a transparent background |
| [`banner.png`](banner.png), [`footer.png`](footer.png) | Top and bottom of the README and the CurseForge page |
| [`headers/`](headers) | Section headers |
| [`badges/`](badges) | Download, loader and LTS badges, rendered at twice their size: show them at `height="40"` |
| [`screenshots/`](screenshots) | The heads in the game, also for the gallery on CurseForge |
| [`../shared/src/main/resources/popoff.png`](../shared/src/main/resources/popoff.png) | The mod's icon in the game |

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
