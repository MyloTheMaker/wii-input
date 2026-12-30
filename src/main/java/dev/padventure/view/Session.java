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
    public int players = 1;
    public Session(App app, Adventure adv, Save save, int slot) { this.app = app; this.adv = adv; this.save = save; this.slot = slot; save.adventure = adv.id; save.renew(adv); }
    static <T> void at(java.util.List<T> l, int i, T v, T none) { while (l.size() <= i) l.add(none); l.set(i, v); }
    public int who(int i) { return i < save.who.size() ? save.who.get(i) : i; }
    public Badge badge(int i) { try { return i < save.badge.size() ? Badge.valueOf(save.badge.get(i)) : Badge.NONE; } catch (IllegalArgumentException e) { return Badge.NONE; } }
    public Power power(int i) { try { return i < save.power.size() ? Power.valueOf(save.power.get(i)) : Power.SMALL; } catch (IllegalArgumentException e) { return Power.SMALL; } }
    public String reserve(int i) { return i < save.reserve.size() ? save.reserve.get(i) : ""; }
    public World world() { save.world = Math.max(0, Math.min(adv.worlds.size() - 1, save.world)); return adv.worlds.get(save.world); }
    public Sim start(Level l, Sim.Back b) {
        Sim s = new Sim(l, b, players);
        s.lives = save.lives; s.coins = save.coins; s.score = save.score;
        for (Player p : s.players) { p.who = who(p.slot); p.badge = badge(p.slot); p.power = power(p.slot); p.reserve = reserve(p.slot); }
        return s;
    }
    public void keep(Sim s) { save.lives = s.lives; save.coins = s.coins; save.score = s.score; for (Player p : s.players) { at(save.power, p.slot, p.power.name(), "SMALL"); at(save.reserve, p.slot, p.reserve, ""); } }
    public void store() { app.save(slot, save); }
}
