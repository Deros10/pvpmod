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
        if (items.stream().allMatch(ItemStack::isEmpty)) return;
        int w = pl.pvpmod.ShulkerPreview.width(), h = pl.pvpmod.ShulkerPreview.height(items);
        int x = mx + 10, y = my - h - 8;
        if (Config.data.shPos == 1) y = my + 56;
        if (Config.data.shPos == 2) { x = 4; y = 4; }
        x = Math.max(2, Math.min(x, c.getScaledWindowWidth() - w - 2));
        y = Math.max(2, Math.min(y, c.getScaledWindowHeight() - h - 2));
        pl.pvpmod.ShulkerPreview.draw(c, x, y, items, focusedSlot.getStack().getName().getString());
        ci.cancel();
    }
}
