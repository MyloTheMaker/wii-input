package dev.padventure.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

public final class PadClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(Shell::tick);
        ScreenEvents.AFTER_INIT.register((mc, s, w, h) -> Shell.tidy(s, Screens.getButtons(s)));
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> { if (Shell.now() != null) Shell.now().end(); });
        if (System.getProperty("padventure.demo") != null) Check.start();
    }
}
