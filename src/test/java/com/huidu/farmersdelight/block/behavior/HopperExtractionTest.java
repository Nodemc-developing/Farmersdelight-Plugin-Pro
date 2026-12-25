package com.huidu.farmersdelight.block.behavior;

import net.momirealms.craftengine.core.item.Item;
import net.momirealms.craftengine.core.world.Container;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HopperExtractionTest {
    @Test void bothDescriptorsAndTheHostInterfaceEnforceTheSameSlots() throws Exception {
        // Skip constructors that require a running Bukkit inventory and CraftEngine platform.
        Class<?> unsafe = Class.forName("sun.misc.Unsafe");
        var field = unsafe.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        var allocate = unsafe.getMethod("allocateInstance", Class.class);
        var host = java.util.Arrays.stream(Container.class.getMethods())
                .filter(method -> method.getName().equals("canTakeItem")).findFirst().orElseThrow();
        for (Class<?> type : List.of(CookingPotBlockEntityController.class,
                CuttingBoardBlockEntityController.class, SkilletBlockEntityController.class)) {
            var controller = allocate.invoke(field.get(null), type);
            if (controller instanceof CookingPotBlockEntityController) {
                var layout = type.getDeclaredField("layout");
                layout.setAccessible(true);
                layout.set(controller, CookingPotLayout.DEFAULT);
            }
            var legacy = type.getDeclaredMethod("canTakeItem", Object.class, int.class, Item.class);
            var modern = type.getDeclaredMethod("canTakeItem", Container.class, int.class, Item.class);
            for (int slot = -1; slot <= 9; slot++) {
                boolean allowed = controller instanceof CookingPotBlockEntityController && slot == 8
                        || controller instanceof CuttingBoardBlockEntityController && slot == 0;
                for (var method : List.of(legacy, modern, host)) {
                    assertEquals(allowed, method.invoke(controller, null, slot, null), method + " slot " + slot);
                }
            }
        }
    }
}
