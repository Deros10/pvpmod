package pl.pvpmod.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;
import pl.pvpmod.Zoom;

@Mixin(Mouse.class)
public class ScrollMixin {
    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void pvp$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (Zoom.active() && Config.data.zoomScroll && MinecraftClient.getInstance().currentScreen == null) {
            Zoom.extra = Math.max(-8, Math.min(20, Zoom.extra + (float) Math.signum(vertical) * Config.data.zoomStep));
            ci.cancel();
        }
    }
}
