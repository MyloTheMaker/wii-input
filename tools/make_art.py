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
def put(name, im): i = len(names); names[name] = i; sheet.paste(im, (i % N * 16, i // N * 16))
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
ic = edge(noise(rgb(0x9FE3FF), 10, .03), 1.15, .8); d = ImageDraw.Draw(ic); d.line((3, 9, 9, 3), fill=rgb(0xFFFFFF)); d.line((4, 11, 11, 4), fill=rgb(0xE4F8FF)); d.line((9, 12, 12, 9), fill=rgb(0xFFFFFF)); put('ice', ic)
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
put('coin', disc(0xFFD23F, 0xFFE680, 0xB57B12, lambda d: (d.rectangle((7, 5, 8, 10), fill=rgb(0xD79A1E)), d.line((5, 3, 4, 5), fill=rgb(0xFFFFFF)))))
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
os.makedirs(OUT, exist_ok=True); sheet.save(OUT + '/sheet.png', optimize=True)
open(OUT + '/sheet.txt', 'w').write('\n'.join('%s %d' % q for q in names.items()) + '\n')
print(len(names), 'pictures')

# ------------------------------------------------------------------ people: ordinary 64x64 skins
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
    im.save(OUT + '/' + name + '.png', optimize=True)
skin('pip', 0xF2C49B, 0xF0E08A, 0x3FC4F0, 0x34406E, 0xF2F2F2, 0x2B5FA8, 'cap'); skin('moss', 0x9A6A48, 0x2F5E34, 0x5AA84A, 0x6B4A2C, 0x3A2A1C, 0x2E8B3D, 'hood'); skin('cinder', 0xE0A47C, 0xC43A2A, 0xF0642E, 0x2E2A3A, 0xFFE066, 0x8A2E1C, 'band'); skin('juno', 0x6E4632, 0x221C2E, 0xB46BF0, 0xE8E4F2, 0x5FE8FF, 0x5B2E8A, 'goggles')
skin('gizmo', 0xD9A27A, 0x8A8FA0, 0xD9824A, 0x4A4E5C, 0x2A2640, 0x3A3A3A, 'goggles'); skin('volta', 0xF2D2B8, 0x5FD8F5, 0x3F6FD8, 0xF4FAFF, 0x2A2640, 0x2FA8D8, 'hood')
# ------------------------------------------------------------------ the arcade machine in the world, and the mod's icon
B = OUT + '/block'; os.makedirs(B, exist_ok=True)
f = noise(rgb(0x2B3668), 90, .04); d = ImageDraw.Draw(f); d.rectangle((0, 0, 15, 2), fill=rgb(0xFF6B5E)); d.rectangle((2, 4, 13, 10), fill=rgb(0x0E1430)); d.rectangle((3, 8, 12, 9), fill=rgb(0x63C74D)); d.rectangle((5, 6, 6, 7), fill=rgb(0x43B5FF)); d.point([(9, 5), (11, 5)], fill=rgb(0xFFC93C)); d.rectangle((0, 12, 15, 12), fill=rgb(0x141A33)); d.point([(3, 13), (3, 14), (2, 14), (4, 14)], fill=rgb(0xFFFFFF)); d.point([(9, 14)], fill=rgb(0xFF6B5E)); d.point([(11, 13)], fill=rgb(0xFFC93C)); d.point([(13, 14)], fill=rgb(0x3DDC97)); f.save(B + '/arcade_front.png')
s = noise(rgb(0x2B3668), 91, .04); d = ImageDraw.Draw(s); d.polygon([(0, 12), (15, 3), (15, 6), (0, 15)], fill=rgb(0xFF6B5E)); d.polygon([(0, 8), (15, -1), (15, 2), (0, 11)], fill=rgb(0xFFC93C)); s.save(B + '/arcade_side.png')
edge(noise(rgb(0x222A4C), 92, .04), 1.2, .7).save(B + '/arcade_top.png')
ic = Image.new('RGBA', (32, 32), rgb(0x43B5FF)); d = ImageDraw.Draw(ic); d.rectangle((0, 24, 31, 31), fill=rgb(0x8E5B3A)); d.rectangle((0, 23, 31, 25), fill=rgb(0x63C74D)); d.rectangle((4, 9, 27, 20), fill=rgb(0x141A33)); d.rectangle((5, 10, 26, 19), fill=rgb(0xFFF6E0)); d.rectangle((8, 14, 12, 15), fill=rgb(0x141A33)); d.rectangle((9, 13, 11, 16), fill=rgb(0x141A33)); d.rectangle((15, 15, 17, 15), fill=rgb(0xA9B4DE)); d.rectangle((20, 15, 21, 16), fill=rgb(0xFF6B5E)); d.rectangle((23, 13, 24, 14), fill=rgb(0x3DDC97)); d.rectangle((4, 21, 7, 23), fill=rgb(0x141A33)); d.rectangle((24, 21, 27, 23), fill=rgb(0x141A33)); ic.alpha_composite(sheet.crop((names['medal'] % N * 16, names['medal'] // N * 16, names['medal'] % N * 16 + 16, names['medal'] // N * 16 + 16)).resize((8, 8), Image.NEAREST), (12, 0))
ic.resize((256, 256), Image.NEAREST).save(OUT + '/../icon.png', optimize=True)
