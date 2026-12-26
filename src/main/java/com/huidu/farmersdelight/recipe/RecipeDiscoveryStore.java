package com.huidu.farmersdelight.recipe;

import com.huidu.farmersdelight.i18n.I18n;
import com.huidu.farmersdelight.util.ServerSqlite;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

class RecipeDiscoveryStore {
    private static final String IMPORT_MARKER = "legacy-yaml-imported";
    private static final String INSERT = "INSERT OR IGNORE INTO unlocks (player, recipe) VALUES (?, ?)";
    private static final String DELETE = "DELETE FROM unlocks WHERE player = ? AND recipe = ?";

    private final Path database;
    private final Path legacyYaml;
    private boolean initialized;
    private final ClassLoader loader;
    private final Consumer<String> warn;
    private Class<? extends Driver> driver;
    private boolean missing;

    synchronized boolean available() {
        if (driver == null && !missing) {
            try {
                driver = ServerSqlite.driverClass(loader);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                missing = true;
                warn.accept("org.sqlite.JDBC: " + failure);
            }
        }
        return !missing;
    }

    RecipeDiscoveryStore(Path database, Path legacyYaml) {
        this(database, legacyYaml, RecipeDiscoveryStore.class.getClassLoader(),
                error -> I18n.logWarning("recipe-discovery.driver_missing", "error", error));
    }

    RecipeDiscoveryStore(Path database, Path legacyYaml, ClassLoader loader, Consumer<String> warn) {
        this.loader = loader;
        this.warn = warn;
        this.database = database.toAbsolutePath();
        this.legacyYaml = legacyYaml;
    }

    void initialize() throws IOException, SQLException {
        if (initialized) return;
        if (!available()) throw new SQLException("Missing org.sqlite.JDBC");
        Files.createDirectories(database.getParent());
        try (Connection connection = connect()) {
            try (var statement = connection.createStatement()) {
                statement.execute("PRAGMA journal_mode=WAL");
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS unlocks (
                            player TEXT NOT NULL, recipe TEXT NOT NULL, PRIMARY KEY (player, recipe)
                        ) WITHOUT ROWID
                        """);
                statement.execute("CREATE TABLE IF NOT EXISTS discovery_metadata (name TEXT PRIMARY KEY)");
            }
            try (var query = connection.prepareStatement("SELECT 1 FROM discovery_metadata WHERE name = ?")) {
                query.setString(1, IMPORT_MARKER);
                try (var result = query.executeQuery()) {
                    if (result.next()) {
                        initialized = true;
                        return;
                    }
                }
            }
            importLegacy(connection);
            initialized = true;
        }
    }

    private void importLegacy(Connection connection) throws IOException, SQLException {
        YamlConfiguration yaml = new YamlConfiguration();
        if (!Files.notExists(legacyYaml)) {
            try (var reader = Files.newBufferedReader(legacyYaml, StandardCharsets.UTF_8)) {
                yaml.load(reader);
            } catch (InvalidConfigurationException e) {
                throw new IOException("Invalid recipe-discovery.yml", e);
            }
        }
        connection.setAutoCommit(false);
        try (var insert = connection.prepareStatement(INSERT);
             var marker = connection.prepareStatement("INSERT INTO discovery_metadata (name) VALUES (?)")) {
            for (var entry : yaml.getValues(false).entrySet()) {
                UUID player;
                try {
                    player = UUID.fromString(entry.getKey());
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid player UUID in recipe-discovery.yml: " + entry.getKey(), e);
                }
                if (!(entry.getValue() instanceof List<?> recipes)) {
                    throw new IOException("Invalid recipe list for " + player);
                }
                for (Object recipe : recipes) {
                    if (!(recipe instanceof String key)) {
                        throw new IOException("Invalid recipe entry for " + player);
                    }
                    addBatch(insert, player, key);
                }
                insert.executeBatch();
            }
            marker.setString(1, IMPORT_MARKER);
            marker.executeUpdate();
            connection.commit();
        } catch (IOException | SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    Set<String> load(UUID player) throws IOException, SQLException {
        initialize();
        try (Connection connection = connect();
             var query = connection.prepareStatement("SELECT recipe FROM unlocks WHERE player = ?")) {
            query.setString(1, player.toString());
            Set<String> keys = new HashSet<>();
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    keys.add(rows.getString(1));
                }
            }
            return keys;
        }
    }

    void write(Map<UUID, Map<String, Boolean>> changes) throws IOException, SQLException {
        initialize();
        try (Connection connection = connect();
             var insert = connection.prepareStatement(INSERT);
             var delete = connection.prepareStatement(DELETE)) {
            connection.setAutoCommit(false);
            try {
                for (var player : changes.entrySet()) {
                    for (var change : player.getValue().entrySet()) {
                        addBatch(change.getValue() ? insert : delete, player.getKey(), change.getKey());
                    }
                }
                insert.executeBatch();
                delete.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static void addBatch(PreparedStatement statement, UUID player, String recipe) throws SQLException {
        statement.setString(1, player.toString());
        statement.setString(2, recipe);
        statement.addBatch();
    }

    private Connection connect() throws SQLException {
        Connection connection = ServerSqlite.open("jdbc:sqlite:" + database, driver);
        try (var sql = connection.createStatement()) {
            sql.execute("PRAGMA busy_timeout=1000");
            return connection;
        } catch (SQLException failure) {
            connection.close();
            throw failure;
        }
    }
}
