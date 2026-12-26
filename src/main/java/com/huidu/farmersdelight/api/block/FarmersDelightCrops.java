package com.huidu.farmersdelight.api.block;

import com.huidu.farmersdelight.block.behavior.TallCropBlockBehavior;
import com.huidu.farmersdelight.block.behavior.TomatoVineBlockBehavior;
import com.huidu.farmersdelight.util.CustomBlockUtils;
import net.momirealms.craftengine.bukkit.api.CraftEngineBlocks;
import net.momirealms.craftengine.bukkit.block.behavior.CropBlockBehavior;
import net.momirealms.craftengine.core.block.BlockDefinition;
import net.momirealms.craftengine.core.block.ImmutableBlockState;
import net.momirealms.craftengine.core.block.property.Property;
import net.momirealms.craftengine.core.util.Key;
import org.bukkit.block.Block;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** Read-only crop queries. Live block lookups require the owning region and never load a chunk. */
@ApiStatus.NonExtendable
public final class FarmersDelightCrops {

    private FarmersDelightCrops() {
    }

    public static boolean isCrop(Block block) {
        return isCropBlockId(blockKey(block));
    }

    public static boolean isCropBlockId(Key blockId) {
        if (blockId == null) {
            return false;
        }
        if (TallCropBlockBehavior.getBehavior(blockId) != null
                || TomatoVineBlockBehavior.getBehavior(blockId) != null) {
            return true;
        }
        BlockDefinition definition = CraftEngineBlocks.byId(blockId);
        return definition != null
                && CustomBlockUtils.cropBehavior(definition.defaultState()) != null;
    }

    /** Alias for callers that speak in terms of maturity rather than harvest readiness. */
    public static boolean isMature(Block block) {
        return isHarvestReady(block);
    }

    /** A read-only snapshot of the live crop at the block, or null when it is not a known crop. */
    public static @Nullable CropSnapshot snapshot(Block block) {
        if (block == null) {
            return null;
        }
        ImmutableBlockState state = CustomBlockUtils.getStateIfResident(block);
        if (state == null || state.isEmpty()) {
            return null;
        }
        Key blockId = state.owner().value().id();
        TallCropBlockBehavior tall = TallCropBlockBehavior.getBehavior(blockId);
        if (tall != null) {
            int age = tall.getAge(state);
            return new CropSnapshot(blockId.toString(), age, tall.isUpperHalf(state)
                    ? tall.getMaxAgeUpper() : tall.getMaxAgeLower(),
                    seedItemId(state), true, tall.resetsOnHarvest(), isTallCropHarvestReady(tall, state));
        }
        TomatoVineBlockBehavior vine = TomatoVineBlockBehavior.getBehavior(blockId);
        if (vine != null) {
            Property<?> ageProperty = state.getProperty("age");
            int age = integerValue(state, ageProperty);
            return new CropSnapshot(blockId.toString(), age, maxAge(ageProperty), seedItemId(state),
                    false, false, vine.isHarvestReady(state));
        }
        CropBlockBehavior crop = CustomBlockUtils.cropBehavior(state);
        if (crop != null) {
            return new CropSnapshot(blockId.toString(), crop.getAge(state), maxAge(crop.ageProperty),
                    seedItemId(state), false, false, crop.isMaxAge(state));
        }

        return null;
    }

    // Whether the block is currently ready to harvest: for tall crops the upper half must be at its max
    // age (a reset-on-harvest crop drops from the top), for tomato vines the age must reach the max.
    public static boolean isHarvestReady(Block block) {
        if (block == null) {
            return false;
        }
        ImmutableBlockState state = CustomBlockUtils.getStateIfResident(block);
        if (state == null || state.isEmpty()) {
            return false;
        }
        Key blockId = state.owner().value().id();
        TallCropBlockBehavior tallCrop = TallCropBlockBehavior.getBehavior(blockId);
        if (tallCrop != null) {
            return isTallCropHarvestReady(tallCrop, state);
        }
        TomatoVineBlockBehavior vine = TomatoVineBlockBehavior.getBehavior(blockId);
        if (vine != null) {
            return vine.isHarvestReady(state);
        }
        CropBlockBehavior crop = CustomBlockUtils.cropBehavior(state);
        if (crop != null) {
            return crop.isMaxAge(state);
        }
        return false;
    }

    // The current growth stage of a tall crop, or -1 when the block is not a tall crop.
    public static int tallCropAge(Block block) {
        TallCropBlockBehavior behavior = TallCropBlockBehavior.getBehavior(blockKey(block));
        if (behavior == null) {
            return -1;
        }
        ImmutableBlockState state = CustomBlockUtils.getStateIfResident(block);
        return state == null ? -1 : behavior.getAge(state);
    }

    // Whether the given block id was declared with reset-on-harvest (the top is harvested and the crop
    // regrows). False for non-crops.
    public static boolean resetsOnHarvest(String blockId) {
        TallCropBlockBehavior behavior = TallCropBlockBehavior.getBehavior(Key.of(blockId));
        return behavior != null && behavior.resetsOnHarvest();
    }

    private static boolean isTallCropHarvestReady(TallCropBlockBehavior behavior, ImmutableBlockState state) {
        if (behavior.isUpperHalf(state)) {
            return behavior.isUpperMature(state);
        }
        return false;
    }

    @Nullable
    private static String seedItemId(ImmutableBlockState state) {
        return state.settings() == null || state.settings().itemId() == null
                ? null : state.settings().itemId().toString();
    }

    private static int maxAge(@Nullable Property<?> property) {
        if (property == null) {
            return -1;
        }
        int max = -1;
        for (Object value : property.possibleValues()) {
            if (value instanceof Number number && number.intValue() > max) {
                max = number.intValue();
            }
        }
        return max;
    }

    private static int integerValue(ImmutableBlockState state, @Nullable Property<?> property) {
        if (property == null || property.valueClass() != Integer.class) {
            return -1;
        }
        Object value = state.get(property);
        return value instanceof Number number ? number.intValue() : -1;
    }

    private static Key blockKey(Block block) {
        if (block == null) {
            return null;
        }
        ImmutableBlockState state = CustomBlockUtils.getStateIfResident(block);
        return state == null || state.isEmpty() ? null : state.owner().value().id();
    }
}
