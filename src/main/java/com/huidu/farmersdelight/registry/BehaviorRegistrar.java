package com.huidu.farmersdelight.registry;

import com.huidu.farmersdelight.block.behavior.BasketBlockBehavior;
import com.huidu.farmersdelight.block.behavior.ConnectedRugBlockBehavior;
import com.huidu.farmersdelight.block.behavior.CookingPotBlockBehavior;
import com.huidu.farmersdelight.block.behavior.CuttingBoardBlockBehavior;
import com.huidu.farmersdelight.block.behavior.DoubleBlockRugBlockBehavior;
import com.huidu.farmersdelight.block.behavior.MushroomColonyBehavior;
import com.huidu.farmersdelight.block.behavior.OrganicCompostBlockBehavior;
import com.huidu.farmersdelight.block.behavior.RichSoilBlockBehavior;
import com.huidu.farmersdelight.block.behavior.RichSoilFarmlandBlockBehavior;
import com.huidu.farmersdelight.block.behavior.RopeBlockBehavior;
import com.huidu.farmersdelight.block.behavior.SeasonCropBehavior;
import com.huidu.farmersdelight.block.behavior.SkilletBlockBehavior;
import com.huidu.farmersdelight.block.behavior.StoveCookingBlockBehavior;
import com.huidu.farmersdelight.block.behavior.TallCropBlockBehavior;
import com.huidu.farmersdelight.block.behavior.TatamiPairingBehavior;
import com.huidu.farmersdelight.block.behavior.TomatoVineBlockBehavior;
import com.huidu.farmersdelight.block.behavior.WildPlantBlockBehavior;
import com.huidu.farmersdelight.block.behavior.WildRiceBlockBehavior;
import com.huidu.farmersdelight.condition.IsAdultCondition;
import com.huidu.farmersdelight.condition.IsBurningCondition;
import com.huidu.farmersdelight.condition.IsKnifeCondition;
import com.huidu.farmersdelight.effect.FoodBuffFunction;
import com.huidu.farmersdelight.i18n.I18n;
import com.huidu.farmersdelight.item.behavior.ConditionalBlockPlantingItemBehavior;
import com.huidu.farmersdelight.item.behavior.SkilletItemBehavior;
import com.huidu.farmersdelight.loot.AwardAdvancementFunction;
import com.huidu.farmersdelight.util.Constants;
import net.momirealms.craftengine.core.block.behavior.BlockBehaviorFactory;
import net.momirealms.craftengine.core.block.behavior.BlockBehaviors;
import net.momirealms.craftengine.core.item.behavior.ItemBehaviorFactory;
import net.momirealms.craftengine.core.item.behavior.ItemBehaviors;
import net.momirealms.craftengine.core.loot.function.LootFunctionFactory;
import net.momirealms.craftengine.core.loot.function.LootFunctions;
import net.momirealms.craftengine.core.plugin.context.CommonConditions;
import net.momirealms.craftengine.core.plugin.context.CommonFunctions;
import net.momirealms.craftengine.core.plugin.context.Condition;
import net.momirealms.craftengine.core.plugin.context.Context;
import net.momirealms.craftengine.core.plugin.context.condition.ConditionFactory;
import net.momirealms.craftengine.core.plugin.context.function.Function;
import net.momirealms.craftengine.core.plugin.context.function.FunctionFactory;
import net.momirealms.craftengine.core.registry.BuiltInRegistries;
import net.momirealms.craftengine.core.util.Key;

public final class BehaviorRegistrar {

    private BehaviorRegistrar() {
    }

    public static void registerBlockBehaviors() {
        registerBlockBehaviors(null);
    }

    public static void registerBlockBehaviors(com.huidu.farmersdelight.FarmersDelightPlugin plugin) {
        registerBehavior(Constants.BEHAVIOR_CONNECTED_RUG, ConnectedRugBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_DOUBLE_BLOCK, DoubleBlockRugBlockBehavior.factory(plugin));
        registerBehavior(Constants.BEHAVIOR_BASKET, BasketBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_COOKING_POT, CookingPotBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_CUTTING_BOARD, CuttingBoardBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_SKILLET, SkilletBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_STOVE, StoveCookingBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_SEASON_CROP, SeasonCropBehavior.factory(
                plugin == null ? new com.huidu.farmersdelight.compat.CropSeasons() : plugin.cropSeasons()));
        registerBehavior(Constants.BEHAVIOR_TALL_CROP, TallCropBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_TATAMI, TatamiPairingBehavior.factory(plugin));
        registerBehavior(Constants.BEHAVIOR_WILD_RICE, WildRiceBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_ROPE, RopeBlockBehavior.FACTORY);
        registerBehavior("farmersdelight:rope_fence", com.huidu.farmersdelight.block.behavior.RopeFenceBlockBehavior.FACTORY);
        registerBehavior("farmersdelight:rope_fence_gate", com.huidu.farmersdelight.block.behavior.RopeFenceGateBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_MUSHROOM_COLONY, MushroomColonyBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_WILD_PLANT, WildPlantBlockBehavior.FACTORY);
        registerBehavior("farmersdelight:sandy_shrub", com.huidu.farmersdelight.block.behavior.SandyShrubBlockBehavior.factory(plugin));
        registerBehavior(Constants.BEHAVIOR_TOMATO_VINE, TomatoVineBlockBehavior.factory(plugin));
        registerBehavior("farmersdelight:tomato_growth", com.huidu.farmersdelight.block.behavior.TomatoGrowthBlockBehavior.factory(plugin));
        registerBehavior(Constants.BEHAVIOR_CAMPFIRE_SIGNAL_SMOKE,
                (block, section) -> new com.huidu.farmersdelight.block.behavior.CampfireSignalSmokeBehavior(block, plugin));
        registerBehavior(Constants.BEHAVIOR_ORGANIC_COMPOST, OrganicCompostBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_RICH_SOIL, RichSoilBlockBehavior.FACTORY);
        registerBehavior(Constants.BEHAVIOR_RICH_SOIL_FARMLAND, RichSoilFarmlandBlockBehavior.factory(plugin));
        com.huidu.farmersdelight.block.behavior.CompatibilityMechanicFactories.blockFactories(plugin)
                .forEach((suffix, factory) -> registerBehavior("farmersdelight:" + suffix, factory));

        // Census line, not news on a healthy boot: routed through the startup detail channel so it is
        // recorded at FINE normally and raised to INFO only for an operator debugging the load phase.
        I18n.logDetail("startup", "plugin.registered_block_behaviors");
    }

