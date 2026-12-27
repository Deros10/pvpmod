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

    @Inject(method = "drawMouseoverTooltip", at = @At("TAIL"))
    private void pvp$shulker(DrawContext c, int mx, int my, CallbackInfo ci) {
        if (!Config.data.enabled || !Config.data.shulker || focusedSlot == null) return;
        var content = focusedSlot.getStack().get(DataComponentTypes.CONTAINER);
        if (content == null) return;
        DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
        content.copyTo(items);
        var font = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
        int x = mx + 10, y = my >= 80 ? my - 76 : my + 50;
        var m = c.getMatrices();
        m.push();
        m.translate(0, 0, 600);
        c.fill(x - 4, y - 4, x + 165, y + 57, 0xF016161C);
        c.drawBorder(x - 4, y - 4, 169, 61, Config.accent());
        for (int i = 0; i < 27; i++) {
            int ix = x + i % 9 * 18, iy = y + i / 9 * 18;
            c.fill(ix, iy, ix + 16, iy + 16, 0x30FFFFFF);
            c.drawItem(items.get(i), ix, iy);
            c.drawStackOverlay(font, items.get(i), ix, iy);
        }
        m.pop();
    }
}
