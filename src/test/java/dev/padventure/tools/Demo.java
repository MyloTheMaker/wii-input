package dev.padventure.tools;

import static dev.padventure.game.Tile.*;

import dev.padventure.game.Adventure;
import dev.padventure.game.World;
import java.util.ArrayList;
import java.util.List;

/** "Unplugged", the adventure that comes with the mod. */
final class Demo {
    static final List<Pen> LEVELS = new ArrayList<>();

    static Pen press() {
        Pen p = new Pen("press", "First Press", 400).area("Meadow", "meadow", 176, 26, 2);
        p.ground(0, 30, 4).thing("start", 4.5, 4).thing("sign", 8.5, 4, "text", "{JUMP} jumps. Hold it to go higher.").thing("sign", 13.5, 4, "text", "Hold {RUN} to run. Run long enough and you get really fast.");
        p.row(16, 7, "bpbpb").in(17, 7, "heart").in(19, 7, "coin").row(18, 11, "p").in(18, 11, "coins").foes("stump", 4, 23, 27);
        p.arc(29, 6, 5, 2).ground(33, 40, 4).gup(40, 4, 2).ground(44, 50, 6).up(50, 6, 3).ground(53, 58, 9).down(58, 9, 5).ground(63, 74, 4);
        p.thing("sign", 54.5, 9, "text", "Hold {DOWN} on a slope to roll. Rolling knocks everybody over.").foes("stump", 4, 65, 67.5, 70).row(45, 9, "bbb").in(46, 9, "coin").foes("stump", 6, 47);
        p.row(48, 13, "ooo").medal(1, 49.5, 14).row(44, 11, "oo");
        p.pipe("a", "1:in", 74, 7, "up", 3, "copper").ground(73, 92, 4).ground(75, 78, 4).thing("sign", 71.5, 4, "text", "Some pipes go somewhere. Stand on top and press {DOWN}.");
        p.pipe("b", "", 84, 6, "up", 2, "copper").thing("eel", 84, 6).thing("check", 90.5, 4);
        p.ground(92, 96, 4).thing("platform", 98.5, 4.2, "w", 3, "points", "0,0;7,0", "speed", ".045").row(99, 8, "ccccc").ground(108, 132, 4);
        p.foes("roly", 4, 113, 121).box(124, 4, 1, 3, BRICK).box(125, 4, 1, 1, BRICK).row(114, 7, "bpb").in(115, 7, "fire").thing("sign", 110.5, 4, "text", "Jump on a Rollypoly, then kick it. Or hold {RUN} to pick it up, and let go to throw.");
        p.thing("spring", 129.5, 4).row(127, 13, "ooooo").medal(3, 131, 14).row(128, 17, "ccc");
        p.ground(135, 176, 4).foes("stump", 4, 138, 141).thing("stump", 145, 4, "wings", 1).up(148, 4, 4).ground(152, 155, 8).foes("roly", 8, 153.5);
        p.thing("goal", 166.5, 4).thing("arrow", 160, 5, "dir", "right");
        p.deco(0, 176, 3, GRASS, FLOWER, GRASS, BUSH);
        p.layer(1).ground(10, 60, 6).ground(66, 120, 5).ground(126, 176, 7).gup(26, 6, 2).ground(30, 44, 8).gdown(44, 8, 2).deco(0, 176, 5, GRASS, BUSH);
        for (int x : new int[]{14, 21, 36, 53, 70, 81, 96, 111, 132, 144, 160}) p.thing(x % 3 == 0 ? "pine" : "tree", x, x >= 126 ? 7 : x >= 66 ? 5 : x >= 30 && x < 44 ? 8 : 6);
        p.thing("tv", 104, 5).thing("plug", 40, 8);
        p.layer(0).to(30, 4).to(45, 6).to(55, 9).to(72, 4).to(74, 7).to(90, 4).to(109, 4).to(134, 4).to(153, 8).to(166.5, 5);
        p.area("Under the meadow", "cave", 34, 18, 1).box(0, 0, 34, 3, GROUND).box(0, 14, 34, 4, GROUND).box(0, 3, 1, 11, GROUND).box(33, 3, 1, 11, GROUND);
        p.pipe("in", "", 5, 14, "down", 3, "copper").row(8, 4, "cccccccccccc").row(8, 6, "cccccccccccc").box(8, 8, 12, 1, BRICK).medal(2, 14, 9.2).row(21, 7, "p").in(21, 7, "coins").row(20, 11, "?").pipe("out", "0:b", 29, 5, "up", 2, "copper").deco(1, 32, 4, CRYSTAL, CABLE);
        return p;
    }

