package me.myogoo.ae2tb.mixin.jei;

import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import mezz.jei.gui.overlay.ingredients.IngredientGridWithNavigation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// The public hover query also includes JEI's lookup history, even for identical items.
@Mixin(value = BookmarkOverlay.class, remap = false)
public interface BookmarkOverlayAccessor {
    @Accessor("contents")
    IngredientGridWithNavigation ae2tb$getBookmarkGrid();
}
