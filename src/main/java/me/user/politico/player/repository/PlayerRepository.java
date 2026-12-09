package me.user.politico.player.repository;

import me.user.politico.database.DatabaseExecutor;
import me.user.politico.database.DatabaseExecutorInterface;
import me.user.politico.player.dto.PlayerDto;
import me.user.politico.player.model.Player;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerRepository implements PlayerRepositoryInterface {

    public PlayerRepository() {
    }

    @Override
    public CompletableFuture<Integer> createPlayer(PlayerDto player) throws RuntimeException {
        if (player == null) {
            throw new IllegalArgumentException("PlayerDto cannot be null");
        }
        String sql = "INSERT INTO players (uuid, name) VALUES (?, ?);";
        return DatabaseExecutor.write(sql, player.uuid(), player.username());
    }

    @Override
    public CompletableFuture<Integer> updatePlayer(PlayerDto player) throws RuntimeException {
        if (player == null) {
            throw new IllegalArgumentException("PlayerDto cannot be null");
        }
        String sql = "UPDATE players SET name = ? WHERE uuid = ?;";
        return DatabaseExecutor.write(sql, player.uuid(), player.username());
    }

    @Override
    public CompletableFuture<Player> readPlayer(String uuid) {
        return DatabaseExecutor.read(connection -> {
            String sql = """
                    SELECT uuid, username
                    FROM players
                    WHERE uuid = ?;
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, uuid);

                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        return null;
                    }

                    return new Player(
                            UUID.fromString(result.getString("uuid")),
                            result.getString("username"),
                            result.getInt("money")
                    );
                }
            }
        });
    }

    @Override
    public CompletableFuture<Player> readPlayer(UUID uuid) {
        return DatabaseExecutor.read(connection -> {
            String sql = """
                    SELECT uuid, username
                    FROM players
                    WHERE uuid = ?;
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, uuid.toString());

                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        return null;
                    }

                    return new Player(
                            UUID.fromString(result.getString("uuid")),
                            result.getString("username"),
                            result.getInt("money")
                    );
                }
            }
        });
    }
}