    static Pen copper() {
        Pen p = new Pen("copper", "Copper Underground", 420).area("Pipe yard", "meadow", 64, 22, 1);
        p.ground(0, 64, 4).thing("start", 4.5, 4).thing("tree", 9, 4).thing("sign", 11.5, 4, "text", "WAY DOWN: open. LIFT: broken. BOSS: grumpy.").pipe("a", "1:a", 18, 7, "up", 3, "copper").pipe("x", "", 36, 6, "up", 2, "copper").thing("goal", 52.5, 4).deco(0, 64, 8, GRASS, FLOWER, BUSH).thing("lamp", 26, 4).thing("pine", 44, 4);
        p.box(24, 4, 2, 9, GROUND).box(26, 4, 2, 5, GROUND);
        p.enter(0, 18, 7);
        p.area("Copper mine", "cave", 178, 30, 2).box(0, 0, 178, 3, GROUND).box(0, 24, 178, 6, GROUND).box(0, 3, 1, 21, GROUND).box(177, 3, 1, 21, GROUND);
        p.pipe("a", "", 5, 24, "down", 4, "copper").box(0, 3, 14, 4, GROUND).row(9, 10, "bpb").in(10, 10, "heart").foes("stump", 3, 18, 21).foes("roly", 3, 25);
        p.box(28, 3, 2, 3, HARD).box(32, 3, 2, 5, HARD).pipe("e1", "", 31, 5, "up", 2, "copper").thing("eel", 31, 5);
        // crushed walls and a fizzler
        p.box(34, 3, 1, 5, HARD).thing("sign", 38.5, 3, "text", "Cracked blocks break when you pound them ({DOWN} in the air) while big, or with something that goes boom.").foes("fizz", 3, 43).refill(37, 8, 3).box(47, 3, 2, 9, CRACKED).box(47, 12, 2, 12, GROUND).row(41, 6, "bpb").in(42, 6, "bomb");
        p.box(37, 8, 5, 1, CRACKED).row(37, 11, "ccccc").medal(1, 39.5, 9.2);
        // donuts over a hole
        p.box(56, 0, 14, 3, AIR).row(57, 5, "ddd").row(62, 7, "dd").row(66, 5, "ddd").row(57, 8, "ccc").foes("bat", 23, 60, 66);
        p.thing("check", 73.5, 3);
        // switch
        p.box(80, 3, 1, 6, RED).box(80, 9, 1, 15, GROUND).row(76, 6, "s").box(84, 0, 10, 3, AIR).row(84, 2, "uuuuuuuuuu").thing("sign", 74.9, 3, "text", "Red or blue: hit the switch.").row(86, 6, "ccccc").foes("roly", 3, 96);
        // lift
        p.box(102, 3, 3, 9, GROUND).thing("platform", 99.5, 3.3, "w", 3, "points", "0,0;0,9", "speed", ".05").box(105, 3, 14, 9, GROUND).foes("spiker", 12, 110, 114).row(108, 15, "bbpbb").in(110, 15, "drill").thing("eel", 0, 0);
        p.a.things.removeIf(s -> s.type.equals("eel") && s.x == 0);
        p.box(119, 0, 8, 3, AIR).thing("platform", 123, 11, "w", 3, "points", "0,0;0,-6;0,4;0,0", "speed", ".04").medal(2, 123, 18);
        p.box(127, 3, 12, 6, GROUND).pipe("e2", "", 132, 11, "up", 2, "copper").thing("eel", 132, 11).foes("fizz", 9, 136);
        p.box(139, 3, 14, 1, GROUND).foes("stump", 4, 143, 146, 149).row(143, 8, "bbbbb").medal(3, 145.5, 9.2);
        // the way out, and a locked one below
        p.box(153, 3, 24, 3, GROUND).pipe("out", "0:x", 168, 8, "up", 2, "copper").thing("key", 152.5, 14).row(150, 12, "===").row(147, 10, "ooo").thing("door", 158.5, 6, "id", "d", "to", "2:d", "lock", 1).thing("sign", 156, 6, "text", "This door wants a key.").deco(1, 176, 2, CRYSTAL, CABLE, CRYSTAL);
        p.layer(1).box(0, 0, 178, 5, GROUND).box(0, 22, 178, 8, GROUND); for (int x = 12; x < 170; x += 17) { p.box(x, 5, 3, 3 + x % 5, GROUND).thing("bigcrystal", x + 9, 5); if (x % 2 == 0) p.thing("gear", x + 5, 10); }
        p.layer(0).to(13, 7).to(27, 3).to(33, 8).to(43, 3).boom(1, 47, 3).boom(1, 48, 3).to(52, 3).to(58, 6).to(63, 8).to(71, 3).to(76.5, 3).to(82, 3).to(95, 3).to(99.5, 4).to(103.5, 12).to(117, 12).to(128, 9).to(133, 11).to(141, 4).to(155, 6).enter(1, 168, 8).to(0, 0, 52.5, 5);
        p.area("Behind the door", "cave", 40, 18, 1).box(0, 0, 40, 4, GROUND).box(0, 14, 40, 4, GROUND).box(0, 4, 1, 10, GROUND).box(39, 4, 1, 10, GROUND).thing("door", 4.5, 4, "id", "d", "to", "1:d").row(10, 5, "cccccccccc").row(10, 7, "cccccccccc").thing("npc", 22.5, 4, "who", "gizmo", "text", "You found my shortcut! Touch the red beacon. It opens another road on the map.").thing("goal", 30.5, 4, "exit", "secret").deco(1, 38, 6, CRYSTAL);
        return p;
    }

    static Pen hills() {
        Pen p = new Pen("hills", "Rolling Start", 400).area("Hills", "meadow", 300, 32, 2);
        p.ground(0, 26, 5).thing("start", 4.5, 5).thing("sign", 9.5, 5, "text", "Crouch, tap {SPIN} a few times, then let go of {DOWN}.").thing("sign", 14.5, 5, "text", "Roll downhill to get fast. Let go of everything uphill and you lose it again.");
        p.ground(26, 70, 3).thing("hill", 26, 5, "points", "0,0;8,5;17,1;27,8;38,0;44,-2").arc(30, 11, 7, 1).arc(48, 16, 9, 1).foes("stump", 7, 40, 43).ground(70, 104, 3);
        p.row(72, 3, ">>").thing("loop", 84, 3, "size", 4).row(82, 8, "ccccc").foes("roly", 3, 94).foes("stump", 3, 97, 99);
        p.up(104, 3, 5).ground(109, 113, 8).medal(1, 118, 14).hint(1, 0, 0, 96, 3, 9).hint(1, 0, 0, 111, 8).arc(114, 13, 9, 3);
        p.ground(124, 150, 4).row(130, 7, "bpppb").in(131, 7, "wing").in(132, 7, "coin").in(133, 7, "coin").thing("check", 137.5, 4).thing("sign", 142.5, 4, "text", "Land on a rail and you grind along it. {JUMP} gets you off.").box(147, 4, 3, 4, HARD);
        p.thing("rail", 151, 8, "points", "0,0;8,-3;16,-3;24,2;30,1").row(158, 6, "cccccccc").medal(2, 167, 12.5).ground(183, 200, 6).foes("stump", 6, 190).thing("spring", 197.5, 6, "power", ".6").row(194, 17, "ooooo").medal(3, 196.5, 18);
        p.ground(200, 262, 3).thing("hill", 200, 6, "points", "0,0;9,6;18,-1;26,5;33,-1;41,7;55,-3").arc(207, 14, 6, 1).arc(224, 13, 6, 1).foes("roly", 9, 225, 240).foes("spiker", 3.4, 234);
        p.ground(255, 300, 3).row(258, 3, ">>").thing("loop", 268, 3, "size", 3.5).thing("goal", 288.5, 3).deco(0, 300, 12, GRASS, FLOWER, FLOWER, BUSH);
        p.layer(1).thing("hill", 0, 6, "points", "0,0;20,7;42,1;66,9;90,3;120,10;150,2;180,8;215,2;240,9;270,3;299,6");
        for (int x = 10; x < 290; x += 23) p.thing(x % 2 == 0 ? "tree" : "pine", x, 6);
        p.layer(0).to(24, 5).to(43, 9).to(66, 4).to(78, 3).to(95, 3).to(110, 8).to(126, 4).to(148, 8).to(160, 5).to(184, 6).to(199, 6).to(218, 6).to(241, 12).to(256, 3).to(275, 3).to(288.5, 4);
        return p;
    }

