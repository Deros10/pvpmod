package pl.pvpmod.mixin;

import net.minecraft.client.texture.SpriteAtlasTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(SpriteAtlasTexture.class)
public class AnimationMixin {
    @Inject(method = "tickAnimatedSprites", at = @At("HEAD"), cancellable = true)
    private void pvp$still(CallbackInfo ci) {
        if (Config.fighting() && Config.data.combatAnim || Config.data.enabled && Config.data.ultra || Config.boost() || Config.data.enabled && Config.data.noAnim) ci.cancel();
    }
}
