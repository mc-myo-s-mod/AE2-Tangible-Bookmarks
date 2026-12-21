package me.myogoo.ae2tb.integration.jei;

import appeng.helpers.InventoryAction;
import appeng.menu.me.common.MEStorageMenu;
import com.mojang.blaze3d.platform.InputConstants;
import me.myogoo.ae2tb.client.KeyBindings;
import me.myogoo.ae2tb.client.ScreenContexts;
import me.myogoo.ae2tb.config.AE2TBConfig;
import me.myogoo.ae2tb.init.AE2TBItems;
import me.myogoo.ae2tb.integration.ae2.HandleInteraction;
import me.myogoo.ae2tb.integration.nei.NeiBookmarks;
import me.myogoo.ae2tb.mixin.jei.BookmarkOverlayAccessor;
import me.myogoo.myotus.api.MyotusAPI;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import mezz.jei.gui.recipes.RecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;

public final class JeiBookmarkInputHandler {
    private static IJeiRuntime runtime;
    private static PressedBookmark pressed;
    private static final boolean NEI_INSTALLED = ModList.get().isLoaded("neiaddon");

    static void setRuntime(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        pressed = null;
    }

    // NEI consumes clicks on its panel at HIGH, including buttons it doesn't use.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        pressed = null;
        var menu = activeMenu();
        var action = action(InputConstants.Type.MOUSE.getOrCreate(event.getButton()));
        if (menu == null || action == null) {
            return;
        }
        var stack = hoveredBookmark(event.getMouseX(), event.getMouseY());
        if (!stack.isEmpty()) {
            pressed = new PressedBookmark(event.getScreen(), menu, event.getButton(), stack.copy(), action);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        var bookmark = pressed;
        if (bookmark == null || bookmark.button() != event.getButton()) {
            return;
        }
        pressed = null;
        if (bookmark.screen() == event.getScreen() && bookmark.menu() == activeMenu()
                && ItemStack.isSameItemSameTags(bookmark.stack(), hoveredBookmark(event.getMouseX(), event.getMouseY()))) {
            HandleInteraction.sendPacket(bookmark.menu(), bookmark.stack(), bookmark.action());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        var menu = activeMenu();
        var action = action(InputConstants.getKey(event.getKeyCode(), event.getScanCode()));
        if (menu == null || action == null || event.getScreen().getFocused() instanceof EditBox
                || runtime.getIngredientListOverlay().hasKeyboardFocus()) {
            return;
        }
        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        var stack = hoveredBookmark(
                minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth(),
                minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
        if (!stack.isEmpty()) {
            HandleInteraction.sendPacket(menu, stack, action);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClosing(ScreenEvent.Closing event) {
        pressed = null;
    }

    private static MEStorageMenu activeMenu() {
        var minecraft = Minecraft.getInstance();
        if (!ScreenContexts.isTerminalOrRecipeViewerScreen(minecraft.screen, RecipesGui.class)) return null;
        var player = minecraft.player;
        if (runtime == null || player == null || !(player.containerMenu instanceof MEStorageMenu menu)) {
            return null;
        }
        return AE2TBConfig.QoL() || MyotusAPI.terminalUpgrades()
                .hasUpgrade(menu, AE2TBItems.TERMINAL_BOOKMARK_INTERACT_CARD.get()) ? menu : null;
    }

    private static InventoryAction action(InputConstants.Key input) {
        if (KeyBindings.PICKED_ITEM_AUTOCRAFTING.isActiveAndMatches(input)) {
            return InventoryAction.AUTO_CRAFT;
        }
        if (KeyBindings.PICKUP_SET_ITEM.isActiveAndMatches(input)) {
            return InventoryAction.SHIFT_CLICK;
        }
        return KeyBindings.PICKUP_SINGLE_ITEM.isActiveAndMatches(input) ? InventoryAction.PICKUP_SINGLE : null;
    }

    private static ItemStack hoveredBookmark(double mouseX, double mouseY) {
        if (NEI_INSTALLED) {
            var stack = NeiBookmarks.hoveredStack(mouseX, mouseY);
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        if (!(runtime.getBookmarkOverlay() instanceof BookmarkOverlay overlay) || !overlay.isListDisplayed()
                || !(overlay instanceof BookmarkOverlayAccessor access)) {
            return ItemStack.EMPTY;
        }
        return access.ae2tb$getBookmarkGrid().getIngredientUnderMouse(mouseX, mouseY)
                .filter(target -> target.canClickToFocus() && target.getElement().isVisible())
                .map(target -> target.getElement())
                .filter(element -> element.getBookmark().isPresent())
                .flatMap(element -> element.getTypedIngredient().getItemStack().stream())
                .findFirst().orElse(ItemStack.EMPTY);
    }

    private record PressedBookmark(Screen screen, MEStorageMenu menu, int button, ItemStack stack,
            InventoryAction action) {
    }
}