    static Pen scenes() {
        Pen p = new Pen("scenes", "Behind the Scenes", 420).area("Backstage", "desert", 170, 28, 3);
        p.ground(0, 28, 4).thing("start", 4.5, 4).thing("sign", 9.5, 4, "text", "See that ground back there? It's as real as this.").foes("stump", 4, 16).box(27, 4, 2, 12, HARD).thing("hop", 23, 4, "to", 1).thing("arrow", 21, 7, "dir", "up");
        p.layer(1).ground(14, 60, 6).row(28, 9, "bpb").in(29, 9, "heart").foes("spiker", 6, 34).foes("stump", 6, 40, 43).row(36, 10, "ccccc").box(56, 6, 3, 10, HARD).thing("hop", 52, 6, "to", 0).foes("bat", 15, 47);
        p.box(18, 6, 1, 3, CRACKED).row(15, 7, "cc").medal(1, 16, 9);
        p.layer(0).ground(44, 76, 4).foes("tosser", 4, 66).row(56, 7, "bpb").in(57, 7, "ice").box(70, 4, 2, 3, HARD).box(76, 0, 1, 1, AIR);
        // both at once: hop to the far one, come back with the key
        p.box(90, 4, 1, 4, LOCK).box(90, 8, 1, 20, HARD).ground(76, 104, 4).thing("sign", 78.5, 4, "text", "Locked. Somebody left the key two layers back.").thing("hop", 83, 4, "to", 2).foes("roly", 4, 87);
        p.layer(2).ground(70, 108, 9).foes("spiker", 9, 90).foes("peeker", 11, 97).row(88, 12, "ooo").thing("key", 101.5, 9.3).row(99, 14, "ccccc").medal(2, 73, 10).thing("hop", 104.5, 9, "to", 1);
        p.layer(1).ground(96, 112, 6).foes("stump", 6, 101).thing("hop", 98, 6, "to", 0, "land", "-14,-2").row(108, 10, "ooo").row(111, 13, "ooo").medal(3, 112.5, 15).hint(3, 0, 1, 109.5, 11).hint(3, 0, 1, 112, 14);
        p.layer(0).thing("check", 96.5, 4).ground(104, 110, 4);
        // moving between layers over a pit
        p.thing("platform", 112, 4, "w", 3, "points", "0,0;8,0", "speed", ".05").ground(123, 128, 4).thing("hop", 125.5, 4, "to", 1);
        p.layer(1).ground(120, 126, 7).row(128, 8, "=====").row(135, 10, "=====").foes("bat", 17, 134).ground(142, 150, 8).thing("hop", 147, 8, "to", 0);
        p.layer(0).ground(142, 170, 4).foes("stump", 4, 151).thing("goal", 162.5, 4).deco(0, 170, 5, GRASS, GRASS, BUSH);
        p.layer(2).ground(0, 60, 7).ground(118, 170, 8).deco(0, 170, 9, BUSH, GRASS); for (int x = 8; x < 60; x += 13) p.thing("rock", x, 7); for (int x = 124; x < 168; x += 11) p.thing(x % 2 == 0 ? "tv" : "rock", x, 8);
        p.to(0, 0, 23, 4).to(0, 1, 30, 6).to(0, 1, 52, 6).to(0, 0, 60, 4).to(0, 0, 71, 7).to(0, 0, 73, 4).to(0, 0, 83, 4).key(0, 2, 101.5, 9).to(0, 2, 104.5, 9).to(0, 1, 100, 6).to(0, 1, 98, 6).to(0, 0, 88, 4).to(0, 0, 96, 4).to(0, 0, 108, 4).to(0, 0, 125.5, 4).to(0, 1, 129, 9).to(0, 1, 137, 11).to(0, 1, 147, 8).to(0, 0, 162.5, 5);
        return p;
    }

