#!/usr/bin/env python3
"""Makes every sound and tune of the mod from scratch: little waves, noise and melodies written down below. Needs numpy and ffmpeg."""
import os, subprocess, sys
import numpy as np
SR = 32000; OUT = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/padventure/sound'
rng = np.random.default_rng(5)
def save(name, a, q=3):
    a = np.asarray(a, float); m = np.abs(a).max()
    if m > .98: a = a / m * .98
    os.makedirs(os.path.dirname(f'{OUT}/{name}'), exist_ok=True)
    ch = 1 if a.ndim == 1 else 2
    subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-f', 's16le', '-ar', str(SR), '-ac', str(ch), '-i', '-', '-c:a', 'libvorbis', '-q:a', str(q), '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact', f'{OUT}/{name}.ogg'], input=(a * 32767).astype('<i2').tobytes(), check=True)
def t(d): return np.arange(int(SR * d)) / SR
def wave(f, kind='square', duty=.5):
    p = np.cumsum(f) / SR % 1
    return {'square': np.where(p < duty, 1., -1.), 'saw': 2 * p - 1, 'tri': 4 * np.abs(p - .5) - 1, 'sin': np.sin(2 * np.pi * p)}[kind]
def env(n, a=.004, k=6.): x = np.arange(n) / SR; return np.minimum(1, x / a) * np.exp(-x * k) * np.minimum(1, (n - np.arange(n)) / (SR * .004))
def tone(f0, f1, d, kind='square', k=6., v=.4, duty=.5, a=.004): x = t(d); f = f0 * (f1 / f0) ** (x / d); return wave(f, kind, duty) * env(len(x), a, k) * v
def noise(d, k=10., v=.4, low=0., a=.002):
    n = rng.uniform(-1, 1, int(SR * d))
    if low > 0:
        o = np.zeros_like(n); s = 0.
        for i, q in enumerate(n): s += (q - s) * low; o[i] = s
        n = o / max(1e-6, np.abs(o).max())
    return n * env(len(n), a, k) * v
