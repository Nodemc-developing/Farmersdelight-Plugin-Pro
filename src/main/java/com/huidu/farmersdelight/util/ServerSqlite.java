package com.huidu.farmersdelight.util;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Use the driver supplied by Paper or Folia, including isolated plugin class loaders. */
public final class ServerSqlite {
    private ServerSqlite() {}

    public static Class<? extends Driver> driverClass(ClassLoader loader) throws ClassNotFoundException {
        return Class.forName("org.sqlite.JDBC", true, loader).asSubclass(Driver.class);
    }

    public static Connection open(String url, Class<? extends Driver> type) throws SQLException {
        Driver driver;
        try {
            driver = DriverManager.getDriver(url);
        } catch (SQLException unavailable) {
            // A visible driver need not be registered with the caller's DriverManager.
            try {
                driver = type.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException failure) {
                failure.addSuppressed(unavailable);
                throw new SQLException("Cannot instantiate server SQLite driver", failure);
            }
        }
        Connection result = driver.connect(url, new Properties());
        if (result == null) throw new SQLException("SQLite driver rejected the database URL");
        return result;
    }
}
