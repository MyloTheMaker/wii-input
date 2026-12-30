package dev.padventure.client;

import dev.padventure.Padventure;
import dev.padventure.game.Save;
import dev.padventure.game.Sim;
import dev.padventure.view.EditView;
import dev.padventure.view.MapView;
import dev.padventure.view.PadsView;
import dev.padventure.view.PlayView;
import dev.padventure.view.Session;
import dev.padventure.view.TitleView;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;

/** Only for the automatic check on GitHub: opens the game, plays a little with a made-up controller and takes pictures. */
final class Check {
    private static int step, wait = 60; private static GameScreen g;
    static void start() { ClientTickEvents.END_CLIENT_TICK.register(mc -> { try { tick(mc); } catch (Throwable e) { Padventure.LOG.error("CHECK failed", e); mc.stop(); } }); }
    private static void shot(Minecraft mc, String n) { Screenshot.grab(mc.gameDirectory, n + ".png", mc.getMainRenderTarget(), c -> { }); Padventure.LOG.info("CHECK {} moments {} controllers {} view {}", n, g == null ? 0 : g.moments, g == null ? "" : g.pads.all.stream().map(p -> p.title() + "/" + p.layout).toList(), g == null || g.app.top() == null ? "" : g.app.top().getClass().getSimpleName()); }
    private static void file(Minecraft mc, String n) throws java.io.IOException { java.nio.file.Files.writeString(mc.gameDirectory.toPath().resolve(n), "go"); }
    private static void tick(Minecraft mc) throws Exception {
        if (wait-- > 0) return;
        switch (step++) {
            case 0 -> { if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) { step = 0; wait = 20; return; } shot(mc, "0-minecraft"); PadClient.open(mc.screen); g = (GameScreen) mc.screen; wait = 100; }
            case 1 -> { shot(mc, "1-title"); g.app.open(new PadsView()); file(mc, "pad-go"); wait = 90; }
            case 2 -> { shot(mc, "2-controllers"); g.app.pop(); Session s = new Session(g.app, g.app.demo(), new Save(), -1); s.save.seen.add("intro"); g.app.open(new MapView(s)); wait = 50; }
            case 3 -> { shot(mc, "3-map"); g.app.pop(); play("press", 0, 6, 4); wait = 70; }
            case 4 -> { shot(mc, "4-play"); file(mc, "pad-play"); wait = 60; }
            case 5 -> { var p = ((PlayView) g.app.top()).sim.players.get(0); Padventure.LOG.info("CHECK walked to {} {}", p.x, p.y); shot(mc, "5-walked"); if (p.x < 8) throw new IllegalStateException("The controller didn't move anybody"); g.app.pop(); play("deep", 0, 40, 12); wait = 80; }
            case 6 -> { shot(mc, "6-water"); g.app.pop(); var v = dev.padventure.game.Adventure.read("check", g.app.demo().write()); var l = v.levels.get("scenes"); var a = l.areas.get(0); int t = l.block("minecraft:diamond_block"); for (int i = 0; i < 5; i++) a.set(0, 10 + i, 9, t); EditView e = new EditView(v, l); g.app.open(e); wait = 40; }
            case 7 -> { shot(mc, "7-edit"); g.app.top().key(258, 0); wait = 50; }
            case 8 -> { shot(mc, "8-edit3d"); g.app.pop(); play("outlet", 1, 14, 4); wait = 110; }
            case 9 -> { shot(mc, "9-boss"); g.app.pop(); Padventure.LOG.info("CHECK blocks {}", g.blocks("oak").size()); mc.keyboardHandler.keyPress(mc.getWindow().getWindow(), 256, 0, 1, 0); wait = 30; }
            case 10 -> { Padventure.LOG.info("CHECK back at {}", mc.screen == null ? "nothing" : mc.screen.getClass().getSimpleName()); Padventure.LOG.info("CHECK finished"); mc.stop(); }
            default -> wait = 1000;
        }
    }
    private static void play(String level, int area, float x, float y) { Session s = new Session(g.app, g.app.demo(), new Save(), -1); s.save.power.add("FIRE"); g.app.open(new PlayView(g.app.demo().levels.get(level), "Test", s, 0, new Sim.Back(area, x, y, 0), (a, b) -> { })); }
}
