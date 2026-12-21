package me.myogoo.ae2tb.integration.jei;

import appeng.helpers.InventoryAction;
import appeng.menu.me.common.MEStorageMenu;
import com.mojang.blaze3d.platform.InputConstants;
import me.myogoo.ae2tb.client.KeyBindings;
import me.myogoo.ae2tb.client.ScreenContexts;
import me.myogoo.ae2tb.config.AE2TBConfig;
import me.myogoo.ae2tb.init.AE2TBItems;
import me.myogoo.ae2tb.integration.ae2.HandleInteraction;
import me.myogoo.ae2tb.mixin.jei.BookmarkOverlayAccessor;
import me.myogoo.myotus.menu.TerminalUpgradeHelper;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import mezz.jei.gui.recipes.RecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** JEI owns the hit test; NeoForge supplies the input before JEI's default actions. */
public final class JeiBookmarkInputHandler {
    private final IJeiRuntime runtime;
    private Press pending;

    private record Press(Screen screen, MEStorageMenu menu, int button, ItemStack stack, InventoryAction action) {}

    JeiBookmarkInputHandler(IJeiRuntime runtime) {
        this.runtime = runtime;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        pending = null;
        var action = action(InputConstants.Type.MOUSE.getOrCreate(event.getButton()));
        if (action == null) return;
        var menu = activeMenu();
        if (menu == null) return;
        var stack = hoveredBookmark(event.getMouseX(), event.getMouseY());
        if (stack.isEmpty()) return;
        pending = new Press(event.getScreen(), menu, event.getButton(), stack.copy(), action);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        var press = pending;
        if (press == null || press.button() != event.getButton()) return;
        pending = null;
        if (event.getScreen() != press.screen() || activeMenu() != press.menu()
                || !ItemStack.isSameItemSameComponents(press.stack(), hoveredBookmark(event.getMouseX(), event.getMouseY()))) return;
        HandleInteraction.sendPacket(press.menu(), press.stack(), press.action());
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (event.getScreen().getFocused() instanceof EditBox || runtime.getIngredientListOverlay().hasKeyboardFocus()) return;
        var action = action(InputConstants.getKey(event.getKeyCode(), event.getScanCode()));
        if (action == null) return;
        var menu = activeMenu();
        if (menu == null) return;
        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        var stack = hoveredBookmark(
                minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth(),
                minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
        if (stack.isEmpty()) return;
        HandleInteraction.sendPacket(menu, stack, action);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onClosing(ScreenEvent.Closing event) {
        pending = null;
    }

    private ItemStack hoveredBookmark(double mouseX, double mouseY) {
        if (!(runtime.getBookmarkOverlay() instanceof BookmarkOverlay overlay) || !overlay.isListDisplayed()
                || !(overlay instanceof BookmarkOverlayAccessor access)) return ItemStack.EMPTY;
        return access.ae2tb$getBookmarkGrid().getIngredientUnderMouse(mouseX, mouseY)
                .filter(target -> target.canClickToFocus() && target.getElement().isVisible())
                .filter(target -> target.getElement().getBookmark().isPresent())
                .flatMap(target -> target.getElement().getTypedIngredient().getItemStack().stream())
                .findFirst().orElse(ItemStack.EMPTY);
    }

    private static MEStorageMenu activeMenu() {
        var minecraft = Minecraft.getInstance();
        if (!ScreenContexts.isTerminalOrRecipeViewerScreen(minecraft.screen, RecipesGui.class)) return null;
        var player = minecraft.player;
        if (player == null || !(player.containerMenu instanceof MEStorageMenu menu)) return null;
        return AE2TBConfig.QoL() || TerminalUpgradeHelper.hasUpgrade(menu, AE2TBItems.TERMINAL_BOOKMARK_INTERACT_CARD.get())
                ? menu : null;
    }

    private static InventoryAction action(InputConstants.Key key) {
        if (KeyBindings.PICKED_ITEM_AUTOCRAFTING.isActiveAndMatches(key)) return InventoryAction.AUTO_CRAFT;
        if (KeyBindings.PICKUP_SET_ITEM.isActiveAndMatches(key)) return InventoryAction.SHIFT_CLICK;
        if (KeyBindings.PICKUP_SINGLE_ITEM.isActiveAndMatches(key)) return InventoryAction.PICKUP_SINGLE;
        return null;
    }
}
