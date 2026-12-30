package dev.padventure.tools;

import static dev.padventure.game.Tile.*;

import dev.padventure.game.Badge;

/** The levels of worlds 1 to 8 that came after the first eleven, the badge trials, and the attic. */
final class Lands {
    private static Pen pen(String id, String name, int time) { return new Pen(id, name, time); }

    // ================================================================ 1: Button Meadow
    static Pen treetop() {
        Pen p = pen("treetop", "Up a Tree", 400).area("Tree", "meadow", 150, 42, 2);
        p.ground(0, 34, 4).thing("start", 4.5, 4).sign(8.5, 4, "Climb with {UP}. {JUMP} lets go.").foes("stump", 4, 16, 19).box(26, 4, 4, 14, WOOD).box(25, 4, 1, 14, VINE).row(20, 8, "ccc").row(21, 11, "oo").medal(1, 22, 13);
        p.box(30, 17, 16, 1, GROUND).foes("stump", 18, 37, 41).row(34, 21, "bpb").in(35, 21, "wing").thing("stump", 49, 20, "wings", 1).row(48, 18, "ooo").row(53, 20, "ooo").row(58, 22, "oo").foes("bat", 29, 56);
        p.box(63, 0, 4, 22, WOOD).box(61, 21, 14, 1, GROUND).foes("roly", 22, 70).thing("check", 64.5, 22).thing("spring", 73.5, 22).row(71, 30, "cccc").box(76, 27, 10, 1, GROUND).foes("spiker", 28, 82).row(78, 32, "ooo").medal(2, 79.5, 34);
        p.move(89, 26, 3, "0,0;8,-6", .05).box(101, 0, 4, 18, WOOD).box(99, 17, 12, 1, GROUND).foes("bat", 27, 104).row(103, 21, "bpb").in(104, 21, "heart").arc(112, 14, 7, 1).row(113, 10, "oo").medal(3, 114, 7).row(113, 5, "oo");
        p.ground(117, 150, 4).foes("stump", 4, 122, 125, 128).thing("goal", 140.5, 4).deco(0, 150, 21, GRASS, FLOWER, BUSH).back(7, 11, "tree", "tree", "pine");
        return p.to(24, 4).to(25.5, 10).to(26.5, 18).to(38, 18).to(50, 19).to(59, 23).to(66, 22).to(73.5, 22).to(80, 28).to(89, 27).to(100, 18).to(110, 18).to(119, 4).to(140.5, 5);
    }

    // ================================================================ 2: Dustdrive Desert
    static Pen quarry() {
        Pen p = pen("quarry", "Quicksand Quarry", 400).area("Quarry", "desert", 160, 26, 2);
        p.ground(0, 24, 5).thing("start", 4.5, 5).sign(10.5, 5, "Quicksand: keep tapping {JUMP}.").box(24, 0, 10, 2, GROUND).box(24, 2, 10, 3, SAND).row(27, 8, "ccc").ground(34, 46, 5).foes("stump", 5, 38, 42).row(37, 8, "bpb").in(38, 8, "heart");
        p.box(46, 0, 16, 2, GROUND).box(46, 2, 16, 3, SAND).row(50, 7, "==").row(56, 9, "==").medal(1, 57, 13).foes("bat", 16, 53).ground(62, 72, 5).foes("spiker", 5, 67);
        p.up(72, 5, 4).ground(76, 84, 9).foes("tosser", 9, 81).thing("check", 78.5, 9).ground(84, 100, 3).box(88, 3, 3, 3, CRACKED).medal(2, 86, 3.2).row(90, 11, "===").row(95, 13, "===").thing("blaster", 99.5, 3, "face", "left");
        p.ground(100, 104, 6).box(104, 0, 12, 2, GROUND).box(104, 2, 12, 4, SAND).falls(7, 107, 112).ground(116, 160, 6).foes("roly", 6, 121, 127).box(131, 6, 2, 3, BRICK).row(124, 9, "bpppb").in(125, 9, "fire").foes("stump", 6, 134, 137).row(130, 13, "oo").medal(3, 131, 15).row(127, 11, "o").thing("goal", 149.5, 6);
        p.deco(0, 160, 22, GRASS, FENCE).back(7, 13, "rock", "tv", "rock");
        return p.to(22, 5).to(36, 5).to(47, 5).to(57, 10).to(64, 5).to(78, 9).to(83, 9).to(91, 12).to(96, 14).to(102, 6).to(112, 8).to(118, 6).to(130, 6).to(149.5, 7);
    }
    static Pen dunes() {
        Pen p = pen("dunes", "Dune Rush", 360).area("Dunes", "desert", 250, 34, 2);
        p.ground(0, 20, 6).thing("start", 4.5, 6).row(12, 9, "bpb").in(13, 9, "star").ground(20, 100, 3).thing("hill", 20, 6, "points", "0,0;8,6;18,0;30,9;42,-1;52,5;64,2;80,-3").foes("stump", 13, 27, 48, 50).foes("spiker", 7, 60, 72).arc(26, 15, 6, 1).arc(46, 18, 8, 1);
        p.row(102, 3, ">>").ground(100, 120, 3).up(112, 3, 6).ground(118, 120, 9).medal(1, 126, 12.5).arc(121, 13, 9, 3).thing("rail", 124, 7, "points", "0,0;8,-2;20,-2;30,4").row(132, 7, "cccccccc").thing("bat", 140, 14);
        p.ground(156, 172, 8).thing("check", 158.5, 8).foes("roly", 8, 166).row(163, 11, "bpb").in(164, 11, "wing").medal(2, 168, 15).row(166, 13, "ooo").ground(172, 250, 4).thing("hill", 172, 8, "points", "0,0;10,7;22,-2;34,6;44,-1;54,-4").foes("stump", 12, 181, 205).arc(196, 17, 7, 1);
        p.row(228, 4, ">>").thing("loop", 233, 4, "size", 3).medal(3, 233, 6.5).thing("goal", 243.5, 4).deco(0, 250, 23, GRASS, BUSH); p.layer(1).thing("hill", 0, 5, "points", "0,0;30,9;60,2;95,11;130,3;170,10;210,2;249,7"); for (int x = 9; x < 245; x += 27) p.thing("rock", x, 5); p.layer(0);
        return p.to(20, 6).to(38, 7).to(62, 6).to(98, 3).to(115, 6).to(119, 9).to(130, 6).to(157, 8).to(172, 8).to(194, 6).to(224, 4).to(243.5, 5);
    }
    static Pen tomb() {
        Pen p = pen("tomb", "The Old Arcade", 450).area("Entrance", "desert", 40, 20, 1).ground(0, 40, 4).thing("start", 4.5, 4).box(18, 4, 14, 3, HARD).box(20, 7, 10, 3, HARD).box(22, 10, 6, 3, HARD).box(24, 4, 2, 3, AIR).thing("door", 25, 4, "id", "a", "to", "1:a").box(18, 4, 6, 3, AIR).box(17, 7, 4, 1, HARD).sign(11.5, 4, "Somebody left the machines on in there.").deco(0, 17, 3, GRASS, BUSH).enter(0, 25, 4);
        p.cave("Halls", "castle", 110, 40, 3, 37, 2).box(1, 13, 80, 2, GROUND).box(28, 25, 81, 2, GROUND).thing("door", 4.5, 3, "id", "a", "to", "0:a").foes("stump", 3, 14, 18).box(22, 3, 2, 3, HARD).foes("pounder", 9.5, 30).row(35, 6, "bpb").in(36, 6, "heart").thing("saw", 42, 3, "points", "0,0;8,0").thing("wheel", 60.5, 7, "arms", 1, "size", 3).put(60, 7, HARD).row(66, 6, "====").medal(1, 68, 8.3).hint(1, 1, 0, 73, 3, 9);
        p.thing("spring", 86.5, 3, "power", ".6").row(89, 9, "====").row(84, 13, "====").thing("check", 76.5, 15).foes("roly", 15, 68).foes("spiker", 15, 60, 52).box(44, 15, 2, 4, HARD).row(47, 17, "==").foes("tosser", 15, 34).thing("key", 8.5, 15.3).medal(2, 14, 19).row(13, 17, "==").row(18, 18, "==").row(23, 21, "==").thing("bat", 20, 33);
        p.box(50, 27, 1, 3, LOCK).box(50, 30, 1, 7, HARD).foes("peeker", 29, 60).row(56, 30, "bppb").in(57, 30, "fire").box(70, 27, 2, 2, SPIKES).row(68, 30, "====").medal(3, 82, 33).hint(3, 1, 0, 90, 27, 9).row(80, 31, "===").row(76, 29, "==").thing("door", 100.5, 27, "id", "z", "to", "2:z").put(95, 31, TORCH).put(40, 30, TORCH).put(10, 7, TORCH);
        p.layer(1).box(0, 0, 110, 3, GROUND); for (int x = 8; x < 105; x += 14) { p.thing("tv", x, 3); p.thing("gear", x + 6, 17); p.thing("gear", x, 29); } p.layer(0);
        p.to(1, 0, 20, 3).to(26, 3).to(40, 3).to(55, 3).to(80, 3).to(86.5, 3).to(90, 10).to(79, 15).to(56, 15).to(47, 18).to(36, 15).key(1, 0, 8.5, 15).to(14, 18).to(19, 19).to(24, 22).to(31, 27).to(48, 27).to(53, 27).to(66, 27).to(73, 27).enter(1, 100.5, 27);
        p.area("Roof", "desert", 40, 20, 1).ground(0, 40, 4).thing("door", 4.5, 4, "id", "z").thing("goal", 28.5, 4).deco(6, 40, 8, GRASS, FENCE).to(28.5, 5);
        return p;
    }
    static Pen dustfort() {
        Pen p = pen("dustfort", "Sandblast Works", 420).cave("Works", "desert", 130, 26, 4, 20, 2).thing("start", 4.5, 4).row(10, 4, "RRRRRRRR").foes("spiker", 5, 16).pit(20, 30, 4, SAND).row(24, 6, "==").box(32, 4, 2, 4, HARD).foes("pounder", 12, 38, 44).row(40, 7, "bpb").in(41, 7, "heart").medal(1, 41.5, 12).row(37, 10, "oo");
        p.pit(50, 66, 4, SPIKES).row(51, 6, "LLL").row(56, 8, "RRR").row(61, 6, "LLL").thing("saw", 57, 11, "points", "0,0;4,0").thing("check", 69.5, 4).row(74, 7, "s").box(80, 4, 1, 16, RED).foes("blaster", 4, 86.5).pit(88, 100, 4, SAND).row(89, 7, "uuu").row(95, 8, "uuu").medal(2, 96, 11).box(100, 4, 3, 3, GROUND).foes("tosser", 7, 101.5);
        p.row(106, 7, "bppb").in(107, 7, "drill").box(112, 4, 8, 1, CRACKED).box(111, 1, 9, 2, AIR).medal(3, 116, 1.2).hint(3, 0, 0, 105, 4, 9).hint(3, 0, 0, 110, 4).hint(3, 0, 0, 112, 4, 2).box(112, 1, 1, 3, AIR).box(112, 4, 1, 1, CRACKED).thing("door", 124.5, 4, "id", "b", "to", "1:b").sign(121.5, 4, "WET FLOOR. (It isn't.)").back(6, 12, "gear", "rock");
        p.to(19, 4).to(25, 7).to(31, 4).to(34, 8).to(48, 4).to(52, 7).to(57, 9).to(62, 7).to(68, 4).flip(0, 74.5, 4, false).to(83, 4).to(87.5, 5).to(90, 8).to(96, 9).to(101, 7).to(110, 4).enter(0, 124.5, 4);
        return p.boss("driller", "desert", 1);
    }

