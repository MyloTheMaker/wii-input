package dev.padventure;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Padventure {
    public static final String ID = "padventure";
    public static final Logger LOG = LoggerFactory.getLogger("Padventure");
    public static ResourceLocation id(String s) { return ResourceLocation.fromNamespaceAndPath(ID, s); }
    private Padventure() {}
}
