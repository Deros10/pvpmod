package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class FaronTitleScreen extends Screen {

    public static boolean vanilla = false;

    public FaronTitleScreen() {
        super(Text.literal("FaronBoost"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF07132B);
        drawBadgeLogo(context, this.width / 2, this.height / 2 - 24, 48);
        context.drawCenteredTextWithShadow(this.textRenderer, "FARON BOOST", this.width / 2, this.height / 2 + 12, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    public static void drawBadgeLogo(DrawContext context, int cx, int cy, int size) {
        int half = Math.max(2, size / 2);
        context.fill(cx - half, cy - half, cx + half, cy + half, 0xFF2563EB);
        context.fill(cx - half, cy - half, cx + half, cy - half + 2, 0xFF7DD3FC);
    }
}