def seq(*p): return np.concatenate(p)
def mixd(*p): n = max(len(q) for q in p); o = np.zeros(n); [o.__setitem__(slice(0, len(q)), o[:len(q)] + q) for q in p]; return o
def hz(m): return 440 * 2 ** ((m - 69) / 12)
def arp(ns, d, kind='square', v=.3, k=8., duty=.25, last=.25): return seq(*[tone(hz(n), hz(n), d if i < len(ns) - 1 else last, kind, k, v, duty) for i, n in enumerate(ns)])
S = {
 'coin': seq(tone(988, 988, .06, 'square', 2, .28, .25), tone(1319, 1319, .3, 'square', 9, .28, .25)), 'medal': arp([72, 76, 79, 84, 88, 91, 96], .06, 'tri', .55, 4, last=.5), 'key': arp([79, 84, 91], .07, 'tri', .5, 6), 'life': arp([72, 79, 76, 84, 81, 88], .08, 'square', .28, 6, .25, .35),
 'grow': seq(*[tone(hz(n), hz(n) * 1.06, .05, 'square', 3, .27, .25) for n in (60, 67, 64, 71, 67, 74, 71, 79)]), 'keep': arp([67, 74], .06, 'tri', .5), 'star': arp([72, 77, 81, 84, 89, 93], .05, 'square', .25, 5, .125, .3), 'hurt': seq(tone(520, 260, .1, 'saw', 5, .35), tone(400, 150, .22, 'saw', 7, .35)), 'die': seq(arp([76, 72, 69], .09, 'square', .3), tone(hz(64), hz(40), .5, 'tri', 3, .55)),
 'jump': tone(260, 620, .16, 'square', 7, .25, .25), 'jump3': mixd(tone(300, 900, .24, 'square', 6, .22, .25), tone(450, 1350, .24, 'tri', 6, .2)), 'jumpmini': tone(600, 1300, .11, 'square', 9, .2, .25), 'walljump': mixd(tone(330, 720, .14, 'square', 8, .24, .25), noise(.06, 30, .2)), 'land': noise(.07, 40, .22, .2), 'skid': noise(.08, 22, .12, .5), 'skim': noise(.07, 28, .15, .35), 'roll': mixd(tone(180, 420, .2, 'saw', 7, .2), noise(.2, 10, .1)),
 'rev': tone(220, 760, .22, 'saw', 5, .28), 'dash': mixd(tone(300, 1200, .3, 'saw', 6, .24), noise(.35, 8, .25, .5)), 'spin': mixd(noise(.2, 10, .22, .4, .05), tone(420, 880, .18, 'tri', 8, .25)), 'pound': tone(900, 320, .18, 'square', 6, .22, .25), 'slam': mixd(tone(130, 40, .3, 'sin', 8, .8), noise(.25, 14, .5, .12)), 'swim': tone(280, 480, .13, 'sin', 9, .5), 'splash': noise(.3, 9, .35, .3), 'flap': noise(.12, 18, .3, .25), 'puff': mixd(noise(.16, 14, .25, .2), tone(360, 560, .12, 'sin', 9, .3)),
 'throw': tone(900, 420, .12, 'square', 10, .2, .125), 'gulp': tone(240, 900, .4, 'saw', 2, .16, a=.05), 'swallow': seq(tone(600, 180, .12, 'sin', 5, .6), tone(200, 340, .1, 'sin', 8, .5)), 'grab': tone(330, 440, .07, 'square', 12, .2), 'kick': mixd(tone(420, 160, .12, 'square', 14, .3), noise(.05, 40, .3)), 'stomp': mixd(tone(420, 130, .13, 'square', 11, .32, .5), noise(.05, 40, .25, .5)), 'knock': tone(700, 200, .16, 'square', 9, .26, .25),
 'shatter': mixd(noise(.28, 13, .5, .5), tone(300, 90, .16, 'square', 12, .2)), 'bump': tone(170, 110, .11, 'square', 14, .35), 'switch': seq(tone(520, 520, .05, 'square', 6, .25), tone(780, 780, .14, 'square', 10, .25)), 'note': mixd(tone(523, 523, .3, 'tri', 7, .5), tone(784, 784, .3, 'tri', 7, .3)), 'sprout': tone(300, 900, .3, 'tri', 3, .45), 'unlock': arp([72, 79, 84], .06, 'tri', .5), 'locked': seq(tone(200, 200, .06, 'square', 8, .3), tone(160, 160, .12, 'square', 10, .3)), 'door': mixd(tone(120, 180, .25, 'saw', 7, .22), noise(.2, 12, .2, .15)), 'pipe': seq(*[tone(hz(n), hz(n) * .8, .09, 'square', 5, .25, .5) for n in (57, 52, 47, 42)]),
 'hop': tone(200, 1100, .42, 'tri', 3, .5), 'spring': tone(180, 900, .3, 'square', 5, .24, .3), 'boing': seq(tone(240, 520, .09, 'sin', 4, .6), tone(520, 340, .13, 'sin', 9, .5)), 'check': arp([67, 72, 76, 79], .08, 'tri', .55, 5, last=.4), 'goal': arp([72, 76, 79, 84, 88], .07, 'square', .26, 5, .25, .4), 'bosswin': arp([60, 64, 67, 72, 76, 79, 84], .08, 'square', .28, 4, .25, .6), 'bosshit': mixd(tone(300, 80, .3, 'saw', 7, .4), noise(.2, 12, .4)), 'bossdown': seq(*[mixd(tone(300 - i * 30, 60, .13, 'saw', 7, .35), noise(.13, 12, .35)) for i in range(6)]), 'roar': mixd(tone(110, 60, .7, 'saw', 3, .45), noise(.7, 4, .3, .1)),
 'charge': tone(200, 900, .45, 'saw', 1, .16, a=.1), 'zap': mixd(tone(1400, 300, .18, 'saw', 9, .25), noise(.14, 14, .2)), 'spark': noise(.04, 50, .12, .8), 'shoot': mixd(tone(200, 60, .2, 'square', 10, .35), noise(.16, 16, .4, .3)), 'screech': tone(1800, 1200, .16, 'saw', 9, .14), 'freeze': arp([96, 91, 98, 93], .04, 'tri', .4), 'chips': mixd(noise(.16, 20, .25, .9), arp([98, 101], .04, 'tri', .3)), 'blast': mixd(noise(.65, 5.5, .8, .1), tone(110, 30, .5, 'sin', 5, .8)), 'fuse': noise(.4, 3, .12, .9, .05), 'creak': tone(220, 180, .16, 'saw', 7, .16), 'cannon': mixd(noise(.4, 8, .6, .12), tone(160, 50, .3, 'sin', 7, .7)), 'load': tone(300, 150, .16, 'tri', 8, .5),
 'rail': mixd(tone(900, 1300, .14, 'square', 8, .16, .125), noise(.1, 20, .2, .9)), 'grind': noise(.07, 20, .1, .9), 'odd': seq(*[tone(hz(60 + (i * 7) % 24), hz(60 + (i * 7) % 24) * 1.3, .06, 'tri', 3, .5) for i in range(14)]), 'oddend': seq(*[tone(hz(84 - i * 4), hz(80 - i * 4), .07, 'tri', 4, .45) for i in range(8)]), 'pop': tone(500, 1500, .07, 'sin', 10, .6), 'puffsmoke': noise(.16, 16, .2, .2),
 'tick': tone(760, 760, .035, 'square', 14, .14, .25), 'ok': seq(tone(620, 620, .045, 'square', 6, .2, .25), tone(930, 930, .11, 'square', 12, .2, .25)), 'back': seq(tone(620, 620, .045, 'square', 6, .18, .25), tone(410, 410, .1, 'square', 12, .18, .25)), 'whoosh': noise(.3, 7, .16, .15, .08), 'pause': arp([76, 71], .06, 'square', .2), 'talk': tone(330, 300, .04, 'square', 12, .12, .25), 'path': tone(523, 660, .1, 'tri', 9, .5), 'step': tone(392, 392, .06, 'tri', 12, .4), 'start': arp([60, 67, 72, 79], .07, 'square', .26, 5, .25, .35), 'join': arp([64, 71, 76], .06, 'square', .24, 6, .25, .2),
 'lost': arp([67, 64, 60, 55], .13, 'tri', .55, 4, last=.4), 'over': arp([72, 67, 64, 60, 57, 55, 53, 48], .18, 'tri', .55, 3, last=.8)}
