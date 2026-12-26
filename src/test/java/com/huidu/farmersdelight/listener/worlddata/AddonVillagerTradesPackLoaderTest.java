package com.huidu.farmersdelight.listener.worlddata;

import com.huidu.farmersdelight.api.trade.TradeOptions;
import com.huidu.farmersdelight.listener.worlddata.WorldDataConfig.TradeOffer;
import com.huidu.farmersdelight.pack.PackSection;
import com.huidu.farmersdelight.pack.PackSections;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AddonVillagerTradesPackLoaderTest {
    @Test
    void parsesBothMerchantsAndIsolatesInvalidRows() throws Exception {
        var yaml = new YamlConfiguration();
        yaml.loadFromString("""
                farmersdelight_villager_trades:
                  soup:
                    profession: minecraft:farmer
                    level: 4
                    ingredient: minecraft:emerald
                    ingredient-amount: 2
                    additional-ingredient: minecraft:bowl
                    result: demo:soup
                    xp: 8
                    demand: 3
                    experience-reward: false
                    ignore-discounts: true
                  invalid: {ingredient: minecraft:emerald, result: demo:soup, level: 8, profession: farmer}
                  unknown: {ingredient: demo:missing, result: demo:soup}
                  odds: {ingredient: minecraft:bowl, result: demo:soup, chance: 2}
                  malformed: {ingredient: minecraft:bowl, result: demo:soup, demand: bad}
                  other:bowl: {ingredient: minecraft:emerald, result: minecraft:bowl}
                """);
        var warnings = new ArrayList<String>();
        var section = new PackSections.Section(PackSection.TRADES, "demo.yml", "demo", yaml);
        var offers = AddonVillagerTradesPackLoader.collect(List.of(section),
                item -> !item.equals("demo:missing"), key -> key.getKey().equals("farmer"), warnings::add);
        assertEquals(4, warnings.size());
        assertEquals(Set.of("demo:soup", "other:bowl"), offers.keySet());
        assertEquals(new TradeOffer("minecraft:farmer", 4, "minecraft:emerald", 2, "minecraft:bowl", 1,
                "demo:soup", 1, 12, 8, 0.05f, 0.15, false, true, 3), offers.get("demo:soup"));
        assertEquals(new TradeOffer(null, 0, "minecraft:emerald", 1, "minecraft:bowl", 1,
                12, 1, 0.05f, 0.15), offers.get("other:bowl"));
    }

    @Test
    void packReloadLeavesRuntimeAndConfiguredOffersIntact() {
        var single = new TradeOffer("farmer", 1, "minecraft:emerald", 1, "demo:soup", 1, 12, 1, 0.05f, 1);
        var pair = new TradeOffer("minecraft:farmer", 1, "minecraft:emerald", 1, "minecraft:bowl", 1,
                "demo:soup", 1, 12, 1, 0.05f, 1);
        assertNotEquals(VillagerTradeListener.tradeKey(single), VillagerTradeListener.tradeKey(pair));
        try {
            ExternalVillagerTrades.register("demo:configured", single);
            assertEquals(Set.of("demo:configured"), ExternalVillagerTrades.replacePackTrades(
                    Map.of("demo:configured", pair, "demo:pack", pair, "demo:old", pair)));
            assertTrue(ExternalVillagerTrades.villagerTradesFor("farmer", 1).contains(pair));
            ExternalVillagerTrades.register("demo:pack", single);
            AddonVillagerTradesPackLoader.clear();
            assertFalse(ExternalVillagerTrades.isRegistered("demo:old"));
            assertTrue(ExternalVillagerTrades.isRegistered("demo:configured"));
            assertTrue(ExternalVillagerTrades.isRegistered("demo:pack"));
            assertFalse(ExternalVillagerTrades.villagerTradesFor("farmer", 1).contains(pair));
        } finally {
            AddonVillagerTradesPackLoader.clear();
            ExternalVillagerTrades.unregister("demo:configured");
            ExternalVillagerTrades.unregister("demo:pack");
        }
    }

    @Test
    void tradeOptionsAreImmutableAndRejectInvalidValues() {
        var defaults = TradeOptions.defaults();
        assertEquals(0, defaults.demand());
        assertTrue(TradeOptions.isValid(defaults.withDemand(1).withIgnoreDiscounts(true)));
        assertThrows(IllegalArgumentException.class, () -> defaults.withMaxUses(0));
        assertThrows(IllegalArgumentException.class, () -> defaults.withPriceMultiplier(Float.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> defaults.withChance(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> defaults.withVillagerXp(-1));
        assertThrows(IllegalArgumentException.class, () -> defaults.withDemand(-1));
    }
}