    // ================================================================ 3: Bubble Reef
    static Pen reef() {
        Pen p = pen("reef", "Reef Run", 420).area("Reef", "deep", 150, 30, 2).box(0, 0, 150, 3, GROUND).box(0, 3, 150, 23, WATER).box(0, 3, 10, 5, GROUND).thing("start", 4.5, 8).thing("nibbler", 16, 12).box(20, 3, 4, 9, GROUND).box(20, 17, 4, 13, GROUND).arc(22, 14, 6, 1).foes("nibbler", 8, 32, 40).box(34, 3, 3, 4, GROUND).foes("nibbler", 16, 36);
        p.box(46, 10, 3, 20, GROUND).box(54, 3, 3, 14, GROUND).medal(1, 51, 23).row(49, 21, "ccccc").box(62, 9, 3, 21, GROUND).thing("eel", 65, 0).foes("nibbler", 13, 59).thing("check", 69.5, 3).box(74, 3, 12, 3, GROUND).row(76, 9, "bpppb").in(77, 9, "ice").foes("nibbler", 12, 82);
        p.a.things.removeIf(s -> s.type.equals("eel")); p.thing("saw", 90, 6, "points", "0,0;0,12", "speed", ".07").thing("saw", 96, 18, "points", "0,0;0,-12", "speed", ".07").medal(2, 93, 20).box(102, 3, 10, 9, GROUND).box(102, 17, 10, 13, GROUND).row(104, 14, "cccccc").box(105, 7, 4, 3, AIR).box(109, 7, 3, 3, WATER).box(105, 7, 4, 3, WATER).medal(3, 106, 7.5).hint(3, 0, 0, 115, 8, 9).foes("nibbler", 6, 120).foes("nibbler", 15, 118, 126);
        p.box(130, 3, 20, 21, GROUND).box(128, 23, 2, 1, PLANK).thing("goal", 142.5, 24).back(6, 12, "bigcrystal", "rock", "bigcrystal");
        return p.to(12, 11).to(22, 14).to(40, 12).to(47.5, 7).to(55.5, 19).to(63.5, 6).to(75, 7).to(90, 14).to(100, 14).to(107, 14).to(116, 14).to(127, 20).to(129, 24).to(142.5, 25);
    }
    static Pen docks() {
        Pen p = pen("docks", "Skipping Stones", 380).area("Docks", "deep", 170, 24, 2).box(0, 0, 170, 1, GROUND).box(0, 1, 170, 4, WATER).box(0, 0, 18, 6, GROUND).thing("start", 4.5, 6).sign(8.5, 6, "Tiny things don't sink, as long as they keep running.").row(12, 9, "p").in(12, 9, "mini");
        p.row(20, 6, "===").row(26, 7, "===").foes("nibbler", 3, 24, 33).row(32, 8, "===").arc(38, 7, 9, 2).box(48, 0, 8, 6, GROUND).foes("stump", 6, 52).falls(6, 59, 62.5, 66).thing("bat", 63, 14).box(70, 0, 10, 7, GROUND).foes("tosser", 7, 77).thing("check", 72.5, 7).medal(1, 63, 11);
        p.move(83, 7, 3, "0,0;9,0", .05).row(86, 11, "ccc").box(96, 0, 6, 8, GROUND).row(97, 11, "bpb").in(98, 11, "heart").thing("spring", 101.5, 8).row(103, 16, "oooo").medal(2, 105, 18).row(106, 8, "dddd").row(113, 7, "dddd").foes("nibbler", 3, 110, 118).box(120, 0, 10, 6, GROUND).foes("roly", 6, 125);
        p.row(132, 8, "nn").row(138, 8, "nn").row(144, 8, "nn").row(133, 13, "c").row(139, 13, "c").medal(3, 145, 14).box(148, 0, 22, 6, GROUND).thing("goal", 160.5, 6).deco(0, 170, 31, GRASS, CRYSTAL).back(3, 15, "bigcrystal", "lamp");
        return p.to(17, 6).to(27, 8).to(33, 9).to(50, 6).to(62, 7).to(72, 7).to(83, 8).to(98, 8).to(107, 9).to(115, 8).to(122, 6).to(133, 9).to(139, 9).to(145, 9).to(150, 6).to(160.5, 7);
    }
    static Pen wreck() {
        Pen p = pen("wreck", "The Sunken Jukebox", 450).area("Sea floor", "deep", 60, 30, 2).box(0, 0, 60, 3, GROUND).box(0, 3, 60, 24, WATER).box(0, 3, 9, 22, GROUND).thing("start", 4.5, 25).box(26, 3, 24, 13, WOOD).box(30, 16, 14, 5, WOOD).box(34, 3, 4, 3, WATER).thing("door", 36, 3, "id", "a", "to", "1:a").box(26, 3, 8, 3, WATER).foes("nibbler", 10, 16).foes("nibbler", 5, 22).back(5, 10, "bigcrystal").to(12, 14).to(24, 4).enter(0, 36, 3);
        p.cave("Inside", "castle", 100, 36, 3, 33, 1).box(1, 3, 98, 15, WATER).thing("door", 4.5, 3, "id", "a", "to", "0:a").box(14, 3, 2, 10, WOOD).box(24, 8, 2, 11, WOOD).foes("nibbler", 6, 20).foes("nibbler", 13, 30).medal(1, 11.5, 3.5).box(34, 3, 2, 12, WOOD).box(36, 16, 14, 3, WOOD).row(39, 19, "bpb").in(40, 22, "heart").row(39, 19, "...");
        p.box(36, 17, 1, 1, WOOD).foes("spiker", 19, 45).box(50, 3, 2, 16, WOOD).box(56, 6, 2, 13, WOOD).medal(2, 54, 4).thing("wheel", 66.5, 12, "arms", 2, "size", 4, "speed", 1.4).put(66, 12, HARD).thing("check", 61.5, 3).box(74, 3, 2, 13, WOOD).foes("nibbler", 8, 82).box(84, 17, 15, 2, WOOD).box(82, 18, 2, 1, PLANK).medal(3, 97, 4).hint(3, 1, 0, 86, 4, 9).thing("door", 95.5, 19, "id", "z", "to", "2:z").foes("roly", 19, 90).put(90, 23, TORCH).put(44, 24, TORCH).put(20, 24, TORCH);
        p.to(1, 0, 15, 15).to(25, 5).to(35, 17).to(38, 19).to(51, 19.5).to(54, 12).to(57, 4.5).to(66, 6).to(75, 17).to(82.5, 19).enter(1, 95.5, 19);
        p.area("Island", "meadow", 40, 20, 1).ground(0, 40, 4).thing("door", 4.5, 4, "id", "z").thing("tree", 12, 4).thing("goal", 28.5, 4).deco(6, 40, 5, GRASS, FLOWER).to(28.5, 5);
        return p;
    }
    static Pen drain() {
        Pen p = pen("drain", "The Main Drain", 450).cave("Pipes", "deep", 120, 30, 4, 26, 2).thing("start", 4.5, 4).pipe("e", "", 13, 7, "up", 3, "blue").thing("eel", 13, 7).pipe("f", "", 20, 8, "up", 4, "blue").thing("eel", 20, 8).pipe("g", "", 16, 22, "down", 4, "blue").thing("eel", 16, 22, "dir", "down").foes("stump", 4, 26, 29).row(24, 8, "bpb").in(25, 8, "heart");
        p.box(34, 4, 4, 4, GROUND).box(38, 1, 34, 18, WATER).box(72, 4, 4, 16, GROUND).box(38, 1, 34, 1, GROUND).foes("nibbler", 6, 46, 58).foes("nibbler", 13, 52, 64).box(50, 9, 3, 17, GROUND).box(60, 2, 3, 11, GROUND).box(60, 17, 3, 9, GROUND).medal(1, 55, 17).thing("saw", 67, 5, "points", "0,0;0,10").box(76, 4, 44, 14, GROUND).thing("check", 78.5, 18);
        p.box(82, 14, 12, 4, AIR).box(82, 13, 12, 1, LAVA).row(84, 18, "AA").row(88, 18, "BB").row(91, 19, "AA").medal(2, 89, 22).foes("spiker", 18, 98).row(97, 21, "bpb").in(98, 21, "ice").pipe("s", "2:s", 106, 20, "up", 2, "gold").foes("eel", 0, 0).thing("door", 114.5, 18, "id", "b", "to", "1:b"); p.a.things.removeIf(s -> s.type.equals("eel") && s.x == 0); p.back(7, 14, "bigcrystal", "gear");
        p.to(10, 4).to(13, 7).to(16.5, 4).to(20, 8).to(23, 4).to(33, 4).to(36, 8).to(45, 8).to(51.5, 6).to(61.5, 15).to(70, 12).to(74, 20).to(80, 18).to(85, 19).to(89, 19).to(95, 18).to(103, 18).enter(0, 114.5, 18);
        p.cave("Boss", "deep", 34, 22, 3, 20, 1).box(1, 3, 32, 13, WATER).box(1, 3, 1, 17, GROUND).box(32, 3, 1, 17, GROUND).thing("door", 4.5, 3, "id", "b").thing("clog", 24, 7).row(12, 7, "===").row(20, 11, "===").to(1, 0, 17, -1);
        p.cave("Treasure", "cave", 26, 14, 3, 11, 1).pipe("s", "0:s", 5, 5, "up", 2, "gold").row(9, 4, "cccccccccc").row(9, 6, "cccccccccc").medal(3, 22, 4);
        return p;
    }