S.update({'prize': mixd(arp([67, 71, 74, 79, 83, 86, 91], .075, 'square', .22, 4, .25, .6), arp([55, 59, 62, 67, 71, 74, 79], .075, 'tri', .45, 4, last=.7), np.concatenate([np.zeros(int(SR * .5)), arp([91, 95, 98, 103], .05, 'tri', .4, 4, last=.6)])), 'rotor': mixd(tone(180, 700, .5, 'saw', 3, .2), noise(.5, 4, .22, .7, .05)), 'clang': mixd(tone(1100, 1080, .16, 'square', 20, .12), tone(1630, 1600, .16, 'tri', 18, .4), noise(.05, 50, .2, .8)), 'blink': seq(tone(1500, 300, .05, 'square', 6, .18, .125), tone(300, 1900, .07, 'square', 8, .18, .125)), 'allred': arp([84, 88, 91, 96, 91, 96, 100], .055, 'square', .26, 5, .25, .45), 'ring': arp([91, 86, 91, 98], .06, 'tri', .55, 5, last=.4), 'clock': seq(*[tone(1400, 1380, .05, 'square', 20, .2, .25) for _ in range(3)], arp([79, 86], .07, 'tri', .5))})
for i in range(1, 8): S['red%d' % i] = tone(hz(83 + [0, 2, 4, 5, 7, 9, 11][i - 1]), hz(83 + [0, 2, 4, 5, 7, 9, 11][i - 1]), .22, 'square', 9, .28, .25)
for n, a in S.items(): save('fx/' + n, a)

