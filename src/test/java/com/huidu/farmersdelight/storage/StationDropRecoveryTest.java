package com.huidu.farmersdelight.storage;

import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class StationDropRecoveryTest {
    @Test
    void baselineWriterMatchesThePaperCollectionFormat() throws IOException {
        List<ItemStack> items = List.of(stack((byte) 1), stack((byte) 2));
        assertArrayEquals(ItemStack.serializeItemsAsBytes(items), StationDropRecovery.serializeItems(items));
    }

    private static ItemStack stack(byte id) {
        return new ItemStack() {
            @Override public boolean isEmpty() { return false; }
            @Override public byte[] serializeAsBytes() { return new byte[]{id, 42}; }
        };
    }
}