    static Pen fuse() {
        Pen p = new Pen("fuse", "Fuse Fortress", 420).area("Fortress", "castle", 150, 26, 2);
        p.box(0, 0, 150, 4, GROUND).box(0, 18, 150, 8, GROUND).box(0, 4, 1, 14, GROUND).thing("start", 4.5, 4).thing("wheel", 14.5, 7, "arms", 1, "size", 4, "speed", 2).put(14, 7, HARD).row(20, 7, "bpb").in(21, 7, "heart");
        lava(p, 26, 34).row(28, 5, "hh").row(31, 6, "hh").foes("pounder", 11, 40.5, 46.5).box(39, 4, 9, 1, GROUND);
        lava(p, 52, 68).thing("platform", 54.5, 4.4, "w", 3, "points", "0,0;11,0", "speed", ".05").thing("wheel", 60.5, 9, "arms", 2, "size", 3, "speed", 1.6).put(60, 9, HARD).row(57, 7, "c.c.c.c");
        p.thing("check", 72.5, 4).thing("saw", 78, 4, "points", "0,0;8,0", "speed", ".07").row(77, 8, "=========").row(80, 9, "ccc").medal(1, 82, 14).row(80, 12, "ooo");
        p.box(90, 4, 3, 2, GROUND).box(93, 4, 3, 4, GROUND).box(96, 4, 8, 6, GROUND).foes("tosser", 10, 101).foes("bat", 17, 97).box(104, 4, 4, 1, GROUND);
        p.row(108, 7, "h").box(108, 8, 1, 10, GROUND).box(108, 4, 1, 3, CRACKED).thing("fizz", 106.5, 5).refill(104, 3, 5).medal(2, 110.5, 5).hint(2, 0, 0, 104.6, 5, 9).hint(2, 0, 0, 108, 5, 2).box(112, 4, 1, 14, GROUND).box(108, 4, 4, 1, AIR).box(108, 4, 4, 1, GROUND);
        p.row(104, 9, "ooo").box(108, 11, 4, 3, AIR).box(112, 11, 1, 3, AIR).box(109, 10, 3, 1, GROUND);
        lava(p, 113, 125).row(114, 9, "ddd").row(119, 8, "ddd").thing("wheel", 122.5, 12, "arms", 1, "size", 3, "speed", -2).put(122, 12, HARD).medal(3, 117.5, 15);
        p.box(126, 4, 24, 3, GROUND).row(129, 10, "bpb").in(130, 10, "fire").thing("door", 141.5, 7, "id", "b", "to", "1:b").thing("torch", 0, 0).thing("sign", 137.5, 7, "text", "DANGER: HIGH VOLTAGE. (He's proud of that sign.)");
        p.a.things.removeIf(s -> s.type.equals("torch")); for (int x = 6; x < 146; x += 12) p.put(x, 9, a(p, x, 9) ? TORCH : AIR.of(p.a.get(0, x, 9)));
        p.layer(1).box(0, 0, 150, 7, GROUND).box(0, 16, 150, 10, GROUND); for (int x = 5; x < 150; x += 14) { p.box(x, 7, 2, 9, HARD); p.thing("gear", x + 8, 9); }
        p.layer(0).to(19, 4).to(29, 6).to(32, 7).to(37, 4).to(50, 4).to(54.5, 5).to(70, 4).to(84, 9).to(89, 4).to(94.5, 8).to(103, 10).to(106, 10).to(111, 11).to(115, 10).to(120, 9).to(128, 7).enter(0, 141.5, 7);
        p.area("The fuse box", "castle", 30, 18, 1).box(0, 0, 30, 4, GROUND).box(0, 16, 30, 2, GROUND).box(0, 4, 2, 12, GROUND).box(28, 4, 2, 12, GROUND).thing("door", 4.5, 4, "id", "b").thing("surge", 21, 4).row(10, 8, "===").row(17, 8, "===").put(8, 11, TORCH).put(21, 11, TORCH).to(1, 0, 15, -1);
        return p;
    }
    private static boolean a(Pen p, int x, int y) { return p.a.get(0, x, y) == 0; }
    private static Pen lava(Pen p, int x, int x2) { return p.box(x, 1, x2 - x, 3, AIR).box(x, 1, x2 - x, 2, LAVA); }

    static Pen bonus() {
        Pen p = new Pen("bonus", "Bonus Round", 120).area("Party", "night", 150, 20, 1);
        p.ground(0, 150, 4).thing("start", 4.5, 4).thing("seed", 12, 5, "effect", "stampede").thing("star", 15, 4).foes("spiker", 4, 60, 90);
        for (int x = 18; x < 130; x += 12) { p.row(x, 7, "bpppb").in(x + 1, 7, "coins").in(x + 2, 7, "coin").in(x + 3, 7, "coin"); p.arc(x + 5, 9, 7, 2); }
        p.medal(1, 45, 12).row(44, 10, "oo").medal(2, 81, 13).hint(2, 0, 0, 77, 9).row(80, 11, "oo").row(76, 8, "oo").medal(3, 117, 12).row(116, 10, "oo").thing("goal", 142.5, 4).deco(0, 140, 7, FLOWER, GRASS);
        return p.to(40, 4).to(80, 4).to(120, 4).to(142.5, 5);
    }

    static Pen frost() {
        Pen p = new Pen("frost", "Frosted Wires", 400).area("Ice field", "snow", 190, 28, 2);
        p.ground(0, 22, 5).thing("start", 4.5, 5).row(12, 8, "bpb").in(13, 8, "ice").thing("sign", 9.5, 5, "text", "Ice: you keep sliding. Frozen things can be picked up ({RUN}) or stood on.").foes("roly", 5, 18);
        p.ground(22, 40, 3).box(22, 3, 18, 1, ICE).foes("stump", 4, 28, 31, 34).arc(24, 6, 12, 2).ground(43, 58, 3).box(43, 3, 15, 1, ICE).foes("spiker", 4, 52);
        p.up(58, 4, 6).ground(64, 72, 10).foes("tosser", 10, 69).down(72, 10, 7).ground(79, 88, 3).foes("stump", 3, 80, 82, 84).row(85, 7, "ccc").medal(1, 68, 16).row(66, 14, "ooo");
        p.thing("platform", 89.5, 3, "w", 2, "move", "fall").thing("platform", 93, 4, "w", 2, "move", "fall").thing("platform", 96.5, 5, "w", 2, "move", "fall").foes("bat", 13, 94);
        p.ground(99, 120, 5).thing("check", 101.5, 5).box(106, 5, 2, 2, ICE).box(108, 5, 2, 4, ICE).box(110, 5, 6, 6, ICE).row(111, 14, "bpb").in(112, 14, "heart").foes("spiker", 11, 114).thing("blaster", 118.5, 5, "face", "left").medal(2, 119.4, 10);
        p.ground(123, 130, 5).thing("wheel", 126.5, 9, "arms", 1, "size", 3).put(126, 9, HARD).ground(130, 136, 5).box(132, 5, 1, 9, HARD).box(136, 5, 1, 10, HARD).row(133, 5, "...").thing("sign", 129, 5, "text", "Two walls? Jump at one, then {JUMP} again, and again.").row(133, 11, "ccc").medal(3, 134.5, 14);
        p.a.set(0, 132, 5, AIR); p.a.set(0, 132, 6, AIR); p.a.set(0, 132, 7, AIR); p.ground(137, 150, 9).foes("stump", 9, 142, 146);
        p.gdown(150, 9, 4).ground(158, 190, 5).box(158, 4, 12, 1, ICE).foes("spiker", 5, 164).foes("fizz", 5, 168).thing("goal", 179.5, 5).deco(0, 190, 6, GRASS, BUSH, FENCE);
        p.layer(1).thing("hill", 0, 7, "points", "0,0;25,6;50,1;80,7;110,2;140,8;189,2"); for (int x = 8; x < 186; x += 12) p.thing("pine", x, 7);
        p.layer(0).to(20, 5).to(38, 4).to(56, 4).to(65, 10).to(80, 3).to(87, 3).to(96.5, 5.5).to(100, 5).to(112, 11).to(117, 5).to(124, 5).to(134.5, 5).to(134.5, 8).to(134.5, 11).to(134.5, 13).to(136.5, 15).to(138, 9).to(149, 9).to(160, 5).to(179.5, 6);
        return p;
    }

