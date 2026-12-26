package com.huidu.farmersdelight.listener.worlddata;

import com.huidu.farmersdelight.FarmersDelightPlugin;
import com.huidu.farmersdelight.api.trade.TradeOptions;
import com.huidu.farmersdelight.listener.worlddata.WorldDataConfig.TradeOffer;
import com.huidu.farmersdelight.pack.PackSection;
import com.huidu.farmersdelight.pack.PackSections;
import com.huidu.farmersdelight.util.ItemUtils;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static com.huidu.farmersdelight.api.config.ConfigSectionReader.*;

/** Reads the CE sections after item publication. One malformed offer cannot invalidate other packs. */
public final class AddonVillagerTradesPackLoader {
    private AddonVillagerTradesPackLoader() {}

    public static void reload(FarmersDelightPlugin plugin) {
        var offers = collect(plugin.packSectionsOf(PackSection.TRADES), id -> {
            var item = ItemUtils.createItem(id);
            return item != null && !item.getType().isAir();
        }, key -> Registry.VILLAGER_PROFESSION.get(key) != null, plugin.getLogger()::warning);
        for (String id : ExternalVillagerTrades.replacePackTrades(offers)) {
            plugin.getLogger().warning("Skipping CE villager trade " + id + " because it is already registered");
        }
    }

    public static void clear() {
        ExternalVillagerTrades.replacePackTrades(Map.of());
    }

    static Map<String, TradeOffer> collect(List<PackSections.Section> sections, Predicate<String> itemExists,
                                           Predicate<NamespacedKey> professionExists, Consumer<String> warn) {
        Map<String, TradeOffer> offers = new LinkedHashMap<>();
        for (var section : sections) {
            String rootKey = PackSection.TRADES.rootKey();
            var root = section.yaml() == null ? null : section.yaml().getConfigurationSection(rootKey);
            if (root == null) {
                warn.accept("Missing " + rootKey + " section at " + section.source());
                continue;
            }
            for (String entry : root.getKeys(false)) {
                try {
                    String id = entry.contains(":") ? entry : section.namespace() + ":" + entry;
                    ConfigurationSection row = root.getConfigurationSection(entry);
                    if (row == null || NamespacedKey.fromString(id) == null) {
                        throw new IllegalArgumentException("expected a namespaced trade section");
                    }
                    TradeOffer offer = parse(row, itemExists, professionExists);
                    if (offers.putIfAbsent(id, offer) != null) {
                        throw new IllegalArgumentException("duplicate trade id " + id);
                    }
                } catch (RuntimeException failure) {
                    warn.accept("Invalid " + rootKey + "." + entry + " at " + section.source() + " - " + failure.getMessage());
                }
            }
        }
        return offers;
    }

    private static TradeOffer parse(ConfigurationSection row, Predicate<String> itemExists,
                                    Predicate<NamespacedKey> professionExists) {
        String profession = optionalString(row, "profession", "").trim().toLowerCase(Locale.ROOT);
        int level = 0;
        if (profession.isEmpty()) {
            profession = null;
        } else {
            var key = NamespacedKey.fromString(profession);
            level = optionalInt(row, "level", 1);
            if (key == null || !professionExists.test(key) || level < 1 || level > 5) {
                throw new IllegalArgumentException("unknown profession or level outside 1-5");
            }
        }
        String ingredient = requireString(row, "ingredient").trim();
        String result = requireString(row, "result").trim();
        String extra = optionalString(row, "additional-ingredient", "").trim();
        int amount = optionalInt(row, "ingredient-amount", 1);
        int count = optionalInt(row, "result-amount", 1);
        int extraAmount = extra.isEmpty() ? 0 : optionalInt(row, "additional-ingredient-amount", 1);
        if (amount <= 0 || count <= 0 || (!extra.isEmpty() && extraAmount <= 0)) {
            throw new IllegalArgumentException("item amounts must be positive");
        }
        if (ingredient.isEmpty() || result.isEmpty() || !itemExists.test(ingredient) || !itemExists.test(result)
                || (!extra.isEmpty() && !itemExists.test(extra))) {
            throw new IllegalArgumentException("missing or unknown ingredient or result");
        }
        var options = new TradeOptions(optionalInt(row, "max-uses", 12), optionalInt(row, "xp", 1, "villager-xp"),
                (float) optionalDouble(row, "price-multiplier", 0.05), optionalDouble(row, "chance", 0.15),
                optionalBoolean(row, "experience-reward", true), optionalBoolean(row, "ignore-discounts", false),
                optionalInt(row, "demand", 0));
        return new TradeOffer(profession, level, ingredient, amount, extra.isEmpty() ? null : extra, extraAmount,
                result, count, options.maxUses(), options.villagerXp(), options.priceMultiplier(), options.chance(),
                options.experienceReward(), options.ignoreDiscounts(), options.demand());
    }
}
