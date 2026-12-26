package com.huidu.farmersdelight.gui;

import com.huidu.farmersdelight.api.util.ItemDelivery;
import com.huidu.farmersdelight.block.behavior.CookingPotBlockEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

// Decides how much of a finished meal a player should get from an output slot click and delivers it
// to their cursor or inventory (dropping leftovers). Kept apart from the GUI so the output handoff
// rules stay a single, self-contained concern.
public class CookingPotOutputTaker {

    private final CookingPotBlockEntity blockEntity;
    private final Map<Integer, Integer> slotMapping;

    public CookingPotOutputTaker(CookingPotBlockEntity blockEntity,
                                 Map<Integer, Integer> slotMapping) {
        this.blockEntity = blockEntity;
        this.slotMapping = slotMapping;
    }

    public int resolveOutputTakeAmount(InventoryClickEvent event, int guiSlot) {
        Integer entitySlot = slotMapping.get(guiSlot);
        if (entitySlot == null) {
            return 0;
        }
        ItemStack currentOutput = blockEntity.getInventorySlot(entitySlot);
        if (currentOutput == null || currentOutput.getType().isAir()) {
            return 0;
        }

        ItemStack cursor = event.getCursor();
        boolean cursorEmpty = cursor == null || cursor.getType().isAir();
        boolean rightClick = event.isRightClick();
        boolean shiftClick = event.isShiftClick();
        int guiStackLimit = event.getView().getTopInventory().getMaxStackSize();

        if (shiftClick) {
            return currentOutput.getAmount();
        }

        if (cursorEmpty) {
            return rightClick ? 1 : Math.min(currentOutput.getAmount(),
                    Math.min(currentOutput.getMaxStackSize(), guiStackLimit));
        }

        if (!cursor.isSimilar(currentOutput)) {
            return 0;
        }

        int availableCursorSpace = Math.min(cursor.getMaxStackSize(), guiStackLimit) - cursor.getAmount();
        if (availableCursorSpace <= 0) {
            return 0;
        }

        return Math.min(rightClick ? 1 : currentOutput.getAmount(), availableCursorSpace);
    }

    public ItemStack takeAndDeliver(InventoryClickEvent event, Player player, int guiSlot, int requestedAmount) {
        Integer entitySlot = slotMapping.get(guiSlot);
        if (entitySlot == null) return null;
        ItemStack delivered = blockEntity.deliverOutput(entitySlot, requestedAmount,
                meal -> deliverOutputToPlayer(event, player, meal));
        if (delivered != null) blockEntity.awardUsedRecipes(player, delivered);
        return delivered;
    }

    private boolean deliverOutputToPlayer(InventoryClickEvent event, Player player, ItemStack meal) {
        if (event.isShiftClick()) {
            return ItemDelivery.tryGiveOrDrop(player, player.getLocation(), meal);
        }

        ItemStack cursor = event.getCursor();
        if (cursor == null || cursor.getType().isAir()) {
            player.setItemOnCursor(meal);
            return true;
        }

        ItemStack previousCursor = cursor.clone();
        int space = Math.min(cursor.getMaxStackSize(), event.getView().getTopInventory().getMaxStackSize())
                - cursor.getAmount();
        if (cursor.isSimilar(meal) && space > 0) {
            int moved = Math.min(space, meal.getAmount());
            cursor.setAmount(cursor.getAmount() + moved);
            meal.setAmount(meal.getAmount() - moved);
            player.setItemOnCursor(cursor);
            if (meal.getAmount() <= 0) {
                return true;
            }
        }

        if (!ItemDelivery.tryGiveOrDrop(player, player.getLocation(), meal)) {
            player.setItemOnCursor(previousCursor);
            return false;
        }
        return true;
    }
}
