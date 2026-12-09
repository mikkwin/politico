
package me.user.politico.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DatabaseExecutor {

    private static final ExecutorService READ_EXECUTOR =
            Executors.newFixedThreadPool(4, runnable -> {
                Thread thread = new Thread(runnable, "Politico-DB-Read");
                thread.setDaemon(true);
                return thread;
            });

    private static final ExecutorService WRITE_EXECUTOR =
            Executors.newSingleThreadExecutor(runnable -> {
                Thread thread = new Thread(runnable, "Politico-DB-Write");
                thread.setDaemon(true);
                return thread;
            });

    private DatabaseExecutor() {
    }

    // --------------------
    // READ OPERATIONS
    // --------------------

    public static <T> CompletableFuture<T> read(
            SqlReadOperation<T> operation
    ) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = DatabaseManager.getConnection()) {
                return operation.execute(connection);
            } catch (Exception exception) {
                throw new RuntimeException(
                        "Database read failed", exception
                );
            }
        }, READ_EXECUTOR);
    }

    // --------------------
    // WRITE OPERATIONS
    // --------------------

    public static CompletableFuture<Integer> write(
            String sql,
            Object... parameters
    ) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = DatabaseManager.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                for (int i = 0; i < parameters.length; i++) {
                    statement.setObject(i + 1, parameters[i]);
                }

                return statement.executeUpdate();

            } catch (SQLException exception) {
                throw new RuntimeException(
                        "Database write failed", exception
                );
            }
        }, WRITE_EXECUTOR);
    }

    // --------------------
    // LIFECYCLE
    // --------------------

    public static void shutdown() {
        READ_EXECUTOR.shutdown();
        WRITE_EXECUTOR.shutdown();
    }

    @FunctionalInterface
    public interface SqlReadOperation<T> {
        T execute(Connection connection) throws Exception;
    }
}