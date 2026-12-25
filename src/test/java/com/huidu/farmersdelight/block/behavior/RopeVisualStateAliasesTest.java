package com.huidu.farmersdelight.block.behavior;

import net.momirealms.craftengine.core.block.BlockStateWrapper;
import net.momirealms.craftengine.core.pack.allocator.VisualBlockStateAllocator;
import net.momirealms.craftengine.core.util.Key;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Array;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.function.Function;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RopeVisualStateAliasesTest {
    private static final String OLD_POST = "farmersdelight:rope[appearance=east=false,north=false,south=false,west=false]";
    private static final String POST_ALIAS = "twisting_vines[id=farmersdelight:rope/appearance_0]";

    @Test void installsBothAliasesWithTheActualHostGroups(@TempDir Path directory) throws Exception {
        // CE 26.12 takes a candidate count where previous versions took an array.
        var constructor = VisualBlockStateAllocator.class.getConstructors()[0];
        var type = constructor.getParameterTypes()[1];
        Object candidates = type == int.class ? 0 : Array.newInstance(type.componentType(), 0);
        Function<String, BlockStateWrapper> factory = key -> fail("Unexpected cache read");
        var allocator = (VisualBlockStateAllocator) constructor.newInstance(directory.resolve("cache"), candidates, factory);
        allocator.reset();
        var field = VisualBlockStateAllocator.class.getDeclaredField("cachedBlockStates");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        var states = (Map<String, BlockStateWrapper>) field.get(allocator);
        states.put(OLD_POST, state("twisting_vines"));
        states.put("kelp[id=farmersdelight:rope/appearance_16]", state("kelp"));
        states.put("twisting_vines[id=farmersdelight:rope/appearance_1]", state("kelp"));
        assertEquals(2, RopeVisualStateAliases.install(allocator));
        assertEquals(0, RopeVisualStateAliases.install(allocator));
    }

    private static BlockStateWrapper state(String block) {
        return (BlockStateWrapper) Proxy.newProxyInstance(BlockStateWrapper.class.getClassLoader(),
                new Class<?>[]{BlockStateWrapper.class}, (proxy, method, args) -> {
                    if (method.getName().equals("ownerId")) return Key.minecraft(block);
                    throw new AssertionError(method);
                });
    }

    @Test void dryPostUsesTheExactOldAppearanceWithoutMutatingSavedMappings() {
        Map<String, String> cache = new LinkedHashMap<>(Map.of(OLD_POST, "old-vine", "other-pack", "other-state"));
        assertEquals(Map.of(POST_ALIAS, "old-vine"), RopeVisualStateAliases.choose(cache, value -> value.endsWith("vine")));
        assertEquals(Map.of(OLD_POST, "old-vine", "other-pack", "other-state"), cache);
    }

    @Test void anAlreadyPublishedExplicitAliasRetainsItsAssignedVisual() {
        Map<String, String> cache = Map.of(OLD_POST, "old-vine", POST_ALIAS, "new-vine");
        assertEquals(Map.of(POST_ALIAS, "new-vine"), RopeVisualStateAliases.choose(cache, value -> value.endsWith("vine")));
    }

    @Test void unrelatedBlocksOrVisualGroupsAreNeverMappedIntoRopeAliases() {
        Map<String, String> cache = Map.of(OLD_POST, "wrong-leaf", "another:rope[appearance=east=false,north=false,south=false,west=false]", "some-vine");
        assertTrue(RopeVisualStateAliases.choose(cache, value -> value.endsWith("vine")).isEmpty());
    }

    @Test void wetRopesReuseTheAlreadyAssignedFirstWetColliderWithoutChangingOldMappings() {
        Map<String, String> cache = Map.of("kelp[id=farmersdelight:rope/appearance_16]", "first-kelp",
                "kelp[id=farmersdelight:rope/appearance_17]", "second-kelp", "other:kelp", "other-kelp");
        assertEquals(Map.of("kelp[id=farmersdelight:rope/waterlogged]", "first-kelp"), RopeVisualStateAliases.chooseWet(cache, value -> value.endsWith("kelp")));
        assertEquals(3, cache.size());
        assertEquals("second-kelp", cache.get("kelp[id=farmersdelight:rope/appearance_17]"));
    }

    @Test void anAlreadyAssignedSharedWetColliderTakesPrecedenceOverTheEarlierSixteen() {
        Map<String, String> cache = Map.of("kelp[id=farmersdelight:rope/appearance_16]", "first-kelp",
                "kelp[id=farmersdelight:rope/waterlogged]", "shared-kelp");
        assertEquals(Map.of("kelp[id=farmersdelight:rope/waterlogged]", "shared-kelp"), RopeVisualStateAliases.chooseWet(cache, value -> value.endsWith("kelp")));
    }

    @Test void aFreshInstallationMakesNoHiddenAllocationBeforeTheContentExists() {
        assertTrue(RopeVisualStateAliases.chooseWet(Map.of(), value -> true).isEmpty());
        assertTrue(RopeVisualStateAliases.chooseWet(Map.of("another:kelp", "other-kelp"), value -> true).isEmpty());
    }
}
