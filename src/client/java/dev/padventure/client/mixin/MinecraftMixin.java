package dev.padventure.client.mixin;

import com.mojang.blaze3d.platform.Window;
import dev.padventure.client.Shell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Minecraft is only the machine underneath: its menu never shows, its window has our name, and it draws as fast as it's allowed to. */
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow @Final private Window window;
    @Shadow public Screen screen;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen padventure$instead(Screen s) { return Shell.instead((Minecraft) (Object) this, s); }

    @Inject(method = "createTitle", at = @At("HEAD"), cancellable = true, require = 0)
    private void padventure$title(CallbackInfoReturnable<String> c) { c.setReturnValue(Shell.title()); }

    /** menus are held at 60 pictures a second, but this isn't a menu */
    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true, require = 0)
    private void padventure$fast(CallbackInfoReturnable<Integer> c) { if (Shell.ours(screen)) c.setReturnValue(window.getFramerateLimit()); }
}
