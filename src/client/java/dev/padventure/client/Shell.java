package dev.padventure.client;

import com.mojang.realmsclient.RealmsMainScreen;
import dev.padventure.Padventure;
import java.lang.reflect.Field;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;

/** What's playable here: this game, and Encore Edition when it's installed. Whatever would lead to an ordinary Minecraft world leads back here. */
public final class Shell {
    private static final String TITLE = "dev.rhythmmod.client.EncoreTitle";
    private static GameScreen game;
    /** we're over in Encore Edition */
    static boolean encore;
    private static boolean leaving;

    static GameScreen game() { if (game == null) game = new GameScreen(); return game; }
    static void forget() { game = null; }
    static GameScreen now() { return game; }
    public static boolean ours(Screen s) { return s instanceof GameScreen; }
    public static String title() { return encore ? "Padventure: Encore Edition" : "Padventure"; }
    static boolean hasEncore() { return FabricLoader.getInstance().isModLoaded("rhythmmod"); }

    /** Which screen really comes up when Minecraft wants to show one. */
    public static Screen instead(Minecraft mc, Screen s) {
        if (s == null) return mc.level == null ? home(mc) : null;
        if (s.getClass() == TitleScreen.class) return home(mc);
        if (s.getClass().getName().equals(TITLE)) return encore ? s : home(mc);
        if (s instanceof SelectWorldScreen || s instanceof CreateWorldScreen || s instanceof JoinMultiplayerScreen || s instanceof SafetyScreen || s instanceof RealmsMainScreen) { back(mc); return game(); }
        return s;
    }
    private static Screen home(Minecraft mc) { if (encore) { Screen s = title(mc); if (s != null) return s; back(mc); } return game(); }
    private static Screen title(Minecraft mc) { try { return (Screen) Class.forName(TITLE).getConstructor().newInstance(); } catch (ReflectiveOperationException | LinkageError e) { Padventure.LOG.warn("Can't open Encore Edition", e); return null; } }

    static void openEncore(Minecraft mc) { if (!hasEncore()) return; encore = true; Screen s = title(mc); if (s == null) { encore = false; return; } mc.setScreen(s); mc.updateTitle(); }
    private static void back(Minecraft mc) {
        if (!encore) return;
        encore = false; mc.updateTitle();
        // its menu music would go on otherwise
        try { Field f = Class.forName("dev.rhythmmod.client.Theme").getDeclaredField("wanted"); f.setAccessible(true); f.setBoolean(null, false); } catch (ReflectiveOperationException | LinkageError e) { Padventure.LOG.warn("Encore's music doesn't stop: {}", e.toString()); }
    }
    /** Encore's menu, with a way back here where the ordinary worlds were. */
    static void tidy(Screen s, Iterable<AbstractWidget> all) {
        if (!s.getClass().getName().equals(TITLE)) return;
        for (AbstractWidget w : all) switch (w.getMessage().getString()) {
            case "Singleplayer" -> { w.setMessage(Component.literal("Padventure")); try { Field f = w.getClass().getDeclaredField("what"); f.setAccessible(true); f.set(w, "Back to the platformer"); } catch (ReflectiveOperationException e) { /* then it keeps its old line */ } }
            case "Multiplayer" -> w.active = false;
            case "Realms", "Normal menu" -> w.visible = false;
            default -> { }
        }
    }
    /** Nobody ends up in any other world, whichever way they got there. */
    static void tick(Minecraft mc) {
        if (mc.level == null) { leaving = false; return; }
        if (leaving || encore && stage(mc)) return;
        leaving = true; Padventure.LOG.info("Leaving a world that isn't part of the game");
        mc.tell(() -> { if (mc.level == null) return; mc.level.disconnect(); mc.disconnect(); mc.setScreen(game()); });
    }
    /** the one world Encore Edition builds for its songs */
    private static boolean stage(Minecraft mc) { var s = mc.getSingleplayerServer(); return s != null && s.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("encore_stage"); }
    private Shell() {}
}
