package me.myogoo.ae2tb.integration.nei;

import neiaddon.BookmarkPanel;
import net.minecraft.world.item.ItemStack;

public final class NeiBookmarks {
    private static final ThreadLocal<NeiBookmarks> LOOKUP = new ThreadLocal<>();
    private final int x;
    private final int y;
    private boolean readX;
    private boolean readY;

    private NeiBookmarks(double x, double y) {
        this.x = (int) Math.floor(x);
        this.y = (int) Math.floor(y);
    }

    public static ItemStack hoveredStack(double mouseX, double mouseY) {
        if (BookmarkPanel.isHidden()) {
            return ItemStack.EMPTY;
        }
        // NEI normally uses the last rendered cursor position, which can be a frame behind.
        var lookup = new NeiBookmarks(mouseX, mouseY);
        LOOKUP.set(lookup);
        try {
            var stack = BookmarkPanel.hoveredStack();
            // If NEI changes its hit test, never pick an item using stale or mixed coordinates.
            return lookup.readX && lookup.readY ? stack : ItemStack.EMPTY;
        } finally {
            LOOKUP.remove();
        }
    }

    public static int mouseX(int original) {
        var lookup = LOOKUP.get();
        if (lookup == null) return original;
        lookup.readX = true;
        return lookup.x;
    }

    public static int mouseY(int original) {
        var lookup = LOOKUP.get();
        if (lookup == null) return original;
        lookup.readY = true;
        return lookup.y;
    }
}
