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
            case 0 -> { if (!(mc.screen instanceof GameScreen) || mc.getOverlay() != null) { step = 0; wait = 20; if (++tries > 90) throw new IllegalStateException("It didn't open by itself, but " + mc.screen); return; } g = (GameScreen) mc.screen; wait = 100; }
            case 1 -> { shot(mc, "1-title"); g.app.open(new PadsView()); file(mc, "pad-go"); wait = 90; }
            case 2 -> { shot(mc, "2-controllers"); g.app.pop(); Session s = new Session(g.app, g.app.demo(), new Save(), -1); s.save.seen.add("intro"); g.app.open(new MapView(s)); wait = 50; }
            case 3 -> { shot(mc, "3-map"); g.app.pop(); play("press", 0, 6, 4); wait = 70; }
            case 4 -> { shot(mc, "4-play"); file(mc, "pad-play"); wait = 60; }
            case 5 -> { var p = ((PlayView) g.app.top()).sim.players.get(0); Padventure.LOG.info("CHECK walked to {} {}", p.x, p.y); shot(mc, "5-walked"); if (p.x < 8) throw new IllegalStateException("The controller didn't move anybody"); g.app.pop(); play("deep", 0, 40, 12); wait = 80; }
            case 6 -> { shot(mc, "6-water"); g.app.pop(); var v = dev.padventure.game.Adventure.read("check", g.app.demo().write()); var l = v.levels.get("scenes"); var a = l.areas.get(0); int t = l.block("minecraft:diamond_block"); for (int i = 0; i < 5; i++) a.set(0, 10 + i, 9, t); EditView e = new EditView(v, l); g.app.open(e); wait = 40; }
            case 7 -> { shot(mc, "7-edit"); g.app.top().key(258, 0); wait = 50; }
            case 8 -> { shot(mc, "8-edit3d"); g.app.pop(); play("outlet_boss", 0, 14, 4); wait = 110; }
            case 9 -> { shot(mc, "9-boss"); g.app.pop(); Padventure.LOG.info("CHECK blocks {} title {}", g.blocks("oak").size(), Shell.title()); g.app.open(new dev.padventure.view.CollectionView()); wait = 30; }
            case 10 -> { shot(mc, "10-collection"); g.app.pop(); g.system(); wait = 30; }
            case 11 -> { shot(mc, "11-settings"); must(mc, "OptionsScreen"); mc.screen.onClose(); wait = 20; }
            case 12 -> { must(mc, "GameScreen"); mc.setScreen(new net.minecraft.client.gui.screens.worldselection.SelectWorldScreen(null)); must(mc, "GameScreen"); mc.setScreen(new TitleScreen()); must(mc, "GameScreen"); mc.setScreen(null); must(mc, "GameScreen"); mc.setScreen(new net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen(new TitleScreen())); must(mc, "GameScreen"); Padventure.LOG.info("CHECK no way into Minecraft"); if (!Shell.hasEncore()) { Padventure.LOG.info("CHECK Encore isn't here"); step = 19; } wait = 20; }
            case 13 -> { g.openEncore(); must(mc, "EncoreTitle"); wait = 160; }
            case 14 -> { shot(mc, "14-encore"); press(mc, "Weeks"); tries = 0; wait = 200; }
            case 15 -> { if (mc.level == null || mc.screen == null || mc.getOverlay() != null) { step = 15; wait = 20; if (++tries > 150) throw new IllegalStateException("Encore's stage never came: " + mc.screen); return; } Padventure.LOG.info("CHECK on Encore's stage with {}", mc.screen.getClass().getSimpleName()); wait = 100; }
            case 16 -> { shot(mc, "16-weeks"); if (mc.level == null) throw new IllegalStateException("Thrown off Encore's stage"); mc.screen.onClose(); wait = 100; }
            case 17 -> { if (mc.level != null && mc.screen != null && ++tries < 170) { Padventure.LOG.info("CHECK closing {}", mc.screen.getClass().getSimpleName()); mc.screen.onClose(); step = 17; wait = 80; return; } shot(mc, "17-encore-again"); must(mc, "EncoreTitle"); press(mc, "Padventure"); wait = 60; }
            case 18 -> { must(mc, "GameScreen"); shot(mc, "18-back"); Shell.encore = false; mc.createWorldOpenFlows().openWorld("encore_stage", () -> { }); tries = 0; wait = 300; }
            case 19 -> { if (Shell.hasEncore()) { if (mc.level != null || !(mc.screen instanceof GameScreen)) { step = 19; wait = 20; if (++tries > 60) throw new IllegalStateException("A world stayed open: " + mc.screen); return; } Padventure.LOG.info("CHECK other worlds close by themselves"); } wait = 10; }
            case 20 -> { Padventure.LOG.info("CHECK finished"); mc.stop(); }
            default -> wait = 1000;
        }
    }
    private static int tries;
    private static void must(Minecraft mc, String n) { if (n.equals("OptionsScreen") && mc.screen instanceof net.minecraft.client.gui.screens.options.OptionsScreen) return; String is = mc.screen == null ? "nothing" : mc.screen.getClass().getSimpleName(); if (!is.equals(n)) throw new IllegalStateException(is + " instead of " + n); }
    private static void press(Minecraft mc, String n) { for (var w : net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(mc.screen)) if (w.getMessage().getString().equals(n) && w instanceof net.minecraft.client.gui.components.AbstractButton b) { b.onPress(); return; } throw new IllegalStateException("No button " + n); }
    private static void play(String level, int area, float x, float y) { Session s = new Session(g.app, g.app.demo(), new Save(), -1); s.save.power.add("FIRE"); g.app.open(new PlayView(g.app.demo().levels.get(level), "Test", s, 0, new Sim.Back(area, x, y, 0), (a, b) -> { })); }
}
