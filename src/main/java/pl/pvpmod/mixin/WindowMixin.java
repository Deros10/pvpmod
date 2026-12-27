package pl.pvpmod.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvpmod.Scale;

@Mixin(Window.class)
public class WindowMixin {
    @Inject(method = "calculateScaleFactor", at = @At("RETURN"), cancellable = true)
    private void pvp$split(int guiScale, boolean unicode, CallbackInfoReturnable<Integer> cir) {
        var mc = MinecraftClient.getInstance();
        int s = mc == null ? 0 : Scale.wanted(mc.currentScreen);
        if (s > 0) cir.setReturnValue(s);
    }
}
