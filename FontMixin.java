package pl.pvpmod.mixin;

import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvpmod.Fonts;

@Mixin(Style.class)
public class FontMixin {
    @Inject(method = "getFont", at = @At("RETURN"), cancellable = true)
    private void pvp$font(CallbackInfoReturnable<Identifier> cir) {
        Identifier chosen = Fonts.selected();
        if (chosen != null && cir.getReturnValue().equals(Identifier.ofVanilla("default")))
            cir.setReturnValue(chosen);
    }
}
