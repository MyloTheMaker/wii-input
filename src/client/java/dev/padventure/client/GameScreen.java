package dev.padventure.client;

import com.mojang.blaze3d.platform.Window;
import dev.padventure.Padventure;
import dev.padventure.pad.Pads;
import dev.padventure.view.App;
import dev.padventure.view.Host;
import dev.padventure.view.TitleView;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.EmptyBlockGetter;
import org.lwjgl.glfw.GLFW;

/** The window between Minecraft and the game. */
public final class GameScreen extends Screen implements Host {
    final Pads pads = new Pads(); final Sounds sounds = new Sounds(); final Devices devices = new Devices(pads); private final McGfx gfx = new McGfx(); final App app;
    private long last; private double due; private boolean closing, shown, away; private static long stumbled; private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("padventure");
    /** how many of its moments went by, for the check */
    int moments;

    GameScreen() { super(Component.literal("Padventure")); app = new App(this, pads); app.open(new TitleView()); }
    @Override protected void init() { if (!shown) { shown = true; closing = false; last = 0; due = 0; away = false; app.reopened(); gfx.forget(); icon(); if (app.cfg.direct) devices.start(); minecraft.getMusicManager().stopPlaying(); } }
    @Override public void removed() { if (!shown) return; shown = false; if (away) app.cfg.save(pads); else app.closed(); sounds.stop(); devices.stop(); }
    void end() { if (shown) removed(); }
    /** only to the settings underneath: everything stays as it is */
    private void aside(Screen s) { away = true; minecraft.setScreen(s); }
    @Override public void onClose() { }
    @Override public boolean isPauseScreen() { return true; }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void renderBackground(GuiGraphics g, int x, int y, float p) { }

    @Override public void render(GuiGraphics g, int x, int y, float p) {
        if (minecraft.getOverlay() != null && last == 0) { g.fill(0, 0, width, height, 0xFF141A33); return; } // still loading
        long now = System.nanoTime(); double dt = last == 0 ? 0 : Math.min(.1, (now - last) / 1e9); last = now; due += dt * 60;
        float k = k(); app.ui.mx = (float) minecraft.mouseHandler.xpos() * k; app.ui.my = (float) minecraft.mouseHandler.ypos() * k;
        try {
            for (int i = 0; due >= 1 && i < 6 && !closing; i++) { due--; pads.look(devices.poll()); app.tick(); moments++; }
            if (due > 6) due = 0;
            if (closing) return;
            gfx.begin(g); try { app.draw(gfx, (float) Math.min(1, due)); } finally { gfx.end(); }
        } catch (RuntimeException e) { // start over once; if that doesn't help, say so properly
            Padventure.LOG.error("Padventure stumbled", e); if (stumbled != 0 && now - stumbled < 30_000_000_000L) throw e; stumbled = now; Shell.forget(); minecraft.setScreen(Shell.game()); return;
        }
        sounds.frame((float) dt);
        if (minecraft.getMusicManager() != null && minecraft.level == null) minecraft.getMusicManager().stopPlaying();
        if (app.cfg.direct != devices.on()) { if (app.cfg.direct) devices.start(); else devices.stop(); }
    }
    /** from the mouse's own units to the game's points */
    private float k() { Window w = minecraft.getWindow(); return w.getWidth() / (float) Math.max(1, w.getScreenWidth()) / McGfx.scale(w); }
    private float at(double gui) { return (float) (gui * minecraft.getWindow().getGuiScale() / McGfx.scale(minecraft.getWindow())); }