# ------------------------------------------------------------------ tunes. A bar is eight steps; numbers are steps of the scale, - holds, . is a rest
SC = {'major': [0, 2, 4, 5, 7, 9, 11], 'minor': [0, 2, 3, 5, 7, 8, 10], 'dorian': [0, 2, 3, 5, 7, 9, 10], 'mixo': [0, 2, 4, 5, 7, 9, 10], 'lydian': [0, 2, 4, 6, 7, 9, 11], 'harm': [0, 2, 3, 5, 7, 8, 11], 'penta': [0, 2, 4, 7, 9, 12, 14]}
T = {
 'title': dict(key=60, sc='major', bpm=132, ch=[0, 3, 4, 0, 5, 3, 1, 4], mel='4.4.6-7- 5-4.2-4- 1.1.3-4- 2---.... 5.5.7-8- 5-4.3-2- 1.3.5.4. 4---.234', lead='pulse', bass='bounce', drum='pop'),
 'map': dict(key=65, sc='major', bpm=112, ch=[0, 5, 3, 4, 0, 5, 1, 4], mel='0.2.4... 5.4.2... 3.5.7.5. 4---.... 0.2.4.7. 9.7.5.4. 3.1.3.5. 4---....', lead='flute', bass='walk', drum='soft'),
 'meadow': dict(key=62, sc='major', bpm=144, ch=[0, 0, 3, 4, 5, 3, 4, 0], mel='2.24.5.4 2.0...12 3.35.7.5 4--.4.5. 7.76.5.4 3.35.4.2 1.23.4.6 7---.... 7.4.5.4. 2.4.2.0. 3.5.7.9. 8.6.4... 5.79.7.5 3.57.5.3 4.32.1.6 0---....', lead='pulse', bass='bounce', drum='pop'),
 'cave': dict(key=57, sc='dorian', bpm=118, ch=[0, 0, 3, 0, 5, 4, 0, 4], mel='0..2..4. ..3.2... 3..5..7. ....4... 5.4.2... 4.3.1... 0..0..2. 1...-...', lead='pluck', bass='sync', drum='clank'),
 'desert': dict(key=62, sc='harm', bpm=126, ch=[0, 0, 4, 0, 3, 0, 4, 0], mel='4-5.4.3. 2.3.4... 6-7.6.5. 4---.... 5.4.3.2. 4.3.2.0. 1.2.3.1. 0---....', lead='reed', bass='drone', drum='hand'),
 'snow': dict(key=67, sc='major', bpm=120, ch=[0, 4, 5, 3, 0, 4, 3, 4], mel='4.7.9.7. 6.4.8... 5.7.9.7. 5.3.5... 4.7.9.11. 8.6.4... 3.5.7.5. 6---....', lead='bell', bass='walk', drum='soft'),
 'sky': dict(key=64, sc='lydian', bpm=138, ch=[0, 1, 0, 1, 5, 4, 3, 4], mel='4--5--7- 8--7--5- 4--5--9- 8---.... 9--7--5- 6--4--6- 5.4.3.5. 4---....', lead='flute', bass='bounce', drum='pop'),
 'castle': dict(key=55, sc='harm', bpm=128, ch=[0, 0, 5, 4, 0, 3, 4, 0], mel='0.0.4.3. 2.1.0... 5.5.7.5. 4---.... 7.6.7.4. 3.4.5.3. 6.4.1.6. 7---....', lead='organ', bass='march', drum='march'),
 'night': dict(key=59, sc='minor', bpm=96, ch=[0, 5, 3, 4, 0, 5, 1, 4], mel='4...7-6. 5...4... 3...5-4. 1---.... 4...7-9. 7...5... 3.4.5.3. 4---....', lead='bell', bass='sync', drum='soft'),
 'deep': dict(key=60, sc='major', bpm=92, ch=[0, 5, 3, 4, 2, 5, 3, 4], mel='4--2--0- 5--4--2- 3--5--7- 6--4---- 6--4--2- 5--7--9- 7--5--3- 4-------', lead='flute', bass='waltz', drum='none'),
 'boss': dict(key=52, sc='harm', bpm=164, ch=[0, 0, 5, 4, 0, 0, 3, 4], mel='7.76.4.7 .7.89.7. 5.57.9.7 6-4-6-8- 7.76.4.7 .9.87.4. 3.35.7.5 4.6.8.6.', lead='saw', bass='eight', drum='rock'),
  'volcano': dict(key=50, sc='harm', bpm=138, ch=[0, 5, 0, 4, 3, 5, 6, 4], mel='0.02.4.2 5-4.2... 0.02.4.7 6-4.... 3.35.7.5 5.57.9.7 6.8.6.4. 7---....', lead='reed', bass='eight', drum='rock'),
 'neon': dict(key=57, sc='dorian', bpm=128, ch=[0, 0, 3, 3, 5, 6, 0, 4], mel='7.4.7.9. 11-9.7.. 7.5.3.5. 7---.... 9.7.5.7. 8.6.4.6. 7.4.2.4. 1---....', lead='pulse', bass='sync', drum='pop'),
 'surge': dict(key=53, sc='minor', bpm=170, ch=[0, 0, 5, 6, 0, 0, 3, 4], mel='0.00.4.0 .0.05.4. 5.55.7.5 6-8-6-4- 7.77.9.7 .7.75.4. 3.35.4.3 4.2.1.4.', lead='saw', bass='eight', drum='rock'),
 'driller': dict(key=50, sc='harm', bpm=146, ch=[0, 4, 0, 4, 3, 0, 4, 0], mel='0-1-2-1- 4.5.4... 7-6-5-4- 3.4.1... 5.5.4.3. 4.4.3.2. 1.2.3.6. 7---....', lead='reed', bass='drone', drum='hand'),
 'clog': dict(key=48, sc='dorian', bpm=132, ch=[0, 3, 0, 4, 5, 3, 4, 0], mel='4--4--3- 2--1--0- 4--5--7- 6---.... 7--7--5- 4--3--2- 1--4--6- 7---....', lead='organ', bass='waltz', drum='march'),
 'frostbyte': dict(key=62, sc='minor', bpm=158, ch=[0, 5, 0, 4, 3, 5, 4, 0], mel='7.9.7.4. 5.7.5.2. 7.9.11.9. 8---.... 5.7.9.7. 5.4.3.2. 1.4.6.8. 7---....', lead='bell', bass='eight', drum='rock'),
 'gearhead': dict(key=45, sc='harm', bpm=140, ch=[0, 0, 4, 0, 5, 5, 4, 0], mel='0..0..4. 0..0..3. 1..1..5. 4-3-1... 5..5..9. 5..5..7. 6.4.1.4. 0---....', lead='saw', bass='march', drum='clank'),
 'blackout': dict(key=57, sc='harm', bpm=122, ch=[0, 3, 4, 0, 5, 3, 4, 4], mel='4-.3.4-. 5-.4.3-. 6-.5.4-. 4---.... 7-.6.7-. 5-.4.5-. 3.4.6.8. 7---....', lead='flute', bass='waltz', drum='hand'),
 'gust': dict(key=60, sc='mixo', bpm=168, ch=[0, 6, 3, 0, 0, 6, 5, 4], mel='4.7.4.7. 6.8.6.3. 5.7.9.7. 4---.... 11.9.7.9. 10.8.6.8. 9.7.5.7. 8---....', lead='pulse', bass='eight', drum='march'),
 'unplug': dict(key=49, sc='harm', bpm=176, ch=[0, 5, 3, 4, 0, 5, 6, 4], mel='0.02.4.7 9-7-5-4- 3.35.7.5 4-6-8-6- 7.79.11.9 12-11-9- 6.68.10.8 11---7---', lead='saw', bass='eight', drum='rock'),
 'star': dict(key=67, sc='major', bpm=176, ch=[0, 1, 0, 1], mel='0.4.7.4. 1.5.8.5. 2.4.9.7. 8.5.3.1.', lead='pulse', bass='eight', drum='rock'),
 'odd': dict(key=61, sc='lydian', bpm=150, ch=[0, 1, 6, 1, 0, 2, 1, 6], mel='4.8.3.9. 1.6.10.5. 7..7..7. 2.9.4.11. 0.4.8.12. 9.6.3.0. 5.5.6.6. 8---....', lead='pluck', bass='sync', drum='clank'),
 'win': dict(key=60, sc='major', bpm=126, ch=[0, 3, 4, 0], mel='4.4.7-6- 5.7.5.3. 4.6.8-6- 7---....', lead='pulse', bass='bounce', drum='pop'),
 'story': dict(key=57, sc='major', bpm=84, ch=[0, 5, 3, 4], mel='4...2... 5...4... 3...5... 4---....', lead='bell', bass='waltz', drum='none'),
 'edit': dict(key=60, sc='mixo', bpm=104, ch=[0, 6, 3, 0, 0, 6, 3, 4], mel='....4.2. ....6.4. 3.5...7. ....4... 0.2.4... 1.3.6... 5...3... 4---....', lead='pluck', bass='walk', drum='soft')}
