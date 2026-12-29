/*
 * Pop Off!: a tiny pixel-art engine shared by every branding page.
 *
 * Art is drawn on small canvases (1 canvas pixel = 1 art pixel) and scaled up
 * with nearest-neighbour sampling, so every output image stays crisp.
 * Everything is deterministic: random details use a seeded generator.
 */
(function (global) {
  'use strict';

  // ---------------------------------------------------------------- palette
  const C = {
    ink: '#1c070d',        // outlines, the darkest corner of the hall
    n0: '#26090f',
    n1: '#330d17',
    n2: '#441222',
    n3: '#57182c',
    n4: '#6c2036',
    n5: '#862c43',
    n6: '#a43c53',

    pop: '#ff5747',
    popLight: '#ffa07c',
    popDark: '#bd2b38',
    gold: '#ffc83d',
    goldLight: '#fff0a6',
    goldDark: '#c5851b',
    cream: '#fff2de',
    creamDim: '#e2bfae',
    haze: '#b5757c',

    wood: '#a0673a',
    woodLight: '#c98d55',
    woodDark: '#6b3d20',
    woodDeep: '#43230f',

    stone: '#9b8c92',
    stoneLight: '#d3c6cb',
    stoneDark: '#62525a',
  };

  // ----------------------------------------------------------------- random
  function rng(seed) {
    let a = seed >>> 0;
    return function () {
      a = (a + 0x6d2b79f5) >>> 0;
      let t = a;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ---------------------------------------------------------------- canvas
  function canvas(w, h) {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    return c;
  }

  function px(ctx, x, y, color) {
    if (!color) return;
    ctx.fillStyle = color;
    ctx.fillRect(x, y, 1, 1);
  }

  /** Nearest-neighbour upscale of an art canvas into a new canvas. */
  function scaled(src, s) {
    const c = canvas(src.width * s, src.height * s);
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(src, 0, 0, c.width, c.height);
    return c;
  }

  // ------------------------------------------------------------- dithering
  const BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
  ];

  /** Picks between two colours using an ordered dither (t in 0..1). */
  function dither(x, y, t, a, b) {
    return (BAYER4[y & 3][x & 3] + 0.5) / 16 < t ? b : a;
  }

  /** Vertical gradient through `stops` (array of colours) with ordered dithering. */
  function vGradient(ctx, x0, y0, w, h, stops) {
    const n = stops.length - 1;
    for (let y = 0; y < h; y++) {
      const f = (y / Math.max(1, h - 1)) * n;
      const i = Math.min(n - 1, Math.floor(f));
      const t = f - i;
      for (let x = 0; x < w; x++) {
        px(ctx, x0 + x, y0 + y, dither(x0 + x, y0 + y, t, stops[i], stops[i + 1]));
      }
    }
  }

  /** Soft circular glow made of dithered rings, drawn only where `mask` allows. */
  function glow(ctx, cx, cy, radius, colors, mask) {
    const n = colors.length;
    for (let y = Math.floor(cy - radius); y <= cy + radius; y++) {
      for (let x = Math.floor(cx - radius); x <= cx + radius; x++) {
        if (mask && !mask(x, y)) continue;
        const d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy) / radius;
        if (d >= 1) continue;
        const f = (1 - d) * n; // 0 at the rim, n at the centre
        const i = Math.floor(f);
        const t = f - i;
        if (i === 0) {
          if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < t) px(ctx, x, y, colors[0]);
        } else {
          px(ctx, x, y, dither(x, y, t, colors[i - 1], colors[Math.min(i, n - 1)]));
        }
      }
    }
  }

  // ---------------------------------------------------------------- sprites
  /**
   * A sprite from an ASCII map. `.` and space are transparent; every other
   * character is looked up in `pal`.
   */
  function sprite(rows, pal) {
    const w = rows[0].length;
    rows.forEach((r, i) => {
      if (r.length !== w) throw new Error(`sprite row ${i} is ${r.length} wide, expected ${w}`);
    });
    const data = rows.map((r) => [...r].map((ch) => (ch === '.' || ch === ' ' ? null : pal[ch])));
    rows.forEach((r) => [...r].forEach((ch) => {
      if (ch !== '.' && ch !== ' ' && !(ch in pal)) throw new Error(`no colour for '${ch}'`);
    }));
    return { w, h: rows.length, data };
  }

  /**
   * A shaded sprite from an inside-test: pixels touching the outside on the top
   * or left get the light shade, on the bottom or right the dark shade, and a
   * one-pixel outline is added around the shape (so the sprite grows by 2).
   */
  function bevel(w, h, inside, col) {
    const ins = (x, y) => x >= 0 && y >= 0 && x < w && y < h && inside(x, y);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = null;
        if (ins(x, y)) {
          if (!ins(x, y - 1) || !ins(x - 1, y)) c = col.light || col.fill;
          else if (!ins(x, y + 1) || !ins(x + 1, y)) c = col.dark || col.fill;
          else c = col.fill;
          if (col.paint) c = col.paint(x, y, c) || c;
        } else if (col.outline && (ins(x - 1, y) || ins(x + 1, y) || ins(x, y - 1) || ins(x, y + 1))) {
          c = col.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Shaded sprite from a mask drawn with `#` (inside) and `.` (outside). */
  function mask(rows, col) {
    const w = rows[0].length;
    return bevel(w, rows.length, (x, y) => rows[y][x] === '#', col);
  }

  function draw(ctx, spr, x, y, opts = {}) {
    for (let j = 0; j < spr.h; j++) {
      for (let i = 0; i < spr.w; i++) {
        const c = spr.data[j][opts.flip ? spr.w - 1 - i : i];
        if (c) px(ctx, x + i, y + j, opts.tint || c);
      }
    }
  }

  // -------------------------------------------------------- sprite library
  const S = {};

  /*
   * Mob faces, 10 by 10 pixels. Capitals and digits are looked up in the
   * face's own palette; `.` is the skin, which gets a little random mottling.
   */
  const FACES = {
    creeper: {
      skin: ['#5cc24c', '#6fd45c', '#4cab42'],
      rows: ['..........', '..........', '..........', '.KKK..KKK.', '.KKK..KKK.', '....KK....', '...KKKK...', '..KKKKKK..', '..KK..KK..', '..........'],
      pal: { K: '#12250f' },
    },
    pig: {
      skin: ['#f2a3a0', '#f7b1ab', '#e79493'],
      rows: ['..........', '..........', '..........', 'KW......WK', 'KW......WK', '...PPPP...', '..PPPPPP..', '..PDPPDP..', '..PPPPPP..', '..........'],
      pal: { K: '#2a1518', W: '#ffffff', P: '#ffc6bd', D: '#9c4650' },
    },
    zombie: {
      skin: ['#5e9a50', '#6aa85a', '#528a47'],
      rows: ['DDDDDDDDDD', 'DDDDDDDDDD', 'D........D', '..........', '.EEE..EEE.', '.EEE..EEE.', '....DD....', '..........', '...DDDD...', '..........'],
      pal: { D: '#3c6a37', E: '#14200f' },
    },
    skeleton: {
      skin: ['#d9d6d2', '#e6e3df', '#c9c5c1'],
      rows: ['..........', '..........', '..........', '.KKK..KKK.', '.KKK..KKK.', '....GG....', '..........', 'GKKKKKKKKG', '.G.G..G.G.', '..........'],
      pal: { K: '#2b262b', G: '#9d979a' },
    },
    enderman: {
      skin: ['#1d1822', '#261f2c', '#17121b'],
      rows: ['..........', '..........', '..........', '..........', '..........', 'PWP....PWP', '..........', '..........', '..........', '..........'],
      pal: { P: '#c86bff', W: '#f6d9ff' },
    },
    cow: {
      skin: ['#6f4a34', '#7d543b', '#5f3e2b'],
      rows: ['...WWWW...', '...WWWW...', '....WW....', 'KW......WK', 'KW......WK', '..........', '..GGGGGG..', '.GGDGGDGG.', '.GGGGGGGG.', '..GKKKKG..'],
      pal: { W: '#f6efe6', K: '#1c1210', G: '#cfc2bb', D: '#4c3b38' },
    },
    sheep: {
      skin: ['#f4ece2', '#fff8ee', '#e3d8cc'],
      rows: ['..........', '..........', '.FFFFFFFF.', '.KWFFFFWK.', '.KWFFFFWK.', '.FFFFFFFF.', '.FFFPPFFF.', '.FFFPPFFF.', '..FFFFFF..', '..........'],
      pal: { F: '#dcb69b', K: '#2a1a18', W: '#ffffff', P: '#c98f86' },
    },
    slime: {
      skin: ['#7fd070', '#92de80', '#6cbd60'],
      rows: ['LLLLLLLLLL', 'L........L', 'L........L', 'L.KK..KK.L', 'L.KK..KK.L', 'L........L', 'L....KK..L', 'L........L', 'L........L', 'LLLLLLLLLL'],
      pal: { L: '#a9eb95', K: '#23461f' },
    },
    blaze: {
      skin: ['#ffb52e', '#ffc84a', '#f09a1f'],
      rows: ['DDDDDDDDDD', 'D..D..D..D', '..........', 'DDDD..DDDD', '.KKW..WKK.', '..........', '..YYYYYY..', '.Y......Y.', '..D.DD.D..', 'DDDDDDDDDD'],
      pal: { D: '#c26a14', K: '#3a1a08', W: '#ffffff', Y: '#ffe88a' },
    },
    spider: {
      skin: ['#3b2f2c', '#473834', '#2f2523'],
      rows: ['..........', '...R..R...', '..........', '.RR....RR.', '.RR.RR.RR.', '....RR....', '..........', '..T....T..', '..TT..TT..', '..T....T..'],
      pal: { R: '#ff4338', T: '#8d7a6e' },
    },
    villager: {
      skin: ['#c98f6f', '#d59c7b', '#b98061'],
      rows: ['..........', '..........', '.BBBBBBBB.', '..........', '.WG....GW.', '....NN....', '....NN....', '....NN....', '.MMMNNMMM.', '..........'],
      pal: { B: '#4a2c20', W: '#ffffff', G: '#2f7a3c', N: '#a96b50', M: '#8a5340' },
    },
    fox: {
      skin: ['#ec8a35', '#f59a45', '#d97826'],
      rows: ['..........', '..........', '..........', '.KW....WK.', '.KW....WK.', 'WWW....WWW', 'WWWW..WWWW', 'WWWWKKWWWW', 'WWWWKKWWWW', '.WWWWWWWW.'],
      pal: { K: '#2a1710', W: '#fff6ea' },
    },
    axolotl: {
      skin: ['#f7b8d4', '#ffc8df', '#e9a2c2'],
      rows: ['..........', '..........', '..........', '..........', 'KK......KK', 'KK......KK', 'P........P', '..DDDDDD..', '..........', '..........'],
      pal: { K: '#3a1c2c', P: '#ff8fb8', D: '#c9688f' },
    },
    ghast: {
      skin: ['#f3eeee', '#fffafa', '#e0d8d8'],
      rows: ['..........', '..........', '..........', '.GKK..KKG.', '..GG..GG..', '..GG..GG..', '..G....G..', '...KKKK...', '..KKRRKK..', '..........'],
      pal: { K: '#4b4146', G: '#a79ca1', R: '#c43b3b' },
    },
    bee: {
      skin: ['#f5c243', '#ffd05a', '#e2ad30'],
      rows: ['..........', '..........', '..........', 'KKB....BKK', 'KKK....KKK', 'KKK....KKK', '..........', '...D..D...', '....DD....', '..........'],
      pal: { K: '#2a1c14', B: '#8fd8ff', D: '#8a5a1a' },
    },
    wither: {
      skin: ['#3b383c', '#474448', '#2f2c30'],
      rows: ['..........', '..........', '..........', '.KWW..WWK.', '.KWW..WWK.', '..........', '..........', '.KKKKKKKK.', '.WKWKKWKW.', '..........'],
      pal: { K: '#121013', W: '#f0f4f6' },
    },
  };

  function shade(hex, f) {
    return '#' + [1, 3, 5].map((i) => Math.max(0, Math.min(255, Math.round(parseInt(hex.slice(i, i + 2), 16) * f))).toString(16).padStart(2, '0')).join('');
  }

  /**
   * A mob's head as a block, seen a little from above and from the side:
   * the face, a dark side of `d` pixels, a light top of `t` pixels, and an outline.
   */
  function headSprite(mob, d = 3, t = 2) {
    const face = FACES[mob], n = 10;
    const rand = rng([...mob].reduce((a, ch) => a * 31 + ch.charCodeAt(0), 7));
    const tones = Array.from({ length: n * n }, () => face.skin[Math.min(2, Math.floor(rand() * 4))]);
    const at = (x, y) => { const ch = face.rows[y][x]; return ch === '.' ? tones[y * n + x] : face.pal[ch]; };
    const W = n + d + 2, H = n + t + 2;
    const data = Array.from({ length: H }, () => Array(W).fill(null));
    for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) data[y + t + 1][x + 1] = at(x, y);
    // The top and the side lean to the back right.
    for (let j = 0; j < t; j++) for (let x = 0; x < n; x++) {
      const lean = Math.round(((j + 1) / t) * d);
      data[t - j][x + 1 + lean] = shade(tones[(j * 3 + x) % (n * n)], 1.18);
    }
    for (let i = 0; i < d; i++) for (let y = 0; y < n; y++) {
      const lean = Math.round(((i + 1) / d) * t);
      data[y + t + 1 - lean][n + 1 + i] = shade(tones[(y * n + i * 7 + 3) % (n * n)], 0.62);
    }
    for (let j = 0; j < H; j++) for (let i = 0; i < W; i++) {
      if (data[j][i]) continue;
      if ([[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => { const c = data[j + b]?.[i + a]; return c && c !== C.ink; })) data[j][i] = C.ink;
    }
    return { w: W, h: H, data };
  }
  S.head = headSprite;

  // The wooden board a trophy hangs on, with a brass name plate.
  S.plaque = () => mask([
    '..#############..',
    '.###############.',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '#################',
    '.###############.',
    '..#############..',
    '...###########...',
    '....#########....',
  ], {
    fill: C.wood, light: C.woodLight, dark: C.woodDark, outline: C.ink,
    paint: (x, y) => {
      if (y >= 16 && y <= 17 && x >= 6 && x <= 10) return y === 16 ? C.goldLight : C.goldDark;
      return (x * 5 + y * 3) % 17 === 0 ? C.woodDark : null;
    },
  });

  /** A plaque with a head on it. */
  S.trophy = (mob) => {
    const board = S.plaque(), head = headSprite(mob);
    const data = board.data.map((row) => [...row]);
    head.data.forEach((row, j) => row.forEach((c, i) => { if (c) data[j + 2][i + 2] = c; }));
    return { w: board.w, h: board.h, data };
  };

  /** The comic-book burst behind something that pops: a star with `n` points. */
  function burst(ctx, cx, cy, r1, r2, n, colors, turn = 0, mask = null) {
    for (let y = Math.floor(cy - r2); y <= cy + r2; y++) for (let x = Math.floor(cx - r2); x <= cx + r2; x++) {
      if (mask && !mask(x, y)) continue;
      const dx = x + 0.5 - cx, dy = y + 0.5 - cy;
      const a = ((Math.atan2(dy, dx) + turn) / (Math.PI * 2)) * n;
      const tip = Math.abs(((a % 1) + 1) % 1 - 0.5) * 2;
      const edge = r1 + (r2 - r1) * tip;
      const k = Math.hypot(dx, dy) / edge;
      if (k < 1) px(ctx, x, y, colors[Math.min(colors.length - 1, Math.floor(k * colors.length))]);
    }
  }

  // The neck that stays behind: the creeper's shoulders, seen from the front.
  S.neck = () => sprite([
    '.oooooooooo.',
    'oGddddddddGo',
    'oGgdgggdggGo',
    'oggggdggggdo',
    'ogdggggggggo',
    'oggggdggdggo',
    'ogggdgggggdo',
    'odggggdggggo',
    'oggdgggggdgo',
    'oggggggdgggo',
  ], { o: C.ink, G: '#8fe678', g: '#5cc24c', d: '#3f9138' });

  // A spring, squeezed or stretched to `h` pixels.
  S.spring = (h) => {
    const rows = [];
    for (let y = 0; y < h; y++) rows.push(['ooooooo.', '.owwwsso', 'ossswwwo'][y % 3 === 0 ? 0 : y % 3]);
    return sprite(rows, { o: C.ink, w: C.stoneLight, s: C.stone });
  };

  S.sword = () => sprite([
    '.........ooo',
    '........olwo',
    '.......olwmo',
    '......olwmo.',
    '.....olwmo..',
    'oo..olwmo...',
    'ogoolwmo....',
    '.oggwmo.....',
    '..oggo......',
    '.obogo......',
    'obo.ogo.....',
    'oo...oo.....',
  ], { o: C.ink, l: '#ffffff', w: C.stoneLight, m: C.stone, g: C.gold, b: C.wood });

  S.trophyCup = () => sprite([
    '..ooooooooo..',
    '.ooLgggggdoo.',
    'ogoLgggggdogo',
    'ogoLgggggdogo',
    'ogoLgggggdogo',
    '.ooLgggggdoo.',
    '...oLgggdo...',
    '....ogggo....',
    '.....ogo.....',
    '.....ogo.....',
    '....oggdo....',
    '...obbbbbo...',
    '...ooooooo...',
  ], { o: C.ink, L: C.goldLight, g: C.gold, d: C.goldDark, b: C.wood });

  S.star = () => mask([
    '....#....',
    '....#....',
    '...###...',
    '..#####..',
    '#########',
    '..#####..',
    '...###...',
    '....#....',
    '....#....',
  ], { fill: C.gold, light: C.goldLight, dark: C.goldDark, outline: C.ink });

  S.sparkle = (color = C.cream, core = '#ffffff') => sprite([
    '..a..',
    '..b..',
    'abcba',
    '..b..',
    '..a..',
  ], { a: C.n6, b: color, c: core });

  S.arrow = () => mask([
    '..#####..',
    '..#####..',
    '..#####..',
    '..#####..',
    '#########',
    '.#######.',
    '..#####..',
    '...###...',
    '....#....',
  ], { fill: C.pop, light: C.popLight, dark: C.popDark, outline: C.ink });

  S.tray = () => mask([
    '#.........#',
    '#.........#',
    '###########',
  ], { fill: C.cream, light: '#ffffff', dark: C.creamDim, outline: C.ink });

  S.question = () => mask([
    '.#####.',
    '###.###',
    '##...##',
    '....###',
    '...###.',
    '..###..',
    '..##...',
    '.......',
    '..##...',
    '..##...',
  ], { fill: C.gold, light: C.goldLight, dark: C.goldDark, outline: C.ink });

  S.shield = () => mask([
    '.#########.',
    '###########',
    '#######..##',
    '##..##..###',
    '###....####',
    '####..#####',
    '###########',
    '.#########.',
    '..#######..',
    '...#####...',
    '....###....',
    '.....#.....',
  ], { fill: C.gold, light: C.goldLight, dark: C.goldDark, outline: C.ink });

  S.gear = (d = 13) => {
    const c = d / 2;
    const inside = (x, y) => {
      const dx = x + 0.5 - c, dy = y + 0.5 - c;
      const r = Math.hypot(dx, dy);
      const a = Math.atan2(dy, dx) + Math.PI / 8;
      const tooth = ((a / (Math.PI / 4)) % 1 + 1) % 1 < 0.5;
      if (r < d * 0.16) return false;
      return r <= d * 0.36 || (r <= d * 0.5 && tooth);
    };
    return bevel(d, d, inside, { fill: C.stone, light: C.stoneLight, dark: C.stoneDark, outline: C.ink });
  };

  S.puzzle = () => mask([
    '....####........',
    '...######.......',
    '...######.......',
    '....####........',
    '############....',
    '############....',
    '############....',
    '############.##.',
    '..##############',
    '..##############',
    '..##############',
    '..##############',
    '############.##.',
    '############....',
    '############....',
    '############....',
  ], { fill: C.pop, light: C.popLight, dark: C.popDark, outline: C.ink });

  S.bubble = () => {
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      const inRect = (X >= 1 && X <= 14 && Y >= 0 && Y <= 9) && !(
        (X < 2 && Y < 1) || (X > 13 && Y < 1) || (X < 2 && Y > 8) || (X > 13 && Y > 8));
      const tail = Y > 9 && Y <= 12 && X >= 3 && X <= 3 + (12 - Y) * 1.4 + 0.5;
      return inRect || tail;
    };
    const dots = [[4, 4], [5, 4], [7, 4], [8, 4], [10, 4], [11, 4], [4, 5], [5, 5], [7, 5], [8, 5], [10, 5], [11, 5]];
    return bevel(15, 12, inside, {
      fill: C.cream, light: '#ffffff', dark: C.creamDim, outline: C.ink,
      paint: (x, y) => (dots.some(([a, b]) => a === x && b === y) ? C.n3 : null),
    });
  };

  S.hammer = () => {
    const head = mask([
      '.##########.',
      '############',
      '############',
      '.##########.',
    ], { fill: C.stone, light: C.stoneLight, dark: C.stoneDark, outline: C.ink });
    const handle = mask(['##', '##', '##', '##', '##', '##', '##', '##'],
      { fill: C.wood, light: '#c08550', dark: C.woodDark, outline: C.ink });
    const w = head.w, h = head.h + handle.h - 1;
    const data = Array.from({ length: h }, () => Array(w).fill(null));
    const put = (spr, ox, oy) => spr.data.forEach((row, j) => row.forEach((c, i) => {
      if (c && (!data[oy + j][ox + i] || data[oy + j][ox + i] === C.ink)) data[oy + j][ox + i] = c;
    }));
    put(handle, 5, head.h - 1);
    put(head, 0, 0);
    return { w, h, data };
  };

  /** Rounded-rectangle frame: clears the corners and draws a 1px outline. */
  function frame(ctx, w, h, r, outline, inner) {
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r : x + 0.5;
      const cy = y < r ? r : y >= h - r ? h - r : y + 0.5;
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r;
    };
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (!inside(x, y)) ctx.clearRect(x, y, 1, 1);
        else if (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) px(ctx, x, y, outline);
        else if (inner && (!inside(x, y - 2) || !inside(x - 2, y) || !inside(x + 2, y))) px(ctx, x, y, inner);
      }
    }
    return inside;
  }

  /** The wall of the trophy hall: dark red wallpaper with a small pattern, lighter in the middle. */
  function wallpaper(ctx, w, h, stops) {
    vGradient(ctx, 0, 0, w, h, stops);
    for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
      const i = ((x % 12) + 12) % 12, j = (((y + (Math.floor(x / 12) % 2) * 6) % 12) + 12) % 12;
      // A little diamond on every tile
      if (Math.abs(i - 6) + Math.abs(j - 6) === 2 || (i === 6 && j === 6)) px(ctx, x, y, 'rgba(255, 190, 190, 0.07)');
    }
  }

  /** The icon moves in icon.gif: this many frames, then it starts over. The first frame is icon.png. */
  const ICON_FRAMES = 24;

  /** The 32×32 mod icon: a creeper's head popping off. */
  function icon(f = 0) {
    // The head bobs on its spring, and the burst behind it swells and turns by one of its points.
    const spring = Math.sin(2 * Math.PI * f / 12), up = Math.round(2.3 * spring), turn = 2 * Math.PI / 12 * f / ICON_FRAMES;
    const W = 32, H = 32;
    const sub = canvas(W, H);
    const c = sub.getContext('2d');
    wallpaper(c, W, H, [C.n5, C.n4, C.n3, C.n2, C.n1]);
    const inside = frame(c, W, H, 3, C.ink, null);
    const inner = (x, y) => inside(x, y) && x > 0 && y > 0 && x < W - 1 && y < H - 1;
    burst(c, 16, 12.5, 10.5 + spring, 16 + spring, 12, [C.goldLight, C.goldLight, C.gold, C.gold, '#ff9a2e', C.pop], 0.13 + turn, inner);
    draw(c, S.neck(), 10, 25);
    draw(c, S.spring(6 + up), 12, 20 - up);
    draw(c, headSprite('creeper', 4, 3), 8, 5 - up);
    frame(c, W, H, 3, C.ink, null);
    return sub;
  }

  /** Marks the page as finished once fonts are loaded (the renderer waits on this). */
  function ready() {
    document.fonts.ready.then(() => requestAnimationFrame(() => { document.body.dataset.ready = '1'; }));
  }

  function param(name, fallback) {
    const v = new URLSearchParams(location.search).get(name);
    return v === null ? fallback : v;
  }

  global.PX = { C, FACES, rng, canvas, px, scaled, dither, vGradient, glow, sprite, bevel, mask, draw, S, burst, wallpaper, frame, icon, ready, param };
})(window);