    static Pen deep() {
        Pen p = new Pen("deep", "The Deep End", 420).area("Pool", "deep", 160, 30, 2);
        p.box(0, 0, 160, 3, GROUND).ground(0, 14, 20).thing("start", 4.5, 20).thing("sign", 9.5, 20, "text", "{JUMP} swims up. {SPIN} darts forward, right through fish.");
        p.box(14, 3, 136, 15, WATER).ground(150, 160, 20).box(0, 26, 160, 4, AIR);
        p.box(22, 3, 4, 8, GROUND).box(30, 11, 4, 7, GROUND).box(40, 3, 5, 6, GROUND).foes("nibbler", 8, 36, 50).foes("nibbler", 13, 27, 47).arc(16, 12, 7, 3).row(41, 10, "ccc");
        p.box(54, 9, 14, 2, GROUND).box(54, 3, 2, 6, GROUND).row(57, 4, "cccccccc").medal(1, 60, 5.5).hint(1, 0, 0, 75, 5, 9).hint(1, 0, 0, 69, 6).foes("nibbler", 6, 64).box(67, 14, 3, 4, GROUND).row(58, 13, "bpb").in(59, 13, "heart");
        p.thing("check", 74.5, 3).box(80, 3, 3, 10, GROUND).box(80, 16, 3, 2, GROUND).foes("nibbler", 14, 86, 92).thing("saw", 88, 8, "points", "0,0;0,6", "speed", ".05").box(94, 6, 3, 12, GROUND);
        p.thing("zone", 100, 3, "kind", "wind", "w", 5, "h", 15, "push", ".0").row(101, 6, "c").row(101, 9, "c").row(101, 12, "c").box(106, 3, 3, 11, GROUND).foes("nibbler", 5, 115, 124).foes("nibbler", 11, 119);
        p.a.things.removeIf(s -> s.type.equals("zone"));
        p.box(112, 7, 10, 1, BRICK).row(112, 8, "xxxxxxxxxx").medal(2, 117, 4).hint(2, 0, 0, 110.5, 5).box(130, 3, 4, 12, GROUND).medal(3, 136.5, 4).foes("nibbler", 8, 141).pipe("a", "1:a", 151, 21, "up", 2, "blue").box(146, 3, 4, 17, GROUND).box(142, 18, 4, 1, PLANK);
        p.box(30, 11, 4, 19, HARD).box(80, 16, 3, 14, HARD).box(94, 6, 3, 24, HARD).box(116, 16, 4, 14, HARD).box(130, 17, 4, 13, HARD); p.layer(1).box(0, 0, 160, 6, GROUND); for (int x = 6; x < 156; x += 15) { p.box(x, 6, 3, 2 + x % 7, GROUND); p.thing("bigcrystal", x + 8, 6); }
        p.layer(0).to(16, 16).to(28, 13).to(32, 9.5).to(36, 9).to(47, 11).to(62, 13).to(75, 9).to(82, 14.5).to(95, 4.5).to(108, 15).to(120, 13).to(132, 15.6).to(143, 16).to(144, 19).to(148, 20).enter(0, 151, 21);
        p.area("Beach", "desert", 40, 20, 1).ground(0, 40, 4).pipe("a", "", 5, 6, "up", 2, "blue").thing("tree", 14, 4).thing("goal", 28.5, 4).deco(8, 40, 3, GRASS, BUSH).to(28.5, 5);
        return p;
    }