    // ================================================================ 4: Static Peaks
    static Pen avalanche() {
        Pen p = pen("avalanche", "Avalanche!", 300).area("Slope", "snow", 270, 60, 2).ground(0, 16, 46).thing("start", 4.5, 46).sign(9.5, 46, "Don't stop. ({DOWN} to roll)");
        int x = 16, y = 46; for (int k = 0; k < 9; k++) { p.gdown(x, y, 3); x += 6; y -= 3; p.ground(x, x + 8, y); if (k % 3 == 0) p.foes("stump", y, x + 4); if (k % 3 == 1) p.arc(x, y + 2, 7, 2); if (k % 3 == 2) p.box(x + 3, y, 1, 2, SNOWY); x += 8; if (k % 2 == 1) { x += 4; } else { p.down(x, y, 1); x++; y--; } }
        int end = x, low = y; p.a.name = "Slope"; p.ground(end, 270, low); p.thing("zone", 10, 0, "kind", "scroll", "w", 200, "h", 60, "push", ".085");
        p.medal(1, 45, 46 - 6 + 2.5).medal(2, 86, 32).medal(3, end + 12, low + 5).row(end + 10, low + 3, "ooo").foes("roly", low, end + 20).thing("goal", end + 34.5, low);
        p.layer(1).thing("hill", 0, 4, "points", "0,40;40,30;90,24;140,14;200,6;269,3"); for (int i = 8; i < 260; i += 14) p.thing("pine", i, 6 + Math.max(0, (200 - i) / 6)); p.layer(0);
        for (int q = 20; q < end; q += 10) { for (int r = 58; r > 0; r--) if (p.a.get(0, q, r) != 0) { p.to(q, r + 1); break; } }
        return p.to(end + 4, low).to(end + 34.5, low + 1);
    }
    private static final dev.padventure.game.Tile SNOWY = CRACKED;
    static Pen icicles() {
        Pen p = pen("icicles", "Cold Storage", 420).cave("Freezer", "snow", 140, 28, 4, 22, 2).thing("start", 4.5, 4).box(8, 3, 24, 1, ICE).foes("stump", 4, 14, 20).box(10, 21, 1, 1, SPIKES).box(16, 21, 3, 1, SPIKES).foes("pounder", 14, 26).row(20, 7, "bpb").in(21, 7, "ice").pit(34, 46, 4, SPIKES).row(36, 5, "iii").row(42, 6, "iii").medal(1, 43.5, 11);
        p.box(48, 4, 4, 3, ICE).box(52, 4, 4, 6, ICE).box(56, 4, 10, 9, ICE).foes("spiker", 13, 61).thing("bat", 60, 21).row(67, 11, "oo").box(70, 4, 1, 9, ICE).thing("check", 74.5, 4).box(78, 3, 20, 1, ICE).foes("fizz", 4, 84).foes("tosser", 4, 94).box(88, 4, 1, 2, ICE).row(83, 8, "ppp").in(84, 8, "heart").medal(2, 90, 9).row(89, 7, "ii");
        p.pit(100, 118, 4, SPIKES).move(102, 5, 3, "0,0;5,0", .05).move(114, 6, 3, "0,0;-5,0", .05).thing("wheel", 109.5, 12, "arms", 1, "size", 4).put(109, 12, HARD).ground(118, 126, 4).box(120, 4, 2, 3, ICE).medal(3, 124, 13).row(123, 11, "oo").thing("goal", 131.5, 4).deco(118, 138, 4, CRYSTAL).back(6, 13, "bigcrystal", "pine");
        return p.to(12, 4).to(24, 4).to(32, 4).to(37, 6).to(43, 7).to(50, 7).to(54, 10).to(60, 13).to(73, 4).to(86, 4).to(98, 4).to(102.5, 6).to(113, 7).to(119, 4).to(121, 7).to(124, 4).to(131.5, 5);
    }
    static Pen lifts() {
        Pen p = pen("lifts", "Broken Ski Lift", 400).area("Lift", "snow", 170, 40, 2).ground(0, 18, 5).thing("start", 4.5, 5).foes("stump", 5, 12).move(20, 6, 3, "0,0;12,6", .05).ground(35, 42, 12).foes("tosser", 12, 40).move(45, 13, 3, "0,0;10,7", .05).thing("bat", 52, 28).ground(59, 68, 20).thing("check", 61.5, 20).row(63, 23, "bpb").in(64, 23, "heart").foes("spiker", 20, 66);
        p.falls(21, 71, 75, 79).medal(1, 75, 26).ground(82, 88, 22).thing("blaster", 87.5, 22, "face", "left").box(88, 0, 2, 26, GROUND).thing("spring", 83.5, 22, "power", ".5").medal(2, 83.5, 32).move(93, 26, 3, "0,0;0,-14", .06).row(92, 18, "c").ground(98, 110, 12).foes("roly", 12, 104).foes("stump", 12, 107).row(101, 15, "bppb").in(102, 15, "wing");
        p.thing("rail", 111, 14, "points", "0,0;10,-3;22,-3;34,-8").row(121, 13, "cccccccc").thing("bat", 128, 22).medal(3, 131, 16.5).ground(146, 170, 4).foes("stump", 4, 150).thing("goal", 160.5, 4).deco(0, 170, 9, BUSH, FENCE, GRASS); p.layer(1).thing("hill", 0, 6, "points", "0,0;40,10;80,17;110,9;150,1;169,3"); for (int x = 7; x < 165; x += 13) p.thing("pine", x, 8); p.layer(0);
        return p.to(17, 5).to(20, 7).to(37, 12).to(45, 14).to(61, 20).to(71, 22).to(79, 22).to(84, 22).to(89, 26).to(93, 24).to(99, 12).to(109, 12).to(122, 11).to(147, 4).to(160.5, 5);
    }
    static Pen icefort() {
        Pen p = pen("icefort", "Freezer Fort", 420).cave("Fort", "castle", 130, 30, 4, 24, 2).thing("start", 4.5, 4).box(8, 3, 16, 1, ICE).thing("wheel", 16.5, 8, "arms", 1, "size", 3).put(16, 8, HARD).pit(24, 36, 4, SPIKES).box(26, 4, 3, 1, ICE).box(32, 5, 2, 1, ICE).box(36, 4, 3, 4, ICE).box(39, 4, 10, 8, GROUND).foes("tosser", 12, 46).row(40, 15, "bpb").in(41, 15, "heart").box(49, 4, 4, 1, GROUND);
        p.thing("spring", 51.5, 5, "power", ".62").box(54, 6, 3, 10, HARD).medal(1, 50.5, 21).row(49, 19, "oo").box(57, 14, 20, 2, GROUND).foes("pounder", 20, 63, 71).thing("check", 59.5, 16).box(77, 14, 12, 2, ICE).foes("spiker", 16, 84).medal(2, 60, 5).hint(2, 0, 0, 51, 5, 9).thing("saw", 66, 4, "points", "0,0;8,0").row(76, 6, "==").row(81, 9, "==");
        p.box(89, 4, 2, 6, HARD).pit(92, 106, 4, LAVA).row(92, 14, "iii").row(98, 12, "ii").row(103, 10, "iii").thing("wheel", 100.5, 17, "arms", 2, "size", 3).put(100, 17, HARD).medal(3, 108, 14).row(107, 12, "oo").box(108, 4, 21, 2, GROUND).row(112, 9, "bppb").in(113, 9, "fire").thing("door", 122.5, 6, "id", "b", "to", "1:b").sign(118.5, 6, "Please close the door. You weren't born in a cinema.").back(6, 14, "gear", "bigcrystal");
        p.to(10, 4).to(22, 4).to(28, 5).to(33, 6).to(38, 8).to(44, 12).to(51.5, 5).to(55.5, 16).to(67, 16).to(76, 16).to(88, 16).to(93, 15).to(99, 13).to(104, 11).to(110, 6).enter(0, 122.5, 6);
        return p.boss("frostbyte", "snow", 1);
    }

