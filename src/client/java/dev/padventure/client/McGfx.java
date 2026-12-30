package dev.padventure.client;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.padventure.Padventure;
import dev.padventure.view.Gfx;
import dev.padventure.view.Mesh;
import dev.padventure.view.Sheet;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;

/** Draws the game with Minecraft's own tools. */
final class McGfx implements Gfx {
    private static final ResourceLocation SHEET_AT = Padventure.id("textures/sheet.png");
    private static final ResourceLocation[] TEX = {SHEET_AT, null, Padventure.id("textures/pip.png"), Padventure.id("textures/moss.png"), Padventure.id("textures/cinder.png"), Padventure.id("textures/juno.png"), Padventure.id("textures/gizmo.png"), Padventure.id("textures/volta.png"), TextureAtlas.LOCATION_BLOCKS};
    private final Minecraft mc = Minecraft.getInstance(); private final Font font = mc.font;
    private final Map<String, float[]> blocks = new HashMap<>();
    GuiGraphics g; private float s = 1; private PlayerSkin skin; private boolean clipped;

    /** screen pixels for each of the game's points: a whole number on big windows, so nothing gets smeared, and halves on small ones, so everything fits */
    static float scale(Window w) { float k = Math.min(w.getHeight() / 270f, w.getWidth() / 480f); return k >= 3 ? (float) Math.floor(k) : Math.max(.5f, (float) Math.floor(k * 2) / 2); }
    void begin(GuiGraphics g) { this.g = g; Window w = mc.getWindow(); s = scale(w); skin = mc.player != null ? mc.player.getSkin() : mc.getSkinManager().getInsecureSkin(mc.getGameProfile()); float k = (float) (s / w.getGuiScale()); g.pose().pushPose(); g.pose().scale(k, k, 1); }
    void end() { unclip(); g.flush(); g.pose().popPose(); }
    void forget() { blocks.clear(); }
    @Override public int w() { return (int) Math.ceil(mc.getWindow().getWidth() / s); }
    @Override public int h() { return (int) Math.ceil(mc.getWindow().getHeight() / s); }
    @Override public boolean slim() { return skin.model() == PlayerSkin.Model.SLIM; }
    private ResourceLocation tex(int t) { return t == YOU ? skin.texture() : TEX[t]; }

    @Override public void mesh(Mesh m, float[] v) {
        g.flush();
        Matrix4f p = new Matrix4f(v[0], v[4], v[8], v[12], v[1], v[5], v[9], v[13], v[2], v[6], v[10], v[14], v[3], v[7], v[11], v[15]);
        RenderSystem.backupProjectionMatrix(); RenderSystem.setProjectionMatrix(p, VertexSorting.DISTANCE_TO_ORIGIN);
        Matrix4fStack ms = RenderSystem.getModelViewStack(); ms.pushMatrix(); ms.identity(); RenderSystem.applyModelViewMatrix();
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        RenderSystem.enableDepthTest(); RenderSystem.depthFunc(GL11.GL_LEQUAL); RenderSystem.depthMask(true); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableCull(); RenderSystem.setShaderColor(1, 1, 1, 1);
        for (int i = 0; i < Mesh.TEX; i++) pile(m.solid[i], i);
        for (int i = 0; i < Mesh.TEX; i++) pile(m.glass[i], i);
        RenderSystem.enableCull();
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        ms.popMatrix(); RenderSystem.applyModelViewMatrix(); RenderSystem.restoreProjectionMatrix();
    }
    private void pile(Mesh.Pile p, int t) {
        if (p.n == 0) return;
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader); RenderSystem.setShaderTexture(0, tex(t));
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0, o = 0; i < p.n; i++, o += 5) b.addVertex(p.v[o], p.v[o + 1], p.v[o + 2]).setUv(p.v[o + 3], p.v[o + 4]).setColor(p.c[i]);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }
    @Override public void fill(float x, float y, float w, float h, int c) { grad(x, y, w, h, c, c); }
    @Override public void grad(float x, float y, float w, float h, int top, int bottom) {
        if (w <= 0 || h <= 0) return;
        VertexConsumer b = g.bufferSource().getBuffer(RenderType.gui()); Matrix4f m = g.pose().last().pose();
        b.addVertex(m, x, y, 0).setColor(top); b.addVertex(m, x, y + h, 0).setColor(bottom); b.addVertex(m, x + w, y + h, 0).setColor(bottom); b.addVertex(m, x + w, y, 0).setColor(top);
    }
    @Override public void icon(String name, float x, float y, float w, float h, int c) {
        g.flush(); float[] t = Sheet.at(name); Matrix4f m = g.pose().last().pose();
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.setShader(GameRenderer::getPositionTexColorShader); RenderSystem.setShaderTexture(0, SHEET_AT);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        b.addVertex(m, x, y, 0).setUv(t[0], t[1]).setColor(c); b.addVertex(m, x, y + h, 0).setUv(t[0], t[3]).setColor(c); b.addVertex(m, x + w, y + h, 0).setUv(t[2], t[3]).setColor(c); b.addVertex(m, x + w, y, 0).setUv(t[2], t[1]).setColor(c);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }
    @Override public void text(String t, float x, float y, int c, float size, boolean shadow) { if (t.isEmpty()) return; g.pose().pushPose(); g.pose().translate(x, y, 0); g.pose().scale(size, size, 1); g.drawString(font, t, 0, 0, c, shadow); g.pose().popPose(); }
    @Override public float width(String t) { return font.width(t); }
    @Override public void clip(float x, float y, float w, float h) { g.flush(); int H = mc.getWindow().getHeight(); RenderSystem.enableScissor(Math.max(0, Math.round(x * s)), Math.max(0, H - Math.round((y + h) * s)), Math.max(0, Math.round(w * s)), Math.max(0, Math.round(h * s))); clipped = true; }
    @Override public void unclip() { if (!clipped) return; g.flush(); RenderSystem.disableScissor(); clipped = false; }
    @Override public float[] block(String name) {
        return blocks.computeIfAbsent(name, n -> {
            ResourceLocation id = ResourceLocation.tryParse(n);
            var b = id == null ? java.util.Optional.<net.minecraft.world.level.block.Block>empty() : BuiltInRegistries.BLOCK.getOptional(id);
            TextureAtlasSprite q = mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(b.orElse(net.minecraft.world.level.block.Blocks.STONE).defaultBlockState());
            return new float[]{q.getU0(), q.getV0(), q.getU1(), q.getV1()};
        });
    }
}