    static Pen odd() {
        Pen p = new Pen("odd", "The Odd Hour", 450).area("Garden", "night", 120, 30, 2);
        p.ground(0, 34, 4).thing("start", 4.5, 4).foes("peeker", 6, 17).thing("sign", 10.5, 4, "text", "They only move while you aren't looking.").row(24, 7, "bpb").in(25, 7, "mimic").foes("stump", 4, 28);
        p.thing("seed", 32, 5, "effect", "moon").ground(37, 40, 4).ground(48, 51, 8).ground(60, 63, 13).row(43, 9, "ccc").row(54, 13, "ccc").row(68, 18, "ccc").ground(72, 78, 10).medal(1, 61.5, 21).hint(1, 0, 0, 30, 4, 9).hint(1, 0, 0, 38, 4).hint(1, 0, 0, 49, 8).hint(1, 0, 0, 61, 13).ground(86, 120, 4).foes("peeker", 8, 92).thing("lamp", 96, 4).thing("door", 106.5, 4, "id", "a", "to", "1:a").thing("check", 100.5, 4);
        p.row(43, 2, "....").row(41, 6, "oo").row(45, 7, "oo").row(52, 10, "oo").row(56, 12, "oo").row(65, 12, "oo").row(68, 11, "oo").row(80, 8, "oo").deco(0, 120, 3, GRASS, FLOWER, BUSH);
        p.layer(1).thing("hill", 0, 6, "points", "0,0;30,8;60,2;95,9;119,3"); for (int x = 6; x < 118; x += 14) p.thing("pine", x, 6);
        p.layer(0).to(20, 4).to(32, 4).to(38, 4).to(49, 8).to(61, 13).to(74, 10).to(88, 4).enter(0, 106.5, 4);
        p.area("House", "castle", 70, 34, 1).box(0, 0, 70, 3, GROUND).box(0, 31, 70, 3, GROUND).box(0, 3, 1, 28, GROUND).box(69, 3, 1, 28, GROUND).box(1, 12, 68, 2, WOOD).box(1, 21, 68, 2, WOOD);
        p.thing("door", 4.5, 3, "id", "a", "to", "0:a").foes("peeker", 6, 20).thing("door", 24.5, 3, "id", "b", "to", "c").thing("door", 40.5, 3, "id", "e", "to", "f").box(32, 3, 1, 9, HARD).thing("sign", 14.5, 3, "text", "The house has more doors than sense.").row(8, 6, "ccccc").put(12, 8, TORCH).put(28, 8, TORCH).put(48, 8, TORCH);
        p.thing("door", 6.5, 14, "id", "c", "to", "b").foes("spiker", 14, 18).foes("peeker", 16, 28).row(14, 17, "bpb").in(15, 17, "heart").thing("door", 34.5, 14, "id", "f", "to", "e").box(38, 14, 1, 7, HARD).medal(2, 44, 15).thing("door", 62.5, 14, "id", "g", "to", "h").foes("tosser", 14, 54).thing("door", 41, 14, "id", "k", "to", "m");
        p.thing("door", 60.5, 3, "id", "m", "to", "k").thing("saw", 46, 3, "points", "0,0;8,0").foes("roly", 3, 56);
        p.thing("door", 64.5, 23, "id", "h", "to", "g").foes("peeker", 25, 50, 36).foes("bat", 30, 44).box(40, 23, 2, 3, WOOD).row(28, 26, "ooo").medal(3, 29.5, 28).hint(3, 1, 0, 37, 23, 9).thing("door", 6.5, 23, "id", "z", "to", "2:z").foes("spiker", 23, 22);
        p.enter(1, 24.5, 3).enter(1, 34.5, 14).to(1, 0, 40.5, 3).to(1, 0, 52, 3).enter(1, 60.5, 3).to(1, 0, 41, 14).enter(1, 62.5, 14).to(1, 0, 42, 25).enter(1, 6.5, 23);
        p.area("Roof", "night", 44, 22, 1).ground(0, 44, 5).thing("door", 4.5, 5, "id", "z").thing("goal", 32.5, 5).deco(6, 44, 2, FENCE, GRASS).to(32.5, 6);
        return p;
    }

    static Pen cloud() {
        Pen p = new Pen("cloud", "Cloud Save", 420).area("Sky", "sky", 230, 34, 2);
        p.box(0, 0, 16, 8, GROUND).thing("start", 4.5, 8).row(9, 11, "bpb").in(10, 11, "wing").thing("sign", 13.5, 8, "text", "Wing pack: tap {JUMP} in the air to flap, hold it to glide.");
        p.row(19, 8, "oooo").row(26, 10, "ooo").row(32, 9, "nn").row(37, 14, "oooo").thing("stump", 39, 15, "wings", 1).arc(22, 13, 9, 2).medal(1, 38.5, 21).row(37, 19, "ooo");
        p.thing("platform", 45, 12, "w", 3, "points", "0,0;6,0", "speed", ".04").thing("platform", 57, 12, "w", 3, "points", "0,0;0,5;0,-3;0,0", "speed", ".05").foes("bat", 22, 52, 59);
        p.box(63, 9, 14, 3, GROUND).foes("roly", 12, 68).foes("spiker", 12, 73).thing("check", 65.5, 12).thing("cannon", 78.5, 12, "aim", 40, "power", ".5", "turn", 0).box(77, 9, 3, 3, GROUND);
        p.box(92, 9, 10, 3, GROUND).arc(82, 17, 9, 2).foes("stump", 12, 96, 99).thing("rail", 103, 12, "points", "0,0;8,-2;18,-2;26,3").row(110, 11, "cccccccc").medal(2, 120, 16);
        p.box(131, 13, 8, 3, GROUND).thing("spring", 137.5, 16, "power", ".62").row(140, 27, "oooooooo").row(141, 28, "cccccc").medal(3, 147, 32).row(150, 23, "ooo").row(156, 20, "ooo");
        p.thing("platform", 163, 17, "w", 3, "move", "fall").thing("platform", 168, 17, "w", 3, "move", "fall").thing("platform", 173, 18, "w", 3, "move", "fall").foes("bat", 26, 170);
        p.box(178, 12, 12, 3, GROUND).foes("tosser", 15, 187).row(181, 18, "bpb").in(182, 18, "wing").row(192, 16, "ddd").row(197, 17, "ddd").thing("platform", 203, 16, "w", 4, "move", "ride", "points", "0,0;10,3", "speed", ".06");
        p.box(217, 13, 13, 3, GROUND).thing("goal", 224.5, 16).deco(0, 16, 3, FLOWER, GRASS);
        p.layer(1); for (int x = 6; x < 226; x += 16) p.row(x, 6 + x * 7 % 17, "oooooo");
        p.layer(0).to(14, 8).to(21, 9).to(27, 11).to(38, 15).to(47, 12.5).to(57, 12.5).to(65, 12).to(78.5, 12).to(94, 12).to(104, 12).to(132, 16).to(137.5, 17).to(143, 28).to(151, 24).to(157, 21).to(163, 17.5).to(173, 18.5).to(180, 15).to(193, 17).to(198, 18).to(204, 16.5).to(218, 16).to(224.5, 17);
        return p;
    }