    // ================================================================ 5: Copper Caverns
    static Pen crystal() {
        Pen p = pen("crystal", "Red Light, Blue Light", 420).cave("Crystals", "cave", 150, 28, 4, 24, 2).thing("start", 4.5, 4).row(10, 7, "s").sign(8.5, 4, "Hit it. Something will change.").box(16, 4, 1, 20, RED).foes("roly", 4, 22).pit(28, 44, 4, SPIKES).row(29, 5, "uuu").row(35, 6, "uuu").row(40, 7, "uuu").medal(1, 41, 10.5).hint(1, 0, 0, 7, 4, 9).hint(1, 0, 0, 10.5, 4, 4).hint(1, 0, 0, 30, 6).row(48, 7, "s").box(54, 4, 1, 20, BLUE).foes("stump", 4, 58, 62).row(60, 8, "bpb").in(61, 8, "heart");
        p.box(68, 4, 4, 4, GROUND).pit(72, 92, 4, LAVA).row(73, 9, "rrr").row(79, 10, "rrr").row(85, 9, "rrr").thing("wheel", 82.5, 15, "arms", 1, "size", 3).put(82, 15, HARD).medal(2, 80.5, 13.2).box(92, 4, 6, 4, GROUND).thing("check", 94.5, 8).ground(98, 120, 4).foes("spiker", 4, 104).row(110, 7, "s").box(115, 4, 1, 8, BLUE).box(115, 12, 1, 12, GROUND).foes("fizz", 4, 108);
        p.box(119, 4, 1, 8, RED).box(119, 12, 1, 12, GROUND).row(117, 7, "s").ground(120, 150, 4).medal(3, 126, 12).row(125, 10, "rr").row(122, 7, "rr").foes("roly", 4, 130).thing("goal", 139.5, 4).deco(1, 148, 41, CRYSTAL, CRYSTAL, CABLE).back(6, 11, "bigcrystal");
        return p.flip(0, 10.5, 4, false).to(20, 4).to(30, 6).to(36, 7).to(41, 8).flip(0, 48.5, 4, true).to(57, 4).to(70, 8).to(74, 10).to(80, 11).to(86, 10).to(94, 8).to(110, 4).flip(0, 117.5, 4, false).to(121, 4).to(139.5, 5);
    }
    static Pen carts() {
        Pen p = pen("carts", "Off the Rails", 380).cave("Shaft", "cave", 220, 40, 3, 37, 2).ground(0, 20, 22).thing("start", 4.5, 22).sign(9.5, 22, "Rails: land on them, lean on nothing, {JUMP} to the next.").pit(20, 60, 3, LAVA).thing("rail", 21, 22, "points", "0,0;14,-4;26,-4;36,-9").arc(28, 21, 8, 1).row(40, 19, "ccccc").medal(1, 45, 23).ground(60, 74, 11).foes("stump", 11, 65, 68).row(66, 14, "bpb").in(67, 14, "heart");
        p.pit(74, 130, 3, LAVA).thing("rail", 75, 12, "points", "0,0;12,-3;22,-1").thing("rail", 101, 13, "points", "0,0;12,-4;24,2").thing("bat", 92, 24).arc(93, 14, 7, 2).medal(2, 99, 15.6).row(104, 13, "cccccc").ground(130, 146, 14).thing("check", 132.5, 14).foes("tosser", 14, 142).row(136, 17, "p").in(136, 17, "wing");
        p.pit(146, 196, 3, LAVA).thing("rail", 147, 15, "points", "0,0;10,-6;20,-6;30,0").thing("rail", 181, 16, "points", "0,0;8,-4;15,-8").foes("bat", 26, 166, 186).medal(3, 189, 13.2).row(152, 13, "cccccc").ground(196, 220, 5).thing("goal", 208.5, 5).deco(0, 218, 42, CRYSTAL, CABLE).back(6, 12, "gear", "bigcrystal", "plug");
        return p.to(18, 22).to(30, 19.5).to(62, 11).to(73, 11).to(85, 10).to(98, 14).to(110, 11).to(132, 14).to(145, 14).to(160, 9).to(178, 16).to(188, 12.5).to(198, 5).to(208.5, 6);
    }
    static Pen boom() {
        Pen p = pen("boom", "Handle With Care", 450).cave("Store", "cave", 150, 26, 4, 22, 2).thing("start", 4.5, 4).sign(8.5, 4, "Fizzlers. Jump on one, pick it up with {RUN}, and don't hold it for long.").foes("fizz", 4, 16).box(24, 4, 2, 6, CRACKED).box(24, 10, 2, 12, GROUND).foes("stump", 4, 30, 33).row(31, 7, "bpb").in(32, 7, "bomb").box(37, 4, 2, 6, CRACKED).box(37, 10, 2, 12, GROUND).refill(10, 12, 4).refill(27, 8, 4).refill(56, 12, 4).refill(114, 14, 4);
        p.box(44, 1, 10, 3, AIR).box(44, 0, 10, 1, GROUND).medal(1, 49, 1.2).foes("fizz", 4, 58, 64).box(70, 4, 2, 6, CRACKED).box(70, 10, 2, 12, GROUND).thing("check", 74.5, 4).box(80, 4, 6, 4, GROUND).foes("tosser", 8, 84).box(86, 4, 3, 7, CRACKED).row(82, 12, "ooo").medal(2, 83.5, 14).box(86, 14, 3, 8, GROUND).foes("roly", 4, 94);
        p.pit(98, 110, 4, LAVA).row(99, 6, "kkk").row(105, 7, "kkk").box(110, 4, 4, 5, CRACKED).ground(114, 130, 4).foes("fizz", 4, 120).foes("spiker", 4, 126).box(130, 4, 2, 6, CRACKED).box(130, 10, 2, 12, GROUND).box(128, 13, 1, 1, PRIZE).in(128, 13, "coins").medal(3, 118, 10).row(117, 8, "oo").thing("goal", 140.5, 4).deco(1, 148, 43, CABLE, CRYSTAL).back(6, 13, "gear", "rock", "plug");
        return p.to(12, 4).boom(0, 24, 4).boom(0, 25, 4).to(29, 4).to(33, 4).boom(0, 37, 4).boom(0, 38, 4).to(42, 4).to(56, 4).boom(0, 70, 4).boom(0, 71, 4).to(74, 4).to(82, 8).to(87, 11).to(92, 4).to(100, 7).to(106, 8).to(112, 9).to(116, 4).boom(0, 130, 4).boom(0, 131, 4).to(140.5, 5);
    }
    static Pen dark() {
        Pen p = pen("dark", "Lights Out", 420).cave("Dark", "cave", 140, 28, 4, 24, 2).thing("start", 4.5, 4).thing("zone", 8, 0, "kind", "dark", "w", 118, "h", 28).sign(6.5, 4, "Dot: stay close. I'm not that bright.").foes("stump", 4, 16, 20).put(14, 7, TORCH).pit(26, 32, 4, SPIKES).row(24, 7, "ccc").arc(27, 7, 5, 1).foes("bat", 23, 36).box(38, 4, 3, 3, GROUND).box(41, 4, 8, 5, GROUND).foes("peeker", 11, 47).put(44, 11, TORCH).row(43, 13, "bpb").in(44, 13, "heart").row(41, 12, "..");
        p.pit(49, 63, 4, SPIKES).row(51, 8, "==").row(56, 9, "==").medal(1, 57, 14).ground(63, 80, 4).thing("check", 65.5, 4).put(66, 7, TORCH).foes("spiker", 4, 71).foes("eel", 7, 77).pipe("e", "", 77, 7, "up", 3, "copper").row(74, 10, "ooo").medal(2, 75.5, 13).ground(80, 96, 4).foes("fizz", 4, 86).foes("peeker", 8, 92);
        p.pit(96, 112, 4, LAVA).move(98, 5, 3, "0,0;10,0", .05).medal(3, 104, 10).foes("bat", 23, 105).ground(112, 140, 4).foes("roly", 4, 118).thing("goal", 130.5, 4).deco(1, 138, 44, CRYSTAL, CABLE, CRYSTAL).back(6, 12, "bigcrystal", "lamp");
        return p.to(13, 4).to(24, 4).to(34, 4).to(39, 7).to(47, 9).to(52, 9).to(57, 10).to(65, 4).to(74, 4).to(80, 4).to(94, 4).to(98, 6).to(113, 4).to(130.5, 5);
    }
    static Pen gearfort() {
        Pen p = pen("gearfort", "The Great Gearbox", 450).cave("Gears", "castle", 130, 34, 4, 30, 2).thing("start", 4.5, 4).thing("platform", 18, 8, "w", 3, "move", "circle", "points", "0,0;4,0", "speed", ".05").pit(12, 26, 4, LAVA).ground(26, 34, 6).foes("spiker", 6, 30).thing("saw", 36, 9, "points", "0,0;8,0;8,5;0,5;0,0", "speed", ".08").pit(34, 48, 4, LAVA).row(36, 7, "===").row(42, 8, "===").medal(1, 41, 16).row(40, 14, "oo").ground(48, 58, 6).row(51, 9, "bpb").in(52, 9, "heart").foes("stump", 6, 55);
        p.move(61, 6, 3, "0,0;0,12", .06).box(65, 4, 12, 13, GROUND).thing("check", 67.5, 17).foes("pounder", 23, 73).row(79, 17, "RRRR").row(85, 16, "LLLL").row(91, 15, "RRRR").thing("wheel", 88.5, 21, "arms", 2, "size", 4, "speed", 1.6).put(88, 21, HARD).medal(2, 81, 23).row(80, 21, "oo").box(96, 4, 6, 10, GROUND).foes("tosser", 14, 100);
        p.box(102, 4, 28, 6, GROUND).foes("roly", 10, 108).row(106, 13, "bppb").in(107, 13, "heart").medal(3, 104, 19).row(103, 17, "oo").thing("door", 122.5, 10, "id", "b", "to", "1:b").sign(117.5, 10, "Do not feed the Fizzlers after midnight.").back(8, 10, "gear");
        p.to(11, 4).to(18, 9).to(27, 6).to(33, 6).to(37, 8).to(43, 9).to(50, 6).to(57, 6).to(61, 12).to(67, 17).to(77, 17).to(82, 18).to(87, 17).to(93, 16).to(99, 14).to(110, 10).enter(0, 122.5, 10);
        return p.boss("gearhead", "cave", 1);
    }

