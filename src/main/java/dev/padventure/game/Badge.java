package dev.padventure.game;

/** One extra trick each player can bring along. */
public enum Badge {
    NONE("No badge", "Just you"), FLOAT("Umbrella", "Hold jump to float down slowly"), CLIMB("Wall climber", "The first wall jump goes straight up"), MAGNET("Magnet", "Coins come to you"),
    LEAP("Big leap", "Jump out of a crouch to go very high"), DASH("Dash shoes", "Run faster, sooner"), PUFF("Puff", "Three more little jumps in the air"), GUARD("Trampoline", "Falling into a hole throws you back up, once"),
    TWIN("Double shot", "Throw twice as many embers, frost balls and bombs"), BATTERY("Backup battery", "Start every try big"), SEEKER("Medal compass", "Points at the nearest medal you don't have");
    public final String title, about;
    Badge(String t, String a) { title = t; about = a; }
}
