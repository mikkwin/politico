
package me.user.politico.database;


import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.bukkit.plugin.java.JavaPlugin;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class DatabaseManager {

    private static HikariDataSource dataSource;

    private DatabaseManager() {
    }

    public static void initialize(JavaPlugin plugin) {
        File dataFolder = plugin.getDataFolder();

        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            throw new IllegalStateException(
                    "Could not create plugin data folder!"
            );
        }

        File databaseFile = new File(dataFolder, "politico.db");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + databaseFile.getAbsolutePath());
        config.setPoolName("Politico-SQLite");
        config.setMaximumPoolSize(1);

        dataSource = new HikariDataSource(config);

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                CREATE TABLE IF NOT EXISTS players (
                    uuid TEXT PRIMARY KEY,
                    username TEXT NOT NULL,
                    money INTEGER NOT NULL DEFAULT 0
                )
                """);

            plugin.getLogger().info("SQLite database initialized!");

        } catch (SQLException e) {
            shutdown();
            throw new IllegalStateException(
                    "Could not initialize SQLite database!", e
            );
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new IllegalStateException(
                    "Database has not been initialized!"
            );
        }

        return dataSource.getConnection();
    }

    public static void shutdown() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}
