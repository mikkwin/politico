package me.user.politico.database;

import java.util.concurrent.CompletableFuture;

import me.user.politico.database.DatabaseExecutor.SqlReadOperation;

public interface DatabaseExecutorInterface {
    <T> CompletableFuture<T> read(SqlReadOperation<T> operation);
    CompletableFuture<Integer> write(String sql, Object... parameters);
}
