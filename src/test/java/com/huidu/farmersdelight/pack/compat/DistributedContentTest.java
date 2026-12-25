package com.huidu.farmersdelight.pack.compat;

import net.momirealms.craftengine.core.plugin.config.yaml.DoubleSensitiveSchema;
import net.momirealms.craftengine.core.plugin.config.yaml.StringKeyConstructor;
import net.momirealms.craftengine.libraries.snakeyaml.engine.v2.api.Load;
import net.momirealms.craftengine.libraries.snakeyaml.engine.v2.api.LoadSettings;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

class DistributedContentTest {
    @Test void loadEveryShippedYamlWithCraftEngineVersionSelection() throws Exception {
        Set<String> sections = new HashSet<>();
        try (var zip = new ZipFile(System.getProperty("fd.contentPack"))) {
            for (var entry : zip.stream().filter(e -> e.getName().endsWith(".yml")).toList()) {
                String name = entry.getName();
                var builder = LoadSettings.builder().setLabel(name);
                if (!name.endsWith("/pack.yml")) builder.setSchema(DoubleSensitiveSchema.INSTANCE);
                var settings = builder.build();
                var loader = new Load(settings, new StringKeyConstructor(settings, Path.of(name)));
                try (var stream = zip.getInputStream(entry)) {
                    var root = assertInstanceOf(Map.class, loader.loadFromInputStream(stream), name);
                    assertFalse(root.isEmpty(), name);
                    for (Object key : root.keySet()) sections.add(key.toString());
                    if (name.endsWith("/gui.yml") || name.endsWith("/meal_icons.yml")) {
                        var images = assertInstanceOf(Map.class, root.get("images"), name);
                        for (Object image : images.values()) {
                            var definition = assertInstanceOf(Map.class, image);
                            String path = definition.get("file").toString().replace(":", "/textures/");
                            assertEquals("farmersdelight:custom", definition.get("font"));
                            if (path.startsWith("minecraft/textures/")) continue; // Vanilla client assets
                            assertNotNull(zip.getEntry("farmersdelight/resourcepack/assets/" + path), path);
                        }
                    }
                }
            }
        }
        assertTrue(sections.containsAll(Set.of("items", "blocks", "images", "furniture", "placed-features",
                "recipes", "farmersdelight_recipes", "translations", "vanilla_loots")), sections::toString);
    }
}