    // ================================================================ 6: Midnight Gardens
    static Pen lanterns() {
        Pen p = pen("lanterns", "Lantern Lane", 400).area("Lane", "night", 160, 26, 2).ground(0, 30, 4).thing("start", 4.5, 4).thing("lamp", 9, 4).foes("peeker", 6, 18).foes("stump", 4, 24).row(20, 7, "bpb").in(21, 7, "heart").row(32, 5, "===").row(37, 7, "===").row(42, 9, "===").foes("bat", 18, 38).medal(1, 43.5, 14).ground(47, 64, 5).foes("peeker", 7, 53, 60).thing("lamp", 50, 5);
        p.box(58, 5, 1, 3, FENCE).foes("spiker", 5, 57).ground(67, 82, 5).thing("check", 69.5, 5).thing("lamp", 72, 5).foes("tosser", 5, 78).row(74, 8, "bpb").in(75, 8, "mimic").falls(6, 85, 89, 93).medal(2, 89, 11).ground(96, 112, 6).foes("stump", 6, 101).thing("stump", 105, 9, "wings", 1).thing("spring", 110.5, 6);
        p.ground(114, 124, 12).foes("peeker", 14, 121).medal(3, 119, 17.5).row(118, 15, "ooo").ground(126, 160, 5).foes("roly", 5, 134).foes("bat", 16, 140).thing("goal", 150.5, 5).deco(0, 160, 51, GRASS, FLOWER, BUSH, FENCE).back(6, 11, "pine", "lamp", "tree");
        return p.to(28, 4).to(33, 6).to(38, 8).to(43, 10).to(49, 5).to(64, 5).to(69, 5).to(81, 5).to(89, 7).to(97, 6).to(110, 6).to(116, 12).to(128, 5).to(150.5, 6);
    }
    static Pen clock() {
        Pen p = pen("clock", "Quarter Past Never", 420).cave("Tower", "castle", 60, 80, 3, 77, 2).thing("start", 4.5, 3).foes("stump", 3, 14).thing("platform", 24, 6, "w", 3, "move", "circle", "points", "0,0;3,0", "speed", ".04").row(27, 6, "==").row(30, 9, "======").row(38, 12, "=====").thing("wheel", 48.5, 14, "arms", 1, "size", 3).put(48, 14, HARD).row(44, 15, "====").row(38, 18, "====").medal(1, 53, 17).row(52, 15, "==");
        p.box(20, 21, 17, 2, GROUND).foes("roly", 23, 26).row(27, 26, "bpb").in(28, 26, "heart").thing("check", 34.5, 23).move(16, 23, 3, "0,0;0,11", .05).row(8, 25, "===").medal(2, 6, 28).row(5, 26, "==").row(18, 34, "=======").row(25, 36, "oooo").row(31, 38, "oooo").row(37, 40, "oooo").box(42, 41, 14, 2, GROUND).foes("tosser", 43, 52).foes("bat", 53, 48);
        p.move(38, 44, 3, "0,0;-8,5", .05).box(12, 50, 16, 2, GROUND).foes("spiker", 52, 18).thing("check", 25.5, 52).box(9, 52, 1, 9, HARD).row(10, 54, "...").box(13, 55, 1, 9, HARD).medal(3, 11.5, 66).row(15, 61, "====").row(22, 60, "====").box(26, 63, 20, 2, GROUND).foes("pounder", 70, 35).thing("door", 42.5, 65, "id", "z", "to", "1:z").back(5, 12, "gear"); for (int y = 14; y < 70; y += 12) p.layer(1).thing("gear", 14, y).thing("gear", 44, y + 6); p.layer(0);
        p.to(18, 3).to(24, 7).to(28, 7).to(32, 10).to(40, 13).to(45, 16).to(39, 19).to(35, 23).to(21, 23).to(16, 30).to(22, 35).to(27, 37).to(33, 39).to(39, 41).to(44, 43).to(38, 46).to(27, 52).to(14.5, 52).to(11.5, 58).to(16, 62).to(23, 61).to(28, 65).enter(0, 42.5, 65);
        p.area("Balcony", "night", 36, 20, 1).ground(0, 36, 4).thing("door", 4.5, 4, "id", "z").thing("goal", 24.5, 4).deco(6, 36, 7, FENCE, BUSH).to(24.5, 5);
        return p;
    }
    static Pen mirror() {
        Pen p = pen("mirror", "Four Deep", 450).area("Garden", "night", 150, 28, 4).ground(0, 26, 4).thing("start", 4.5, 4).foes("stump", 4, 14).thing("hop", 22, 4, "to", 1).box(26, 0, 2, 20, HARD);
        p.layer(1).ground(14, 44, 6).foes("spiker", 6, 30).row(32, 9, "bpb").in(33, 9, "heart").thing("hop", 41, 6, "to", 2).medal(1, 16, 11).row(15, 9, "oo");
        p.layer(2).ground(34, 66, 8).foes("roly", 8, 48).foes("bat", 20, 56).thing("hop", 62, 8, "to", 3).medal(2, 36, 9); p.layer(3).ground(54, 90, 10).foes("peeker", 12, 72).foes("stump", 10, 78, 81).row(70, 13, "bppb").in(71, 13, "fire").thing("hop", 87, 10, "to", 0, "land", "0,-6");
        p.layer(0).ground(70, 102, 4).thing("check", 89.5, 4).foes("tosser", 4, 97).box(80, 4, 1, 4, HARD).medal(3, 73, 5).thing("hop", 100, 4, "to", 2); p.layer(2).ground(94, 118, 8).foes("spiker", 8, 106).row(108, 12, "ccc").thing("hop", 115, 8, "to", 1); p.layer(1).ground(108, 132, 6).foes("fizz", 6, 122).thing("hop", 129, 6, "to", 0);
        p.layer(0).ground(122, 150, 4).thing("goal", 141.5, 4).deco(0, 150, 61, GRASS, BUSH); for (int i = 1; i < 4; i++) { p.layer(i).ground(i == 1 ? 60 : 0, i == 1 ? 96 : i == 2 ? 26 : 44, i == 1 ? 5 : i == 2 ? 7 : 9).ground(136, 150, 4 + i * 2).deco(0, 150, 61 + i, GRASS, FLOWER, BUSH); } p.layer(3).thing("pine", 10, 9).thing("tree", 24, 9).thing("lamp", 142, 10); p.layer(0);
        return p.to(0, 0, 22, 4).to(0, 1, 36, 6).to(0, 1, 41, 6).to(0, 2, 55, 8).to(0, 2, 62, 8).to(0, 3, 76, 10).to(0, 3, 87, 10).to(0, 0, 91, 4).to(0, 0, 100, 4).to(0, 2, 110, 8).to(0, 2, 115, 8).to(0, 1, 122, 6).to(0, 1, 129, 6).to(0, 0, 141.5, 5);
    }
    static Pen manor() {
        Pen p = pen("manor", "Blackout Manor", 450).cave("Manor", "castle", 120, 32, 4, 28, 2).thing("start", 4.5, 4).foes("peeker", 7, 16).thing("zone", 24, 0, "kind", "dark", "w", 40, "h", 32).row(13, 7, "bpb").in(14, 7, "heart").box(24, 4, 3, 3, WOOD).box(27, 4, 3, 6, WOOD).box(30, 4, 14, 9, WOOD).foes("spiker", 13, 36).foes("peeker", 16, 42).put(33, 16, TORCH).medal(1, 26, 14).row(25, 12, "oo");
        p.pit(44, 58, 4, SPIKES).row(46, 13, "==").row(51, 12, "==").foes("bat", 27, 50).box(56, 4, 12, 8, WOOD).foes("tosser", 12, 64).thing("check", 58.5, 12).row(69, 11, "AA").row(73, 10, "BB").row(77, 9, "AA").pit(68, 84, 4, SPIKES).medal(2, 74, 15).box(84, 4, 10, 4, WOOD).foes("roly", 8, 90).thing("wheel", 88.5, 14, "arms", 1, "size", 4).put(88, 14, HARD);
        p.thing("key", 97.5, 14).row(96, 12, "===").row(93, 10, "==").box(94, 4, 26, 2, WOOD).box(104, 6, 1, 4, LOCK).box(104, 10, 1, 18, HARD).medal(3, 107, 14).row(106, 12, "oo").row(109, 9, "oo").thing("door", 114.5, 6, "id", "b", "to", "1:b").sign(110.5, 6, "Madame receives nobody. Madame means it.").put(108, 9, AIR).back(7, 13, "lamp", "tv");
        p.to(12, 4).to(22, 4).to(25, 7).to(28, 10).to(40, 13).to(46.5, 14).to(51.5, 13).to(58, 12).to(66, 12).to(70, 12).to(74, 11).to(78, 10).to(86, 8).key(0, 0, 97.5, 14).to(102, 6).to(107, 6).enter(0, 114.5, 6);
        return p.boss("blackout", "night", 1);
    }

