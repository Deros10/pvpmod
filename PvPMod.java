package pl.pvpmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PvPMod implements ClientModInitializer {
    private final List<BlockPos> webs = new ArrayList<>();
    private int ticks;
    static int infoHeight = 50;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        KeyBinding menuAlt = key("menu_alt", GLFW.GLFW_KEY_K);
        KeyBinding web = key("web", GLFW.GLFW_KEY_UNKNOWN);
        KeyBinding particles = key("particles", GLFW.GLFW_KEY_UNKNOWN);

        Zoom.key = key("zoom", GLFW.GLFW_KEY_C);

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> ModToggle.apply());

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Startup.tick(mc);
            Zoom.tick(mc);
            while (menu.wasPressed()) {
                if (!(mc.currentScreen instanceof RightShiftConfigMenu)) {
                    mc.setScreen(new RightShiftConfigMenu(mc.currentScreen));
                }
            }
            while (menuAlt.wasPressed()) {
                if (!(mc.currentScreen instanceof MenuScreen)) {
                    mc.setScreen(new MenuScreen());
                }
            }
            while (web.wasPressed()) { Config.data.web = !Config.data.web; Config.save(); }
            while (particles.wasPressed()) { Config.data.noParticles = !Config.data.noParticles; Config.save(); }
            if (++ticks % 10 == 0) scan(mc);
            Effects.tick(mc);
            Macros.tick(mc);
            var p = mc.player;
            if (p != null && Config.data.enabled && Config.data.autoSprint && mc.currentScreen == null
                    && mc.options.forwardKey.isPressed() && !p.isSneaking() && !p.isUsingItem() && !p.horizontalCollision
                    && (p.getHungerManager().getFoodLevel() > 6 || p.getAbilities().allowFlying))
                p.setSprinting(true);
            Elements.tick(mc);
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(this::outline);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Hitboxes::render);
        WorldRenderEvents.BLOCK_OUTLINE.register(BlockOverlay::render);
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
        Zoom.hud(ctx, mc);
        if (Config.data.cross && mc.options.getPerspective().isFirstPerson()) crosshair(ctx);
        int n = Config.PALETTE[Config.data.nameColor], v = Config.PALETTE[Config.data.valueColor];
        float hs = Config.data.hudScale / 100f;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(Config.data.infoX, Config.data.infoY, 0);
        ctx.getMatrices().scale(hs, hs, 1);
        if (Config.data.fps) y = label(ctx, mc, "FPS: ", n, String.valueOf(mc.getCurrentFps()), v, y);
        if (Config.data.coords) {
            BlockPos p = mc.player.getBlockPos();
            y = label(ctx, mc, "XYZ: ", n, p.getX() + " " + p.getY() + " " + p.getZ(), v, y);
        }
        if (Config.data.facing)
            y = label(ctx, mc, "facing: ", n, mc.player.getHorizontalFacing().asString().toLowerCase(Locale.ROOT), v, y);
        if (Config.data.ping && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) y = label(ctx, mc, "ping: ", n, String.valueOf(entry.getLatency()), v, y);
        }
        ctx.getMatrices().pop();
        y = (int) (y * hs);
        infoHeight = y;
        if (!(mc.currentScreen instanceof HudEditScreen)) for (int i = 0; i < 7; i++) Elements.draw(ctx, mc, i);
        if (Config.data.armor && !(mc.currentScreen instanceof MoveScreen)) armor(ctx, mc);
        if (Config.data.keys && !(mc.currentScreen instanceof MoveScreen)) {
            int kx = Config.data.keysX, ky = Config.data.keysY;
            if (kx < 0) { kx = 2; ky = y; }
            keys(ctx, mc, Math.min(kx, ctx.getScaledWindowWidth() - 58 * Config.data.keysScale / 100),
                    Math.min(ky, ctx.getScaledWindowHeight() - 38 * Config.data.keysScale / 100));
        }
    }

    static void crosshair(DrawContext c) {
        var d = Config.data;
        var mc = MinecraftClient.getInstance();
        int col = Config.PALETTE[d.crossColor];
        if (d.crossRainbow) col = java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000f, 0.8f, 1f);
        if (d.crossTarget && mc.targetedEntity != null) col = 0xFFFF3333;
        int extra = d.crossDynamic && mc.player != null && mc.player.getVelocity().horizontalLengthSquared() > 0.005 ? 3 : 0;
        shape(c, c.getScaledWindowWidth() / 2, c.getScaledWindowHeight() / 2, col, extra);
    }

    static void shape(DrawContext c, int x, int y, int color, int extra) {
        var d = Config.data;
        int g = d.crossGap + extra, l = d.crossSize, t = d.crossThick, h = t / 2;
        var m = c.getMatrices();
        m.push();
        m.translate(x + 0.5f, y + 0.5f, 0);
        m.scale(d.crossScale / 100f, d.crossScale / 100f, 1);
        m.translate(-x - 0.5f, -y - 0.5f, 0);
        List<int[]> r = new ArrayList<>();
        if (d.crossDot) r.add(new int[]{x - h, y - h, t, t});
        if (d.crossShape == 0 || d.crossShape == 1) {
            r.add(new int[]{x - g - l, y - h, l, t});
            r.add(new int[]{x + g + 1, y - h, l, t});
            r.add(new int[]{x - h, y + g + 1, t, l});
            if (d.crossShape == 0) r.add(new int[]{x - h, y - g - l, t, l});
        } else if (d.crossShape == 2) {
            int rad = g + l;
            for (int a = 0; a < 360; a += 6)
                r.add(new int[]{x + (int) Math.round(Math.cos(Math.toRadians(a)) * rad) - h,
                        y + (int) Math.round(Math.sin(Math.toRadians(a)) * rad) - h, t, t});
        } else if (d.crossShape == 3) {
            int q = g + l;
            r.add(new int[]{x - q, y - q, q * 2 + 1, t});
            r.add(new int[]{x - q, y + q, q * 2 + 1, t});
            r.add(new int[]{x - q, y - q, t, q * 2 + 1});
            r.add(new int[]{x + q, y - q, t, q * 2 + 1});
        } else if (d.crossShape == 4) {
            for (int i = g + 1; i <= g + l; i++)
                for (int sx : new int[]{-1, 1})
                    for (int sy : new int[]{-1, 1}) r.add(new int[]{x + sx * i, y + sy * i, t, t});
        } else {
            for (int i = 0; i < Math.min(121, d.grid.length()); i++)
                if (d.grid.charAt(i) == '1') r.add(new int[]{x - 5 + i % 11, y - 5 + i / 11, 1, 1});
        }
        int alpha = d.crossAlpha * 255 / 100 << 24;
        if (d.crossOutline)
            for (int[] q : r) c.fill(q[0] - 1, q[1] - 1, q[0] + q[2] + 1, q[1] + q[3] + 1, alpha);
        for (int[] q : r) c.fill(q[0], q[1], q[0] + q[2], q[1] + q[3], alpha | (color & 0xFFFFFF));
        m.pop();
    }

    static int armorCount() { return Config.data.armorHand ? 5 : 4; }
    static int armorText() { return Config.data.armorDur > 0 && !Config.data.armorVertical ? 8 : 0; }
    static int armorWidth() { var d = Config.data; return (d.armorVertical ? 48 : armorCount() * 20 + 2) * d.armorScale / 100; }
    static int armorHeight() { var d = Config.data; return (d.armorVertical ? armorCount() * 20 + 2 : 22 + armorText()) * d.armorScale / 100; }

    static void armor(DrawContext ctx, MinecraftClient mc) {
        var d = Config.data;
        int x = d.armorX, y = d.armorY;
        if (x < 0) { x = ctx.getScaledWindowWidth() / 2 + 95; y = ctx.getScaledWindowHeight() - armorHeight(); }
        x = Math.min(x, ctx.getScaledWindowWidth() - armorWidth());
        y = Math.min(y, ctx.getScaledWindowHeight() - armorHeight());
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        var m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(d.armorScale / 100f, d.armorScale / 100f, 1);
        int n = armorCount();
        if (d.armorSlots) {
            if (d.armorVertical) for (int i = 0; i < n; i++) frame(ctx, 0, i * 20, 21);
            else frame(ctx, 0, armorText(), n * 20 + 1);
        }
        for (int i = 0; i < n; i++) {
            ItemStack s = mc.player.getEquippedStack(slots[i]);
            if (s.isEmpty()) continue;
            int ix = d.armorVertical ? 3 : i * 20 + 3, iy = d.armorVertical ? i * 20 + 3 : armorText() + 3;
            ctx.drawItem(s, ix, iy);
            ctx.drawStackOverlay(mc.textRenderer, s, ix, iy);
            if (d.armorDur > 0 && s.isDamageable()) {
                int left = s.getMaxDamage() - s.getDamage(), pct = left * 100 / s.getMaxDamage();
                m.push();
                m.translate(d.armorVertical ? 25 : ix - 1, d.armorVertical ? iy + 5 : 1, 0);
                m.scale(0.75f, 0.75f, 1);
                ctx.drawTextWithShadow(mc.textRenderer, d.armorDur == 1 ? pct + "%" : String.valueOf(left), 0, 0,
                        d.armorWarn && pct < 25 ? 0xFFFF5555 : Config.PALETTE[d.valueColor]);
                m.pop();
            }
        }
        m.pop();
    }

    private static void frame(DrawContext c, int x, int y, int width) {
        Identifier hotbar = Identifier.ofVanilla("hud/hotbar");
        c.drawGuiTexture(RenderLayer::getGuiTextured, hotbar, 182, 22, 0, 0, x, y, width, 22);
        c.drawGuiTexture(RenderLayer::getGuiTextured, hotbar, 182, 22, 181, 0, x + width, y, 1, 22);
    }

    static void keys(DrawContext ctx, MinecraftClient mc, int x, int y) {
        var o = mc.options;
        var m = ctx.getMatrices();
        float s = Config.data.keysScale / 100f;
        m.push();
        m.translate(x, y, 0);
        m.scale(s, s, 1);
        m.translate(-x, -y, 0);
        cell(ctx, mc, "W", o.forwardKey, x + 20, y);
        cell(ctx, mc, "A", o.leftKey, x, y + 20);
        cell(ctx, mc, "S", o.backKey, x + 20, y + 20);
        cell(ctx, mc, "D", o.rightKey, x + 40, y + 20);
        m.pop();
    }

    private int label(DrawContext ctx, MinecraftClient mc, String a, int ca, String b, int cb, int y) {
        var d = Config.data;
        int wa = mc.textRenderer.getWidth(a), w = wa + mc.textRenderer.getWidth(b);
        int x = d.hudRight ? (int) (ctx.getScaledWindowWidth() * 100f / d.hudScale) - w - 3 : 3;
        if (d.hudBg) ctx.fill(x - 2, y - 1, x + w + 2, y + 10, 0x90000000);
        ctx.drawText(mc.textRenderer, a, x, y, ca, d.hudShadow);
        ctx.drawText(mc.textRenderer, b, x + wa, y, cb, d.hudShadow);
        return y + 11;
    }

    private static void cell(DrawContext ctx, MinecraftClient mc, String t, KeyBinding k, int x, int y) {
        ctx.fill(x, y, x + 18, y + 18, k.isPressed() ? 0x90FFFFFF : 0x90000000);
        ctx.drawTextWithShadow(mc.textRenderer, t, x + 6, y + 5, 0xFFFFFFFF);
    }
}
