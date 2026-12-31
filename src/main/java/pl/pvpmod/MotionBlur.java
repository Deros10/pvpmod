package pl.pvpmod;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.lwjgl.opengl.GL30;

public class MotionBlur {
    private static SimpleFramebuffer last;
    private static boolean ready;
    private static float yaw, pitch;

    public static void render() {
        var d = Config.data;
        var mc = MinecraftClient.getInstance();
        if (!d.enabled || !d.blur || mc.player == null || mc.currentScreen != null) { ready = false; return; }
        var main = mc.getFramebuffer();
        int w = main.textureWidth, h = main.textureHeight;
        if (last == null || last.textureWidth != w || last.textureHeight != h) {
            if (last != null) last.delete();
            last = new SimpleFramebuffer(w, h, false);
            ready = false;
        }
        boolean moved = Math.abs(mc.player.getYaw() - yaw) + Math.abs(mc.player.getPitch() - pitch) > 0.05f;
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
        main.beginWrite(false);
        if (ready && (!d.blurMove || moved)) {
            float a = Math.min(60, d.blurPower) / 100f;
            // rogi ekranu przeliczone na aktualną kamerę
            var inv = new org.joml.Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix()).invert();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.colorMask(true, true, true, false);
            RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
            RenderSystem.setShaderTexture(0, last.getColorAttachment());
            var b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (int[] q : new int[][]{{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
                var v = inv.transformProject(new org.joml.Vector3f(q[0], q[1], 0));
                b.vertex(v.x, v.y, v.z).texture((q[0] + 1) / 2f, (q[1] + 1) / 2f).color(1f, 1f, 1f, a);
            }
            BufferRenderer.drawWithGlobalProgram(b.end());
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.setShaderTexture(0, 0);
            RenderSystem.enableDepthTest();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, last.fbo);
        GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_NEAREST);
        main.beginWrite(false);
        ready = true;
    }
}
