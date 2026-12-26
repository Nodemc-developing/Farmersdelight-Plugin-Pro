package com.huidu.farmersdelight.pack.compat;

import com.google.gson.JsonParser;
import net.momirealms.craftengine.core.plugin.config.yaml.DoubleSensitiveSchema;
import net.momirealms.craftengine.core.plugin.config.yaml.StringKeyConstructor;
import net.momirealms.craftengine.libraries.snakeyaml.engine.v2.api.Load;
import net.momirealms.craftengine.libraries.snakeyaml.engine.v2.api.LoadSettings;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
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
                    boolean hud = name.equals("farmersdelight/configuration/buff_hud.yml");
                    if (hud || name.endsWith("/gui.yml") || name.endsWith("/meal_icons.yml")) {
                        var images = assertInstanceOf(Map.class, root.get("images"), name);
                        if (hud) assertEquals(Set.of("farmersdelight:buff_hud_comfort",
                                "farmersdelight:buff_hud_nourishment"), images.keySet());
                        for (Object image : images.values()) {
                            var definition = assertInstanceOf(Map.class, image);
                            String path = definition.get("file").toString().replace(":", "/textures/");
                            assertEquals(hud ? "farmersdelight:buff_icons_9" : "farmersdelight:custom", definition.get("font"));
                            if (hud) {
                                assertEquals(9, definition.get("height"));
                                assertEquals(9, definition.get("ascent"));
                                assertTrue(path.startsWith("farmersdelight/textures/font/buff_effect/"), path);
                            }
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

    @Test void hudPackContainsAllUpstreamAssetsAndDecodableFontTextures() throws Exception {
        String root = "farmersdelight/";
        String assets = "resourcepack/assets/farmersdelight/";
        try (var zip = new ZipFile(System.getProperty("fd.contentPack"))) {
            var origins = json(zip, root + "ASSET-ORIGINS-HUD.json").getAsJsonObject("sha256");
            Set<String> expected = new HashSet<>();
            expected.add("configuration/buff_hud.yml");
            for (String font : Set.of("buff_hud", "buff_background")) {
                String path = assets + "font/" + font + ".json";
                expected.add(path);
                for (var provider : json(zip, root + path).getAsJsonArray("providers")) {
                    var file = provider.getAsJsonObject().get("file");
                    if (file == null) continue;
                    String id = file.getAsString();
                    assertTrue(id.startsWith("farmersdelight:font/" + font + "/"), id);
                    expected.add(assets + "textures/" + id.substring("farmersdelight:".length()));
                }
            }
            for (String id : Set.of("comfort", "nourishment")) {
                expected.add(assets + "textures/font/buff_effect/" + id + ".png");
            }
            assertEquals(13, expected.size());
            assertEquals(expected, origins.keySet());
            for (String path : expected) {
                var entry = zip.getEntry(root + path);
                assertNotNull(entry, path);
                try (var input = zip.getInputStream(entry)) {
                    assertEquals(origins.get(path).getAsString(), BundledContentManifest.digest(input), path);
                }
                if (path.endsWith(".png")) {
                    try (var input = zip.getInputStream(entry)) {
                        assertNotNull(ImageIO.read(input), path);
                    }
                }
            }
        }
    }

    private static com.google.gson.JsonObject json(ZipFile zip, String path) throws Exception {
        var entry = zip.getEntry(path);
        assertNotNull(entry, path);
        try (var reader = new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
