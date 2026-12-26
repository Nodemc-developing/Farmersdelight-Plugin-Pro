package com.huidu.farmersdelight.recipe;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class RecipeDiscoveryStoreTest {
    private static final String TYPE = RecipeDiscoveryManager.TYPE_COOKING_POT;
    private final YamlConfiguration config = new YamlConfiguration();
    private final Queue<Runnable> tasks = new ArrayDeque<>();
    @TempDir Path temp;

    @Test
    void importsTheProWriterFormatIncludingOfflinePlayers() throws Exception {
        var writer = new RecipeDiscoveryPersistence(legacy());
        UUID player = UUID.randomUUID();
        UUID offline = UUID.randomUUID();
        writer.stage(player, Set.of(TYPE + " demo:stew", TYPE + " soup"));
        writer.stage(offline, Set.of("farmersdelight:cutting_board bread"));
        writer.flush();
        var migrated = store();
        assertEquals(writer.read(player), migrated.load(player));
        assertEquals(writer.read(offline), migrated.load(offline));
    }

    @Test
    void rejectedLoadCompletesCommandAndCanBeRetried() {
        var accepting = new java.util.concurrent.atomic.AtomicBoolean();
        var manager = new RecipeDiscoveryManager(null, store(), () -> config,
                task -> accepting.get() && tasks.offer(task), event -> {});
        var player = UUID.randomUUID();
        assertFalse(manager.prepareCommand(player).join());
        manager.releaseCommand(player);
        accepting.set(true);
        var retry = manager.prepareCommand(player);
        drain();
        assertTrue(retry.join());
        manager.releaseCommand(player);
    }

    @Test
    void importsLegacyOnceAndDoesNotResurrectADeletedUnlock() throws Exception {
        UUID player = UUID.randomUUID();
        UUID offline = UUID.randomUUID();
        String original = player + ": ['" + TYPE + " soup']\n" + offline + ": ['" + TYPE + " fish']\n";
        Files.writeString(legacy(), original);
        var store = store();
        assertEquals(Set.of(TYPE + " soup"), store.load(player));
        store.write(Map.of(player, Map.of(TYPE + " soup", false, TYPE + " stew", true)));
        assertEquals(Set.of(TYPE + " stew"), store().load(player));
        assertEquals(Set.of(TYPE + " fish"), store().load(offline));
        assertEquals(original, Files.readString(legacy()));
    }

    @Test
    void invalidLegacyDataRollsBackAndCanBeRetriedAfterRepair() throws Exception {
        UUID player = UUID.randomUUID();
        Files.writeString(legacy(), player + ": ['" + TYPE + " soup']\ninvalid: ['anything']\n");
        assertThrows(IOException.class, () -> store().initialize());
        Files.writeString(legacy(), player + ": ['" + TYPE + " fish']\n");
        assertEquals(Set.of(TYPE + " fish"), store().load(player));
    }

    @Test
    void changesBeforeThePlayerLoadOverlayStoredData() throws Exception {
        UUID player = UUID.randomUUID();
        Files.writeString(legacy(), player + ": ['" + TYPE + " soup', '" + TYPE + " fish']");
        var manager = enabledManager(store());
        manager.join(player);
        manager.lock(player, TYPE, "soup");
        manager.unlock(player, TYPE, "stew");
        drain();
        assertEquals(Set.of("fish", "stew"), manager.unlockedOf(player, TYPE));
        manager.queueSave();
        drain();
        assertEquals(Set.of(TYPE + " fish", TYPE + " stew"), store().load(player));
    }

    @Test
    void failedWriteDuringQuitKeepsTheChangesAndRejoiningUsesTheSameState() throws Exception {
        UUID player = UUID.randomUUID();
        CountDownLatch writing = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger writes = new AtomicInteger();
        var failing = new RecipeDiscoveryStore(database(), legacy()) {
            @Override
            void write(Map<UUID, Map<String, Boolean>> changes) throws IOException, SQLException {
                if (writes.incrementAndGet() == 1) {
                    writing.countDown();
                    try {
                        if (!release.await(10, TimeUnit.SECONDS)) throw new IOException("write timed out");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new IOException(e);
                    }
                    throw new IOException("injected failure");
                }
                super.write(changes);
            }
        };
        Files.writeString(legacy(), player + ": ['" + TYPE + " soup']");
        var manager = enabledManager(failing);
        manager.join(player);
        drain();
        manager.unlock(player, TYPE, "stew");
        try (var executor = Executors.newSingleThreadExecutor()) {
            var flush = executor.submit(manager::save);
            try {
                assertTrue(writing.await(10, TimeUnit.SECONDS));
                manager.quit(player);
                manager.join(player);
                manager.lock(player, TYPE, "soup");
            } finally {
                release.countDown();
            }
            flush.get(10, TimeUnit.SECONDS);
        }
        assertEquals(Set.of("stew"), manager.unlockedOf(player, TYPE));
        manager.quit(player);
        assertEquals(1, cacheSize(manager));
        manager.queueSave();
        drain();
        assertEquals(0, cacheSize(manager));
        assertEquals(Set.of(TYPE + " stew"), store().load(player));
        assertEquals(2, writes.get());
    }

    @Test
    void aSuccessfulFlushDoesNotDiscardChangesMadeWhileItRuns() throws Exception {
        UUID player = UUID.randomUUID();
        var storage = new RecipeDiscoveryStore(database(), legacy()) {
            Runnable beforeCommit;
            @Override
            void write(Map<UUID, Map<String, Boolean>> changes) throws IOException, SQLException {
                if (beforeCommit != null) {
                    Runnable action = beforeCommit;
                    beforeCommit = null;
                    action.run();
                }
                super.write(changes);
            }
        };
        var manager = enabledManager(storage);
        manager.join(player);
        drain();
        manager.unlock(player, TYPE, "stew");
        storage.beforeCommit = () -> {
            manager.lock(player, TYPE, "stew");
            manager.quit(player);
        };
        manager.save();
        assertEquals(Set.of(TYPE + " stew"), store().load(player));
        assertEquals(1, cacheSize(manager));
        manager.save();
        assertTrue(store().load(player).isEmpty());
        assertEquals(0, cacheSize(manager));
    }

    @Test
    void disabledDiscoveryDoesNotAllocateAndCommandsCanStillReadAndSave() throws Exception {
        UUID offline = UUID.randomUUID();
        Files.writeString(legacy(), offline + ": ['" + TYPE + " soup']");
        var manager = manager(store());
        manager.load();
        for (int i = 0; i < 1000; i++) {
            UUID player = new UUID(0, i);
            manager.join(player);
            manager.quit(player);
        }
        assertTrue(tasks.isEmpty());
        assertEquals(0, cacheSize(manager));
        assertFalse(Files.exists(database()));

        var prepared = manager.prepareCommand(offline);
        assertFalse(prepared.isDone());
        drain();
        assertTrue(prepared.join());
        assertEquals(Set.of("soup"), manager.unlockedOf(offline, TYPE));
        manager.lock(offline, TYPE, "soup");
        manager.unlock(offline, TYPE, "stew");
        manager.releaseCommand(offline);
        manager.queueSave();
        manager.queueSave();
        assertEquals(1, tasks.size());
        drain();
        assertEquals(Set.of(TYPE + " stew"), store().load(offline));
        assertEquals(0, cacheSize(manager));
    }

    @Test
    void staleLoadCannotPopulateAnEvictedPlayerAfterRejoin() throws Exception {
        UUID player = UUID.randomUUID();
        Files.writeString(legacy(), player + ": ['" + TYPE + " soup']");
        var manager = enabledManager(store());
        manager.join(player);
        manager.quit(player);
        manager.join(player);
        drain();
        assertEquals(Set.of("soup"), manager.unlockedOf(player, TYPE));
        assertEquals(1, cacheSize(manager));
    }

    @Test
    void aLoginBurstSharesOneLoadWorker() throws Exception {
        var manager = enabledManager(store());
        drain();
        for (int i = 0; i < 600; i++) {
            manager.join(new UUID(0, i));
        }
        assertEquals(1, tasks.size());
        drain();
        assertTrue(manager.prepareCommand(new UUID(0, 599)).isDone());
        manager.releaseCommand(new UUID(0, 599));
        assertEquals(600, cacheSize(manager));
    }

    @Test
    void missingServerDriverFailsOpenAndWarnsOnlyOnce() {
        var warnings = new java.util.ArrayList<String>();
        var storage = new RecipeDiscoveryStore(database(), legacy(), ClassLoader.getPlatformClassLoader(), warnings::add);
        var manager = enabledManager(storage);
        manager.reloadConfig();
        var player = UUID.randomUUID();
        assertFalse(manager.isEnabled());
        assertTrue(manager.isUnlocked(player, TYPE, "soup"));
        assertFalse(manager.unlock(player, TYPE, "soup"));
        assertFalse(manager.prepareCommand(player).join());
        manager.releaseCommand(player);
        assertEquals(1, warnings.size());
        assertTrue(warnings.getFirst().contains("org.sqlite.JDBC"));
        assertFalse(Files.exists(database()));
    }

    @Test
    void shutdownPersistsDirtyProgressWithoutRunningQueuedTasks() throws Exception {
        var manager = enabledManager(store());
        var player = UUID.randomUUID();
        manager.unlock(player, TYPE, "stew");
        manager.flushOnShutdown(com.huidu.farmersdelight.api.util.ShutdownBudget.ofMillis(
                5000, java.util.logging.Logger.getAnonymousLogger()));
        assertEquals(Set.of(TYPE + " stew"), store().load(player));
    }

    private RecipeDiscoveryManager enabledManager(RecipeDiscoveryStore store) {
        config.set("enabled", true);
        var manager = manager(store);
        manager.load();
        return manager;
    }

    private RecipeDiscoveryManager manager(RecipeDiscoveryStore store) {
        return new RecipeDiscoveryManager(null, store, () -> config, tasks::offer, event -> {});
    }

    private RecipeDiscoveryStore store() {
        return new RecipeDiscoveryStore(database(), legacy());
    }

    private Path database() {
        return temp.resolve("recipe-discovery.db");
    }

    private Path legacy() {
        return temp.resolve("recipe-discovery.yml");
    }

    private static int cacheSize(RecipeDiscoveryManager manager) throws Exception {
        var field = RecipeDiscoveryManager.class.getDeclaredField("players");
        field.setAccessible(true);
        return ((Map<?, ?>) field.get(manager)).size();
    }

    private void drain() {
        while (!tasks.isEmpty()) tasks.remove().run();
    }
}
