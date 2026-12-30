package dev.padventure.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Everything there is to win: characters, badges, hats and trails, and how to get each. What's been won stays, in every save. */
public final class Unlock {
    public static final String[] HATS = {"No hat", "Party hat", "Bucket", "Traffic cone", "Headphones", "Chef hat", "Wizard hat", "Antenna", "Halo", "Crown"};
    public static final String[] TRAILS = {"No trail", "Sparks", "Bubbles", "Hearts", "Notes", "Pixels", "Rainbow"};
    /** what it is, like "who:3", "badge:DASH", "hat:2" or "trail:1" */
    public final String id, kind, title, how;
    public final int number;
    /** a level that has to be beaten, how many medals it takes, or what it costs in the shop; 0 or "" for none */
    private final String level; private final int medals; public final int price;
    private Unlock(String kind, int number, String title, String how, String level, int medals, int price) { this.kind = kind; this.number = number; this.title = title; this.how = how; this.level = level; this.medals = medals; this.price = price; id = kind + ":" + (kind.equals("badge") ? Badge.values()[number].name() : number); }

    public static final List<Unlock> ALL = new ArrayList<>();
    private static void add(String kind, int n, String how, String level, int medals, int price) { ALL.add(new Unlock(kind, n, switch (kind) { case "who" -> Player.WHO[n]; case "badge" -> Badge.values()[n].title; case "hat" -> HATS[n]; default -> TRAILS[n]; }, how, level, medals, price)); }
    static {
        add("who", 0, "Always here", "", 0, 0); add("who", 1, "Always here", "", 0, 0);
        String[] boss = {"fuse", "dustfort", "drain", "icefort", "gearfort", "manor", "windfort", "outlet"}, who = {"Surge", "Dusty Driller", "Captain Clog", "Frostbyte", "Gearhead", "Madame Blackout", "Major Gust", "Lord Unplug"};
        for (int i = 0; i < 8; i++) add("who", i + 2, "Beat " + who[i] + " in world " + (i + 1), boss[i] + "_boss", 0, 0);
        add("who", 10, "Collect 40 medals", "", 40, 0); add("who", 11, "Collect 90 medals", "", 90, 0);
        add("badge", 0, "Always here", "", 0, 0);
        Badge[] b = {Badge.FLOAT, Badge.DASH, Badge.GUARD, Badge.CLIMB, Badge.LEAP, Badge.MAGNET, Badge.PUFF, Badge.TWIN};
        for (int i = 0; i < 8; i++) add("badge", b[i].ordinal(), "Badge house in world " + (i + 1), "trial_" + b[i].name().toLowerCase(), 0, 0);
        add("badge", Badge.SEEKER.ordinal(), "Medal shop", "", 0, 6); add("badge", Badge.BATTERY.ordinal(), "Medal shop", "", 0, 10);
        add("hat", 0, "Always here", "", 0, 0); add("hat", 1, "Beat your first level", "press", 0, 0); add("hat", 2, "Medal shop", "", 0, 3); add("hat", 3, "Medal shop", "", 0, 4); add("hat", 4, "Coin rush in world 2", "-", 0, 0); add("hat", 5, "Collect 20 medals", "", 20, 0); add("hat", 6, "Coin rush in world 6", "-", 0, 0); add("hat", 7, "Medal shop", "", 0, 7); add("hat", 8, "Collect 70 medals", "", 70, 0); add("hat", 9, "Finish the story", "outlet_boss", 0, 0);
        add("trail", 0, "Always here", "", 0, 0); add("trail", 1, "Collect 10 medals", "", 10, 0); add("trail", 2, "Coin rush in world 4", "-", 0, 0); add("trail", 3, "Medal shop", "", 0, 5); add("trail", 4, "Medal shop", "", 0, 8); add("trail", 5, "Coin rush in world 8", "-", 0, 0); add("trail", 6, "Beat everything in the Attic", "attic3", 0, 0);
    }
    public static Unlock of(String id) { for (Unlock u : ALL) if (u.id.equals(id)) return u; return null; }
    public static List<Unlock> in(String kind) { List<Unlock> l = new ArrayList<>(); for (Unlock u : ALL) if (u.kind.equals(kind)) l.add(u); return l; }
    public boolean free() { return price == 0 && medals == 0 && level.isEmpty(); }
    /** has this save done what it takes? Shop things and rush prizes come another way */
    private boolean earned(Save s) { return price == 0 && !level.equals("-") && (level.isEmpty() || (s.bits(level) & 3) != 0) && s.medals() >= medals; }
    /** Everything new that this save has earned. Adds it to what's there. */
    public static List<Unlock> look(Save s, Set<String> have) { List<Unlock> l = new ArrayList<>(); for (Unlock u : ALL) if (!u.free() && u.earned(s) && have.add(u.id)) l.add(u); return l; }
    public static boolean has(Set<String> have, String kind, int n) { for (Unlock u : ALL) if (u.kind.equals(kind) && u.number == n) return u.free() || have.contains(u.id); return true; }
}
