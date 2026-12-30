package dev.padventure.view;

import dev.padventure.game.Adventure;
import dev.padventure.game.Badge;
import dev.padventure.game.Level;
import dev.padventure.game.Player;
import dev.padventure.game.Power;
import dev.padventure.game.Save;
import dev.padventure.game.Sim;
import dev.padventure.game.World;

/** An adventure being played: who's in it, and how far they are. */
public final class Session {
    public final App app; public final Adventure adv; public final Save save; public final int slot;
    public int players = 1; private boolean own;
    /** an adventure that isn't the story: it has a save of its own, next to the three */
    public static Session own(App app, Adventure a) { Save s = app.saveOf(a.id); Session o = new Session(app, a, s == null ? new Save() : s, -1); o.own = true; return o; }
    public Session(App app, Adventure adv, Save save, int slot) { this.app = app; this.adv = adv; this.save = save; this.slot = slot; save.adventure = adv.id; save.renew(adv); }
    static <T> void at(java.util.List<T> l, int i, T v, T none) { while (l.size() <= i) l.add(none); l.set(i, v); }
    public int who(int i) { return i < save.who.size() ? save.who.get(i) : i; }
    public Badge badge(int i) { try { return i < save.badge.size() ? Badge.valueOf(save.badge.get(i)) : Badge.NONE; } catch (IllegalArgumentException e) { return Badge.NONE; } }
    /** something that was won: nobody can bring what isn't theirs yet */
    public boolean has(String kind, int n) { return dev.padventure.game.Unlock.has(app.won(), kind, n); }
    public int hat(int i) { return i < save.hat.size() && has("hat", save.hat.get(i)) ? save.hat.get(i) : 0; }
    public int trail(int i) { return i < save.trail.size() && has("trail", save.trail.get(i)) ? save.trail.get(i) : 0; }
    /** the badge a trial lends to everybody */
    public Badge lent;
    public Power power(int i) { try { return i < save.power.size() ? Power.valueOf(save.power.get(i)) : Power.SMALL; } catch (IllegalArgumentException e) { return Power.SMALL; } }
    public String reserve(int i) { return i < save.reserve.size() ? save.reserve.get(i) : ""; }
    public World world() { save.world = Math.max(0, Math.min(adv.worlds.size() - 1, save.world)); return adv.worlds.get(save.world); }
    public Sim start(Level l, Sim.Back b) {
        Sim s = new Sim(l, b, players);
        s.lives = save.lives; s.coins = save.coins; s.score = save.score;
        for (Player p : s.players) { p.who = who(p.slot); p.badge = lent != null ? lent : badge(p.slot); p.power = lent != null ? lent == Badge.TWIN ? Power.FIRE : Power.BIG : power(p.slot); p.reserve = lent != null ? "" : reserve(p.slot); p.hat = hat(p.slot); p.trail = trail(p.slot); if (p.badge == Badge.BATTERY && p.power == Power.SMALL) p.power = Power.BIG; if (lent != null) p.hat = p.trail = 0; }
        return s;
    }
    public void keep(Sim s) { save.lives = s.lives; save.coins = s.coins; save.score = s.score; if (lent == null) for (Player p : s.players) { at(save.power, p.slot, p.power.name(), "SMALL"); at(save.reserve, p.slot, p.reserve, ""); } }
    public void store() { if (own) app.saveOf(adv.id, save); else app.save(slot, save); }
}