    // ================================================================ 7: Cloud Nine
    static Pen updraft() {
        Pen p = pen("updraft", "Updraft", 400).area("Sky", "sky", 150, 44, 2).box(0, 0, 14, 8, GROUND).thing("start", 4.5, 8).sign(9.5, 8, "The wind does the work here.").thing("zone", 15, 0, "kind", "wind", "w", 5, "h", 20, "push", ".006").arc(15, 13, 5, 1).box(21, 14, 8, 3, GROUND).foes("stump", 17, 26).row(23, 20, "bpb").in(24, 20, "wing").thing("zone", 31, 4, "kind", "wind", "w", 5, "h", 26, "push", ".006").medal(1, 33.5, 32);
        p.box(38, 22, 10, 3, GROUND).foes("spiker", 25, 44).foes("bat", 38, 50).row(51, 24, "ooo").row(57, 22, "ooo").thing("zone", 62, 0, "kind", "wind", "w", 6, "h", 22, "push", ".004").box(70, 16, 12, 3, GROUND).thing("check", 72.5, 19).foes("roly", 19, 78).row(75, 22, "bpb").in(76, 22, "heart").medal(2, 65, 9);
        p.thing("saw", 86, 22, "points", "0,0;0,8", "speed", ".06").thing("zone", 84, 0, "kind", "wind", "w", 6, "h", 28, "push", ".006").box(92, 26, 8, 3, GROUND).foes("tosser", 29, 97).row(103, 27, "dd").row(107, 26, "dd").row(111, 25, "dd").foes("bat", 40, 106).medal(3, 108, 31).box(116, 14, 34, 3, GROUND).foes("stump", 17, 122, 125).thing("goal", 139.5, 17).deco(0, 150, 71, FLOWER, GRASS); p.layer(1); for (int x = 5; x < 145; x += 15) p.row(x, 6 + x * 11 % 27, "ooooo"); p.layer(0);
        return p.to(13, 8).to(18, 15).to(23, 17).to(33, 24).to(40, 25).to(52, 25).to(58, 23).to(72, 19).to(81, 19).to(87, 25).to(94, 29).to(104, 28).to(112, 26).to(118, 17).to(139.5, 18);
    }
    static Pen storm() {
        Pen p = pen("storm", "Storm Front", 400).area("Storm", "sky", 160, 34, 2).box(0, 6, 16, 3, GROUND).thing("start", 4.5, 9).sign(8.5, 9, "Purple, green, purple, green. Listen for the ticks.").row(18, 9, "AAA").row(23, 10, "BBB").row(28, 11, "AAA").box(33, 9, 10, 3, GROUND).foes("stump", 12, 38).thing("blaster", 42.5, 12, "face", "left", "every", 170).row(36, 15, "bpb").in(37, 15, "heart");
        p.row(46, 12, "BBBB").row(51, 13, "ooo").row(55, 14, "AAAA").row(60, 15, "oo").medal(1, 54, 18.5).box(64, 12, 12, 3, GROUND).thing("check", 66.5, 15).foes("spiker", 15, 73).row(78, 16, "nn").row(83, 18, "nn").medal(2, 84, 24).box(88, 14, 8, 3, GROUND).foes("tosser", 17, 94);
        p.row(98, 17, "AAAA").row(103, 18, "oo").row(106, 18, "BBBB").row(111, 19, "ooo").foes("bat", 30, 108).box(116, 16, 8, 3, GROUND).foes("roly", 19, 121).row(118, 22, "p").in(118, 22, "wing").move(127, 18, 3, "0,0;10,-4", .05).medal(3, 133, 21).box(141, 12, 19, 3, GROUND).thing("goal", 151.5, 15).deco(0, 160, 72, FLOWER, BUSH); p.layer(1); for (int x = 5; x < 155; x += 17) p.row(x, 5 + x * 7 % 19, "oooooo"); p.layer(0);
        return p.to(15, 9).to(19, 10).to(24, 11).to(29, 12).to(35, 12).to(42.5, 13).to(48, 13).to(52.5, 14).to(57, 15).to(61, 16).to(66, 15).to(78.5, 17).to(84, 19).to(90, 17).to(100, 18).to(104, 19).to(108, 19).to(112.5, 20).to(118, 19).to(127, 19).to(143, 15).to(151.5, 16);
    }
    static Pen cannons() {
        Pen p = pen("cannons", "Human Cannonball", 380).area("Range", "sky", 190, 36, 2).box(0, 5, 14, 3, GROUND).thing("start", 4.5, 8).sign(8.5, 8, "Climb in, wait for it, {JUMP}.").thing("cannon", 12.5, 8, "aim", 45, "power", ".5", "turn", 0).arc(19, 14, 9, 2).box(27, 6, 14, 3, GROUND).foes("stump", 9, 35).thing("cannon", 39.5, 9, "aim", 60, "power", ".56", "turn", 0).medal(1, 45, 17.4).box(50, 10, 10, 3, GROUND).foes("spiker", 13, 55).row(52, 16, "bpb").in(53, 16, "heart");
        p.row(62, 13, "ooo").thing("check", 58.5, 13).box(67, 9, 6, 3, GROUND).thing("cannon", 71.5, 12, "aim", 35, "power", ".55", "turn", 0).foes("bat", 28, 82).box(90, 9, 12, 3, GROUND).foes("roly", 12, 98).thing("cannon", 93.5, 12, "aim", 90, "power", ".6", "turn", 0).medal(2, 93.5, 25).row(103, 13, "ooo").row(108, 15, "ooo").box(113, 13, 6, 3, GROUND);
        p.thing("cannon", 117.5, 16, "aim", 45, "power", ".55", "turn", 25).arc(124, 23, 9, 2).box(131, 13, 24, 3, GROUND).foes("tosser", 16, 146).foes("stump", 16, 141).medal(3, 151, 21).row(150, 19, "oo").move(158, 15, 3, "0,0;10,3", .05).box(173, 13, 17, 3, GROUND).thing("goal", 182.5, 16).deco(0, 190, 73, FLOWER, GRASS); p.layer(1); for (int x = 5; x < 185; x += 16) p.row(x, 5 + x * 13 % 21, "ooooo"); p.layer(0);
        return p.to(12.5, 8).to(29, 9).to(39.5, 9).to(52, 13).to(63, 14).to(71.5, 12).to(91, 12).to(101, 12).to(104, 14).to(109, 16).to(117.5, 16).to(133, 16).to(154, 16).to(158, 16).to(174, 16).to(182.5, 17);
    }
    static Pen windfort() {
        Pen p = pen("windfort", "Weather Station", 450).cave("Station", "sky", 130, 40, 4, 36, 2).thing("start", 4.5, 4).pit(12, 24, 4, SPIKES).thing("zone", 13, 3, "kind", "wind", "w", 10, "h", 14, "push", ".0").row(14, 6, "==").row(19, 8, "==").box(24, 4, 8, 6, GROUND).foes("spiker", 10, 28).thing("zone", 33, 4, "kind", "wind", "w", 5, "h", 22, "push", ".006").box(32, 4, 6, 1, SPIKES).box(39, 4, 12, 16, GROUND).foes("tosser", 20, 47).row(41, 23, "bpb").in(42, 23, "heart").medal(1, 35.5, 28);
        p.a.things.removeIf(s -> s.type.equals("zone") && s.get("push").equals(".0")); p.thing("check", 49.5, 20).row(53, 20, "AAA").row(58, 20, "BBB").row(63, 20, "AAA").thing("wheel", 59.5, 27, "arms", 1, "size", 4).put(59, 27, HARD).box(68, 4, 10, 15, GROUND).foes("pounder", 26, 73).medal(2, 70, 26).row(69, 24, "oo").pit(78, 98, 4, LAVA).thing("rail", 79, 19, "points", "0,0;8,-6;14,-6;19,-3").medal(3, 90, 18);
        p.box(98, 4, 30, 10, GROUND).foes("roly", 14, 104).foes("blaster", 14, 110.5).row(104, 17, "bppb").in(105, 17, "wing").thing("door", 120.5, 14, "id", "b", "to", "1:b").sign(115.5, 14, "Forecast: him, with a chance of more him.").back(8, 13, "gear");
        p.to(11, 4).to(15, 7).to(20, 9).to(26, 10).to(31, 10).to(36, 18).to(41, 20).to(50, 20).to(54, 21).to(59, 21).to(64, 21).to(70, 19).to(77, 19).to(88, 13).to(99, 14).to(108, 14).enter(0, 120.5, 14);
        p.cave("Boss", "sky", 34, 22, 4, 19, 1).box(1, 4, 1, 15, GROUND).box(32, 4, 1, 15, GROUND).thing("door", 4.5, 4, "id", "b").thing("gust", 17, 4).row(6, 8, "===").row(25, 8, "===");
        return p.to(1, 0, 17, -1);
    }

