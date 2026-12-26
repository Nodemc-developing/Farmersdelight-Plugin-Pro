package com.huidu.farmersdelight.util.compat;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class KaleidoscopeCompatTest {
    @Test void recordedListsKeepDuplicatesAndNormalizeCraftEnginePrefixes() {
        assertEquals(List.of("minecraft:beef", "minecraft:beef", "farmersdelight:tomato"),
                KaleidoscopeCompat.parseIngredients("minecraft:beef, minecraft:beef,craftengine:farmersdelight:tomato"));
    }
    @Test void malformedAndOversizedListsAreRejectedAsAWhole() {
        for (String text : List.of("minecraft:beef,", ",minecraft:beef", "minecraft:beef,broken", "minecraft:air",
                "minecraft:beef,".repeat(10), "x".repeat(4097), "")) {
            assertTrue(KaleidoscopeCompat.parseIngredients(text).isEmpty(), text.substring(0, Math.min(30, text.length())));
        }
        assertTrue(KaleidoscopeCompat.parseIngredients(null).isEmpty());
        assertEquals(9, KaleidoscopeCompat.parseIngredients(String.join(",", java.util.Collections.nCopies(9, "minecraft:beef"))).size());
    }
    @Test
    void aCraftEngineItemIdIsPrefixedForTheOtherRegistry() {
        assertEquals("craftengine:farmersdelight:flint_knife",
                KaleidoscopeCompat.toKnifeRegisterId("farmersdelight:flint_knife"));
        assertEquals("craftengine:farmersdelight:iron_knife",
                KaleidoscopeCompat.toKnifeRegisterId(" FarmersDelight:Iron_Knife "));
    }

    @Test
    void vanillaAndAlreadyPrefixedIdsAreRegisteredAsTheyAre() {
        assertEquals("minecraft:iron_sword", KaleidoscopeCompat.toKnifeRegisterId("minecraft:iron_sword"));
        assertEquals("craftengine:other:knife", KaleidoscopeCompat.toKnifeRegisterId("craftengine:other:knife"));
    }

    @Test
    void multiPartAndMalformedIdsAreNotRegistered() {
        assertNull(KaleidoscopeCompat.toKnifeRegisterId("mmoitems:SWORD:steel_knife"), "a three-part id is not a CE id");
        assertNull(KaleidoscopeCompat.toKnifeRegisterId("knife"));
        assertNull(KaleidoscopeCompat.toKnifeRegisterId(""));
        assertNull(KaleidoscopeCompat.toKnifeRegisterId(null));
    }

    @Test
    void importedIdsLoseTheOtherPluginsPrefix() {
        assertEquals("farmersdelight:flint_knife",
                KaleidoscopeCompat.normalizeKnifeId("craftengine:farmersdelight:flint_knife"));
        assertEquals("minecraft:iron_sword", KaleidoscopeCompat.normalizeKnifeId("Minecraft:Iron_Sword"));
        assertNull(KaleidoscopeCompat.normalizeKnifeId(" "));
    }

    @Test
    void tagMembersKeepNestedReferencesAndLoseTheItemPrefix() {
        assertEquals("#kaleidoscopecookery:other", KaleidoscopeCompat.normalizeTagMember("#KaleidoscopeCookery:Other"));
        assertEquals("kaleidoscopecookery:iron_knife",
                KaleidoscopeCompat.normalizeTagMember("craftengine:kaleidoscopecookery:iron_knife"));
        assertNull(KaleidoscopeCompat.normalizeTagMember("plain"), "a tag member needs a namespace");
        assertNull(KaleidoscopeCompat.normalizeTagMember(null));
    }

    @Test
    void tagKeysAreLowercaseWithoutTheHash() {
        assertEquals("kaleidoscopecookery:kitchen_knife",
                KaleidoscopeCompat.normalizeTagKey("#KaleidoscopeCookery:Kitchen_Knife"));
        assertNull(KaleidoscopeCompat.normalizeTagKey("#"));
        assertNull(KaleidoscopeCompat.normalizeTagKey("kitchen_knife"));
    }

    @Test
    void importedKnivesAreIgnoredWhileTheSwitchIsOff() {
        assertFalse(KaleidoscopeCompat.isImportedKnife("craftengine:farmersdelight:flint_knife"));
        assertFalse(KaleidoscopeCompat.isImportedKnife(null));
    }
}
