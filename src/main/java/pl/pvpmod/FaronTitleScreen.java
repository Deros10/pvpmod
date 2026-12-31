package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class FaronTitleScreen extends Screen {
    public static boolean vanilla = false;

    private static final Identifier BOLT_LOGO = Identifier.of("pvpmod", "textures/icon_bolt.png");
    private int x, y, w = 220, h = 24;

    public FaronTitleScreen() {
        super(Text.literal("FaronClient"));
    }

    @Override
    protected void init() {
        x = (width - w) / 2;
        y = height / 2 - 10;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderPanoramaBackground(context, delta);

        int logoSize = 64;
        int lx = (width - logoSize) / 2;
        int ly = y - logoSize - 18;
        context.drawTexture(RenderLayer::getGuiTextured, BOLT_LOGO, lx, ly, 0, 0, logoSize, logoSize, logoSize, logoSize);

        drawNavButton(context, mouseX, mouseY, "Gra jednoosobowa", y, () -> client.setScreen(new SelectWorldScreen(this)));
        drawNavButton(context, mouseX, mouseY, "Gra wieloosobowa", y + 30, () -> client.setScreen(new MultiplayerScreen(this)));
        drawNavButton(context, mouseX, mouseY, "Konfiguracja", y + 60, () -> client.setScreen(new MenuScreen()));
        drawNavButton(context, mouseX, mouseY, "Opcje gry", y + 90, () -> client.setScreen(new OptionsScreen(this, client.options)));
        drawNavButton(context, mouseX, mouseY, "Menu waniliowe", y + 120, () -> {
            vanilla = true;
            client.setScreen(new TitleScreen());
        });

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawNavButton(DrawContext context, int mx, int my, String label, int by, Runnable action) {
        boolean hovered = mx >= x && mx < x + w && my >= by && my < by + h;
        int fill = hovered ? 0xFF2563EB : 0xFF1E3A8A;
        int border = hovered ? 0xFF93C5FD : 0xFF3B82F6;
        int textColor = hovered ? 0xFFE0F2FE : 0xFFFFFFFF;

        context.fill(x, by, x + w, by + h, fill);
        context.fill(x, by, x + 5, by + h, hovered ? 0xFF60A5FA : 0xFF1D4ED8);
        context.drawBorder(x, by, w, h, border);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + w / 2, by + (h - 8) / 2, textColor);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int mx = (int) mouseX, my = (int) mouseY;
        if (hit(mx, my, y)) { client.setScreen(new SelectWorldScreen(this)); return true; }
        if (hit(mx, my, y + 30)) { client.setScreen(new MultiplayerScreen(this)); return true; }
        if (hit(mx, my, y + 60)) { client.setScreen(new MenuScreen()); return true; }
        if (hit(mx, my, y + 90)) { client.setScreen(new OptionsScreen(this, client.options)); return true; }
        if (hit(mx, my, y + 120)) { vanilla = true; client.setScreen(new TitleScreen()); return true; }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean hit(int mx, int my, int by) {
        return mx >= x && mx < x + w && my >= by && my < by + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