    @Override public boolean mouseClicked(double x, double y, int b) { if (app.busy() || app.top() == null) return true; app.ui.mx = at(x); app.ui.my = at(y); if (!app.top().click(at(x), at(y), b)) { if (b == 0) app.ui.clicked = true; if (b == 1) app.ui.right = true; } return true; }
    @Override public boolean mouseReleased(double x, double y, int b) { if (app.top() != null) app.top().release(at(x), at(y), b); return true; }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) { if (app.top() != null) app.top().drag(at(x), at(y), b, at(dx), at(dy)); return true; }
    @Override public boolean mouseScrolled(double x, double y, double h, double v) { if (app.top() != null && !app.top().scroll(at(x), at(y), (float) v)) app.ui.wheel += (float) v; return true; }
    @Override public boolean keyPressed(int k, int scan, int mods) { if (!app.busy() && !app.key(k, mods) && k == GLFW.GLFW_KEY_ESCAPE && app.top() != null) { app.sound("back"); app.top().back(); } return true; }
    @Override public boolean charTyped(char c, int mods) { app.typed(c); return true; }

    private static boolean iconed;
    /** our own picture on the window */
    private void icon() {
        if (iconed || Minecraft.ON_OSX) return; iconed = true; java.nio.ByteBuffer px = null;
        try (var in = GameScreen.class.getResourceAsStream("/assets/padventure/icon.png"); var im = com.mojang.blaze3d.platform.NativeImage.read(in); var st = org.lwjgl.system.MemoryStack.stackPush()) {
            int w = im.getWidth(), h = im.getHeight(); px = org.lwjgl.system.MemoryUtil.memAlloc(w * h * 4); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int c = im.getPixelRGBA(x, y); px.put((byte) c).put((byte) (c >> 8)).put((byte) (c >> 16)).put((byte) (c >>> 24)); } px.flip();
            var i = org.lwjgl.glfw.GLFWImage.malloc(1, st); i.position(0).width(w).height(h).pixels(px); GLFW.glfwSetWindowIcon(minecraft.getWindow().getWindow(), i);
        } catch (Exception e) { Padventure.LOG.warn("No window icon: {}", e.toString()); } finally { if (px != null) org.lwjgl.system.MemoryUtil.memFree(px); }
    }

    // ---------------------------------------------------------------- Host
    @Override public void sound(String n, float v, float p) { sounds.play(n, v, p); }
    @Override public void music(String n) { sounds.music(n); }
    @Override public void volume(float m, float s) { sounds.volume(m, s); }
    @Override public Path dir() { return dir; }
    @Override public void quit() { if (closing) return; closing = true; minecraft.stop(); }
    @Override public boolean encore() { return Shell.hasEncore(); }
    @Override public void openEncore() { Shell.openEncore(minecraft); }
    @Override public void system() { aside(new OptionsScreen(this, minecraft.options)); }
    @Override public boolean fullscreen() { return minecraft.getWindow().isFullscreen(); }
    @Override public void fullscreen(boolean on) { minecraft.options.fullscreen().set(on); minecraft.options.save(); }
    @Override public void onFilesDrop(List<Path> l) { app.dropped(l); }
    @Override public void folder(Path p) { Util.getPlatform().openPath(p); }
    @Override public String clipboard(String s) { if (s != null) { Minecraft.getInstance().keyboardHandler.setClipboard(s); return s; } return Minecraft.getInstance().keyboardHandler.getClipboard(); }
    @Override public boolean key(int k) { return GLFW.glfwGetKey(Minecraft.getInstance().getWindow().getWindow(), k) == GLFW.GLFW_PRESS; }
    @Override public List<String> blocks(String find) {
        List<String> l = new ArrayList<>(); String f = find.toLowerCase().trim().replace(' ', '_');
        for (var b : BuiltInRegistries.BLOCK) { String n = BuiltInRegistries.BLOCK.getKey(b).toString(); if (!n.contains(f)) continue; try { if (!b.defaultBlockState().isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) continue; } catch (RuntimeException e) { continue; } l.add(n); if (l.size() >= 600) break; }
        return l;
    }
    @Override public List<String> news() { return devices.news(); }
    @Override public void pair() { devices.pair(); }
    @Override public void log(String s) { Padventure.LOG.warn(s); }
}
