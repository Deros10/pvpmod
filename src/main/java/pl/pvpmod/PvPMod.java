package pl.pvpmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class PvPMod implements ClientModInitializer {
    private final List<BlockPos> webs = new ArrayList<>();
    private int ticks;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menu = key("menu", GLFW.GLFW_KEY_K);
        KeyBinding web = key("web", GLFW.GLFW_KEY_UNKNOWN);
        KeyBinding particles = key("particles", GLFW.GLFW_KEY_UNKNOWN);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
            while (web.wasPressed()) { Config.data.web = !Config.data.web; Config.save(); }
            while (particles.wasPressed()) { Config.data.noParticles = !Config.data.noParticles; Config.save(); }
            if (++ticks % 10 == 0) scan(mc);
            Effects.tick(mc);
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(this::outline);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Hitboxes::render);
        HudRenderCallback.EVENT.register((ctx, counter) -> hud(ctx));
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvpmod." + name, InputUtil.Type.KEYSYM, code, "category.pvpmod"));
    }

    private void scan(MinecraftClient mc) {
        webs.clear();
        if (!Config.data.enabled || !Config.data.web || mc.world == null || mc.player == null) return;
        BlockPos p = mc.player.getBlockPos();
        for (BlockPos pos : BlockPos.iterate(p.add(-12, -8, -12), p.add(12, 8, 12)))
            if (mc.world.getBlockState(pos).isOf(Blocks.COBWEB)) webs.add(pos.toImmutable());
    }

    private void outline(WorldRenderContext ctx) {
        if (!Config.data.enabled || !Config.data.web || webs.isEmpty() || ctx.consumers() == null) return;
        MatrixStack m = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        VertexConsumer lines = ctx.consumers().getBuffer(RenderLayer.getLines());
        int c = Config.accent();
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
        for (BlockPos pos : webs) {
            double x = pos.getX() - cam.x, y = pos.getY() - cam.y, z = pos.getZ() - cam.z;
            VertexRendering.drawBox(m, lines, x, y, z, x + 1, y + 1, z + 1, r, g, b, 1f);
        }
    }

    private void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.data.enabled || mc.player == null || mc.options.hudHidden) return;
        int y = 2;
        if (Config.data.cross && mc.options.getPerspective().isFirstPerson()) crosshair(ctx);
        int n = Config.PALETTE[Config.data.nameColor], v = Config.PALETTE[Config.data.valueColor];
        if (Config.data.fps) y = label(ctx, mc, "FPS: ", n, String.valueOf(mc.getCurrentFps()), v, y);
        if (Config.data.coords) {
            BlockPos p = mc.player.getBlockPos();
            y = label(ctx, mc, "XYZ: ", n, p.getX() + " " + p.getY() + " " + p.getZ(), v, y);
        }
        if (Config.data.facing)
            y = label(ctx, mc, "facing: ", n, mc.player.getHorizontalFacing().asString().toLowerCase(java.util.Locale.ROOT), v, y);
        if (Config.data.ping && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) y = label(ctx, mc, "ping: ", n, String.valueOf(entry.getLatency()), v, y);
        }
        if (Config.data.armor && !(mc.currentScreen instanceof MoveScreen)) armor(ctx, mc);
        if (Config.data.keys && !(mc.currentScreen instanceof MoveScreen)) {
            int kx = Config.data.keysX, ky = Config.data.keysY;
            if (kx < 0) { kx = 2; ky = y; }
            keys(ctx, mc, Math.min(kx, ctx.getScaledWindowWidth() - 58), Math.min(ky, ctx.getScaledWindowHeight() - 38));
        }
    }

    static void crosshair(DrawContext c) {
        var d = Config.data;
        int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2, col = Config.PALETTE[d.crossColor];
        int g = d.crossGap, l = d.crossSize;
        if (d.crossDot) c.fill(x, y, x + 1, y + 1, col);
        c.fill(x - g - l, y, x - g, y + 1, col);
        c.fill(x + g + 1, y, x + g + 1 + l, y + 1, col);
        c.fill(x, y - g - l, x + 1, y - g, col);
        c.fill(x, y + g + 1, x + 1, y + g + 1 + l, col);
    }

    static int armorCount() { return Config.data.armorHand ? 5 : 4; }
    static int armorWidth() { var d = Config.data; return (d.armorVertical ? 46 : armorCount() * 24) * d.armorScale / 100; }
    static int armorHeight() { var d = Config.data; return (d.armorVertical ? armorCount() * 20 : 28) * d.armorScale / 100; }

    static void armor(DrawContext ctx, MinecraftClient mc) {
        var d = Config.data;
        int x = d.armorX, y = d.armorY;
        if (x < 0) { x = ctx.getScaledWindowWidth() / 2 + 95; y = ctx.getScaledWindowHeight() - armorHeight() - 2; }
        x = Math.min(x, ctx.getScaledWindowWidth() - armorWidth());
        y = Math.min(y, ctx.getScaledWindowHeight() - armorHeight());
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        var m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(d.armorScale / 100f, d.armorScale / 100f, 1);
        for (int i = 0; i < armorCount(); i++) {
            ItemStack s = mc.player.getEquippedStack(slots[i]);
            int ix = d.armorVertical ? 1 : i * 24 + 3, iy = d.armorVertical ? i * 20 + 1 : 1;
            if (d.armorSlots) ctx.fill(ix - 1, iy - 1, ix + 17, iy + 17, 0x90000000);
            if (s.isEmpty()) continue;
            ctx.drawItem(s, ix, iy);
            ctx.drawStackOverlay(mc.textRenderer, s, ix, iy);
            if (d.armorDur > 0 && s.isDamageable()) {
                int left = s.getMaxDamage() - s.getDamage(), pct = left * 100 / s.getMaxDamage();
                ctx.drawTextWithShadow(mc.textRenderer, d.armorDur == 1 ? pct + "%" : String.valueOf(left),
                        d.armorVertical ? ix + 19 : ix - 2, d.armorVertical ? iy + 5 : iy + 19,
                        d.armorWarn && pct < 25 ? 0xFFFF5555 : Config.PALETTE[d.valueColor]);
            }
        }
        m.pop();
    }

    static void keys(DrawContext ctx, MinecraftClient mc, int x, int y) {
        var o = mc.options;
        cell(ctx, mc, "W", o.forwardKey, x + 20, y);
        cell(ctx, mc, "A", o.leftKey, x, y + 20);
        cell(ctx, mc, "S", o.backKey, x + 20, y + 20);
        cell(ctx, mc, "D", o.rightKey, x + 40, y + 20);
    }

    private int label(DrawContext ctx, MinecraftClient mc, String a, int ca, String b, int cb, int y) {
        ctx.drawTextWithShadow(mc.textRenderer, a, 3, y, ca);
        ctx.drawTextWithShadow(mc.textRenderer, b, 3 + mc.textRenderer.getWidth(a), y, cb);
        return y + 11;
    }

    private static void cell(DrawContext ctx, MinecraftClient mc, String t, KeyBinding k, int x, int y) {
        ctx.fill(x, y, x + 18, y + 18, k.isPressed() ? Config.accent() : 0x90000000);
        ctx.drawTextWithShadow(mc.textRenderer, t, x + 6, y + 5, 0xFFFFFFFF);
    }
}
