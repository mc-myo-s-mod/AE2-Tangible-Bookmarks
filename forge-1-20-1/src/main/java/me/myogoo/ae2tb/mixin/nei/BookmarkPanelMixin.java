package me.myogoo.ae2tb.mixin.nei;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.myogoo.ae2tb.integration.nei.NeiBookmarks;
import neiaddon.BookmarkPanel;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BookmarkPanel.class, remap = false)
public abstract class BookmarkPanelMixin {
    @ModifyExpressionValue(method = "hoveredStack()Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "FIELD", target = "Lneiaddon/BookmarkPanel;lastMx:I", opcode = Opcodes.GETSTATIC),
            require = 0)
    private static int ae2tb$mouseX(int original) {
        return NeiBookmarks.mouseX(original);
    }

    @ModifyExpressionValue(method = "hoveredStack()Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "FIELD", target = "Lneiaddon/BookmarkPanel;lastMy:I", opcode = Opcodes.GETSTATIC),
            require = 0)
    private static int ae2tb$mouseY(int original) {
        return NeiBookmarks.mouseY(original);
    }
}