    // ================================================================ 8: The Motherboard
    static Pen melt() {
        Pen p = pen("melt", "Overheating", 400).area("Heatsink", "volcano", 160, 30, 2).box(0, 0, 160, 1, GROUND).box(0, 1, 160, 2, LAVA).box(0, 0, 16, 6, GROUND).thing("start", 4.5, 6).foes("stump", 6, 11).row(18, 6, "===").row(23, 7, "ddd").row(28, 8, "ddd").box(34, 0, 10, 7, GROUND).foes("spiker", 7, 39).row(36, 10, "bpb").in(37, 10, "heart").move(47, 7, 3, "0,0;8,0", .06).thing("wheel", 51.5, 12, "arms", 1, "size", 3).put(51, 12, HARD).medal(1, 53, 10);
        p.box(59, 0, 4, 9, GROUND).box(65, 0, 3, 11, GROUND).box(70, 0, 12, 7, GROUND).foes("tosser", 7, 79).thing("check", 72.5, 7).medal(2, 66.5, 16).falls(8, 85, 89, 93).foes("bat", 20, 88).box(96, 0, 14, 8, GROUND).foes("roly", 8, 101).foes("fizz", 8, 106).row(100, 11, "bppb").in(101, 11, "fire");
        p.row(111, 9, "AAA").row(116, 10, "BBB").row(121, 11, "AAA").box(126, 0, 6, 11, GROUND).thing("blaster", 131.5, 11, "face", "left").medal(3, 122, 16).box(134, 0, 26, 7, GROUND).foes("stump", 7, 139, 142).thing("goal", 151.5, 7).deco(0, 160, 81, GRASS, CABLE).back(4, 14, "gear", "rock");
        return p.to(15, 6).to(19, 7).to(24, 8).to(29, 9).to(35, 7).to(47, 8).to(60, 9).to(66, 11).to(72, 7).to(85, 9).to(93, 9).to(98, 8).to(109, 8).to(112, 10).to(117, 11).to(122, 12).to(128, 11).to(136, 7).to(151.5, 8);
    }
    static Pen circuit() {
        Pen p = pen("circuit", "Short Circuit", 360).area("Board", "neon", 250, 30, 2).ground(0, 24, 5).thing("start", 4.5, 5).row(12, 5, ">>").row(20, 5, ">>").ground(24, 60, 3).thing("hill", 24, 5, "points", "0,0;10,5;20,0;30,6;36,-2").foes("stump", 9, 34).arc(30, 13, 8, 2).row(62, 3, ">>").ground(60, 90, 3).thing("loop", 68, 3, "size", 4).medal(1, 68, 6.4).foes("roly", 3, 78).up(82, 3, 5).ground(87, 90, 8);
        p.thing("rail", 96, 8, "points", "0,0;8,-3;18,-3;26,2").row(102, 7, "cccccccccc").medal(2, 112, 9).ground(124, 142, 7).thing("check", 126.5, 7).row(131, 10, "bpb").in(132, 10, "star").foes("spiker", 7, 136, 139).row(143, 8, "AAAA").row(149, 9, "BBBB").row(155, 8, "AAAA").ground(161, 178, 6).foes("tosser", 6, 174).row(165, 6, ">>");
        p.box(180, 0, 1, 5, HARD).ground(182, 250, 3).thing("hill", 182, 5, "points", "0,0;8,5;18,-1;28,6;40,-2").foes("stump", 9, 189, 209).medal(3, 210, 17).row(208, 15, "ooo").row(224, 3, ">>").thing("loop", 230, 3, "size", 3).thing("goal", 241.5, 3).deco(0, 250, 82, CABLE, CRYSTAL, SCREEN).back(5, 14, "tv", "plug", "gear");
        return p.to(22, 5).to(44, 5).to(58, 3).to(75, 3).to(88, 8).to(104, 5.5).to(125, 7).to(141, 7).to(145, 9).to(151, 10).to(157, 9).to(163, 6).to(177, 6).to(184, 5).to(200, 5).to(222, 3).to(241.5, 4);
    }
    static Pen memory() {
        Pen p = pen("memory", "Memory Lanes", 450).area("Lanes", "neon", 150, 28, 3).ground(0, 22, 4).thing("start", 4.5, 4).foes("fizz", 4, 12).thing("hop", 19, 4, "to", 2).box(22, 0, 1, 18, HARD);
        p.layer(2).ground(10, 40, 8).foes("spiker", 8, 28).row(30, 11, "bpb").in(31, 11, "ice").row(42, 9, "AAA").row(47, 10, "BBB").row(52, 9, "AAA").ground(57, 68, 8).foes("tosser", 8, 65).medal(1, 48.5, 15).thing("hop", 59, 8, "to", 1);
        p.layer(1).ground(50, 74, 6).thing("saw", 63, 6, "points", "0,0;6,0").row(76, 7, "dd").row(80, 8, "dd").row(84, 9, "dd").foes("bat", 20, 80).medal(2, 52, 11).row(51, 9, "oo").ground(88, 104, 8).thing("check", 90.5, 8).foes("peeker", 10, 98).thing("hop", 101, 8, "to", 0);
        p.layer(0).ground(90, 112, 5).row(106, 8, "s").box(112, 0, 1, 5, HARD).row(113, 6, "uuu").row(118, 7, "uuu").medal(3, 119, 10.6).hint(3, 0, 0, 104, 5, 9).hint(3, 0, 0, 106.5, 5, 4).ground(123, 150, 5).foes("roly", 5, 128).thing("goal", 140.5, 5).deco(0, 150, 83, CABLE, SCREEN); p.layer(1).ground(112, 150, 6).ground(0, 40, 6).deco(0, 150, 84, CABLE, CRYSTAL).thing("tv", 20, 6).thing("plug", 130, 6); p.layer(2).ground(80, 150, 9).deco(72, 150, 85, CRYSTAL, SCREEN).thing("gear", 100, 10).thing("gear", 124, 12); p.layer(0);
        return p.to(0, 0, 19, 4).to(0, 2, 34, 8).to(0, 2, 43, 10).to(0, 2, 48, 11).to(0, 2, 53, 10).to(0, 2, 59, 8).to(0, 1, 72, 6).to(0, 1, 80.5, 9).to(0, 1, 90, 8).to(0, 1, 101, 8).flip(0, 106.5, 5, false).to(0, 0, 114, 7).to(0, 0, 119, 8).to(0, 0, 125, 5).to(0, 0, 140.5, 6);
    }
    static Pen gauntlet() {
        Pen p = pen("gauntlet", "Everything at Once", 500).cave("Core", "neon", 200, 34, 4, 30, 2).thing("start", 4.5, 4).foes("stump", 4, 12, 15).thing("stump", 19, 7, "wings", 1).pit(22, 32, 4, LAVA).row(23, 6, "BB").row(28, 7, "AA").foes("fizz", 4, 40).refill(33, 11, 4).box(46, 4, 2, 5, CRACKED).box(46, 9, 2, 21, GROUND).row(38, 7, "bpb").in(39, 7, "heart").box(52, 1, 20, 12, WATER).box(52, 0, 20, 1, GROUND).box(50, 4, 2, 9, GROUND).box(48, 4, 1, 3, GROUND).box(49, 4, 1, 6, GROUND).foes("nibbler", 7, 58, 66).medal(1, 62, 2);
        p.box(72, 4, 14, 9, GROUND).thing("check", 74.5, 13).foes("pounder", 20, 82).thing("rail", 87, 13, "points", "0,0;8,-4;16,-4;22,0").pit(86, 110, 4, LAVA).medal(2, 99, 15).box(110, 4, 12, 9, GROUND).foes("tosser", 13, 118).row(112, 16, "bppb").in(113, 16, "fire").thing("cannon", 121.5, 13, "aim", 45, "power", ".52", "turn", 0).pit(122, 136, 4, LAVA).box(137, 4, 10, 8, GROUND).foes("spiker", 12, 143).thing("check", 139.5, 12);
        p.thing("zone", 148, 4, "kind", "wind", "w", 5, "h", 20, "push", ".006").box(147, 4, 6, 1, SPIKES).medal(3, 150.5, 26).box(154, 4, 8, 16, GROUND).foes("roly", 20, 159).move(165, 19, 3, "0,0;8,-8", .05).thing("wheel", 170.5, 20, "arms", 2, "size", 3).put(170, 20, HARD).ground(177, 200, 6).foes("peeker", 9, 184).thing("goal", 190.5, 6).deco(1, 198, 86, CABLE, SCREEN).back(6, 13, "gear", "tv", "plug");
        return p.to(11, 4).to(20, 4).to(23.5, 7).to(28.5, 8).to(36, 4).boom(0, 46, 4).boom(0, 47, 4).to(48.5, 7).to(49.5, 10).to(51, 13).to(62, 8).to(73, 13).to(85, 13).to(98, 9).to(111, 13).to(121.5, 13).to(139, 12).to(146, 12).to(151, 18).to(156, 20).to(165, 20).to(179, 6).to(190.5, 7);
    }

