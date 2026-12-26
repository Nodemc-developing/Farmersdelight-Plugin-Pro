package com.huidu.farmersdelight.recipe;

import net.momirealms.craftengine.core.util.Key;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

// Per-tag cache of CraftEngine's vanillaItemIdsByTag result so recipe matching does not re-stream the
// full vanilla tag membership on every lookup. Concurrent: read on
// Folia region/entity threads, cleared on reload.
public final class VanillaTagItemIdCache {

    private final Function<Key, Set<String>> loader;
    private volatile Map<Key, Set<String>> cache = new ConcurrentHashMap<>();

    public VanillaTagItemIdCache(Function<Key, Set<String>> loader) {
        this.loader = loader;
    }

    public Set<String> getIds(Key tagKey) {
        if (tagKey == null) {
            return Set.of();
        }
        return cache.computeIfAbsent(tagKey, key -> Set.copyOf(loader.apply(key)));
    }

    public void clear() {
        // In-progress lookups can finish in their retired map without blocking publication or
        // inserting old tag membership into the next content epoch.
        cache = new ConcurrentHashMap<>();
    }
}
