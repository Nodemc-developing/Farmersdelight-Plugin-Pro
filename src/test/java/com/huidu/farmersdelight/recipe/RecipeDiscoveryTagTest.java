package com.huidu.farmersdelight.recipe;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RecipeDiscoveryTagTest {
    @Test
    void nativeEditorRoundTripPreservesDiscoveryAndStationFields() {
        for (String spelling : List.of("discover-on-tags", "discovery_tags", "discovery-tags")) {
            var tags = List.of("#c:crops/tomato");
            var pot = new YamlConfiguration();
            NativeRecipeSchema.formatPot(Map.of(spelling, tags, "match-mode", "fuzzy", "group", "soup"))
                    .forEach(pot::set);
            var normalized = RecipeSchemaAdapter.normalizePot(pot);
            assertEquals("fuzzy", normalized.getString("match-mode"));
            assertEquals("soup", normalized.getString("group"));
            assertEquals(List.of("c:crops/tomato"), RecipeDiscoveryManager.discoveryTags(normalized));
            var board = new YamlConfiguration();
            NativeRecipeSchema.formatBoard(Map.of(spelling, tags, "sound", "demo:cut", "sound-volume", 0.5))
                    .forEach(board::set);
            normalized = RecipeSchemaAdapter.normalizeBoard(board);
            assertEquals(0.5, normalized.getDouble("sound-volume"));
            assertEquals(List.of("c:crops/tomato"), RecipeDiscoveryManager.discoveryTags(normalized));
        }
    }

    @Test
    void onlyAnExplicitTriggerIndexesTomatoAndDeduplicatesTheSameRecipe() throws Exception {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString("""
                legacy:
                  ingredients: ["#c:crops/tomato"]
                aliases:
                  discovery_tags: ["#c:crops/tomato"]
                sauce:
                  discover-on-tags: ["c:crops/tomato", "#c:crops/tomato"]
                """);
        assertEquals(List.of(), RecipeDiscoveryManager.discoveryTags(yaml.getConfigurationSection("legacy")));
        assertEquals(List.of("c:crops/tomato"),
                RecipeDiscoveryManager.discoveryTags(yaml.getConfigurationSection("sauce")));
        assertEquals(List.of("c:crops/tomato"),
                RecipeDiscoveryManager.discoveryTags(yaml.getConfigurationSection("aliases")));
        var index = new RecipeDiscoveryManager.ObtainIndex(
                Map.of("demo:cherry_tomato", Set.of("pot sauce", "pot existing_exact")),
                Map.of("c:crops/tomato", Set.of("pot sauce")), RecipeUnlockRules.EMPTY, false);
        assertEquals(Set.of("pot sauce", "pot existing_exact"),
                index.keysFor("demo:cherry_tomato", "c:crops/tomato"::equals));
        assertEquals(Set.of("pot sauce"), index.keysFor("demo:second_tomato", "c:crops/tomato"::equals));
        assertTrue(index.keysFor("minecraft:stone", ignored -> false).isEmpty());
    }
}
