package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    @Shadow
    private net.minecraft.client.gui.screen.SplashTextRenderer splashText;

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void faronclient$cleanSplash(CallbackInfo ci) {
        this.splashText = null;
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/LogoDrawer;draw(Lnet/minecraft/client/gui/DrawContext;IF)V"
            ),
            require = 0
    )
    private void faronclient$hideDefaultLogo(Object logoDrawer, DrawContext context, int screenWidth, float alpha) {
        // Ukrywa domyślne logo Mojang/Minecraft, żeby nie kolidowało z FARONCLIENT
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
        // 1. Delikatne obramowanie i podświetlenie samych przycisków (bez duplikowania tekstu)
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

        // 2. Czysty nagłówek FARONCLIENT na górze
        int centerX = this.width / 2;
        int headerY = 26;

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

        // 3. Mała karta informacyjna w lewym górnym rogu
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
        // Głęboki gradient nocnego błękitu
        context.fillGradient(0, 0, this.width, this.height, 0xFF040B16, 0xFF0B254A);

        // Subtelny panel centralny pod przyciskami (bez ostrej ramki wokół całego ekranu)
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
