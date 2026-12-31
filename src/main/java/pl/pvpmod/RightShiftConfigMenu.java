package pl.pvpmod;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class RightShiftConfigMenu extends Screen {

    public static class Btn {
        public int x;
        public int y;
        public int w;
        public int h;
        public String label;
        public boolean hovered;
        public boolean active = true;

        public Btn(int x, int y, int w, int h, String label) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
        }

        public boolean isHovered(double mouseX, double mouseY) {
            return active && mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        }

        public boolean clicked(double mouseX, double mouseY, int button) {
            return button == 0 && isHovered(mouseX, mouseY);
        }

        public void render(DrawContext context, TextRenderer textRenderer, int mouseX, int mouseY) {
            hovered = isHovered(mouseX, mouseY);
            int bg = !active ? 0xAA1E293B : (hovered ? 0xFF2563EB : 0xFF0F234A);
            int border = hovered ? 0xFF7DD3FC : 0xFF1D4ED8;

            context.fill(x, y, x + w, y + h, bg);
            context.fill(x, y, x + w, y + 1, border);
            context.fill(x, y + h - 1, x + w, y + h, border);
            context.fill(x, y, x + 1, y + h, border);
            context.fill(x + w - 1, y, x + w, y + h, border);

            if (textRenderer != null && label != null) {
                int color = active ? 0xFFFFFFFF : 0xFF94A3B8;
                context.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + (h - 8) / 2, color);
            }
        }
    }

    private final Screen parent;
    private Btn config;
    private Btn closeBtn;

    public RightShiftConfigMenu() {
        this(null);
    }

    public RightShiftConfigMenu(Screen parent) {
        super(Text.literal("FaronBoost Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int panelW = 320;
        int panelH = 190;
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;

        this.config = new Btn(x + 24, y + 120, panelW - 48, 26, "Ustawienia moda");
        this.closeBtn = new Btn(x + 24, y + 152, panelW - 48, 24, "Zamknij");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int panelW = 320;
        int panelH = 190;
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;

        context.fill(0, 0, this.width, this.height, 0x99040A17);

        context.fill(x, y, x + panelW, y + panelH, 0xFF07132B);
        context.fill(x, y, x + panelW, y + 2, 0xFF38BDF8);
        context.fill(x, y + panelH - 2, x + panelW, y + panelH, 0xFF1D4ED8);
        context.fill(x, y, x + 2, y + panelH, 0xFF1D4ED8);
        context.fill(x + panelW - 2, y, x + panelW, y + panelH, 0xFF1D4ED8);

        FaronTitleScreen.drawBadgeLogo(context, x + 36, y + 36, 28);
        context.drawTextWithShadow(this.textRenderer, "FARON BOOST", x + 60, y + 24, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "Menu konfiguracyjne (RightShift)", x + 60, y + 38, 0xFF93C5FD);

        if (config != null) {
            config.render(context, this.textRenderer, mouseX, mouseY);
        }
        if (closeBtn != null) {
            closeBtn.render(context, this.textRenderer, mouseX, mouseY);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (config != null && config.clicked(mouseX, mouseY, button)) {
            if (this.client != null) {
                this.client.setScreen(new MenuScreen());
            }
            return true;
        }
        if (closeBtn != null && closeBtn.clicked(mouseX, mouseY, button)) {
            close();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
