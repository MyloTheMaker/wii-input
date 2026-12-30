#!/usr/bin/env python3
"""Draws every texture of the mod: one sheet of 16x16 pictures, a list of where each one is, and the skins. All of it is made here, nothing is taken from other games."""
import math, os, random, sys
from PIL import Image, ImageDraw
OUT = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/padventure/textures'
N = 32
sheet = Image.new('RGBA', (512, 512)); names = {}
def rgb(h, a=255): return (h >> 16 & 255, h >> 8 & 255, h & 255, a)
def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(4))
def dark(c, k): return (max(0, min(255, int(c[0] * k))), max(0, min(255, int(c[1] * k))), max(0, min(255, int(c[2] * k))), c[3])
def put(name, im):
    if name in names: raise SystemExit('two pictures called ' + name)
    i = len(names); names[name] = i; sheet.paste(im, (i % N * 16, i // N * 16))
def new(c=None): return Image.new('RGBA', (16, 16), c or (0, 0, 0, 0))
def noise(base, seed, amount=.09, step=1):
    r = random.Random(seed); im = new(); g = {}
    for y in range(16):
        for x in range(16):
            k = g.setdefault((x // step, y // step), r.choice([1 - amount, 1, 1, 1 + amount])); im.putpixel((x, y), dark(base, k))
    return im
def edge(im, light=1.22, low=.72, w=1):
    for i in range(16):
        for k in range(w):
            for p, f in (((i, k), light), ((k, i), light * .96), ((i, 15 - k), low), ((15 - k, i), low * 1.06)): im.putpixel(p, dark(im.getpixel(p), f))
    return im

# ------------------------------------------------------------------ the ground of every theme: fringe, dirt, light spots
THEMES = {'meadow': (0x63C74D, 0x8E5B3A, 0xA9734A), 'cave': (0x7C8CA6, 0x4B5468, 0x5D6880), 'desert': (0xF4D27A, 0xD59B52, 0xE3B067), 'snow': (0xF4FAFF, 0x6E88A8, 0x86A2C2), 'sky': (0xFFFFFF, 0xA9C6F2, 0xC4DAFA), 'castle': (0x8A7F98, 0x4A4358, 0x5B5370), 'night': (0x4C8C86, 0x3D3A63, 0x4E4A7C), 'deep': (0x4FD0B0, 0x2F6A86, 0x3F82A0), 'volcano': (0xFF8A3A, 0x4A2A2E, 0x6A3634), 'neon': (0x3DE8E0, 0x1B2450, 0x2A3A78)}
for i, (t, (top, dirt, spot)) in enumerate(THEMES.items()):
    top, dirt, spot = rgb(top), rgb(dirt), rgb(spot); r = random.Random(i * 7 + 1)
    side = noise(dirt, i, .05)
    if t == 'castle' or t == 'cave':
        d = ImageDraw.Draw(side)
        for y in range(0, 16, 8):
            d.line((0, y, 15, y), fill=dark(dirt, .7)); d.line((0, y + 1, 15, y + 1), fill=dark(dirt, 1.18))
            x = 4 if y else 11; d.line((x, y, x, y + 7), fill=dark(dirt, .7)); d.line((x + 1, y + 1, x + 1, y + 7), fill=dark(dirt, 1.14))
    else:
        for _ in range(7):
            x, y = r.randrange(15), r.randrange(15); side.putpixel((x, y), spot); side.putpixel((x + 1, y), spot); side.putpixel((x, y + 1), dark(dirt, .82)); side.putpixel((x + 1, y + 1), dark(dirt, .82))
    put('ground_side_' + t, side)
    f = side.copy()
    for x in range(16):
        n = 4 + [0, 1, 2, 1, 0, 1, 2, 2, 1, 0, 0, 1, 2, 1, 1, 0][(x * 5 + i * 3) % 16]
        for y in range(n): f.putpixel((x, y), dark(top, 1.12 if y == 0 else 1.0 if y < n - 1 else .78))
        f.putpixel((x, n), dark(dirt, .72))
    put('ground_top_' + t, f)
    up = noise(top, i + 40, .045)
    for _ in range(6): up.putpixel((r.randrange(16), r.randrange(16)), dark(top, .86))
    put('ground_up_' + t, up)

# ------------------------------------------------------------------ blocks
def brick(c, seed=3):
    im = noise(c, seed, .05); d = ImageDraw.Draw(im); m = dark(c, .58); h = dark(c, 1.25)
    for k, y in enumerate((0, 5, 10)):
        d.line((0, y, 15, y), fill=m); d.line((0, y + 1, 15, y + 1), fill=h)
        for x in ((3, 11) if k % 2 else (7, 15)): d.line((x, y, x, y + 5), fill=m)
    d.line((0, 15, 15, 15), fill=m); return im
put('brick', brick(rgb(0xD0683C)))
STAR = ['.......##.......', '......####......', '......####......', '.....######.....', '.##############.', '.##############.', '..############..', '...##########...', '....########....', '....########....', '...##########...', '...####..####...', '..###......###..', '..##........##..']
for f in range(4):
    c = rgb([0xFFC933, 0xFFC933, 0xFFD65C, 0xFFE28A][f]); im = edge(noise(c, 9, .03), 1.2, .68)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): im.putpixel((x, y), rgb(0x9A5A12))
    small = Image.new('RGBA', (16, 14)); [small.putpixel((x, y), rgb(0xFFFFFF)) for y, l in enumerate(STAR) for x, q in enumerate(l) if q == '#']
    s = small.resize((10, 9), Image.NEAREST); sh = Image.new('RGBA', (10, 9)); [sh.putpixel((x, y), rgb(0xA8641A)) for x in range(10) for y in range(9) if s.getpixel((x, y))[3]]
    im.alpha_composite(sh, (4, 4)); im.alpha_composite(s, (3, 3)); put('prize%d' % f, im)
u = edge(noise(rgb(0x8E6A4C), 4, .05), 1.15, .66); [u.putpixel(p, rgb(0x4E3624)) for p in ((2, 2), (13, 2), (2, 13), (13, 13))]; put('used', u)
h = edge(noise(rgb(0xB9B4C6), 5, .04), 1.12, .8); put('hard', h)
w = noise(rgb(0xB98249), 6, .05)
for y in (3, 7, 11, 15): ImageDraw.Draw(w).line((0, y, 15, y), fill=rgb(0x7D5229))
for x, y in ((4, 1), (11, 5), (6, 9), (13, 13)): w.putpixel((x, y), rgb(0x7D5229))
put('wood', w)
put('stone', noise(rgb(0x8C93A1), 8, .08, 2))
ic = noise(rgb(0x8AD4F7), 10, .035)
for y in range(16):
    for x in range(16):
        k = (x + y) / 30; c = ic.getpixel((x, y)); ic.putpixel((x, y), tuple(int(c[i] + (255 - c[i]) * max(0, .42 - k * .7)) if k < .6 else int(c[i] * (1 - (k - .6) * .35)) for i in range(3)) + (255,))
d = ImageDraw.Draw(ic); d.line((0, 0, 15, 0), fill=rgb(0xF6FDFF)); d.line((0, 0, 0, 15), fill=rgb(0xDDF5FF)); d.line((0, 15, 15, 15), fill=rgb(0x4E9BD0)); d.line((15, 1, 15, 15), fill=rgb(0x5FAEDF)); d.line((1, 14, 14, 14), fill=rgb(0x6FBBE8))
d.line((3, 8, 8, 3), fill=rgb(0xFFFFFF)); d.line((3, 9, 9, 3), fill=rgb(0xFFFFFF)); d.line((5, 11, 11, 5), fill=rgb(0xE4F8FF)); d.line((10, 13, 13, 10), fill=rgb(0xD2F1FF))
d.line([(12, 2), (10, 4), (12, 6)], fill=rgb(0x5DB3E4)); d.line([(2, 12), (4, 11), (5, 13)], fill=rgb(0x5DB3E4)); ic.putpixel((12, 3), rgb(0xFFFFFF)); ic.putpixel((3, 3), rgb(0xFFFFFF)); put('ice_block', ic)
ck = edge(noise(rgb(0xB59B7C), 11, .06), 1.18, .66); d = ImageDraw.Draw(ck); d.line([(3, 1), (6, 5), (4, 8), (8, 11), (7, 15)], fill=rgb(0x5E4632)); d.line([(6, 5), (11, 4), (14, 7)], fill=rgb(0x5E4632)); d.line([(8, 11), (12, 12)], fill=rgb(0x5E4632)); put('cracked', ck)
cl = noise(rgb(0xF5FBFF), 12, .02); [cl.putpixel((x, y), rgb(0xCFE2F8)) for x in range(16) for y in range(12, 16)]; put('cloud', cl)
pl = noise(rgb(0xD79A55), 13, .05); d = ImageDraw.Draw(pl); [d.line((0, y, 15, y), fill=rgb(0x8B5A2B)) for y in (5, 10, 15)]; d.line((5, 0, 5, 5), fill=rgb(0x8B5A2B)); d.line((11, 6, 11, 10), fill=rgb(0x8B5A2B)); put('plank', pl)
nt = edge(noise(rgb(0xFF9BCB), 14, .02), 1.12, .72); d = ImageDraw.Draw(nt); d.rectangle((9, 3, 10, 10), fill=rgb(0xFFFFFF)); d.rectangle((6, 9, 9, 11), fill=rgb(0xFFFFFF)); d.rectangle((10, 3, 12, 5), fill=rgb(0xFFFFFF)); put('note', nt)
dn = edge(noise(rgb(0xF2A65A), 15, .04), 1.2, .66); ImageDraw.Draw(dn).ellipse((4, 4, 11, 11), fill=rgb(0x9A5B25), outline=rgb(0xFFD8A3)); put('donut', dn)
for f in range(4):
    b = noise(rgb(0x4A4E5C), 16, .03); d = ImageDraw.Draw(b)
    for k in range(-1, 3): x = k * 8 + f * 2; d.line([(x, 2), (x + 4, 7), (x, 12)], fill=rgb(0xFFD23F), width=2)
    d.line((0, 0, 15, 0), fill=rgb(0x8890A6)); d.line((0, 15, 15, 15), fill=rgb(0x23262F)); put('belt%d' % f, b)
sl = noise(rgb(0x7BE07B, 215), 17, .03); ImageDraw.Draw(sl).rectangle((4, 4, 11, 11), fill=rgb(0x4DBB58, 230)); edge(sl, 1.15, .75); put('slime', sl)
sp = new(); d = ImageDraw.Draw(sp)
for x in (0, 5, 10): d.polygon([(x, 15), (x + 2.5, 1), (x + 5, 15)], fill=rgb(0xC9CEDB)); d.line((x + 3, 4, x + 5, 15), fill=rgb(0x7D8496)); d.line((x + 2, 2, x + 2, 5), fill=rgb(0xFFFFFF))
put('spikes', sp)
for f in range(4):
    l = new()
    for y in range(16):
        for x in range(16):
            v = math.sin((x + f * 4) * math.pi / 8 + math.sin(y * math.pi / 8 + f * math.pi / 2) * 1.5) + math.sin(y * math.pi / 4 + x * math.pi / 8 + f * math.pi / 2); l.putpixel((x, y), rgb(0xFFE066 if v > 1.2 else 0xFF9A2E if v > .2 else 0xF2541B if v > -1 else 0xC93612))
    put('lava%d' % f, l)
for f in range(4):
    l = new()
    for y in range(16):
        for x in range(16): v = math.sin((x + f * 4) * math.pi / 8 + math.sin(y * math.pi / 8) * 2); l.putpixel((x, y), rgb(0x62B6F6 if v > .97 else 0x3F9FF0, 98 if v > .97 else 86))
    put('water%d' % f, l)
put('sand', noise(rgb(0xE8C06A), 18, .1))
v = new(); d = ImageDraw.Draw(v); d.line((7, 0, 7, 15), fill=rgb(0x2E8B3D), width=2)
for y, s in ((2, -1), (6, 1), (10, -1), (14, 1)): d.ellipse((7 - 5 if s < 0 else 8, y - 2, 7 if s < 0 else 13, y + 1), fill=rgb(0x5FCF5F), outline=rgb(0x2E8B3D))
put('vine', v)
def disc(a, b, c, sym):
    im = new(); d = ImageDraw.Draw(im); d.ellipse((1, 1, 14, 14), fill=rgb(a), outline=rgb(c)); d.ellipse((3, 3, 12, 12), fill=rgb(b)); sym(d); return im
put('coin_edge', noise(rgb(0xE0A424), 19, .05))
hi = new(); d = ImageDraw.Draw(hi); [d.point((x, y), fill=rgb(0xFFFFFF, 190)) for x in range(16) for y in range(16) if (x in (0, 15) or y in (0, 15)) and (x + y) % 3]; d.text((5, 2), '?', fill=rgb(0xFFFFFF, 200)); put('hidden', hi)
for n, c in (('red', 0xF0484F), ('blue', 0x3F8CF5)):
    a = edge(noise(rgb(c), 20, .03), 1.25, .66, 2); d = ImageDraw.Draw(a); d.rectangle((5, 5, 10, 10), fill=dark(rgb(c), 1.3)); put(n, a)
    o = new(); d = ImageDraw.Draw(o); [d.point((x, y), fill=rgb(c, 200)) for x in range(16) for y in range(16) if (x in (0, 15) or y in (0, 15)) and (x + y) % 4 < 2]; put(n + '_off', o)
for n, c in (('switch_on', 0xF0484F), ('switch_off', 0x3F8CF5)):
    a = edge(noise(rgb(0xF4F4FA), 21, .02), 1.0, .66, 2); d = ImageDraw.Draw(a); d.ellipse((3, 3, 12, 12), fill=rgb(c), outline=dark(rgb(c), .6)); d.line((5, 5, 7, 4), fill=rgb(0xFFFFFF)); put(n, a)
for f in range(2):
    a = noise(rgb(0x2A3B66), 22, .03); d = ImageDraw.Draw(a)
    for k in range(3): x = k * 6 - 1 + f * 3; d.polygon([(x, 2), (x + 3, 2), (x + 6, 8), (x + 3, 14), (x, 14), (x + 3, 8)], fill=rgb(0x53F2FF if k % 2 == f else 0xFFE34D))
    put('dash%d' % f, a)
lk = edge(noise(rgb(0xD7A93A), 23, .04), 1.2, .6, 2); d = ImageDraw.Draw(lk); d.ellipse((5, 4, 10, 9), fill=rgb(0x3A2A12)); d.polygon([(7, 7), (9, 7), (10, 13), (5, 13)], fill=rgb(0x3A2A12)); put('lock', lk)
gl = new(rgb(0xCFF3FF, 60)); d = ImageDraw.Draw(gl); d.rectangle((0, 0, 15, 15), outline=rgb(0xEAFBFF, 230)); d.line((3, 7, 7, 3), fill=rgb(0xFFFFFF, 220)); d.line((3, 10, 10, 3), fill=rgb(0xFFFFFF, 150)); put('glass', gl)
p = new(); [p.putpixel((x, y), rgb(int('%02x' % int(255 * [.62, .8, 1, 1, .95, .88, .84, .82, .8, .77, .74, .7, .66, .6, .52, .42][x]) * 3, 16))) for x in range(16) for y in range(16)]; put('pipe', p)
q = new(); d = ImageDraw.Draw(q); d.rectangle((0, 0, 15, 15), fill=rgb(0xE8E8E8)); d.rectangle((2, 2, 13, 13), fill=rgb(0x141018)); put('pipe_mouth', q); put('white', new(rgb(0xFFFFFF)))
def art(name, rows, pal, seed=None):
    im = new(); h = len(rows); oy = (16 - h) if name in ('grass', 'flower', 'flower2', 'bush', 'fence', 'torch', 'crystal', 'cable', 'screen') else (16 - h) // 2
    for y, l in enumerate(rows):
        ox = (16 - len(l)) // 2
        for x, c in enumerate(l):
            if c != '.' and c != ' ': im.putpixel((x + ox, y + oy), rgb(pal[c]))
    put(name, im); return im
G = {'g': 0x4FB845, 'G': 0x2F8A3A, 'l': 0x86E06B, 'r': 0xF0525A, 'y': 0xFFE066, 'w': 0xFFFFFF, 'b': 0x6BA8FF, 'd': 0x6B4526, 'D': 0x4A2E18, 'o': 0xFF9A2E, 'k': 0x1E1A2B, 'c': 0x5FE8FF, 'C': 0x2FA8D8, 'p': 0xC77DFF, 'P': 0x8A46D0, 's': 0x9AA3B8, 'S': 0x5D667C, 'm': 0xFF7AC8, 'e': 0xE8E4F2, 'n': 0xC98A4A}
art('grass', ['...l......l.....', 'l..g..l..g...l..', 'g.lg..g.lg..lg.l', 'gGgg.gg.gG.lgg.g', 'GgGGgGggGgGgGggG'], G)
art('flower', ['....rr..........', '...ryyr....bb...', '...ryyr...bwwb..', '....rr....bwwb..', '....G......bb...', '..g.G.......G.g.', '...gG.....g.G.g.', '....G......gGg..', '..g.G.g.....G...'], G)
art('bush', ['.....llgg.......', '...llgggggg.....', '..lgggggggGg....', '.lgggllgggggGg..', '.gggglgggggGgGg.', 'lggggggggGgggGG.', 'ggGggggGggggGgGG', 'GgggGggggGggGGGG', '.GGGGGGGGGGGGGG.'], G)
art('fence', ['.nn........nn...', '.nd........nd...', 'nnnnnnnnnnnnnnnn', 'dddddddddddddddd', '.nd........nd...', '.nd........nd...', 'nnnnnnnnnnnnnnnn', 'dddddddddddddddd', '.nd........nd...', '.nd........nd...', '.nd........nd...'], G)
art('torch', ['......yy........', '.....yooy.......', '.....oyyo.......', '.....owwo.......', '......oo........', '......nd........', '......nd........', '......nd........', '......nd........', '.....sSsS.......'], G)
art('crystal', ['.......c........', '......cwc....c..', '......cwC...cwC.', '..c...cwC...cwC.', '.cwC..cwC..ccwC.', '.cwC.ccwCC.cwCC.', '.cwCcccwCCccwCC.', 'ccwCCcCwCCCcwCCC'], G)
art('cable', ['................', '...kkk......kkk.', '..kk.kk....kk.k.', '..k...kk..kk....', '.kk....kkkk.....', 'kk........kk..kk', 'k..........kkkk.'], G)
art('screen', ['ssssssssssssss', 'sSSSSSSSSSSSSs', 'sSkkkkkkkkkkSs', 'sSkcckkkkkkkSs', 'sSkkkkcckkkkSs', 'sSkcccckkkkkSs', 'sSkkkkkkkkkkSs', 'sSSSSSSSSrSySs', 'ssssssssssssss', '...ss....ss...'], G)
# ------------------------------------------------------------------ things to pick up
art('heart', ['.....ssss.....', '...kkkkkkkk...', '..kwgggggGk...', '..kwgyygGGk...', '..kwgyygGGk...', '..kgyyyyGGk...', '..kggyyyGGk...', '..kggyygGGk...', '..kggyygGGk...', '..kwggggGGk...', '..kssssssSk...', '..kssssssSk...', '...kkkkkkkk...'], G)
def bulb(n, a, b): art(n, ['.....kkkk.....', '...kkaaaakk...', '..kaawwaaabk..', '..kawwaaaabk..', '.kaawaabaaabk.', '.kaaabaabaabk.', '.kaaabbbbaabk.', '..kaabaabaabk.', '..kkaaaaaabk..', '...kkaaabbk...', '....kssssk....', '....kSssSk....', '.....kssk.....', '......kk......'], {**G, 'a': a, 'b': b})
bulb('fire', 0xFF8A2E, 0xD8431C); bulb('ice', 0x8FE8FF, 0x3FA0E0)
art('wing', ['..............', 'kkk........kkk', 'kwwkk.kk.kkwwk', 'kwwwwkookwwwwk', '.kwewwoowweawk'.replace('a', 'w'), '.kwwewoowewwk.', '..kwwwoowwwk..', '..kkwwoowwkk..', '....kkoooo....'.replace('oooo', 'ookk'), '.....koook....', '......kk......'], G)
art('drill', ['......kk......', '......kwk.....', '.....kwsk.....', '.....kssSk....', '....kwwwsk....', '....kssSSk....', '...kwwwwwsk...', '...ksssSSSk...', '..kwwwwwwwsk..', '..kssssSSSSk..', '.kooooooooook.', '.koyyooooooDk.', '..kkkkkkkkkk..'], G)
art('mimic', ['..kkk....kkk..', '.kmmmkkkkmmmk.', '.kmmmmmmmmmmk.', 'kmmmmmmmmmmmmk', 'kmwwkmmmmwwkmk', 'kmwkkmmmmwkkmk', 'kmmmmmmmmmmmmk', 'kmmkkkkkkkkmmk', 'kmmkrrrrrrkmmk', '.kmmkrrrrkmmk.', '..kmmkkkkmmk..', '...kkkkkkkk...'], G)
art('bomb', ['........kk....', '.......kooy...', '......kk.oy...', '....kkkkkk....', '...kPPPPPPkk..', '..kPwwPPPPPPk.', '.kPPwwPPPPPPk.', '.kPPPPPPPPPPk.', '.kPPPPPPPPkPk.', '.kPPPPPPPPPPk.', '..kPPPPPPPkk..', '...kkkkkkkk...'], {**G, 'P': 0x6A5BE8})
art('mini', ['..k..k..k..k..', '..s..s..s..s..', '.kkkkkkkkkkkk.', 'skccccccccCCks', '.kcwwccccccCk.', 'skcwccccccCCks', '.kcccckkccCCk.', 'skcccckkcCCCks', '.kccccccCCCCk.', '.kkkkkkkkkkkk.', '..s..s..s..s..', '..k..k..k..k..'], G)
art('giant', ['.k.k.k..k.k.k.', '.s.s.s..s.s.s.', 'kkkkkkkkkkkkkk', 'kyyyyyyyyyyook', 'kywwyyyyyyyook', 'kywyyrryyyyyok', 'kyyyrrrryyyyok', 'kyyrrrrrryyook', 'kyyyyrryyyyook', 'kyyyyrryyyyook', 'kyyyyyyyyoooo'.ljust(14, 'k'), 'kkkkkkkkkkkkkk', '.s.s.s..s.s.s.', '.k.k.k..k.k.k.'], G)
art('star', ['......kk......', '.....kwwk.....', '....kwccwk....', '...kwcccppk...', '..kwccccpppk..', '.kwcccmmpppPk.', 'kwccymmmmppPPk', 'kyyyyommmmPPPk', '.kyyyoorrmPPk.', '..kyyoorrrPk..', '...kyoorrrk...', '....kyorrk....', '.....koyk.....', '......kk......'], {**G, 'P': 0x7A4BE0})
art('life', ['....kkkkkk....', '..kkggggggkk..', '.kglllggggGGk.', '.kglkkggkkgGk.', 'kgglkkggkkggGk', 'kgggggggggggGk', 'kggkggggggkgGk', 'kgggkkkkkkggGk', '.kgggrrrrggGk.', '.kGggggggggGk.', '..kkGGGGGGkk..', '....kkkkkk....'], G)
art('medal', ['....kkkkkk....', '..kkyyyyyykk..', '.kyywwyyyyyyk.', '.kywyyooyyyok.', 'kyyyyyooyyyyok', 'kyyoooooooo'+'yok', 'kyyyoooooo'+'yyok', 'kyyyyooooyyyok', 'kyyyoo..ooyyok'.replace('..', 'yy'), 'kyyyoyyyyoyyok', '.kyyyyyyyyyok.', '.kyyyyyyyyook.', '..kkooooookk..', '....kkkkkk....'], {**G, 'o': 0xE8942A})
art('key', ['...kkkkk......', '..kyyyyyk.....', '.kyykkkyyk....', '.kyk...kyk....', '.kyk...kyk....', '.kyykkkyyk....', '..kyyyyyk.....', '...kkyyk......', '....kyyk......', '....kyyykk....', '....kyyyyk....', '....kyykk.....', '....kyyyyk....', '.....kkkk.....'], G)
art('seed', ['......kk......', '.....kllk.....', '....klggk.....', '...kkkkkkkk...', '..krrooyyllk..', '.krrwwyyllcck.', '.kroww.llccbk.'.replace('.l', 'yl'), '.kooyyllccbbk.', '.koyyllccbbpk.', '.kyyllccbbppk.', '..kllccbbppk..', '...kccbbppk...', '....kkkkkk....'], G)
# ------------------------------------------------------------------ enemies: front and side of each part
def face(name, base, seed, rows=None, pal=None, top=None):
    im = noise(rgb(base), seed, .06); r = random.Random(seed)
    if top: [im.putpixel((x, y), dark(rgb(top), 1.05 if y == 0 else 1)) for x in range(16) for y in range(3 + (x * 7 + seed) % 3)]
    if rows:
        oy = (16 - len(rows)) // 2
        for y, l in enumerate(rows):
            ox = (16 - len(l)) // 2
            for x, c in enumerate(l):
                if c not in '. ': im.putpixel((x + ox, y + oy), rgb({**G, **(pal or {})}[c]))
    put(name, im)
EYES = ['................', '..kk........kk..', '...kkk....kkk...', '...wwk....kww...', '...wkk....kkw...', '...wkk....kkw...', '................', '................', '....kkkkkkkk....', '....kw.kk.wk....'.replace('.k', 'kk', 1).replace('k.', 'kk'), '................']
face('stump_f', 0x9C6B3F, 31, EYES, None, 0x63C74D); face('stump_s', 0x9C6B3F, 32, None, None, 0x63C74D); face('stump_t', 0xD9B27A, 33, ['..dddddddddd..', '.d..........d.', 'd...dddddd...d', 'd..d......d..d', 'd..d..dd..d..d', 'd..d..dd..d..d', 'd..d......d..d', 'd...dddddd...d', '.d..........d.', '..dddddddddd..'], {'d': 0x9C6B3F}); face('stump_foot', 0x5E3D22, 34)
face('roly_f', 0xE9D7B0, 35, ['.kk........kk.', '.wkk......kkw.', '.wkk......kkw.', '.wkk......kkw.', '..............', '....rrrrrr....', '......rr......'], None); face('roly_s', 0x4F7FD8, 36, ['................', 'kkkkkkkkkkkkkkkk', 'cccccccccccccccc', '................', '................', 'kkkkkkkkkkkkkkkk', 'cccccccccccccccc', '................', '................', 'kkkkkkkkkkkkkkkk', 'cccccccccccccccc'], {'k': 0x2D4C94, 'c': 0x7FA8F5}); face('roly_foot', 0xE0A23C, 37)
face('spiker_f', 0xC94A5C, 38, EYES); face('spiker_s', 0xC94A5C, 39); face('spike', 0xF2EFE4, 40)
face('eel_f', 0x2FA6A0, 41, ['..yyyyy..yyyyy..', '..ykkky..ykkky..', '..ykwky..ykwky..', '..yyyyy..yyyyy..', '................', 'kkkkkkkkkkkkkkkk', 'krwrrwrrwrrwrrwk', 'krrrrrrrrrrrrrrk', 'krwrrwrrwrrwrrwk', 'kkkkkkkkkkkkkkkk']); face('eel_s', 0x2FA6A0, 42, ['yyyyyyyyyyyyyyyy', '................', '................', '................', 'yyyyyyyyyyyyyyyy', '................', '................', '................', 'yyyyyyyyyyyyyyyy'], {'y': 0x7FE8C8})
face('fizz_f', 0x3B3A52, 43, ['................', '..yy........yy..', '...yyy....yyy...', '...wyy....yyw...', '...wyy....yyw...', '................', '................', '...yyyyyyyyyy...', '....yyyyyyyy....']); face('fizz_s', 0x3B3A52, 44); face('fizz_hot', 0xFF5A3C, 45, ['................', '..ww........ww..', '..wkw......wkw..', '..ww........ww..', '................', '....kkkkkkkk....', '...kwkwkwkwkk...', '....kkkkkkkk....'])
face('peeker_f', 0xEFEAFF, 46, ['................', '...kk......kk...', '...kk......kk...', '...kk......kk...', '................', '...kkkkkkkkkk...', '...krrrrrrrrk...', '...kwrrrrrrwk...', '....kkrrrrkk....', '......kkkk......']); face('peeker_shy', 0xEFEAFF, 47, ['................', '................', '..eekkee..eekkee'.replace('e', 'm')[:14] + '..', '...kkkk..kkkk...', '..mm........mm..', '................', '......kkkk......']); face('peeker_s', 0xDCD4F7, 48)
face('nibbler_f', 0xFF8F3F, 49, ['..ww........ww..', '..wk........kw..', '..ww........ww..', '................', '.kkkkkkkkkkkkkk.', '.kwkwkwkwkwkwkk.', '..kkkkkkkkkkkk..']); face('nibbler_s', 0xFF8F3F, 50, ['.....w....w.....', '....ww...ww.....', '....ww...ww.....', '....ww...ww.....', '....ww...ww.....', '....ww...ww.....', '.....w....w.....']); face('nibbler_fin', 0xFFD23F, 51)
face('tosser_f', 0xE3B23C, 52, ['kkkkkkkkkkkkkkkk', 'kccccckkkkccccck', 'kcwcccckkcwccccc'[:16], 'kccccckkkkccccck', 'kkkkkkkkkkkkkkkk', '................', '................', '.....kkkkkk.....', '....k......k....']); face('tosser_s', 0xE3B23C, 53); face('tosser_b', 0x4A6FA8, 54, ['.......kk.......', '.......kk.......', 'yyyyyyyyyyyyyyyy', '.......kk.......'], None); face('wrench', 0xC4CAD8, 55)
face('bat_f', 0x6D4BA8, 56, ['................', '..yy........yy..', '..yky......yky..', '..yy........yy..', '................', '.....w....w.....', '.....w....w.....']); face('bat_s', 0x6D4BA8, 57); face('bat_wing', 0x4B3080, 58, ['k...k...k...k...', 'k...k...k...k...', 'k...k...k...k...', 'k...k...k...k...', 'k...k...k...k...'], {'k': 0x8D6BD0})
face('blaster_f', 0x33374A, 59, ['....kkkkkkkk....', '..kkkkkkkkkkkk..', '..kkkkkkkkkkkk..', '.kkkkkkkkkkkkkk.', '.kkkkkkkkkkkkkk.', '.kkkkkkkkkkkkkk.', '..kkkkkkkkkkkk..', '..kkkkkkkkkkkk..', '....kkkkkkkk....'], {'k': 0x0C0D14}); face('blaster_s', 0x3E4359, 60, ['................', 'rrrrrrrrrrrrrrrr', 'rrrrrrrrrrrrrrrr'])
face('bolt_f', 0x2B2E40, 61, ['..ww........ww..', '..wwk......kww..', '..wkk......kkw..', '................', '...wwwwwwwwww...', '...wkwkwkwkww...']); face('bolt_s', 0x2B2E40, 62, ['.....ww.........', '....wwk.........', '....wkk.........'])
face('pounder_f', 0x7E8699, 63, ['kkkkk......kkkkk', '..kkkkk..kkkkk..', '..rrkk....kkrr..', '..rrk......krr..', '................', '................', '.kkkkkkkkkkkkkk.', '.kwkwkwkwkwkwkk.', '.kkwkwkwkwkwkwk.', '.kkkkkkkkkkkkkk.']); edge_im = edge(noise(rgb(0x7E8699), 64, .06), 1.2, .6, 2); put('pounder_s', edge_im)
face('ember', 0xFF8A2E, 65, ['....yyyyyyyy....', '..yyyywwwwyyyy..', '..yywwwwwwwwyy..', '..yywwwwwwwwyy..', '..yyyywwwwyyyy..', '....yyyyyyyy....']); face('frostball', 0x8FE8FF, 66, ['....wwwwww....', '..wwwwwwwwww..', '..wwwwwwwwww..', '....wwwwww....'])
sw = new(); d = ImageDraw.Draw(sw)
for k in range(12): a = k * math.pi / 6; d.polygon([(8 + 8 * math.cos(a), 8 + 8 * math.sin(a)), (8 + 5.5 * math.cos(a + .3), 8 + 5.5 * math.sin(a + .3)), (8 + 5.5 * math.cos(a - .3), 8 + 5.5 * math.sin(a - .3))], fill=rgb(0xE6EAF4))
d.ellipse((2, 2, 13, 13), fill=rgb(0xB6BDCD), outline=rgb(0x737B90)); d.ellipse((6, 6, 9, 9), fill=rgb(0x3B4054)); put('saw', sw)
face('surge_f', 0xF5C93B, 67, ['.kkkk......kkkk.', '...kkkk..kkkk...', '..wwwk....kwww..', '..wkkk....kkkw..', '..wwww....wwww..', '................', '..kkkkkkkkkkkk..', '..kwkkwkkwkkwk..', '..kkwkkwkkwkkk..', '..kkkkkkkkkkkk..']); face('surge_s', 0xF5C93B, 68, ['........kk......', '.......kkk......', '......kkk.......', '.....kkkkkk.....', '.......kkk......', '......kkk.......', '.....kk.........']); face('surge_dizzy', 0xD9C27A, 69, ['..k..k....k..k..', '...kk......kk...', '...kk......kk...', '..k..k....k..k..', '................', '.....kkkkkk.....', '....kkrrrrkk....', '.....kkkkkk.....'])
face('unplug_f', 0x3A3550, 70, ['rrrr........rrrr', '.rrrrr....rrrrr.', '...wwwr..rwww...', '..wwkkw..wkkww..', '..wwkkw..wkkww..', '...wwww..wwww...', '................', '.wwwwwwwwwwwwww.', '.wkwkwkwkwkwkww.', '.wwkwkwkwkwkwkw.', '.wwwwwwwwwwwwww.']); face('unplug_s', 0x3A3550, 71, ['................', '................', 'kkkkkkkkkkkkkkkk', '................', '................', 'kkkkkkkkkkkkkkkk', '................', '................', 'kkkkkkkkkkkkkkkk'], {'k': 0x262238}); face('unplug_dizzy', 0x4D4668, 72, ['..w..w....w..w..', '...ww......ww...', '...ww......ww...', '..w..w....w..w..', '................', '....wwwwwwww....', '....wkkkkkkw....', '....wwwwwwww....']); face('prong', 0xE8C75A, 73); face('cord', 0x1E1B2C, 74)
face('dot_f', 0x3DF08A, 75, ['................', '....kk....kk....', '....kk....kk....', '....kk....kk....', '................', '...k........k...', '....kkkkkkkk....']); face('dot_s', 0x3DF08A, 76)
face('leaf', 0x4FB845, 80); face('leaf_night', 0x2F6E72, 81); face('leaf_snow', 0xDDF0FF, 82); face('bark', 0x7A4F2C, 83); face('leaf_gold', 0xF0A83C, 84); face('metal', 0x8890A6, 85); face('glow', 0xFFF2B0, 86); face('crystalside', 0x5FD8F5, 87); face('copper', 0xD9824A, 88); face('sail', 0xF0525A, 89, ['wwww....wwww....'] * 16)
be = new(); d = ImageDraw.Draw(be); [be.putpixel((x, y), rgb(0xFFFFFF, int(200 * (1 - abs(x - 7.5) / 8)))) for x in range(16) for y in range(16)]; put('beam', be)
# ------------------------------------------------------------------ small bits that fly around
def soft(n, f): im = new(); [im.putpixel((x, y), (255, 255, 255, max(0, min(255, int(f(x - 7.5, y - 7.5)))))) for x in range(16) for y in range(16)]; put(n, im)
soft('puff', lambda x, y: 230 if math.hypot(x, y) < 6.5 else 0); soft('ring', lambda x, y: 255 if 5.5 < math.hypot(x, y) < 7.6 else 0); soft('shine', lambda x, y: 255 if abs(x) * abs(y) < 2.2 and abs(x) + abs(y) < 8 else 0); soft('halo', lambda x, y: 170 * (1 - math.hypot(x, y) / 8)); soft('chip', lambda x, y: 255 if abs(x) < 4 and abs(y) < 4 else 0)
for n, c in (('beat_a', 0xB46BF0), ('beat_b', 0x3DDC97)):
    a = edge(noise(rgb(c), 24, .03), 1.25, .66, 2); d = ImageDraw.Draw(a); d.rectangle((6, 4, 7, 10), fill=rgb(0xFFFFFF)); d.rectangle((4, 9, 7, 11), fill=rgb(0xFFFFFF)); d.rectangle((8, 4, 11, 5), fill=rgb(0xFFFFFF)); put(n, a)
    o = new(); d = ImageDraw.Draw(o); [d.point((x, y), fill=rgb(c, 200)) for x in range(16) for y in range(16) if (x in (0, 15) or y in (0, 15)) and (x + y) % 4 < 2]; put(n + '_off', o)
face('driller_f', 0xD9A24A, 100, ['kkkk........kkkk', '.kkkk......kkkk.', '..www......www..', '..wkk......kkw..', '..www......www..', '................', '...kkkkkkkkkk...', '...kwwkwwkwwk...', '...kkkkkkkkkk...']); face('driller_s', 0xD9A24A, 101, ['................', 'kkkk....kkkk....', '....kkkk....kkkk', '................'], {'k': 0x3A3550}); face('driller_dizzy', 0xC9AE7A, 102, ['..k..k....k..k..', '...kk......kk...', '...kk......kk...', '..k..k....k..k..', '................', '......kkkk......', '......krrk......', '......kkkk......'])
face('clog_f', 0x4FA878, 103, ['..kkkk....kkkk..', '..wwww....wwww..', '..wkkw....wkkw..', '..wwww....wwww..', '................', 'kkkkkkkkkkkkkkkk', 'kwwkwwkwwkwwkwwk', 'krrrrrrrrrrrrrrk', 'kwwkwwkwwkwwkwwk', 'kkkkkkkkkkkkkkkk']); face('clog_s', 0x4FA878, 104, ['..gg....gg......', '..gg....gg...gg.', '.............gg.', '.....gg.........', '.....gg...gg....', '..........gg....'], {'g': 0x2F7A54}); face('clog_dizzy', 0x7FB898, 105, ['..k..k....k..k..', '...kk......kk...', '..k..k....k..k..', '................', '....kkkkkkkk....', '....krrrrrrk....', '....kkkkkkkk....'])
face('frostbyte_f', 0xEAF6FF, 106, ['..CC........CC..', '...CCC....CCC...', '...ccc....ccc...', '...ckc....ckc...', '................', '..kkkkkkkkkkkk..', '..kwkwkwkwkwkk..', '..kkkkkkkkkkkk..']); face('frostbyte_s', 0xD8ECFA, 107, ['...c.......c....', '..ccc.....ccc...', '...c.......c....', '.......c........', '......ccc.......', '.......c........']); face('frostbyte_dizzy', 0xEAF6FF, 108, ['..C..C....C..C..', '...CC......CC...', '..C..C....C..C..', '................', '......kkkk......', '......kkkk......'])
face('gearhead_f', 0xB86A3A, 109, ['................', '..yyyy....yyyy..', '..ykky....ykky..', '..yyyy....yyyy..', '................', '.ssssssssssssss.', '.sksksksksksk s.'.replace(' ', 'k'), '.ssssssssssssss.']); face('gearhead_s', 0xB86A3A, 110, ['.s............s.', '................', '................', '......SSSS......', '......SssS......', '......SSSS......', '................', '................', '.s............s.'])
face('blackout_f', 0x3A2450, 111, ['..mm........mm..', '...mm......mm...', '..www......www..', '..wkw......wkw..', '..www......www..', '................', '......rrrr......', '.....rrrrrr.....', '......rrrr......']); face('blackout_s', 0x3A2450, 112); face('blackout_dizzy', 0x54406A, 113, ['................', '..kkkk....kkkk..', '...kk......kk...', '................', '......rrrr......']); face('bulb_on', 0xFFF2A0, 114); face('bulb_off', 0x6A6478, 115)
face('gust_f', 0x5FA0E0, 116, ['..kkk......kkk..', '...kkk....kkk...', '..www......www..', '..wkk......kkw..', '..www......www..', '......yyyy......', '.....yyyyyy.....', '......yyyy......', '...wwwwwwwwww...', '..ww..wwww..ww..']); face('gust_s', 0x5FA0E0, 117, ['wwwwwwwwwwwwwwww', '................', '................', 'wwwwwwwwwwwwwwww']); face('gust_dizzy', 0x8FB8E0, 118, ['..k..k....k..k..', '...kk......kk...', '..k..k....k..k..', '......yyyy......', '.....yyyyyy.....', '......kkkk......', '......kkkk......'])
# ------------------------------------------------------------------ controllers, white, for the menus
W = {'w': 0xFFFFFF, 'k': 0x2A2640, 's': 0xB8B4D0}
art('pad_wii', ['....wwwwww....', '....wsswsw....'.replace('s', 'w'), '....wwkkww....', '....wkkkkw....', '....wwkkww....', '....wwwwww....', '....wwkkww....', '....wwkkww....', '....wwwwww....', '....wkwkww....', '....wwwwww....', '....wwkkww....', '....wwwwww....', '....wwkkww....', '....wwwwww....'], W)
art('pad_nunchuk', ['...wwwww......', '..wwkkkww.....', '..wkkskkw.....', '..wwkkkww.....', '..wwwwwww.....', '...wwwww......', '...wwwww......', '....www....www', '....www...w..w', '.....w....w..w', '.....w...w...w', '......wwww....'], W)
art('pad_classic', ['..............', '.wwwwwwwwwwww.', 'wwkwwwwwwwwkww', 'wkkkwwwwwwkwkw', 'wwkwwwwwwwwkww', 'wwwwkkwwkkwwww', 'wwwwkkwwkkwwww', '.wwwwwwwwwwww.'], W)
art('pad_pro', ['...ww....ww...', '..wwwwwwwwww..', '.wkkwwwwwwkww.', '.wkkwwwwwkwkw.', 'wwwwwwwwwwkwww', 'wwwkwwwwkkwwww', 'wwkkkwwwkkwwww', 'wwwkwwwwwwwwww', 'www........www', 'ww..........ww'], W)
art('pad_joycon', ['.wwww....wwww.', 'wwwww....wwwww', 'wwkkw....wkwkw', 'wwkkw....wwkww', 'wwwww....wkwkw', 'wwkww....wwwww', 'wkwkw....wkkww', 'wwkww....wkkww', 'wwwww....wwwww', 'wwwkw....wkwww', '.wwww....wwww.'], W)
art('pad_gc', ['...w......w...', '.wwwwwwwwwwww.', 'wwkkwwwwwwwkww', 'wkkkkwwwwkkwkw', 'wwkkwwwwwkkwww', 'wwwwwwwwwwwwww', 'wwwkwwwwwkkwww', 'wwkkkwwwwkkwww', '.wwkw....wwww.', '.www......www.'], W)
art('pad_n64', ['.wwwwwwwwwwww.', 'wwkwwwwwwwkwww', 'wkkkwwwwwkwkww', 'wwkwwwkwwwkwww', 'wwwwwwwwwkwwww', 'wwwwwkkwwwwwww', 'www.wkkw..wwww', 'ww..wwww...www', '.w..wwww...ww.', '....wwww......', '.....ww.......'], W)
art('pad_snes', ['..wwwwwwwwww..', '.wwwwwwwwwkww.', 'wwkwwwwwwkwkww', 'wkkkwwkkwwkwww', 'wwkwwwwwwwwwww', '.wwwwwwwwwwww.', '..www....www..'], W)
art('pad_ps', ['..www....www..', '.wwwwwwwwwwww.', 'wwkwwwwwwwwkww', 'wkkkwwwwwwkwkw', 'wwkwwwwwwwwkww', 'wwwwkkwwkkwwww', 'wwwwkkwwkkwwww', 'wwww......wwww', 'www........www', '.w..........w.'], W)
art('pad_xbox', ['...www..www...', '..wwwwwwwwww..', '.wwkkwwkwwwkw.'[:14], '.wwkkwwwwwkwkw', 'wwwwwwwwwwwkww', 'wwwwkwwwkkwwww', 'wwwkkkwwkkwwww', 'wwwwkwwwwwwwww', 'wwww......wwww', 'www........www'], W)
art('pad_steam', ['.wwwwwwwwwwww.', 'wwkkkwwwwkkkww', 'wkkskkwwkkskkw', 'wwkkkwwwwkkkww', 'wwwwwwwwwwwwww', 'wwwwkkwwwkwwww', 'wwwwkkwwkwkwww', 'www..wwwwk.www', 'ww..........ww'], W)
art('pad_retro', ['wwwwwwwwwwwwww', 'wwwwwwwwwwwwww', 'wwkwwwwwwwwwww', 'wkkkwwkwkwwkkw', 'wwkwwwwwwwwkkw', 'wwwwwwwwwwwwww', 'wwwwwwwwwwwwww'], W)
art('pad_keys', ['wwwwwwwwwwwwww', 'wkwkwkwkwkwkww', 'wwwwwwwwwwwwww', 'wwkwkwkwkwkwkw', 'wwwwwwwwwwwwww', 'wkwkkkkkkkwkww', 'wwwwwwwwwwwwww'], W)
art('pad_guitar', ['..........www.', '.........wkw..', '........wkw...', '.......wkw....', '......wkw.....', '..ww.wkw......', '.wwwwkwww.....', '.wwwwwwww.....', 'wwwkkwww......', 'wwwkkwww......', '.wwwwwww......', '..wwww........'], W)
art('pad_drum', ['..............', '..wwww..wwww..', '.wkkkkwwkkkkw.', '.wwwwwwwwwwww.', '.wwwwwwwwwwww.', '..wwww..wwww..', '....wwwwww....', '...wkkkkkkw...', '...wwwwwwww...', '....wwwwww....'], W)
art('ui_clock', ['....wwwwww....', '..wwkkkkkkww..', '.wkkkkwkkkkkw.', '.wkkkkwkkkkkw.', 'wkkkkkwkkkkkkw', 'wkkkkkwkkkkkkw', 'wkkkkkwwwwkkkw', 'wkkkkkkkkkkkkw', '.wkkkkkkkkkkw.', '.wkkkkkkkkkkw.', '..wwkkkkkkww..', '....wwwwww....'], W)
art('ui_plug', ['...kk....kk...', '...kk....kk...', '..wwwwwwwwww..', '..wwwwwwwwww..', '..wwwwwwwwww..', '...wwwwwwww...', '....wwwwww....', '......ww......', '......ww......', '.......ww.....', '........www...'], {**W, 'k': 0xFFD23F})
# ------------------------------------------------------------------ the newer things to pick up
art('rotor', ['.kkkkkkkkkkkk.', 'kccccckkcccCCk', '.kkkkkkkkkkkk.', '......kk......', '......ss......', '....kkkkkk....', '...krwrrrrk...', '..krwrrrrrrk..', '..krrryyrrrk..', '.krrryyyyrrRk.', '.krrrryyrrrRk.', '.kRRRRRRRRRRk.', '..kkkkkkkkkk..'], {**G, 'R': 0xB8283A})
art('seal', ['....kkkkkk....', '...kBBBBBBk...', '..kBwkBBkwBk..', '..kBkkBBkkBk..', '..kBBkooBkBk..'.replace('kooBk', 'BooBB'), '.kBBwwwwwwBBk.', 'kBBwwwwwwwwBBk', 'kBkwwwwwwwwkBk', '.k.kwwwwwwk.k.', '...kBwwwwBk...', '..kookBBkook..', '...kk.kk.kk...'], {**G, 'B': 0x3A5AC0})
art('shell', ['.....kkkk.....', '...kkggggkk...', '..kgglggGGGk..', '.kggGkkkkGGGk.', '.kgkllggkGGk..', 'kggkllgggkGGGk', 'kgkllggggGkGGk', 'kgkgggggGGkGGk', 'kggkgggGGkGGGk', '.kwwkkkkkkwwk.', '.kwwwwwwwwwwk.', '..kkkkkkkkkk..'], G)
art('hammer', ['..kkkkkkk.....', '.kwsssssSk....', '.kssssssSkk...', '.kssssssSSk...', '.kSSSSSSSSk...', '..kkkkkkkk....', '....kook......', '....kookk.....', '.....kook.....', '.....kook.....', '......kook....', '......kook....', '.......kk.....'], G)
art('balloon', ['....kkkkkk....', '..kkmmmmmmkk..', '.kmwwmmmmmmpk.', '.kmwmmmmmmmpk.', 'kmmmmmmmmmmppk', 'kmmmmmmmmmmppk', 'kmmmmmmmmmpppk', '.kmmmmmmmpppk.', '.kpmmmmmppppk.', '..kkppppppkk..', '....kkkkkk....', '.....kppk.....', '....kppppk....', '.....kkkk.....'], G)
art('clock', ['.....kkkk.....', '.....kyyk.....', '......kk..kk..', '...kkkkkkkkyk.', '..kwwwwwwwwkk.', '.kwwwwkwwwwwk.', 'kwwwwwkwwwwwwk', 'kwwwwwkwwwwwwk', 'kwwwwwkkkkwwwk', 'kwwwwwwwwwwwwk', '.kwwwwwwwwwwk.', '..kswwwwwwsk..', '...kkkkkkkk...'], G)
art('coins', ['....kkkkkk....', '..kkyywwyykk..', '..kyywwyyyok..', '..kkoooooykk..'.replace('oyk', 'okk'), '..kyykkkkyok..', '..kyyyyyyyok..', '.kkkooooookkk.', 'kyyykkkkkkyyyk', 'kywyyyyyyyyyok', 'kkyyyyyyyyyokk', 'kyykkkkkkkkyok', 'kyyyyyyyyyyyok', '.kkoooooooookk'[:14], '...kkkkkkkk...'], G)
art('redcoin', ['....kkkkkk....', '..kkrrrrrrkk..', '.krrwwrrrrrrk.', '.krwrrkkrrrRk.', 'krrrrkrrkrrRRk'.replace('krrk', 'kook'), 'krrrrkookrrRRk', 'krrrrkookrrRRk', 'krrrrkookrrRRk', 'krrrrkookrrRRk', '.krrrrkkrrrRk.', '.krrrrrrrrRRk.', '..kkRRRRRRkk..', '....kkkkkk....'], {**G, 'R': 0xB8283A})
art('blimp', ['....mmmmmm....', '..mm......mm..', '.m..ww......m.', '.m.ww.......m.', 'm..w.........m', 'm............m', 'm............m', 'm............m', '.m..........m.', '.m..........m.', '..mm......mm..', '....mmmmmm....', '......mm......'], {**G, 'm': 0xFF8AD0})
bm = edge(noise(rgb(0x3A62D8), 120, .03), 1.2, .6, 2); d = ImageDraw.Draw(bm); d.polygon([(8, 2), (10, 6), (14, 5), (11, 8), (13, 12), (8, 10), (3, 13), (5, 8), (2, 5), (6, 6)], fill=rgb(0xFFFFFF)); d.rectangle((6, 6, 9, 9), fill=rgb(0xFFC93C)); put('boom', bm)
fl = edge(noise(rgb(0x43B5FF), 121, .03), 1.22, .62, 2); d = ImageDraw.Draw(fl); d.polygon([(4, 7), (4, 5), (10, 5), (10, 3), (13, 6), (10, 9), (10, 7)], fill=rgb(0xFFFFFF)); d.polygon([(12, 10), (12, 12), (6, 12), (6, 13), (3, 11), (6, 8), (6, 10)], fill=rgb(0xFFE066)); put('flip', fl)
# pictures for the editor
art('i_zone', ['c.cc.cc.cc.c.c', '..............', 'c............c', 'c..wwwwwwww..c', '......ww......', 'c.....ww.....c', 'c....ww......c', '....ww........', 'c...ww.......c', 'c..wwwwwwww..c', '..............', 'c.c.cc.cc.cc.c'], G)
art('i_goal', ['......cc......', '.....cwwc.....', '.....cwwc.....', '.....cwwc.....', '.....cwwc.....', '.....cwwc.....', '.....cwwc.....', '.....cwwc.....', '....ccwwcc....', '...kkkkkkkk...', '..kssssssSSk..', '..kkkkkkkkkk..'], G)
art('i_start', ['..kk..........', '..ksggggg.....', '..ksgggggggg..', '..ksggggggggg.', '..ksggggggGG..', '..ksgggGG.....', '..ks..........', '..ks..........', '..ks..........', '..ks..........', '.kssk.........', 'kkkkkk........'], G)
art('i_spring', ['.krrrrrrrrrrk.', '.kkkkkkkkkkkk.', '...ss....ss...', '....ss..ss....', '......ss......', '....ss..ss....', '...ss....ss...', '.kkkkkkkkkkkk.', '.kssssssssSSk.', '.kkkkkkkkkkkk.'], G)
# ------------------------------------------------------------------ badges: a round pin with a picture on it
def badge(n, c, rows, pal=None):
    im = new(); d = ImageDraw.Draw(im); d.ellipse((0, 0, 15, 15), fill=rgb(c), outline=rgb(0xFFD23F)); d.ellipse((1, 1, 14, 14), outline=rgb(0xB57B12)); d.point([(4, 2), (3, 3), (2, 4)], fill=rgb(0xFFFFFF)); ox, oy = (16 - len(rows[0])) // 2, (16 - len(rows)) // 2
    for y, l in enumerate(rows):
        for x, q in enumerate(l):
            if q != '.': im.putpixel((x + ox, y + oy), rgb({**G, **(pal or {})}[q]))
    put('badge_' + n, im)
badge('none', 0x55608A, ['........', '........', '........', 'ssssssss', 'ssssssss', '........', '........', '........'])
badge('float', 0x43B5FF, ['...rr...', '.rrwwrr.', 'rrwwwwrr', 'rrwwwwrr', '...k....', '...k....', '...k....', '...kkk..']); badge('climb', 0x8E6A4C, ['ss......', 'ssg.....', 'ss.g....', 'ssggg...', 'ssrrgg..', 'ssr..g..', 'ss......', 'ssssssss'])
badge('magnet', 0x6A5BE8, ['rr....rr', 'ww....ww', 'rr....rr', 'rr....rr', 'rr....rr', 'rrr..rrr', '.rrrrrr.', '..rrrr..']); badge('leap', 0x3DBB6A, ['...ww...', '..wwww..', '.wwwwww.', '...ww...', '...ww...', '...yy...', '..yyyy..', '.yyyyyy.'])
badge('dash', 0xFF6B5E, ['.....yy.', '....yy..', '...yy...', '..yyyyy.', '....yy..', '...yy...', '..yy....', '.yy.....']); badge('puff', 0x8FD8F8, ['..www...', '.wwwww..', 'wwwwwwww', 'wwwwwwww', '........', '..ww.ww.', '...ww...', '........'], {'w': 0xFFFFFF}); badge('guard', 0x3A4A9A, ['...gg...', '...gg...', '..gggg..', '........', 'rrrrrrrr', 's..ss..s', '.ss..ss.', 's......s'])
badge('twin', 0xE8942A, ['rr......', 'rwr.....', '.rr.....', '........', '.....rr.', '.....rwr', '......rr', '........']); badge('battery', 0x2E8B5A, ['...ss...', '.wwwwww.', '.w....w.', '.wgg..w.', '.wggg.w.', '.wggggw.', '.wggggw.', '.wwwwww.']); badge('seeker', 0x9B7BFF, ['...rr...', '...rr...', '..rrrr..', '..rrrr..', '..wwww..', '..wwww..', '...ww...', '...ww...'])
# ------------------------------------------------------------------ hats, trails, houses
def plain(n, c, seed, fn=None):
    im = noise(rgb(c), seed, .04)
    if fn: fn(ImageDraw.Draw(im), im)
    put(n, im)
plain('hat_party', 0xFF6B9E, 130, lambda d, i: [d.line((x, 0, x - 8, 15), fill=rgb(0xFFE066), width=2) for x in (4, 12, 20)]); plain('hat_pom', 0xFFFFFF, 131); plain('hat_bucket', 0x9AA4B8, 132, lambda d, i: (d.line((0, 3, 15, 3), fill=rgb(0x6A748A)), d.line((0, 12, 15, 12), fill=rgb(0x6A748A))))
plain('hat_cone', 0xFF7A2E, 133); plain('hat_cone_w', 0xF8F8F8, 134); plain('hat_cone_b', 0xD85A1A, 135); plain('hat_band', 0x3A3F55, 136); plain('hat_ear', 0x53F2FF, 137, lambda d, i: d.ellipse((4, 4, 11, 11), fill=rgb(0x1F2540)))
plain('hat_chef', 0xFAFAF5, 138, lambda d, i: [d.line((x, 0, x, 15), fill=rgb(0xDCDCE8)) for x in (3, 8, 13)]); plain('hat_wizard', 0x5A3FB8, 139, lambda d, i: [d.rectangle((x, y, x + 1, y + 1), fill=rgb(0xFFE066)) for x, y in ((2, 3), (9, 1), (12, 8), (5, 10), (10, 13))]); plain('hat_ant', 0x55607A, 140); plain('hat_light', 0xFF4A4A, 141); plain('hat_halo', 0xFFF4A0, 142)
plain('hat_crown', 0xFFC93C, 143, lambda d, i: d.line((0, 13, 15, 13), fill=rgb(0xC8881A))); plain('hat_gem', 0xE83A5A, 144)
art('spark_y', ['......yy......', '......yy......', '.....yyyy.....', 'yyyyyywwyyyyyy', 'yyyyyywwyyyyyy', '.....yyyy.....', '......yy......', '......yy......'], G); art('bubble', ['....cccccc....', '..cc......cc..', '.c..ww......c.', '.c.ww.......c.', 'c..w.........c', 'c............c', 'c............c', '.c..........c.', '.c........w.c.', '..cc....ww.c..'.replace('c..', 'c..')[:14], '....cccccc....'], G)
art('love', ['..rrr....rrr..', '.rwwrr..rrrrr.', 'rrwrrrrrrrrrrr', 'rrrrrrrrrrrrrr', 'rrrrrrrrrrrrrr', '.rrrrrrrrrrrr.', '..rrrrrrrrrr..', '...rrrrrrrr...', '....rrrrrr....', '.....rrrr.....', '......rr......'], {'r': 0xFF5C8A, 'w': 0xFFFFFF}); art('tune', ['.....bbbbbbbb.', '.....bbbbbbbb.', '.....b......b.', '.....b......b.', '.....b......b.', '..bbbb...bbbb.', '.bbbbb..bbbbb.', '.bbbb...bbbb..'], {'b': 0x6FE8FF})
for q, c in (('a', 0x3DDC97), ('b', 0xFF6B5E), ('c', 0x43B5FF), ('w', 0xFFFFFF)): im = new(); ImageDraw.Draw(im).rectangle((3, 3, 12, 12), fill=rgb(c)); put('pixel_' + q, im)
plain('house_hut', 0xD8A468, 150, lambda d, i: [d.line((x, 0, x, 15), fill=rgb(0xA87038)) for x in (3, 7, 11, 15)]); plain('roof_hut', 0xE84A4A, 151); plain('house_badge', 0x6FA8E8, 152, lambda d, i: [d.rectangle((x, 4, x + 2, 7), fill=rgb(0xFFF2A0)) for x in (2, 11)]); plain('roof_badge', 0x3A56A8, 153); plain('house_rush', 0xC8881A, 154, lambda d, i: d.rectangle((2, 5, 13, 10), outline=rgb(0xFFE066))); plain('house_shop', 0x8A62C8, 155, lambda d, i: d.rectangle((3, 5, 12, 11), fill=rgb(0xD8C8F8), outline=rgb(0x5A3A98))); plain('roof_shop', 0x9B7BFF, 156)
plain('map_spot', 0xA8B0C4, 157, lambda d, i: d.ellipse((2, 2, 13, 13), outline=rgb(0x7C849A))); plain('map_path', 0xF2D898, 158); plain('map_bridge', 0xA8713C, 159, lambda d, i: [d.line((0, y, 15, y), fill=rgb(0x6E4520)) for y in (3, 7, 11, 15)])
# ------------------------------------------------------------------ gadgets and odds and ends
plain('rubble', 0xC08A60, 160, lambda d, i: d.line((2, 3, 13, 11), fill=rgb(0x7A5030))); plain('loop_road', 0x3A4670, 161, lambda d, i: [d.line((x, 7, x + 3, 7), fill=rgb(0xFFE34D), width=2) for x in (1, 9)]); plain('hop_pad', 0xB08CF0, 162, lambda d, i: d.polygon([(8, 2), (13, 8), (10, 8), (10, 13), (5, 13), (5, 8), (2, 8)], fill=rgb(0xFFFFFF))); plain('blue_platform', 0x3FA0E8, 163, lambda d, i: d.line((0, 8, 15, 8), fill=rgb(0xBFE8FF))); plain('redring', 0xF04A5A, 164, lambda d, i: d.rectangle((5, 5, 10, 10), fill=rgb(0xFFB0B0))); plain('hammer_grip', 0x9A6232, 165); plain('hammer_head', 0x7C8499, 166, lambda d, i: d.rectangle((0, 0, 3, 15), fill=rgb(0xB8C0D4)))
plain('wing_a', 0xFFFFFF, 167, lambda d, i: [d.line((0, y, 15, y + 2), fill=rgb(0xBCD4F4)) for y in (3, 7, 11)]); plain('wing_b', 0xFFF0C8, 168, lambda d, i: [d.line((x, 6, x, 15), fill=rgb(0xE0B870)) for x in (4, 8, 12)])
# everything that's made of the same stuff still gets its own: another colour and another pattern for each
TINT = {'check': 0x5FC890, 'door': 0x7A4428, 'fizz': 0xC9A070, 'pine': 0x5C4636, 'rail': 0x4F7FA8, 'sign': 0xB07A40, 'tree': 0x8A5A30, 'driller': 0xE0A030, 'gearhead': 0x9A5A34, 'plug': 0x4A5068, 'surge': 0x5A5230, 'tosser': 0x6A5A8A, 'tv': 0x6E4A34, 'clog': 0xB8745A, 'gear': 0xC88A3A, 'lamp': 0x3E4660, 'unplug': 0x2E2A44, 'bigcrystal': 0x8F7BFF, 'blaster': 0x2A2E44, 'goal': 0x9FE8F8, 'frostbyte': 0xB0E4FF, 'icicle': 0xD0F2FF, 'start': 0x5FC860, 'stump': 0x7CC84A, 'cannon': 0x8A3A34, 'gust': 0x7A9AC0, 'hop': 0x7A6AA8, 'platform': 0xC4CCDC, 'spring': 0xE8B030, 'wheel': 0x584A5C, 'arrow': 0xFF8A3A, 'eel': 0x9AE070, 'loop': 0xF0605C, 'spiker': 0xF6E8D0, 'rock': 0x9A8E80, 'pounder': 0x5A6072, 'bolt': 0xE8C050}
def pattern(im, k, c):
    d = ImageDraw.Draw(im); a, b = dark(c, 1.28), dark(c, .66)
    if k == 0: [d.rectangle((x, y, x + 1, y + 1), fill=a) for x in (1, 12) for y in (1, 12)]; d.rectangle((0, 0, 15, 15), outline=b)
    if k == 1: [d.line((0, y, 15, y), fill=b) for y in (4, 9, 14)]; [d.line((0, y + 1, 15, y + 1), fill=a) for y in (4, 9)]
    if k == 2: [d.line((x, 0, x, 15), fill=b) for x in (3, 8, 13)]; [d.line((x + 1, 0, x + 1, 15), fill=a) for x in (3, 8)]
    if k == 3: [d.line((x, 0, x + 15, 15), fill=b, width=2) for x in (-12, -4, 4, 12)]
    if k == 4: d.rectangle((3, 3, 12, 12), outline=b); d.rectangle((4, 4, 11, 11), outline=a)
    if k == 5: d.line((0, 0, 15, 15), fill=b); d.line((15, 0, 0, 15), fill=b); d.rectangle((6, 6, 9, 9), fill=a)
    if k == 6: [d.point((x, y), fill=b) for x in range(1, 16, 3) for y in range(1, 16, 3)]
    if k == 7: [d.line((x, 0, x - 3, 4), fill=a) or d.line((x, 8, x - 3, 12), fill=b) for x in range(3, 20, 5)]
    if k == 8: d.ellipse((3, 3, 12, 12), outline=b); d.ellipse((6, 6, 9, 9), fill=a)
STUFF = {'metal': 0x9AA2B6, 'prong': 0xF0CC58, 'red': 0xE84848, 'bark': 0x7A4F2C}
# ------------------------------------------------------------------ more of everybody and everything
W2 = ['..ww........ww..', '..wk........kw..', '..wk........kw..', '..ww........ww..']
def eyes(rows): return ['................'] * 3 + rows
face('chomp_f', 0x3A4152, 201, eyes(['..www......www..', '..wkw......wkw..', '..www......www..', '................', 'rrrrrrrrrrrrrrrr', 'wrwrwrwrwrwrwrwr', 'rrrrrrrrrrrrrrrr', 'rwrwrwrwrwrwrwrw', 'rrrrrrrrrrrrrrrr']), {'r': 0x8E2436}); face('chomp_s', 0x3A4152, 202, eyes(['................', '...ll...........', '..llll..........', '..llll..........', '...ll...........']), {'l': 0x5A6478}); face('chomp_link', 0x8A93A8, 203)
face('courier_f', 0xE8B04A, 204, eyes(['..www......www..', '..wkw......kww..', '..www......www..', '................', '.....kkkkkk.....', '......kkkk......'])); face('courier_s', 0xE8B04A, 205); face('courier_cap', 0x3A6FD8, 206, eyes(['................', '......yyyy......', '......yyyy......']), {'y': 0xFFE066}); put('courier_cloud', edge(noise(rgb(0xF4F8FF), 207, .03), 1.04, .86))
face('crawl_f', 0x8FD04A, 208, eyes(['...ww......ww...', '...wk......kw...', '...ww......ww...', '................', '....k......k....', '.....kkkkkk.....'])); face('crawl_fa', 0xF0503A, 209, eyes(['..k..........k..', '..wkk......kkw..', '...wk......kw...', '................', '....kkkkkkkk....', '...kwkwkwkwkk...'])); face('crawl_s', 0xF0C83C, 210); face('crawl_sa', 0xE8702A, 211); face('crawl_foot', 0x3A5A2A, 212); face('crawl_bud', 0xFF8FC8, 213)
face('stack_f', 0xF2D06B, 214, eyes(['..kk........kk..', '..kk........kk..', '................', '....kkkkkkkk....', '....krrrrrrk....', '.....kkkkkk.....']), {'r': 0xC83A4A}); face('stack_s', 0xF2D06B, 215, ['................', '..o......o......', '......o......o..', '................', '..o......o......', '......o......o..', '................', '..o......o......', '......o......o..'], {'o': 0xD8A03C}); face('stack_thorn', 0xB87A2A, 216)
face('snap_f', 0xD8384A, 217, eyes(['...ww......ww...', '...ww......ww...', '................', 'wwwwwwwwwwwwwwww', 'kwkkwkkwkkwkkwkk', 'kkkkkkkkkkkkkkkk', 'kwkkwkkwkkwkkwkk', 'wwwwwwwwwwwwwwww'])); face('snap_s', 0xD8384A, 218, eyes(['..ww......ww....', '..ww......ww....', '................', '.......ww.......', '.......ww.......'])); face('snap_stem', 0x3FA04A, 219); face('snap_leaf', 0x58C25A, 220); face('snap_hot', 0xFF8A2E, 221)
face('ink_f', 0xE8ECF8, 222, eyes(['..kkkk....kkkk..', '..kwwk....kwwk..', '..kkkk....kkkk..', '................', '......kkkk......'])); face('ink_s', 0xE8ECF8, 223); face('ink_arm', 0xC4CCE4, 224)
face('leap_f', 0x4AB8C8, 225, eyes(W2 + ['................', '.....oooooo.....']), {'o': 0xFFB08A}); face('leap_s', 0x4AB8C8, 226, ['................', '....l...l...l...', '...l...l...l....', '................', '....l...l...l...', '...l...l...l....'], {'l': 0x8FE4EC}); face('leap_fin', 0xF0E05A, 227)
face('puff_f', 0xB05AC8, 228, eyes(['..kkk......kkk..', '..wwk......kww..', '................', '....oooooooo....', '....owowowow....', '....oooooooo....']), {'o': 0x5A2468}); face('puff_s', 0xB05AC8, 229); face('puff_spike', 0xF6E8A8, 230)
face('bone_f', 0xEDE8D8, 231, eyes(['..kkk......kkk..', '..kkk......kkk..', '..kkk......kkk..', '.......kk.......', '................', '..k.k.k.k.k.k...', '..k.k.k.k.k.k...'])); face('bone_s', 0xEDE8D8, 232); face('bone_shell', 0x7A7F92, 233, ['................', '..kkkkkkkkkkkk..', '................', '..kkkkkkkkkkkk..', '................', '..kkkkkkkkkkkk..']); face('bone_foot', 0xC8C0A8, 234)
face('mole_f', 0x7A5238, 235, eyes(['...kk......kk...', '...kk......kk...', '......pppp......', '......pppp......', '.....wwwwww.....', '.....ww..ww.....']), {'p': 0xF0A0A8}); face('mole_s', 0x7A5238, 236); face('mole_paw', 0xF0C8A0, 237); face('mole_belly', 0xD8B088, 238)
face('duck_f', 0x5A9AB0, 239, eyes(['.gggggggggggggg.', '.gwwwggggggwwwg.', '.gwkwggggggwkwg.', '.gggggggggggggg.', '................', '.....kkkkkk.....']), {'g': 0xE8A03C}); face('duck_s', 0x5A9AB0, 240); face('duck_lid', 0x6A7288, 241, ['................', '....dddddddd....', '...d........d...', '..d..........d..', '..d..dddddd..d..', '..d..........d..', '...d........d...', '....dddddddd....'], {'d': 0x40465A})
face('zapper_f', 0x2A3050, 242, eyes(['..yyy......yyy..', '..yky......yky..', '..yyy......yyy..', '................', '..y.y.y..y.y.y..', '...y.y.yy.y.y...']), {'y': 0xFFF06A}); face('zapper_s', 0x2A3050, 243, ['................', '......yy........', '.....yy.........', '....yyyyy.......', '.......yy.......', '......yy........', '.....yy.........'], {'y': 0xFFF06A})
face('prick_f', 0x4A3A78, 244, eyes(['...ww......ww...', '...wk......kw...', '...ww......ww...', '................', '....kkkkkkkk....'])); face('prick_s', 0x4A3A78, 245); face('prick_spike', 0xB8A0F0, 246)
face('blob_f', 0xFF7A1E, 247, eyes(['...kk......kk...', '...kk......kk...', '................', '.....kkkkkk.....', '....yyyyyyyy....']), {'y': 0xFFD84A}); face('blob_s', 0xFF7A1E, 248, ['................', '..yyy.....yy....', '...yyy...yyy....', '................', '.......yyy......', '....yyyyyy......'], {'y': 0xFFD84A})
face('hang_ice', 0xA8E4FA, 249, ['..w.............', '..w....w........', '..w....w....w...', '.......w....w...', '............w...']); face('boulder', 0x8A8478, 250, ['....dd..........', '...d..d....dd...', '....dd....d..d..', '...........dd...', '..dd............', '.d..d.....ddd...', '..dd.....d...d..', '..........ddd...', '.....dd.........', '....d..d........', '.....dd.........'], {'d': 0x6A6458}); face('boulder_knob', 0xB0AA9C, 251)
face('wiz_f', 0x3FB0A8, 252, eyes(['..ooooo..ooooo..', '..owwwo..owwwo..', '..owkwooookwwo..', '..ooooo..ooooo..', '................', '......kkkk......']), {'o': 0xF4F6FC}); face('wiz_robe', 0x4A4AB8, 253, ['................', '......yy........', '.....yyyy.......', '......yy........', '................', '...........yy...', '..........yyyy..', '...........yy...'], {'y': 0xFFE066}); face('wiz_hat', 0x3A3A98, 254); face('wiz_wand', 0xF0E8D0, 255)
face('crabby_f', 0xE8603A, 256, eyes(['...ww......ww...', '...wk......kw...', '................', '....kkkkkkkk....'])); face('crabby_s', 0xE8603A, 257); face('crabby_claw', 0xF08A5A, 258); face('crabby_leg', 0xB8402A, 259)
face('wind_f', 0x5AB88A, 260, eyes(['.kkkkkkkkkkkkkk.', '.krrkkkkkkkkrrk.', '.krrkkkkkkkkrrk.', '.kkkkkkkkkkkkkk.', '................', '..wkwkwkwkwkwk..']), {'r': 0xFF5A4A}); face('wind_s', 0x5AB88A, 261, ['................', '...yyyyyyyyyy...', '...y........y...', '...y........y...', '...yyyyyyyyyy...'], {'y': 0xE8D05A}); face('wind_key', 0xF0C83C, 262); face('wind_foot', 0x3A5A58, 263)
face('top_f', 0xE84A8A, 264, eyes(['..kkkk....kkkk..', '..kwwk....kwwk..', '................', '....wwwwwwww....', '....kkkkkkkk....'])); face('top_s', 0xE84A8A, 265, ['wwwwwwwwwwwwwwww', '................', '................', '................', '................', 'wwwwwwwwwwwwwwww']); face('top_tip', 0xD8DCE8, 266)
face('slide_f', 0x3A5A9A, 267, eyes(['..wwww....wwww..', '..wkkw....wkkw..', '..wwww....wwww..', '......oooo......', '.....oooooo.....']), {'o': 0xFFB03C}); face('slide_s', 0x3A5A9A, 268); face('slide_belly', 0xF4F8FF, 269); face('slide_foot', 0xFFA02A, 270)
face('rat_f', 0x8A8298, 271, eyes(['...rr......rr...', '...rr......rr...', '................', '......pppp......', '.....ww..ww.....']), {'r': 0xFF4A5A, 'p': 0xF0A0B0}); face('rat_s', 0x8A8298, 272); face('rat_ear', 0xE8A8B8, 273)
face('mask_f', 0xF4F4F8, 274, eyes(['..kkkk....kkkk..', '..kkkk....kkkk..', '...kk......kk...', '................', '......kkkk......', '......kkkk......'])); face('mask_robe', 0xFFFFFF, 275); face('mask_belt', 0x6A4A2E, 276); face('mask_shoe', 0x3A4A8A, 277); face('mask_float', 0xFF6B8A, 278, ['................', '...www..........', '..ww............', '..w.............'])
face('hot_f', 0xFF5A2A, 279, eyes(['..yyyy....yyyy..', '...yyy....yyy...', '................', '...yyyyyyyyyy...', '....yy.yy.yy....']), {'y': 0xFFF08A}); face('hot_s', 0xFF5A2A, 280); face('hot_tip', 0xFFC83A, 281)
face('ride_f', 0x3FC8B0, 282, eyes(['................', '......wwww......', '.....wwwwww.....', '....wwwwwwww....'])); face('ride_s', 0x3FC8B0, 283); face('ride_belly', 0xFFF4D8, 284); face('ride_eye', 0xFFFFFF, 285, eyes(['......kkkk......', '......kkkk......', '......kkkk......', '......kkkk......'])); face('ride_beak', 0xFFA83C, 286); face('ride_saddle', 0xE84A5A, 287, ['wwwwwwwwwwwwwwww']); face('ride_boot', 0x8A5AE0, 288); face('ride_crest', 0xFFE066, 289); face('ride_tongue', 0xFF7AA0, 290)
face('carry_crate', 0xC08A4A, 291, ['dddddddddddddddd', 'd..............d', 'd.dd........dd.d', 'd..dd......dd..d', 'd...dd....dd...d', 'd....dd..dd....d', 'd.....dddd.....d', 'd......dd......d', 'd.....dddd.....d', 'd....dd..dd....d', 'd...dd....dd...d', 'd..dd......dd..d', 'd.dd........dd.d', 'd..............d', 'dddddddddddddddd'], {'d': 0x8A5A2A}); face('carry_barrel', 0xA86A3A, 292, ['................', 'gggggggggggggggg', '...d...d...d...d', '...d...d...d...d', '...d...d...d...d', '...d...d...d...d', '...d...d...d...d', 'gggggggggggggggg'], {'g': 0x6A7288, 'd': 0x7A4A24}); face('carry_lid', 0xB87A48, 293); face('carry_ice', 0x9FE4FF, 294, ['................', '..www...........', '..ww............', '..w.......w.....', '.........ww.....', '........www.....'])
face('carry_rotor', 0xF0C83C, 295, eyes(['...kk......kk...', '...kk......kk...', '................', '................', '....rrrrrrrr....']), {'r': 0xE84A5A}); face('carry_blade', 0xE8F0FF, 296); face('carry_glow', 0xFFF6C0, 297, eyes(['....kk....kk....', '....kk....kk....', '................', '.....kkkkkk.....'])); face('carry_boom', 0x4A6FE0, 298, eyes(['................', '.ww...ww..w.w.w.', '.w.w.w..w.w.w.w.', '.ww..w..w.w.w.w.', '.w....ww...w.w..']))
face('lobber_s', 0x3E4668, 311, ['dddddddddddddddd', 'llllllllllllllll', '................', '................', '................', '................', 'dddddddddddddddd', 'llllllllllllllll', '................', '................', '................', '................', '................', '................', 'dddddddddddddddd', 'dddddddddddddddd'], {'l': 0x5A648E, 'd': 0x2A3050})
face('lobber_rim', 0xC9A23A, 312, ['................', '.d............d.', '................', '................', '................', '................', '................', '................', '................', '................', '................', '................', '................', '................', '.d............d.', '................'], {'d': 0x7A5E1A})
face('boomerang', 0xE8C27A, 313, ['rrrr............', 'rrrr............', '................', '............bbbb', '............bbbb'], {'r': 0xD8483C, 'b': 0x4A78D8})
face('iron_ball', 0x34384A, 314, ['................', '................', '...ll...........', '..llll..........', '..lll...........', '...l............'], {'l': 0x7C86A8})
face('box_metal', 0x9AA4BC, 299, ['................', '.d............d.', '................', '................', '................', '................', '................', '................', '................', '................', '................', '................', '................', '.d............d.'], {'d': 0x5A6478}); face('box_wood', 0xB88650, 300, ['................', '................', 'dddddddddddddddd', '................', '................', '................', 'dddddddddddddddd', '................', '................', '................', 'dddddddddddddddd'], {'d': 0x8A5E34}); face('box_ice', 0xB4ECFF, 301, ['................', '...www..........', '...ww...........', '...w............']); put('box_brick', brick(rgb(0xC87A4C), 302))
face('box_prize', 0xFFB020, 303, ['................', '......wwww......', '....ww....ww....', '....ww....ww....', '..........ww....', '........ww......', '.......ww.......', '................', '.......ww.......', '.......ww.......']); face('box_spin', 0xFF7AC8, 304, ['................', '....wwwwwwww....', '...w........w...', '..w..........w..', '..w....ww....w..', '..w....ww....w..', '..w..........w..', '...w........w...', '....wwwwwwww....']); face('box_talk', 0x43B5FF, 305, ['................', '.wwwwwwwwwwwwww.', '.w............w.', '.w.kkkk.kkkkk.w.', '.w............w.', '.w.kkkkkk.kkk.w.', '.w............w.', '.wwwwwwwwwwwwww.', '....ww..........', '...ww...........']); face('box_signal', 0xE84A5A, 306, ['................', '................', '.......ww.......', '.......ww.......', '.......ww.......', '.......ww.......', '.......ww.......', '................', '.......ww.......', '.......ww.......']); face('box_empty', 0x8A7A68, 307)
face('press_foot', 0x5A6278, 308); face('press_one', 0xE84A5A, 309, ['................', '......wwww......', '......wwww......', '......wwww......', '......wwww......', '.......ww.......', '................', '......wwww......']); face('press_p', 0x3A7AF0, 310, ['................', '....wwwwwww.....', '....ww....ww....', '....ww....ww....', '....wwwwwww.....', '....ww..........', '....ww..........'])
face('jet_box', 0x6A5A58, 311, ['................', '...oooooooooo...', '...okkkkkkkko...', '...okkkkkkkko...', '...oooooooooo...'], {'o': 0xE88A3C}); face('jet_wire', 0x4A5A88, 312, eyes(['.......yy.......', '......yy........', '.....yyyyy......', '........yy......', '.......yy.......']), {'y': 0xFFF06A}); face('spark_wire', 0xBFF4FF, 313); face('stomp_s', 0x7E8698, 314, ['................', '.d............d.', '.d............d.', '.d............d.', '.d............d.', '.d............d.', '.d............d.', '.d............d.'], {'d': 0x5A6072}); face('stomp_tip', 0xC8504A, 315, ['wwwwkkkkwwwwkkkk', '.wwwwkkkkwwwwkkk', 'kkwwwwkkkkwwwwkk', 'kkkwwwwkkkkwwwwk'])
face('rope_v', 0xC8A468, 316, ['...d....d....d..', '..d....d....d...', '.d....d....d....', 'd....d....d.....'], {'d': 0x94723E}); face('rope_knot', 0xE8C88A, 317); face('see_top', 0xE89A4A, 318, ['................', 'dddddddddddddddd'], {'d': 0xA8622A}); face('see_foot', 0x6A7288, 319); face('turn_top', 0x6FA0D8, 320, ['................', 'dddddddddddddddd'], {'d': 0x3A6AA8}); face('turn_hub', 0xF0C83C, 321)
face('pebble', 0x9A948A, 322); face('prickle', 0x5A5A6A, 323, ['w...w...w...w...', '................', '..w...w...w...w.']); face('flare', 0xFF9A3A, 324, eyes(['.....yyyyyy.....', '.....yyyyyy.....', '.....yyyyyy.....']), {'y': 0xFFF4A0}); face('hub_wheel', 0x8A93B0, 325, ['................', '......yyyy......', '....yy....yy....', '...y........y...', '...y...yy...y...', '...y...yy...y...', '...y........y...', '....yy....yy....', '......yyyy......'], {'y': 0xFFE066}); face('logic_chip', 0x2A6A58, 326, ['................', '...yyyyyyyyyy...', '...y........y...', '...y.wwwwww.y...', '...y.wwwwww.y...', '...y........y...', '...yyyyyyyyyy...'], {'y': 0xE8D05A})
face('slab_half', 0xA88A6A, 327, ['llllllllllllllll'], {'l': 0xD0B088})
art('net', ['a.......a.......', '.a.....a.a.....a', '..a...a...a...a.', '...a.a.....a.a..', '....a.......a...', '...a.a.....a.a..', '..a...a...a...a.', '.a.....a.a.....a', 'a.......a.......', '.a.....a.a.....a', '..a...a...a...a.', '...a.a.....a.a..', '....a.......a...', '...a.a.....a.a..', '..a...a...a...a.', '.a.....a.a.....a'], {'a': 0xC8D0E0})
art('coin', ['................', '.....kkkkkk.....', '...kkyyyyyykk...', '..kyyywwyyyyok..', '..kyywyyyyyook..', '.kyyywyyyyyyook.', '.kyyyyyyyyyyook.', '.kyyyyyyyyyyook.', '.kyyyyyyyyyyook.', '.kyyyyyyyyyyook.', '..kyyyyyyyyook..', '..kyyyyyyyoook..', '...kkoooooookk..', '.....kkkkkk.....'], {'k': 0x9A5A12, 'y': 0xFFD23F, 'o': 0xE8A020, 'w': 0xFFFFFF})
art('bluecoin', ['................', '.....kkkkkk.....', '...kkyyyyyykk...', '..kyyywwyyyyok..', '..kyywyyyyyook..', '.kyyywyyyyyyook.', '.kyyyyyyyyyyook.', '.kyyyyyyyyyyook.', '.kyyyyyyyyyyook.', '.kyyyyyyyyyyook.', '..kyyyyyyyyook..', '..kyyyyyyyoook..', '...kkoooooookk..', '.....kkkkkk.....'], {'k': 0x123A9A, 'y': 0x4A9AFF, 'o': 0x2A6AE0, 'w': 0xFFFFFF})
art('spincoin', ['................', '.....d.d.d......', '...d.......d....', '................', '..d..wwww...d...', '....w....w......', '.d..w.ww.w...d..', '....w.ww.w......', '.d..w....w...d..', '.....wwww.......', '..d.........d...', '................', '...d.......d....', '.....d.d.d......'], {'d': 0xFFE066, 'w': 0xFFF6C8})
art('fruit', ['.......g........', '......gg.gg.....', '.....g.gggg.....', '....rrgrrgr.....', '...rrrrrrrrrr...', '..rrwwrrrrrrrr..', '..rrwrrrrrrrrd..', '..rrrrrrrrrrdd..', '..rrrrrrrrrrdd..', '...rrrrrrrrdd...', '....rrrrrddd....', '......dddd......'], {'g': 0x3FA04A, 'r': 0xE8486A, 'd': 0xB02A4A, 'w': 0xFFC8D4})
art('feather', ['............www.', '..........wwwww.', '........wwwwwww.', '......wwwwwwwws.', '....wwwwwwwwwss.', '..wwwwwwwwwwss..', '.wwwwwwwwwwss...', '..wwwwwwwsss....', '...wwwwwss......', '..wwwwwss.......', '...wwss.........'], {'w': 0xFFFFFF, 's': 0xBCD0F0})
face('palm_trunk', 0xB08850, 330, ['................', '................', 'dddddddddddddddd', '................', '................', '................', 'dddddddddddddddd', '................', '................', '................', 'dddddddddddddddd'], {'d': 0x8A6636}); face('palm_leaf', 0x4AB84A, 331); face('bush_big', 0x4FB04A, 332, ['................', '...l....l....l..', '.l....l....l....', '................', '...l....l....l..', '.l....l....l....'], {'l': 0x7AD86A}); face('muncher', 0x2A3040, 333, ['wwkwwkwwkwwkwwkw', '.k..k..k..k..k..', '................', 'kkkkkkkkkkkkkkkk', 'wkwwkwwkwwkwwkww', '................', 'rrrrrrrrrrrrrrrr'], {'r': 0xC03A4A})

for i, l in enumerate(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'own.txt')).read().split('\n')):
    if not l.strip(): continue
    s, w = l.split(); c = rgb(TINT.get(w, 0x9AA2B6)); c = mix(c, rgb(STUFF[s]), .5) if s in STUFF else c; c = rgb(0x4FB845) if l == 'leaf tree' else c
    im = noise(c, 200 + i, .05)
    if s == 'glass': im = new((c[0], c[1], c[2], 90)); ImageDraw.Draw(im).rectangle((0, 0, 15, 15), outline=c); ImageDraw.Draw(im).line((3, 9, 9, 3), fill=rgb(0xFFFFFF))
    elif s == 'saw': im = new(); d = ImageDraw.Draw(im); [d.pieslice((0, 0, 15, 15), a, a + 24, fill=rgb(0xD8904A)) for a in range(0, 360, 45)]; d.ellipse((2, 2, 13, 13), fill=rgb(0xB86A3A), outline=rgb(0x7A3E1C)); d.ellipse((6, 6, 9, 9), fill=rgb(0x4A2410))
    elif s == 'screen': d = ImageDraw.Draw(im); d.rectangle((1, 1, 14, 13), fill=rgb(0x101830)); [d.line((2, y, 13, y), fill=rgb(k)) for y, k in ((3, 0x3DDC97), (6, 0xFFC93C), (9, 0xFF6B5E), (11, 0x43B5FF))]
    elif s == 'lock': d = ImageDraw.Draw(im); im.paste(rgb(0xE8C050), (0, 0, 16, 16)); d.rectangle((0, 0, 15, 15), outline=rgb(0x8A6A1A)); d.ellipse((5, 3, 10, 8), fill=rgb(0x4A2A12)); d.rectangle((7, 7, 8, 12), fill=rgb(0x4A2A12))
    elif s == 'leaf': r = random.Random(i); [im.putpixel((r.randrange(16), r.randrange(16)), dark(c, r.choice([.75, 1.25]))) for _ in range(60)]
    elif s == 'spike': pattern(im, 7, c)
    else: pattern(im, i % 9, c)
    put(s + '_' + w, im)
os.makedirs(OUT, exist_ok=True); sheet.save(OUT + '/sheet.png', optimize=True)
open(OUT + '/sheet.txt', 'w').write('\n'.join('%s %d' % q for q in names.items()) + '\n')
print(len(names), 'pictures')

# ------------------------------------------------------------------ people: ordinary 64x64 skins, all on one long picture. The first half is people, the second half is what each power-up looks like when it's worn over them
PEOPLE = Image.new('RGBA', (32 * 64, 64))
def skin(name, skinc, hair, shirt, legs, shoes, eyes, style):
    im = Image.new('RGBA', (64, 64)); d = ImageDraw.Draw(im); r = random.Random(name)
    def box(x, y, w, h, dp, c, fn=None):
        for (ax, ay, aw, ah, k) in ((x + dp, y, w, dp, 1.08), (x + dp + w, y, w, dp, .8), (x, y + dp, dp, h, .92), (x + dp, y + dp, w, h, 1), (x + dp + w, y + dp, dp, h, .92), (x + 2 * dp + w, y + dp, w, h, .95)):
            for q in range(ax, ax + aw):
                for p in range(ay, ay + ah): im.putpixel((q, p), dark(rgb(c), k * r.choice([.97, 1, 1, 1.03])))
    box(0, 0, 8, 8, 8, skinc); box(16, 16, 8, 12, 4, shirt); box(40, 16, 4, 12, 4, shirt); box(32, 48, 4, 12, 4, shirt); box(0, 16, 4, 12, 4, legs); box(16, 48, 4, 12, 4, legs)
    for ax, ay in ((40, 16), (32, 48)):
        for q in range(ax, ax + 16):
            for p in range(ay + 12, ay + 16): im.putpixel((q, p), dark(rgb(skinc), r.choice([.97, 1, 1.02])))
    for ax, ay in ((0, 16), (16, 48)):
        for q in range(ax, ax + 16):
            for p in range(ay + 13, ay + 16): im.putpixel((q, p), rgb(shoes))
    H = rgb(hair)
    d.rectangle((8, 0, 15, 7), fill=H); d.rectangle((0, 8, 7, 11), fill=dark(H, .92)); d.rectangle((16, 8, 23, 11), fill=dark(H, .92)); d.rectangle((24, 8, 31, 14), fill=dark(H, .9)); d.rectangle((8, 8, 15, 9), fill=H)
    for x in (9, 13): im.putpixel((x, 12), rgb(0xFFFFFF)); im.putpixel((x + 1, 12), rgb(eyes)); im.putpixel((x, 11), dark(H, .8)); im.putpixel((x + 1, 11), dark(H, .8))
    im.putpixel((11, 14), dark(rgb(skinc), .7)); im.putpixel((12, 14), dark(rgb(skinc), .7))
    if style == 'cap': d.rectangle((40, 0, 47, 7), fill=rgb(shirt)); d.rectangle((32, 8, 63, 10), fill=rgb(shirt)); d.rectangle((40, 10, 47, 10), fill=dark(rgb(shirt), .7))
    if style == 'hood': d.rectangle((40, 0, 47, 7), fill=rgb(shirt)); d.rectangle((32, 8, 38, 15), fill=rgb(shirt)); d.rectangle((49, 8, 63, 15), fill=rgb(shirt)); d.rectangle((39, 8, 48, 8), fill=rgb(shirt))
    if style == 'band': d.rectangle((32, 9, 63, 10), fill=rgb(0xFFE066)); 
    if style == 'goggles': d.rectangle((32, 10, 63, 10), fill=rgb(0x2A2640)); d.rectangle((40, 9, 42, 11), fill=rgb(0x5FE8FF)); d.rectangle((45, 9, 47, 11), fill=rgb(0x5FE8FF))
    d.rectangle((20, 24, 27, 25), fill=dark(rgb(shirt), 1.25)); d.rectangle((23, 20, 24, 31), fill=dark(rgb(shirt), .8))
    if style == 'clock': d.rectangle((40, 0, 47, 7), fill=H); d.ellipse((21, 22, 26, 27), fill=rgb(0xFFF6E0), outline=rgb(0xE8C050)); d.line((24, 24, 24, 23), fill=rgb(0x2A2640)); d.rectangle((32, 8, 63, 9), fill=rgb(0xE8C050))
    if style == 'puffy': [d.rectangle((x, 8, x + 2, 9 + (x // 3) % 3), fill=rgb(0xFFFFFF)) for x in range(32, 64, 3) if not 41 <= x <= 46]; d.rectangle((40, 0, 47, 7), fill=rgb(0xF4FAFF)); d.rectangle((40, 8, 47, 9), fill=rgb(0xFFFFFF))
    if style == 'socket': d.rectangle((21, 22, 26, 27), fill=rgb(0xFFFFFF), outline=rgb(0xB0B4C4)); d.line((22, 23, 22, 25), fill=rgb(0x2A2640)); d.line((25, 23, 25, 25), fill=rgb(0x2A2640)); d.rectangle((32, 8, 63, 8), fill=rgb(0xF0605C))
    if style == 'crown': [d.rectangle((x, 7, x + 1, 9), fill=rgb(0xFFF2B0)) for x in range(32, 64, 4)]; d.rectangle((32, 9, 63, 9), fill=rgb(0xFFF2B0))
    if style == 'glitch':
        for _ in range(46): x, y = r.randrange(16, 56), r.randrange(20, 32); im.putpixel((x, y), rgb(r.choice([0x53F2FF, 0xFF5CC8, 0xFFE34D]))) if im.getpixel((x, y))[3] else None
        d.rectangle((40, 11, 47, 11), fill=rgb(0x53F2FF, 160)); d.rectangle((44, 13, 51, 13), fill=rgb(0xFF5CC8, 160))
    return im
WHO = [('pip', 0xF2C49B, 0xF0E08A, 0x3FC4F0, 0x34406E, 0xF2F2F2, 0x2B5FA8, 'cap'), ('moss', 0x9A6A48, 0x2F5E34, 0x5AA84A, 0x6B4A2C, 0x3A2A1C, 0x2E8B3D, 'hood'), ('cinder', 0xE0A47C, 0xC43A2A, 0xF0642E, 0x2E2A3A, 0xFFE066, 0x8A2E1C, 'band'), ('juno', 0x6E4632, 0x221C2E, 0xB46BF0, 0xE8E4F2, 0x5FE8FF, 0x5B2E8A, 'goggles'), ('volta', 0xF2D2B8, 0x5FD8F5, 0x3F6FD8, 0xF4FAFF, 0x2A2640, 0x2FA8D8, 'hood'), ('gizmo', 0xD9A27A, 0x8A8FA0, 0xD9824A, 0x4A4E5C, 0x2A2640, 0x3A3A3A, 'goggles'), ('tock', 0xC08A62, 0x4A2E5C, 0x6A4A8A, 0x2E2A44, 0xE8C050, 0x5A3A1A, 'clock'), ('nimbus', 0xEAF2FF, 0xFFFFFF, 0x9CC8F8, 0xDCE8F8, 0xFFFFFF, 0x3F6FB8, 'puffy'), ('socket', 0x8A5A3E, 0x3A2A22, 0xE8E4DC, 0x5A6478, 0xF0605C, 0x2A2640, 'socket'), ('goldie', 0xF8D078, 0xFFE680, 0xE8B030, 0xB57B12, 0xFFF2B0, 0x7A4A08, 'crown'), ('glitch', 0x6FE8D8, 0xFF5CC8, 0x201C40, 0x201C40, 0x53F2FF, 0xFF2E7A, 'glitch')]
for i, w in enumerate(WHO): PEOPLE.paste(skin(*w), (i * 64, 0))
# ------------------------------------------------------------------ suits: what's see-through shows who's underneath
def suit(i, top, bottom, hands, head, seed, extra=None, face=(2, 2, 5, 6)):
    im = Image.new('RGBA', (64, 64)); r = random.Random(seed); px = im.load()
    def part(x, y, w, h, dp, c, y0=0, y1=99):
        for (ax, ay, aw, ah, k, side) in ((x + dp, y, w, dp, 1.1, 0), (x + dp + w, y, w, dp, .75, 0), (x, y + dp, dp, h, .9, 1), (x + dp, y + dp, w, h, 1, 1), (x + dp + w, y + dp, dp, h, .9, 1), (x + 2 * dp + w, y + dp, w, h, .94, 1)):
            for q in range(ax, ax + aw):
                for p in range(ay, ay + ah):
                    if side and not y0 <= p - ay < y1: continue
                    px[q, p] = dark(rgb(c), k * r.choice([.97, 1, 1, 1.03]))
    part(16, 16, 8, 12, 4, top); part(40, 16, 4, 12, 4, top, 0, 9); part(32, 48, 4, 12, 4, top, 0, 9); part(0, 16, 4, 12, 4, bottom, 0, 9); part(16, 48, 4, 12, 4, bottom, 0, 9)
    part(40, 16, 4, 12, 4, hands, 9, 12); part(32, 48, 4, 12, 4, hands, 9, 12); part(0, 16, 4, 12, 4, hands, 9, 12); part(16, 48, 4, 12, 4, hands, 9, 12)
    # sleeves have a top from the second call too: put the sleeve colour back
    for x, y in ((44, 16), (36, 48), (4, 16), (20, 48)):
        for q in range(x, x + 4):
            for p in range(y, y + 4): px[q, p] = dark(rgb(top if x in (44, 36) else bottom), 1.1)
    if head is not None:
        part(0, 0, 8, 8, 8, head)
        for q in range(8 + face[0] - 1, 8 + face[2] + 2):
            for p in range(8 + face[1], 8 + face[3] + 2): px[q, p] = (0, 0, 0, 0)
    d = ImageDraw.Draw(im)
    if extra: extra(d, px, r)
    PEOPLE.paste(im, (i * 64, 0))
def R(d, x0, y0, x1, y1, c): d.rectangle((x0, y0, x1, y1), fill=rgb(c))
def fire(d, px, r):
    for x in range(16, 40): h = 3 + (x * 7) % 4; [px.__setitem__((x, 31 - k), rgb(0xFFE066 if k < h - 2 else 0xFFA83C)) for k in range(h)]
    for ax, ay in ((40, 16), (32, 48)): [px.__setitem__((ax + x, ay + 12 - k), rgb(0xFFE066 if k < 1 else 0xFFA83C)) for x in range(16) for k in range(1 + x * 5 % 3)]
    for x in range(32): [px.__setitem__((x, 8 + k), rgb(0xFFE066 if k < 1 else 0xFFA83C)) for k in range(1 + x * 5 % 3) if not (9 <= x <= 14 and k > 1)]
    R(d, 23, 22, 24, 25, 0xFFF6C0)
def ice(d, px, r):
    for x, y in ((21, 22), (25, 27), (34, 21), (38, 27), (18, 24), (42, 23), (50, 22), (35, 55), (43, 54), (3, 10), (20, 11), (26, 13), (12, 3), (9, 5), (5, 24), (21, 56)): px[x, y] = rgb(0xFFFFFF); px[x - 1, y] = px[x + 1, y] = px[x, y + 1] = rgb(0xE4FAFF)
    for x in range(16, 40): [px.__setitem__((x, 20 + k), rgb(0xFFFFFF)) for k in range(1 + x * 5 % 3)]
def wing(d, px, r): R(d, 16, 28, 39, 29, 0xFFC93C); R(d, 23, 28, 24, 29, 0xFF6B5E); [d.line((20 + k, 20, 24, 24 + k), fill=rgb(0xBCD4F4)) for k in range(0, 4, 2)]; R(d, 0, 9, 31, 10, 0x5A6A9A); R(d, 9, 9, 11, 10, 0x6FE8FF); R(d, 13, 9, 15, 10, 0x6FE8FF)
def drill(d, px, r):
    for x in range(16, 40): [px.__setitem__((x, y), rgb(0xFFD23F if (x + y) // 2 % 2 else 0x2A2A34)) for y in (25, 26, 27)]
    for x in range(8, 16):
        for y in range(8): m = max(abs(x - 11.5), abs(y - 3.5)); px[x, y] = rgb(0xF4F6FC if m < 1 else 0xC4CAD8 if int(m) % 2 == 0 else 0x8890A6)
    R(d, 0, 10, 31, 10, 0xFFA84A); R(d, 11, 8, 12, 9, 0xFFF6A0)
def mimic(d, px, r): R(d, 0, 8, 31, 9, 0xFF7AC8); R(d, 9, 9, 10, 9, 0x2A2640); R(d, 13, 9, 14, 9, 0x2A2640); R(d, 20, 22, 27, 28, 0x9A2A4A); [px.__setitem__((x, 22), rgb(0xFFFFFF)) for x in range(20, 28, 2)]; [px.__setitem__((x, 28), rgb(0xFFFFFF)) for x in range(21, 28, 2)]
def bomb(d, px, r): d.line((20, 20, 27, 31), fill=rgb(0xE8A03C), width=2); d.line((36, 20, 32, 31), fill=rgb(0xE8A03C), width=2); d.ellipse((22, 23, 26, 27), fill=rgb(0x1A1A24)); px[26, 22] = rgb(0xFFE066); px[23, 24] = rgb(0xFFFFFF); R(d, 0, 8, 31, 9, 0xE8A03C)
def mini(d, px, r): [d.line((x, 20, x, 31), fill=rgb(0x2FA8D8)) for x in range(17, 40, 3)]; R(d, 21, 23, 26, 27, 0x1F2540); R(d, 23, 24, 24, 26, 0x6FFFD8); [d.line((x, 8, x, 9), fill=rgb(0x2FA8D8)) for x in range(1, 32, 3)]
def rotor(d, px, r):
    R(d, 23, 20, 24, 31, 0xFFE066); R(d, 16, 29, 39, 29, 0x3A3F55); R(d, 8, 3, 15, 4, 0x8FE8FF); R(d, 11, 0, 12, 7, 0x8FE8FF); R(d, 11, 3, 12, 4, 0xFFFFFF); R(d, 0, 9, 31, 9, 0xFFFFFF); [d.line((x, 21, x, 24), fill=rgb(0xFFFFFF)) for x in (41, 45, 49)]
def seal(d, px, r): d.ellipse((20, 20, 27, 32), fill=rgb(0xF4F8FF)); R(d, 9, 9, 9, 9, 0x101018); R(d, 14, 9, 14, 9, 0x101018); R(d, 11, 9, 12, 9, 0xFFA83C); R(d, 32, 20, 39, 31, 0x2A4498); [px.__setitem__((x, 14), rgb(0xF4F8FF)) for x in range(8, 16) if px[x, 14][3]]
def shell(d, px, r):
    R(d, 20, 20, 27, 31, 0xF0DCA0); [d.line((20, y, 27, y), fill=rgb(0xD0B470)) for y in (23, 27)]
    for x in range(32, 40):
        for y in range(20, 32): e = x in (32, 39) or y in (20, 31); px[x, y] = rgb(0xF8F4E4 if e else 0x1F6A48 if (x + y) % 5 == 0 or (x - y) % 5 == 0 else 0x3FBF7A)
    for x in range(8, 16):
        for y in range(8): px[x, y] = rgb(0x1F6A48 if (x + y) % 4 == 0 or (x - y) % 4 == 0 else 0x3FBF7A)
def ham(d, px, r): R(d, 0, 10, 31, 10, 0xFFC93C); R(d, 16, 27, 39, 28, 0xFFC93C); R(d, 21, 21, 26, 23, 0xB8C0D4); R(d, 23, 24, 24, 26, 0x9A6232); R(d, 11, 0, 12, 7, 0x5A6278)
S = 16
suit(S + 2, 0xF0502A, 0xC8341C, 0xFFF0D0, 0xF0502A, 1, fire, (1, 3, 6, 6)); suit(S + 3, 0x6FC8F0, 0x3F8FD0, 0xF0FBFF, 0x8FE0FF, 2, ice, (1, 2, 6, 6)); suit(S + 4, 0xF6F8FF, 0x8FA8D8, 0xFFC93C, 0xF6F8FF, 3, wing, (1, 3, 6, 6)); suit(S + 5, 0xE88A2E, 0x6A5038, 0x3A3F4E, 0x9AA2B6, 4, drill, (1, 3, 6, 6)); suit(S + 6, 0xFF7AC8, 0xE05AA8, 0xFFB8E4, 0xFF7AC8, 5, mimic, (1, 3, 6, 6)); suit(S + 7, 0x5A4BB8, 0x3A2F80, 0x1F1A34, 0x4A3CA0, 6, bomb, (1, 2, 6, 6)); suit(S + 8, 0xB8F2FF, 0x7FD8F0, 0xFFFFFF, 0x9FE8FF, 7, mini, (1, 2, 6, 6))
suit(S + 9, 0xE8384E, 0xB02238, 0xFFF0D0, 0xE8384E, 8, rotor, (1, 3, 6, 6)); suit(S + 10, 0x3A5AC0, 0x2A4498, 0xFFA83C, 0x3A5AC0, 9, seal, (1, 2, 6, 5)); suit(S + 11, 0x3FBF7A, 0xF0DCA0, 0xF0DCA0, 0x3FBF7A, 10, shell, (1, 2, 6, 6)); suit(S + 12, 0x3A3F55, 0x2A2D3E, 0xFFC93C, 0x2A2D3E, 11, ham, (1, 3, 6, 6))
PEOPLE.save(OUT + '/people.png', optimize=True)
# ------------------------------------------------------------------ the mod's icon
ic = Image.new('RGBA', (32, 32), rgb(0x43B5FF)); d = ImageDraw.Draw(ic); d.rectangle((0, 24, 31, 31), fill=rgb(0x8E5B3A)); d.rectangle((0, 23, 31, 25), fill=rgb(0x63C74D)); d.rectangle((4, 9, 27, 20), fill=rgb(0x141A33)); d.rectangle((5, 10, 26, 19), fill=rgb(0xFFF6E0)); d.rectangle((8, 14, 12, 15), fill=rgb(0x141A33)); d.rectangle((9, 13, 11, 16), fill=rgb(0x141A33)); d.rectangle((15, 15, 17, 15), fill=rgb(0xA9B4DE)); d.rectangle((20, 15, 21, 16), fill=rgb(0xFF6B5E)); d.rectangle((23, 13, 24, 14), fill=rgb(0x3DDC97)); d.rectangle((4, 21, 7, 23), fill=rgb(0x141A33)); d.rectangle((24, 21, 27, 23), fill=rgb(0x141A33)); ic.alpha_composite(sheet.crop((names['medal'] % N * 16, names['medal'] // N * 16, names['medal'] % N * 16 + 16, names['medal'] // N * 16 + 16)).resize((8, 8), Image.NEAREST), (12, 0))
ic.resize((256, 256), Image.NEAREST).save(OUT + '/../icon.png', optimize=True)
