package com.huidu.farmersdelight.pack.compat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

class SlimPluginJarTest {
    private static final Gson JSON = new Gson();

    @TempDir Path directory;

    @Test void shippedPluginJarExcludesSqliteAndCraftEngineAssetsAndShipsPrecomputedHashes() throws Exception {
        Path pluginJar = Path.of(System.getProperty("fd.pluginJar"));
        Path contentPack = Path.of(System.getProperty("fd.contentPack"));
        long sizeBytes = Files.size(pluginJar);
        assertTrue(sizeBytes < 8L * 1024 * 1024, "Expected slimmed plugin JAR under 8 MiB, got " + sizeBytes);

        Map<String, String> hashes;
        try (var jar = new ZipFile(pluginJar.toFile())) {
            assertFalse(jar.stream().anyMatch(e -> e.getName().startsWith("org/sqlite/")),
                    "Plugin JAR should rely on server-provided SQLite JDBC");
            assertFalse(jar.stream().anyMatch(e -> e.getName().startsWith("craftengine/")),
                    "Plugin JAR should not duplicate craftengine/ assets shipped in content-pack.zip");
            var manifestEntry = jar.getEntry("content/bundled-current.json");
            assertNotNull(manifestEntry, "Missing precomputed content/bundled-current.json");
            try (InputStream input = jar.getInputStream(manifestEntry)) {
                hashes = JSON.fromJson(new String(input.readAllBytes(), StandardCharsets.UTF_8),
                        new TypeToken<Map<String, String>>() { }.getType());
            }
        }
        assertNotNull(hashes);
        assertTrue(hashes.size() >= 900, "Expected precomputed hashes for bundled content, got " + hashes.size());

        try (var files = Files.walk(Path.of("src/main/resources/craftengine"))) {
            assertEquals(files.filter(Files::isRegularFile).count(), hashes.size());
        }
        try (var api = new ZipFile(System.getProperty("fd.apiJar"))) {
            assertFalse(api.stream().anyMatch(e -> e.getName().startsWith("content/")
                    || e.getName().startsWith("craftengine/") || e.getName().startsWith("org/sqlite/")));
        }
        try (var pack = new ZipFile(contentPack.toFile())) {
            for (var entry : hashes.entrySet()) {
                assertTrue(entry.getKey().startsWith("craftengine/"));
                String packPath = entry.getKey().substring("craftengine/".length());
                var packEntry = pack.getEntry(packPath);
                assertNotNull(packEntry, "Missing from content-pack.zip: " + packPath);
                try (InputStream input = pack.getInputStream(packEntry)) {
                    assertEquals(entry.getValue(), BundledContentManifest.digest(input), packPath);
                }
            }
        }
    }

    @Test void historyOnlyEntriesAreCheckedAndInvalidPathsCannotAdoptFiles() throws Exception {
        var manifest = new BundledContentManifest(directory.resolve("owners.json"));
        Path root = Files.createDirectory(directory.resolve("resources"));
        Path legacy = Files.writeString(root.resolve("legacy.yml"), "old");
        Path outside = Files.writeString(directory.resolve("outside.yml"), "old");
        Path custom = Files.writeString(root.resolve("custom.yml"), "old");
        String hash = BundledContentManifest.digest(Files.readAllBytes(legacy));
        var history = new java.util.HashMap<String, List<String>>();
        history.put("craftengine/legacy.yml", List.of(hash));
        history.put("craftengine/custom.yml", null);
        history.put("craftengine/../outside.yml", List.of(hash));
        history.put("craftengine/sub/../custom.yml", List.of(hash));
        history.put("craftengine/bad\0name", List.of(hash));
        history.put(null, List.of(hash));
        manifest.adoptFromManifest(root, null, history);
        manifest.adoptFromManifest(root, Map.of("craftengine/..\\outside.yml", hash), null);
        assertTrue(manifest.isBundled(legacy));
        assertFalse(manifest.isBundled(custom));
        assertFalse(manifest.isBundled(outside));
    }

    @Test void adoptFromManifestAdoptsMatchingAndHistoricalFilesButPreservesOperatorEdits() throws Exception {
        Path resourcesRoot = directory.resolve("CraftEngine/resources");
        Path untouched = resourcesRoot.resolve("farmersdelight/configuration/blocks.yml");
        Path historical = resourcesRoot.resolve("farmersdelight/configuration/items.yml");
        Path edited = resourcesRoot.resolve("farmersdelight/configuration/gui.yml");
        Files.createDirectories(untouched.getParent());

        byte[] untouchedBytes = "blocks: current\n".getBytes(StandardCharsets.UTF_8);
        byte[] oldBytes = "items: legacy\n".getBytes(StandardCharsets.UTF_8);
        byte[] editedBytes = "gui: custom-operator\n".getBytes(StandardCharsets.UTF_8);
        Files.write(untouched, untouchedBytes);
        Files.write(historical, oldBytes);
        Files.write(edited, editedBytes);

        var manifest = new BundledContentManifest(directory.resolve("bundled-sources.json"));
        manifest.adoptFromManifest(
                resourcesRoot,
                Map.of(
                        "craftengine/farmersdelight/configuration/blocks.yml", BundledContentManifest.digest(untouchedBytes),
                        "craftengine/farmersdelight/configuration/items.yml", BundledContentManifest.digest("items: current\n".getBytes(StandardCharsets.UTF_8)),
                        "craftengine/farmersdelight/configuration/gui.yml", BundledContentManifest.digest("gui: stock\n".getBytes(StandardCharsets.UTF_8))
                ),
                Map.of("craftengine/farmersdelight/configuration/items.yml", List.of(BundledContentManifest.digest(oldBytes)))
        );

        assertTrue(manifest.isBundled(untouched));
        assertTrue(manifest.isBundled(historical));
        assertFalse(manifest.isBundled(edited));
    }
}
