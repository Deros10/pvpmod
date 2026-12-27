package pl.pvpmod.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;
import pl.pvpmod.Scale;

@Mixin(MinecraftClient.class)
public class ScreenScaleMixin {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void pvp$scale(Screen screen, CallbackInfo ci) {
        if (Config.data.guiSplit) Scale.apply(screen);
    }
}
