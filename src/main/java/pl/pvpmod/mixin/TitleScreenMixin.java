package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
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

    @Inject(method = "render", at = @At("HEAD"))
    private void faronclient$renderBlueBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        // Granatowo-niebieski gradient na całe menu
        context.fillGradient(0, 0, this.width, this.height, 0xFF071326, 0xFF0E3A75);

        // Cienki niebieski pasek akcentowy pod nagłówkiem
        int barWidth = 220;
        int barX = (this.width - barWidth) / 2;
        int barY = 58;
        context.fill(barX, barY, barX + barWidth, barY + 2, 0xFF38BDF8);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void faronclient$renderBranding(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        // Napis FARONCLIENT na górze ekranu
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("FARONCLIENT"),
                this.width / 2,
                36,
                0xFF7DD3FC
        );
    }
}