def note(kind, f, d):
    x = t(d); n = len(x); v = f * (1 + .004 * np.sin(2 * np.pi * 5.5 * x) * np.minimum(1, x / .25)); r = np.minimum(1, (n - np.arange(n)) / (SR * .02))
    if kind == 'pulse': return wave(v, 'square', .25) * (.35 + .65 * np.exp(-x * 5)) * r * .2
    if kind == 'saw': return (wave(v, 'saw') + wave(v * 1.006, 'saw')) * (.4 + .6 * np.exp(-x * 4)) * r * .11
    if kind == 'reed': return wave(v, 'square', .12) * np.minimum(1, x / .03) * r * .17
    if kind == 'organ': return (np.sin(2 * np.pi * np.cumsum(v) / SR) + .5 * wave(v * 2, 'tri') + .3 * wave(v, 'square')) * r * .16
    if kind == 'flute': return (wave(v, 'tri') * .85 + .15 * wave(v * 2, 'sin')) * np.minimum(1, x / .035) * r * .32
    if kind == 'bell': return (np.sin(2 * np.pi * f * x) + .4 * np.sin(2 * np.pi * f * 2.76 * x) * np.exp(-x * 7) + .25 * np.sin(2 * np.pi * f * 5.4 * x) * np.exp(-x * 14)) * np.exp(-x * 3.2) * r * .27
    return (wave(v, 'square', .3) * .6 + wave(v, 'tri')) * np.exp(-x * 7) * r * .22
