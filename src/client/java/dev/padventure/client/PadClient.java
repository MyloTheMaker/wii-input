package dev.padventure.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.padventure.Padventure;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class PadClient implements ClientModInitializer {
    /** the game goes on where it was when you come back */
    private static GameScreen game;
    static void open(Screen from) { Minecraft mc = Minecraft.getInstance(); if (game == null) game = new GameScreen(); game.from = from; mc.setScreen(game); }
    static void forget() { game = null; }

    @Override public void onInitializeClient() {
        Padventure.open = () -> open(null);
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.padventure.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F9, "key.categories.padventure"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (key.consumeClick()) if (mc.screen == null) open(null); });
        // a button in the corner of the main menu and the pause menu. Encore Edition's own main menu is a TitleScreen too
        ScreenEvents.AFTER_INIT.register((mc, s, w, h) -> {
            if (s instanceof TitleScreen || s instanceof PauseScreen) Screens.getButtons(s).add(Button.builder(Component.literal("Padventure"), b -> open(s)).bounds(4, 4, 74, 18).build());
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> { if (game != null) game.end(); });
        if (System.getProperty("padventure.demo") != null) Check.start();
    }
}
