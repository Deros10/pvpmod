package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public class ShulkerPreview {
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/gui/container/shulker_box.png");

    private static List<String> names(List<ItemStack> items) {
        List<String> out = new ArrayList<>();
        if (Config.data.shCount) out.add(items.stream().filter(i -> !i.isEmpty()).count() + " / 27");
        if (!Config.data.shNames) return out;
        for (ItemStack s : items) {
            if (s.isEmpty()) continue;
            if (out.size() == 7) { out.add("..."); break; }
            out.add(s.getCount() + "x " + s.getName().getString());
        }
        return out;
    }

    public static int width() { return 176 * Config.data.shScale / 100; }

    public static int height(List<ItemStack> items) {
        int n = names(items).size();
        return (67 + (n == 0 ? 0 : n * 10 + 4)) * Config.data.shScale / 100;
    }

    public static void draw(DrawContext c, int x, int y, List<ItemStack> items, String title) {
        var font = MinecraftClient.getInstance().textRenderer;
        float s = Config.data.shScale / 100f;
        var m = c.getMatrices();
        m.push();
        m.translate(x, y, 600);
        m.scale(s, s, 1);
        c.drawTexture(RenderLayer::getGuiTextured, TEXTURE, 0, 0, 0, 0, 176, 7, 256, 256);
        c.drawTexture(RenderLayer::getGuiTextured, TEXTURE, 0, 7, 0, 17, 176, 54, 256, 256);
        c.drawTexture(RenderLayer::getGuiTextured, TEXTURE, 0, 61, 0, 160, 176, 6, 256, 256);
        for (int i = 0; i < 27; i++) {
            int ix = 8 + i % 9 * 18, iy = 8 + i / 9 * 18;
            c.drawItem(items.get(i), ix, iy);
            c.drawStackOverlay(font, items.get(i), ix, iy);
        }
        List<String> names = names(items);
        if (!names.isEmpty()) c.fill(0, 68, 176, 71 + names.size() * 10, 0xF0100010);
        for (int i = 0; i < names.size(); i++)
            c.drawTextWithShadow(font, font.trimToWidth(names.get(i), 166), 5, 70 + i * 10, 0xFFFFFFFF);
        m.pop();
    }
}