def degree(sc, d): o, i = divmod(d, 7); return SC[sc][i] + 12 * o if sc != 'penta' else SC[sc][i] + 12 * o
def add(a, i, s, g=1., pan=0.):
    n = len(a); m = min(len(s), n); idx = np.arange(i, i + len(s)) % n # what rings past the end is heard at the start: a clean loop
    np.add.at(a[:, 0], idx, s * g * (1 - max(0, pan))); np.add.at(a[:, 1], idx, s * g * (1 + min(0, pan)))
KICK, SNARE, HAT, CLANK, HAND = tone(140, 42, .16, 'sin', 14, .75), mixd(noise(.14, 20, .34, .8), tone(210, 160, .08, 'tri', 20, .3)), noise(.035, 70, .13, 1.), mixd(tone(1250, 1240, .1, 'square', 30, .08), tone(1790, 1780, .1, 'square', 34, .06)), mixd(tone(260, 180, .1, 'sin', 22, .5), noise(.03, 60, .12, .6))
for name, q in T.items():
    bars = q['mel'].split(); st = 60 / q['bpm'] / 2; nb = len(bars); step = int(SR * st); rep = 2 if nb <= 8 else 1; a = np.zeros((step * 8 * nb * rep, 2)); ch = q['ch']
    for r in range(rep):
        for b, bar in enumerate(bars):
            o = (r * nb + b) * 8 * step; c = ch[b % len(ch)]; i = 0; pos = 0
            toks = []
            while i < len(bar):
                if bar[i] in '.-': toks.append(bar[i]); i += 1
                elif bar[i] == '1' and i + 1 < len(bar) and bar[i + 1] in '012' and len(bar) > 8: toks.append(bar[i:i + 2]); i += 2
                else: toks.append(bar[i]); i += 1
            for k, tk in enumerate(toks[:8]):
                if tk in '.-': continue
                l = 1
                while k + l < len(toks) and toks[k + l] == '-': l += 1
                f = hz(q['key'] + 12 + degree(q['sc'], int(tk))); s = note(q['lead'], f, st * (l + .55)); add(a, o + k * step, s, 1, -.12); add(a, o + k * step + int(step * 1.5), s, .22, .5)
                if r == 1 and q['drum'] != 'none': add(a, o + k * step, note('pluck', hz(q['key'] + degree(q['sc'], int(tk) + 2)), st * l), .4, .45)
            tri = [degree(q['sc'], c + d) for d in (0, 2, 4)]; root = q['key'] - 24 + tri[0]; root += 12 if root < 34 else 0
            bass = {'bounce': '0.2.0.2.', 'walk': '0.1.2.1.', 'sync': '0..0..2.', 'drone': '0..00.0.', 'march': '0.0.2.0.', 'eight': '00002222', 'waltz': '0---2---'}[q['bass']]
            for k, z in enumerate(bass):
                if z.isdigit(): n = root + [0, tri[1] - tri[0], tri[2] - tri[0]][int(z)]; add(a, o + k * step, tone(hz(n), hz(n), st * (3.6 if q['bass'] == 'waltz' else 1.25), 'tri', 2.2 if q['bass'] == 'waltz' else 4, .5, a=.006))
            for k in range(8):
                if q['bass'] == 'waltz' or q['lead'] in ('bell', 'flute'): add(a, o + k * step, note('bell' if q['lead'] != 'bell' else 'pluck', hz(q['key'] + tri[[0, 1, 2, 1][k % 4]]), st * 1.6), .26, .4 if k % 2 else -.4)
                elif k % 2 == 1: [add(a, o + k * step, note('pluck', hz(q['key'] + n), st * .8), .24, .35) for n in tri]
                d = q['drum']
                if d == 'pop': p = [KICK, HAT, SNARE, HAT, KICK, KICK if b % 2 else HAT, SNARE, HAT][k]; add(a, o + k * step, p, .8)
                elif d == 'rock': add(a, o + k * step, [KICK, HAT, SNARE, KICK, KICK, HAT, SNARE, HAT][k], .95); add(a, o + k * step + step // 2, HAT, .6)
                elif d == 'soft': add(a, o + k * step, [KICK, HAT, HAT, HAT, SNARE, HAT, HAT, HAT][k], .42)
                elif d == 'march': add(a, o + k * step, [KICK, SNARE * .5, SNARE, SNARE * .5, KICK, SNARE * .5, SNARE, SNARE][k], .7)
                elif d == 'clank' and k in (0, 2, 3, 5, 6): add(a, o + k * step, [KICK, None, CLANK, HAT, None, KICK, CLANK][k], .9, .3 if k == 2 else -.3 if k == 6 else 0)
                elif d == 'hand' and k in (0, 2, 3, 5, 6): add(a, o + k * step, HAND, 1 if k in (0, 5) else .6, -.2)
    save('music/' + name, a / np.abs(a).max() * .72, 2)
print(len(S), 'sounds,', len(T), 'tunes'); open(OUT + '/list.txt', 'w').write('\n'.join(S) + '\n')
