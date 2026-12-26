package com.huidu.farmersdelight.block.behavior;

import com.huidu.farmersdelight.recipe.CookingPotRecipe;
import com.huidu.farmersdelight.util.BlockPosKey;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CookingPotRecipeValidityTest {
    @Test
    void staticResultsAreCachedAndRepublishReplacesAndRemovesTheCurrentObject() {
        var pot = new CookingPotBlockEntity(new BlockPosKey(0, 0, 0));
        var original = recipe(200);
        var replacement = recipe(400);
        AtomicInteger matches = new AtomicInteger();
        assertTrue(pot.canCookInternal(1, () -> { matches.incrementAndGet(); return original; }, candidate -> true));
        assertTrue(pot.canCookInternal(1, () -> fail("unchanged static input was matched twice"), candidate -> true));
        assertSame(original, pot.getCurrentRecipe());

        assertTrue(pot.canCookInternal(2, () -> { matches.incrementAndGet(); return replacement; }, candidate -> true));
        assertSame(replacement, pot.getCurrentRecipe());
        assertFalse(pot.canCookInternal(3, () -> { matches.incrementAndGet(); return null; }, candidate -> true));
        assertNull(pot.getCurrentRecipe());
        assertEquals(3, matches.get());
    }

    private static CookingPotRecipe recipe(int duration) {
        return new CookingPotRecipe("same_id", List.of(), null, false,
                new CookingPotConcurrencyTest.StubStack(1), 0, duration, "", 0);
    }
}