    public static void registerItemBehaviors() {
        registerItemBehaviors(null);
    }

    public static void registerItemBehaviors(com.huidu.farmersdelight.FarmersDelightPlugin plugin) {
        registerItemBehavior();
        registerItemBehavior(Constants.ITEM_BEHAVIOR_SKILLET, SkilletItemBehavior.FACTORY);
        com.huidu.farmersdelight.block.behavior.CompatibilityMechanicFactories.itemFactories(
                plugin == null ? () -> null : plugin::getSkewerCookingService)
                .forEach((suffix, factory) -> registerItemBehavior("farmersdelight:" + suffix, factory));
    }

    public static void registerFunctions() {
        registerFunctions(null);
    }

    public static void registerFunctions(com.huidu.farmersdelight.FarmersDelightPlugin plugin) {
        registerFunction("farmersdelight:comfort",
                FoodBuffFunction.factory(plugin, FoodBuffFunction.Kind.COMFORT, CommonConditions::fromConfig));
        registerFunction("farmersdelight:nourishment",
                FoodBuffFunction.factory(plugin, FoodBuffFunction.Kind.NOURISHMENT, CommonConditions::fromConfig));
        com.huidu.farmersdelight.effect.ContentEffectFunction.factories(plugin)
                .forEach((suffix, factory) -> registerFunction("farmersdelight:" + suffix, factory));
    }

    // Conditions and loot functions the bundled drop packs use, so a rule that needs plugin knowledge (what
    // counts as a knife, whether the victim was an adult) or plugin state (the advancement system) can live
    // in the pack next to the rest of its loot instead of in a Java listener.
    public static void registerConditions() {
        registerCondition(Constants.CONDITION_IS_ADULT, IsAdultCondition.FACTORY);
        registerCondition(Constants.CONDITION_IS_BURNING, IsBurningCondition.FACTORY);
        registerCondition(Constants.CONDITION_IS_KNIFE, IsKnifeCondition.FACTORY);
        registerCondition("farmersdelight:is_sneaking", com.huidu.farmersdelight.condition.SneakingCondition.FACTORY);
    }

    public static void registerLootFunctions() {
        registerLootFunctions(null);
    }

    public static void registerLootFunctions(com.huidu.farmersdelight.FarmersDelightPlugin plugin) {
        registerLootFunction(Constants.LOOT_FUNCTION_AWARD_ADVANCEMENT, AwardAdvancementFunction.FACTORY);
        registerLootFunction("farmersdelight:grant_advancement", com.huidu.farmersdelight.loot.GrantAdvancementFunction.factory(plugin));
    }

    private static void registerBehavior(String key, BlockBehaviorFactory<?> factory) {
        Key keyObj = Key.of(key);
        if (BuiltInRegistries.BLOCK_BEHAVIOR_TYPE.getValue(keyObj) == null) {
            BlockBehaviors.register(keyObj, factory);
        }
    }

    private static void registerItemBehavior() {
        registerItemBehavior(Constants.ITEM_BEHAVIOR_CONDITIONAL_PLANTING, ConditionalBlockPlantingItemBehavior.FACTORY);
    }

    private static void registerItemBehavior(String key, ItemBehaviorFactory<?> factory) {
        Key keyObj = Key.of(key);
        if (BuiltInRegistries.ITEM_BEHAVIOR_TYPE.getValue(keyObj) == null) {
            ItemBehaviors.register(keyObj, factory);
        }
    }

    private static <T extends Function<Context>> void registerFunction(String key, FunctionFactory<Context, T> factory) {
        Key keyObj = Key.of(key);
        if (BuiltInRegistries.COMMON_FUNCTION_TYPE.getValue(keyObj) == null) {
            CommonFunctions.register(keyObj, factory);
        }
    }

    private static <T extends Condition<Context>> void registerCondition(String key, ConditionFactory<Context, T> factory) {
        Key keyObj = Key.of(key);
        if (BuiltInRegistries.COMMON_CONDITION_TYPE.getValue(keyObj) == null) {
            CommonConditions.register(keyObj, factory);
        }
    }

    private static void registerLootFunction(String key, LootFunctionFactory<?> factory) {
        Key keyObj = Key.of(key);
        if (BuiltInRegistries.LOOT_FUNCTION_TYPE.getValue(keyObj) == null) {
            LootFunctions.register(keyObj, factory);
        }
    }
}