    static Pen outlet() {
        Pen p = new Pen("outlet", "The Big Outlet", 500).area("Way up", "castle", 120, 28, 2);
        p.box(0, 0, 120, 4, GROUND).box(0, 22, 120, 6, GROUND).box(0, 4, 1, 18, GROUND).thing("start", 4.5, 4).row(9, 7, "bpb").in(10, 7, "heart").box(16, 4, 1, 5, BLUE).row(12, 7, "s").thing("wheel", 22.5, 8, "arms", 2, "size", 4, "speed", 1.5).put(22, 8, HARD);
        lava(p, 28, 46).row(29, 5, "RRRR").row(35, 6, "LLLL").row(41, 5, "RRRR").thing("blaster", 47.5, 6, "face", "left", "every", 130).box(47, 4, 2, 2, HARD).foes("bat", 21, 38);
        p.thing("check", 52.5, 4).box(58, 4, 2, 7, HARD).thing("hop", 55, 4, "to", 1).layer(1).box(0, 0, 120, 7, GROUND).box(0, 20, 120, 8, GROUND).foes("pounder", 13, 62.5, 69.5).foes("spiker", 7, 66).medal(1, 48, 8).box(76, 7, 2, 13, HARD).thing("hop", 73, 7, "to", 0); for (int x = 82; x < 118; x += 12) p.thing("gear", x, 9);
        p.layer(0).box(64, 4, 14, 1, GROUND).foes("fizz", 5, 78).refill(66, 12, 5).box(80, 4, 2, 6, CRACKED).box(80, 10, 2, 12, GROUND).medal(2, 62, 5).hint(2, 0, 0, 67, 5, 9).row(85, 8, "bppb").in(86, 8, "fire").in(87, 8, "heart").thing("saw", 90, 4, "points", "0,0;9,0", "speed", ".08").row(91, 8, "====").medal(3, 92.5, 14).row(91, 12, "oo").row(96, 10, "oo");
        p.thing("door", 110.5, 4, "id", "b", "to", "1:b").thing("sign", 105.5, 4, "text", "Last door. He heard you coming.");
        for (int x = 7; x < 116; x += 13) if (a(p, x, 10)) p.put(x, 10, TORCH);
        p.to(12.5, 4).to(18, 4).to(27, 4).to(31, 6).to(37, 7).to(43, 6).to(51, 4).to(55, 4).to(0, 1, 60, 7).to(0, 1, 73, 7).to(0, 0, 77, 5).boom(0, 80, 4).boom(0, 81, 4).to(0, 0, 84, 4).to(0, 0, 102, 4).enter(0, 110.5, 4);
        p.area("Outlet", "castle", 34, 22, 2).box(0, 0, 34, 4, GROUND).box(0, 20, 34, 2, GROUND).box(0, 4, 2, 16, GROUND).box(32, 4, 2, 16, GROUND).thing("door", 4.5, 4, "id", "b").thing("unplug", 23, 4).row(7, 8, "===").row(24, 8, "===").put(6, 13, TORCH).put(27, 13, TORCH);
        p.thing("zone", 2, 4, "kind", "talk", "w", 10, "h", 10, "text", "unplug: You again! Do you know how LONG it took me to pull all those cords?|unplug: No more games. For anybody. Ever.|dot: You could've just asked for a turn...|unplug: ...|unplug: TOO LATE!");
        p.layer(1).box(0, 0, 34, 8, GROUND).thing("gear", 9, 10).thing("gear", 25, 11).thing("tv", 17, 8).layer(0).to(1, 0, 17, -1);
        return p;
    }

