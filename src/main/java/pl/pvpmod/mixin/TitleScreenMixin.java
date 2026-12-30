package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.Element;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    // 1. Blokuje domyślną panoramę 1.21.4 i rysuje niebieskie tło
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void faronclient$replacePanorama(DrawContext context, float delta, CallbackInfo ci) {
        faronclient$drawBlueBackground(context);
        ci.cancel();
    }

    // 2. Bezpiecznik, gdyby w danym buildzie tło było rysowane w render()
    @Inject(method = "render", at = @At("HEAD"))
    private void faronclient$beforeRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        faronclient$drawBlueBackground(context);
    }

    // 3. Stylizuje przyciski na niebiesko i dodaje nagłówek FARONCLIENT
    @Inject(method = "render", at = @At("TAIL"))
    private void faronclient$afterRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        for (Element element : this.children()) {
            if (element instanceof ClickableWidget widget && widget.visible) {
                int x = widget.getX();
                int y = widget.getY();
                int w = widget.getWidth();
                int h = widget.getHeight();
                boolean hovered = widget.isHovered();

                int fillColor = hovered ? 0xE61D4ED8 : 0xCC0B1F3A;
                int borderColor = hovered ? 0xFF7DD3FC : 0xFF2563EB;

                context.fill(x, y, x + w, y + h, fillColor);
                context.drawBorder(x, y, w, h, borderColor);

                context.drawCenteredTextWithShadow(
                        this.textRenderer,
                        widget.getMessage(),
                        x + w / 2,
                        y + (h - 8) / 2,
                        hovered ? 0xFFFFFFFF : 0xFFE0F2FE
                );
            }
        }

        int titleY = 28;
        context.fill(this.width / 2 - 110, titleY + 16, this.width / 2 + 110, titleY + 18, 0xFF38BDF8);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("FARONCLIENT"),
                this.width / 2,
                titleY,
                0xFF7DD3FC
        );
    }

    private void faronclient$drawBlueBackground(DrawContext context) {
        context.fillGradient(0, 0, this.width, this.height, 0xFF050D1A, 0xFF0F3B78);
        int panelW = Math.min(340, this.width - 40);
        int panelX = (this.width - panelW) / 2;
        context.fill(panelX, 62, panelX + panelW, this.height - 24, 0x5507182E);
        context.drawBorder(panelX, 62, panelW, this.height - 86, 0x6638BDF8);
    }
}
