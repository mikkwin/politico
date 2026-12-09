package me.user.politico.playerHealth.repository;

import me.user.politico.database.DatabaseExecutor;
import me.user.politico.playerHealth.model.HealthState;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class HealthRepository implements HealthRepositoryInterface {

    @Override
    public CompletableFuture<Optional<HealthState>> getHealth(UUID playerUuid) {
        String sql = """
                SELECT health FROM characters
                WHERE player_uuid = ? AND death_cause IS NULL
                """;

        return queryOne(sql, playerUuid.toString());
    }

    @Override
    public CompletableFuture<Integer> setHealth(UUID playerUuid, HealthState state) {
        try {
            String sql = """
                    UPDATE characters
                    SET health = ?
                    WHERE player_uuid = ? AND death_cause IS NULL
            """;

            return DatabaseExecutor.write(sql, state.health(), playerUuid.toString());
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    private CompletableFuture<Optional<HealthState>> queryOne(String sql, String value) throws RuntimeException {
        try {
            return DatabaseExecutor.read(c -> {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    if (value == null) {
                        throw new NullPointerException("values can't be null");
                    }
                    ps.setString(1, value);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            return Optional.empty();
                        }

                        return Optional.of(map(rs));
                    }
                }
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("Something went wrong during query", e);
        }
    }

    private HealthState map(ResultSet rs) throws SQLException {
        return new HealthState(
                rs.getInt("health")
        );
    }
}
