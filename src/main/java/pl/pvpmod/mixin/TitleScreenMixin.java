package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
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

    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void faronclient$replacePanorama(DrawContext context, float delta, CallbackInfo ci) {
        faronclient$drawBackground(context);
        ci.cancel();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void faronclient$beforeRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        faronclient$drawBackground(context);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void faronclient$afterRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        for (Element element : this.children()) {
            if (element instanceof ClickableWidget widget && widget.visible) {
                int x = widget.getX();
                int y = widget.getY();
                int w = widget.getWidth();
                int h = widget.getHeight();
                boolean hovered = widget.isHovered();

                int border = hovered ? 0xFF38BDF8 : 0x663B82F6;
                int tint = hovered ? 0x3338BDF8 : 0x140EA5E9;

                context.fill(x, y, x + w, y + h, tint);
                context.drawBorder(x, y, w, h, border);
            }
        }

        int centerX = this.width / 2;
        int headerY = 24;

        context.getMatrices().push();
        context.getMatrices().translate(centerX, headerY, 0);
        context.getMatrices().scale(2.0f, 2.0f, 1.0f);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("FARONCLIENT"), 0, 0, 0xFFE0F2FE);
        context.getMatrices().pop();

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("FABRIC 1.21.4  •  PVP EDITION"),
                centerX,
                headerY + 22,
                0xFF7DD3FC
        );

        int cardX = 14;
        int cardY = 14;
        int cardW = 148;
        int cardH = 38;
        context.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0x99061224);
        context.drawBorder(cardX, cardY, cardW, cardH, 0x6638BDF8);
        context.drawTextWithShadow(this.textRenderer, Text.literal("FARONCLIENT"), cardX + 8, cardY + 7, 0xFF38BDF8);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Status: Ready"), cardX + 8, cardY + 21, 0xFFBAE6FD);
    }

    private void faronclient$drawBackground(DrawContext context) {
        context.fillGradient(0, 0, this.width, this.height, 0xFF040B16, 0xFF0B254A);

        int panelW = Math.min(280, this.width - 60);
        int panelTop = 76;
        int panelBottom = this.height - 34;
        if (panelBottom > panelTop + 40) {
            context.fillGradient(
                    (this.width - panelW) / 2,
                    panelTop,
                    (this.width + panelW) / 2,
                    panelBottom,
                    0x55081933,
                    0x22040D1C
            );
            context.fill(
                    (this.width - panelW) / 2,
                    panelTop,
                    (this.width + panelW) / 2,
                    panelTop + 1,
                    0x8838BDF8
            );
        }
    }
}