    // ================================================================ the attic: for people who found nearly everything
    static Pen attic1() {
        Pen p = pen("attic1", "Dust and Glory", 300).area("Attic", "castle", 130, 30, 1).box(0, 0, 14, 5, WOOD).thing("start", 4.5, 5).row(16, 6, "dd").row(20, 8, "dd").row(24, 10, "dd").thing("saw", 21, 12, "points", "0,0;4,0").box(28, 0, 3, 11, WOOD).foes("spiker", 11, 29.5).row(34, 12, "AA").row(38, 13, "BB").row(42, 14, "AA").row(46, 15, "BB").medal(1, 42, 19).box(50, 0, 6, 14, WOOD).foes("tosser", 14, 54).thing("wheel", 53.5, 19, "arms", 1, "size", 3).put(53, 19, HARD);
        p.falls(14, 59, 62.5, 66, 69.5).foes("bat", 27, 64).medal(2, 64, 19).box(72, 0, 5, 12, WOOD).thing("check", 73.5, 12).thing("rail", 78, 12, "points", "0,0;7,-5;14,-5;18,0").thing("rail", 101, 12, "points", "0,0;6,-4;12,-2").medal(3, 99, 14).box(116, 0, 14, 9, WOOD).thing("goal", 123.5, 9);
        return p.to(13, 5).to(17, 7).to(21, 9).to(25, 11).to(29.5, 11).to(35, 13).to(39, 14).to(43, 15).to(47, 16).to(52, 14).to(60, 15).to(69.5, 15).to(74, 12).to(85, 7).to(98, 13).to(107, 8).to(118, 9).to(123.5, 10);
    }
    static Pen attic2() {
        Pen p = pen("attic2", "The Ups and Downs", 300).cave("Chimney", "volcano", 40, 90, 3, 87, 1).thing("start", 4.5, 3); int y = 6; for (int k = 0; k < 11; k++) { int x = k % 2 == 0 ? 12 + k % 3 : 18 + k % 3; p.row(x, y, k % 4 == 3 ? "AAAA" : k % 4 == 1 ? "====" : k % 4 == 2 ? "oooo" : "===="); if (k % 4 == 0 && k > 0) p.foes("bat", y + 9, x + 2); if (k == 3) p.medal(1, 33, y + 3).row(32, y + 1, "=="); if (k == 6) p.medal(2, 6, y + 2).row(5, y, "=="); p.to(x + 2, y + 1); if (k < 10) y += 3; }
        p.box(8, y + 3, 24, 1, GROUND).box(18, y + 3, 4, 1, PLANK).thing("check", 14.5, y + 4).to(20, y + 4); y += 4; p.thing("spring", 28.5, y, "power", ".62").row(20, y + 9, "=======").to(28.5, y).to(22, y + 10); y += 10; for (int k = 0; k < 8; k++) { int x = k % 2 == 0 ? 15 : 21; p.row(x, y + 2, k % 2 == 0 ? "oooo" : k == 3 ? "AAAA" : "===="); p.to(x + 2, y + 3); y += 3; if (k == 4) p.medal(3, 34, y + 1).row(33, y - 1, "=="); }
        p.box(8, y + 3, 24, 1, GROUND).box(17, y + 3, 5, 1, PLANK).to(19.5, y + 4).thing("goal", 26.5, y + 4).to(26.5, y + 5);
        return p;
    }
    static Pen attic3() {
        Pen p = pen("attic3", "Lights, Camera, Traction", 400).area("Finale", "neon", 230, 34, 2).ground(0, 20, 6).thing("start", 4.5, 6).row(14, 6, ">>").thing("rail", 21, 9, "points", "0,0;8,-3;16,-3;22,2").ground(48, 58, 8).foes("spiker", 8, 53).thing("cannon", 56.5, 8, "aim", 55, "power", ".55", "turn", 0).medal(1, 63, 14.5).hint(1, 0, 0, 54, 8, 9).hint(1, 0, 0, 56.5, 8).box(70, 0, 8, 12, GROUND).foes("tosser", 12, 75).row(80, 13, "AAA").row(85, 14, "BBB").row(90, 15, "AAA").foes("bat", 26, 88).box(95, 0, 6, 14, GROUND).thing("check", 96.5, 14);
        p.thing("zone", 102, 0, "kind", "wind", "w", 5, "h", 24, "push", ".006").box(108, 0, 8, 22, GROUND).foes("roly", 22, 113).medal(2, 104.5, 28).ground(116, 160, 4).thing("hill", 116, 22, "points", "0,0;12,-6;22,-10;36,-12;44,-17").foes("stump", 13, 140).row(162, 4, ">>").ground(160, 176, 4).thing("loop", 170, 4, "size", 4).medal(3, 170, 7.2).row(178, 5, "nn").row(183, 7, "nn").row(188, 9, "nn").row(193, 11, "dddd").ground(200, 230, 8).foes("fizz", 8, 206).thing("goal", 218.5, 8).deco(0, 230, 91, CABLE, SCREEN).back(5, 13, "tv", "gear");
        return p.to(18, 6).to(30, 6.5).to(50, 8).to(56.5, 8).to(72, 12).to(81, 14).to(86, 15).to(91, 16).to(97, 14).to(105, 20).to(110, 22).to(128, 16).to(150, 10).to(166, 4).to(175, 4).to(178.5, 6).to(184, 8).to(189, 10).to(195, 12).to(203, 8).to(218.5, 9);
    }

    // ================================================================ badge trials: short, and only with the badge you're after
    private static Pen trial(String id, String name, Badge b, String theme, int w, int h) { Pen p = pen("trial_" + id, name, 60).area("Trial", theme, w, h, 1); p.badge = b; return p.thing("start", 3.5, 6); }
    static Pen[] trials() {
        return new Pen[]{
            trial("float", "Umbrella trial", Badge.FLOAT, "meadow", 60, 24).ground(0, 10, 6).sign(6.5, 6, "Hold {JUMP} on the way down.").ground(24, 28, 6).row(12, 9, "cccccccccc").ground(42, 60, 6).row(30, 9, "cccccccccc").thing("goal", 51.5, 6).to(9, 6).to(26, 6).to(43, 6).to(51.5, 7),
            trial("dash", "Dash trial", Badge.DASH, "desert", 90, 20).ground(0, 30, 6).sign(6.5, 6, "Run! It gets faster sooner.").ground(41, 62, 6).box(50, 6, 1, 2, HARD).row(32, 9, "ccccccc").ground(73, 90, 6).thing("goal", 82.5, 6).to(28, 6).to(43, 6).to(61, 6).to(75, 6).to(82.5, 7),
            trial("guard", "Trampoline trial", Badge.GUARD, "deep", 60, 26).ground(0, 12, 6).sign(6.5, 6, "Go on, jump in. Once.").ground(18, 40, 14).row(13, 8, "cccc").ground(40, 60, 6).foes("stump", 14, 30).thing("goal", 51.5, 6).to(11, 6).to(20, 14).to(42, 6).to(51.5, 7),
            trial("climb", "Climbing trial", Badge.CLIMB, "snow", 50, 40).ground(0, 18, 6).sign(6.5, 6, "Jump at the wall, then {JUMP} again while you hold on: straight up.").ground(18, 26, 13).ground(26, 34, 20).ground(34, 50, 27).row(15, 10, "cc").row(23, 17, "cc").row(31, 24, "cc").thing("goal", 43.5, 27).to(17, 6).to(20, 13).to(25, 13).to(28, 20).to(33, 20).to(36, 27).to(43.5, 28),
            trial("leap", "Big leap trial", Badge.LEAP, "cave", 50, 40).ground(0, 16, 6).sign(6.5, 6, "Crouch first. Then jump.").ground(16, 24, 13).ground(24, 32, 20).ground(32, 50, 27).thing("goal", 42.5, 27).to(14, 6).to(18, 13).to(22, 13).to(26, 20).to(30, 20).to(34, 27).to(42.5, 28),
            trial("magnet", "Magnet trial", Badge.MAGNET, "night", 70, 22).ground(0, 70, 6).sign(6.5, 6, "Just walk by. They'll come.").box(14, 11, 40, 1, GLASS).row(14, 8, "cccccccccccccccccccccccccccccccccccccccc").row(14, 9, "cccccccccccccccccccccccccccccccccccccccc").foes("spiker", 6, 30, 44).thing("goal", 62.5, 6).to(40, 6).to(62.5, 7),
            trial("puff", "Puff trial", Badge.PUFF, "sky", 70, 30).ground(0, 10, 6).sign(6.5, 6, "Three more jumps. In the air!").ground(24, 28, 9).ground(41, 45, 13).row(12, 11, "cccccccc").row(30, 15, "cccccccc").ground(55, 70, 6).thing("goal", 63.5, 6).to(9, 6).to(26, 9).to(43, 13).to(57, 6).to(63.5, 7),
            trial("twin", "Double shot trial", Badge.TWIN, "neon", 70, 20).ground(0, 70, 6).sign(6.5, 6, "Twice as many shots at once.").row(10, 9, "p").in(10, 9, "fire").foes("spiker", 6, 22, 25, 28, 34, 37, 46, 49).foes("tosser", 6, 42).thing("goal", 62.5, 6).to(10.5, 6).to(30, 6).to(45, 6).to(62.5, 7)};
    }
    private Lands() {}
}
