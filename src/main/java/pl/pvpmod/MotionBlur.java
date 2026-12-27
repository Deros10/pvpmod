package pl.pvpmod;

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
        if (!d.enabled || !d.blur || mc.player == null || mc.currentScreen != null && !(mc.currentScreen instanceof MenuScreen)) { ready = false; return; }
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
            float sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight(), a = d.blurPower / 100f;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
            RenderSystem.setShaderTexture(0, last.getColorAttachment());
            var b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            b.vertex(0, 0, 0).texture(0, 1).color(1f, 1f, 1f, a);
            b.vertex(0, sh, 0).texture(0, 0).color(1f, 1f, 1f, a);
            b.vertex(sw, sh, 0).texture(1, 0).color(1f, 1f, 1f, a);
            b.vertex(sw, 0, 0).texture(1, 1).color(1f, 1f, 1f, a);
            BufferRenderer.drawWithGlobalProgram(b.end());
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, last.fbo);
        GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_NEAREST);
        main.beginWrite(false);
        ready = true;
    }
}
