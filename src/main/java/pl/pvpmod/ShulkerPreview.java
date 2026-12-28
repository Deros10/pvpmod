package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class ShulkerPreview {
    private static List<String> names(List<ItemStack> items) {
        List<String> out = new ArrayList<>();
        if (!Config.data.shNames) return out;
        for (ItemStack s : items) {
            if (s.isEmpty()) continue;
            if (out.size() == 6) { out.add("..."); break; }
            out.add(s.getCount() + "x " + s.getName().getString());
        }
        return out;
    }

    public static int width() { return 170 * Config.data.shScale / 100; }

    public static int height(List<ItemStack> items) {
        int n = names(items).size();
        return (62 + (n == 0 ? 0 : n * 10 + 4)) * Config.data.shScale / 100;
    }

    public static void draw(DrawContext c, int x, int y, List<ItemStack> items) {
        var d = Config.data;
        var font = MinecraftClient.getInstance().textRenderer;
        List<String> names = names(items);
        int h = 62 + (names.isEmpty() ? 0 : names.size() * 10 + 4);
        float s = d.shScale / 100f;
        var m = c.getMatrices();
        m.push();
        m.translate(x, y, 600);
        m.scale(s, s, 1);
        c.fill(0, 0, 170, h, (d.shAlpha * 255 / 100) << 24 | 0x121215);
        if (d.shBorder) c.drawBorder(0, 0, 170, h, 0xFF5A5A62);
        for (int i = 0; i < 27; i++) {
            int ix = 5 + i % 9 * 18, iy = 5 + i / 9 * 18;
            c.fill(ix - 1, iy - 1, ix + 16, iy + 16, 0x22FFFFFF);
            c.drawItem(items.get(i), ix, iy);
            c.drawStackOverlay(font, items.get(i), ix, iy);
        }
        for (int i = 0; i < names.size(); i++)
            c.drawTextWithShadow(font, font.trimToWidth(names.get(i), 160), 5, 62 + i * 10, 0xFFD0D0D8);
        m.pop();
    }
}