    static Adventure all() {
        Adventure a = new Adventure();
        a.id = "unplugged"; a.name = "Unplugged"; a.author = "Padventure";
        LEVELS.clear();
        for (Pen p : List.of(press(), copper(), hills(), scenes(), fuse(), bonus(), frost(), deep(), odd(), cloud(), outlet(), Lands.treetop(), Lands.quarry(), Lands.dunes(), Lands.tomb(), Lands.dustfort(), Lands.reef(), Lands.docks(), Lands.wreck(), Lands.drain(), Lands.avalanche(), Lands.icicles(), Lands.lifts(), Lands.icefort(), Lands.crystal(), Lands.carts(), Lands.boom(), Lands.dark(), Lands.gearfort(), Lands.lanterns(), Lands.clock(), Lands.mirror(), Lands.manor(), Lands.updraft(), Lands.storm(), Lands.cannons(), Lands.windfort(), Lands.melt(), Lands.circuit(), Lands.memory(), Lands.gauntlet(), Lands.attic1(), Lands.attic2(), Lands.attic3())) { LEVELS.add(p); a.levels.put(p.level.id, p.level); }
        for (Pen p : Lands.trials()) { LEVELS.add(p); a.levels.put(p.level.id, p.level); }
        a.intro = "intro"; a.ending = "ending";
        a.scenes.put("intro", List.of("@meadow", "dot: Psst! You, holding the controller! Finally somebody picked up.", "dot: I'm Dot. I used to be the light that says this machine is on.", "unplug: HA HA! Not any more!", "unplug: I am LORD UNPLUG! All day long I sit behind the shelf in the dust. Everybody plays, and nobody EVER asks the plug!", "unplug: So I'm pulling out every cord on these islands. Good night!", "dot: ...He took the power with him. Half the islands are frozen on the pause screen already.", "dot: You've got buttons. I've got no hands. Shall we?"));
        a.scenes.put("copper", List.of("@cave", "gizmo: Mind your head! And your feet. The floor comes and goes since the power went.", "gizmo: Name's Gizmo. I keep the pipes running. If you find a key down there, it's for my shortcut."));
        a.scenes.put("fuse", List.of("@castle", "dot: That's the fuse box. If we get it back, this whole island lights up again.", "surge: Bzzt. Nobody gets in. Orders from upstairs. Bzzt.", "dot: He always runs straight at people. I wonder what he does about walls."));
        a.scenes.put("fused", List.of("@meadow", "surge: Bzz... ow. Fine. Take the fuse.", "surge: Honestly, he never even says thank you.", "dot: The meadow's back on! Next stop, the Static Peaks. Bring a scarf."));
        a.scenes.put("frost", List.of("@snow", "volta: Oh good, a visitor who isn't frozen to the spot. I'm Volta.", "volta: The cords up here are iced over. You'll slide. Everybody slides. Try to look like you meant to."));
        a.scenes.put("odd", List.of("@night", "dot: The clock in this garden stopped at an odd hour. Things grow here that shouldn't.", "dot: If you see a seed glowing in every colour... well, I can't tell you what to do. But touch it."));
        a.scenes.put("outlet", List.of("@castle", "dot: There it is. The Big Outlet. Everything on these islands is plugged in there. Was.", "volta: When he slams down, his prongs get stuck. That's when you jump on him.", "gizmo: How do you know that?", "volta: How do you think the hole in my roof got there?"));
        a.scenes.put("ending", List.of("@meadow", "unplug: Ow. OW. All right! I'm plugged in, I'm plugged in!", "unplug: ...Huh. It's warm in here.", "dot: You were the one keeping everything on. The whole time. Nobody told you?", "unplug: NOBODY TOLD ME!", "dot: Well. Thank you.", "unplug: ...You're welcome. Is there a second controller?", "@night", "dot: The islands are back on. All of them. Even the pause screen's moving again.", "dot: And there's an editor in the main menu, if you'd like some islands of your own."));

        World m = new World(34, 20); m.name = "Button Meadow"; m.theme = "meadow";
        land(m, 5, "..**", 17, 10, 14, 8);
        for (int x = 25; x < 31; x++) for (int y = 11; y < 16; y++) m.land[y * m.w + x] = '#'; for (int x = 26; x < 30; x++) for (int y = 11; y < 14; y++) m.land[y * m.w + x] = '.';
        place(m, "start", "dot", "", 5, 6, "", "", ""); place(m, "n1", "level", "press", 9, 6, "", "", ""); place(m, "n2", "level", "copper", 14, 6, "copper", "", ""); place(m, "n3", "level", "hills", 14, 11, "", "", "");
        place(m, "hut", "hut", "", 9, 11, "", "", "Prize hut"); place(m, "n4", "level", "scenes", 20, 11, "", "", ""); place(m, "fort", "fort", "fuse", 27, 12, "fuse", "fused", "");
        place(m, "bonus", "level", "bonus", 20, 4, "", "", ""); place(m, "warp", "pipe", "", 26, 4, "", "", "To Static Peaks"); m.node("warp").to = "1:warp"; m.node("bonus").medals = 0; place(m, "out", "pipe", "", 27, 8, "", "", "To Static Peaks"); m.node("out").to = "1:start";
        path(m, "start", "n1", "free"); path(m, "n1", "n2", "normal"); path(m, "n2", "n3", "normal"); path(m, "n2", "bonus", "secret"); path(m, "bonus", "warp", "normal"); path(m, "n3", "hut", "normal"); path(m, "n3", "n4", "normal"); path(m, "n4", "fort", "normal"); path(m, "fort", "out", "normal");
        a.worlds.add(m);
        World s = new World(34, 20); s.name = "Static Peaks"; s.theme = "snow";
        land(s, 9, "oo*^", 17, 10, 14, 8);
        for (int x = 13; x < 18; x++) for (int y = 9; y < 14; y++) s.land[y * s.w + x] = '~'; 
        place(s, "start", "pipe", "", 5, 5, "", "", "To Button Meadow"); s.node("start").to = "0:out"; place(s, "n1", "level", "frost", 10, 5, "frost", "", ""); place(s, "n2", "level", "deep", 10, 11, "", "", ""); place(s, "n3", "level", "odd", 20, 14, "odd", "", ""); place(s, "n4", "level", "cloud", 24, 9, "", "", ""); place(s, "fort", "fort", "outlet", 24, 4, "outlet", "ending", "");
        place(s, "hut", "hut", "", 28, 14, "", "", "Prize hut"); s.node("hut").medals = 12; place(s, "warp", "pipe", "", 16, 3, "", "", "To Button Meadow"); s.node("warp").to = "0:warp";
        path(s, "start", "n1", "free"); path(s, "n1", "n2", "normal"); path(s, "n2", "n3", "normal"); path(s, "n3", "n4", "normal"); path(s, "n4", "fort", "normal"); path(s, "n3", "hut", "normal"); path(s, "n1", "warp", "free");
        s.paths.get(1).way.add(new int[]{10, 8});
        for (World.Path q : s.paths) { List<int[]> k = s.points(q); for (int i = 0; i + 1 < k.size(); i++) { int[] c = k.get(i).clone(), d = k.get(i + 1); while (c[0] != d[0] || c[1] != d[1]) { flat(s, c); c[0] += Integer.signum(d[0] - c[0]); c[1] += Integer.signum(d[1] - c[1]); } flat(s, d); } }
        for (World.Path q : m.paths) { List<int[]> k = m.points(q); for (int i = 0; i + 1 < k.size(); i++) { int[] c = k.get(i).clone(), d = k.get(i + 1); while (c[0] != d[0] || c[1] != d[1]) { flat(m, c); c[0] += Integer.signum(d[0] - c[0]); c[1] += Integer.signum(d[1] - c[1]); } flat(m, d); } }
        a.worlds.add(s);
        return a;
    }
    private static void flat(World w, int[] c) { char n = w.theme.equals("snow") ? 'o' : '.'; w.land[c[1] * w.w + c[0]] = w.at(c[0], c[1]) == '~' ? ',' : n; }
    private static void land(World w, int seed, String mix, int cx, int cy, int rx, int ry) {
        java.util.Random r = new java.util.Random(seed);
        for (int y = 0; y < w.h; y++) for (int x = 0; x < w.w; x++) {
            double d = Math.pow((x - cx + .5) / rx, 2) + Math.pow((y - cy + .5) / ry, 2) + Math.sin(x * .9 + seed) * .07 + Math.cos(y * 1.1 + seed) * .07;
            w.land[y * w.w + x] = d > 1.08 ? '~' : d > .92 ? ',' : mix.charAt(r.nextInt(3) == 0 ? r.nextInt(mix.length()) : 0);
        }
    }
    private static void place(World w, String id, String kind, String level, int x, int y, String before, String after, String name) { World.Node n = new World.Node(); n.id = id; n.kind = kind; n.level = level; n.x = x; n.y = y; n.before = before; n.after = after; n.name = name; w.nodes.add(n); }
    private static void path(World w, String a, String b, String by) { World.Path p = new World.Path(); p.a = a; p.b = b; p.by = by; w.paths.add(p); }
}
