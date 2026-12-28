package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(HandledScreen.class)
public class ShulkerMixin {
    @Shadow protected Slot focusedSlot;

    @Inject(method = "drawMouseoverTooltip", at = @At("HEAD"), cancellable = true)
    private void pvp$shulker(DrawContext c, int mx, int my, CallbackInfo ci) {
        if (!Config.data.enabled || !Config.data.shulker || focusedSlot == null) return;
        var content = focusedSlot.getStack().get(DataComponentTypes.CONTAINER);
        if (content == null) return;
        DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
        content.copyTo(items);
        if (!Config.data.shEmpty && items.stream().allMatch(ItemStack::isEmpty)) return;
        if (Config.data.shShift && !net.minecraft.client.gui.screen.Screen.hasShiftDown()) return;
        int w = pl.pvpmod.ShulkerPreview.width(), h = pl.pvpmod.ShulkerPreview.height(items);
        int x = mx + 12, y = my - 12;
        if (x + w > c.getScaledWindowWidth() - 4) x = mx - w - 12;
        x += Config.data.shX;
        y += Config.data.shY;
        x = Math.max(2, Math.min(x, c.getScaledWindowWidth() - w - 2));
        y = Math.max(2, Math.min(y, c.getScaledWindowHeight() - h - 2));
        pl.pvpmod.ShulkerPreview.draw(c, x, y, items, focusedSlot.getStack().getName().getString());
        ci.cancel();
    }
}
