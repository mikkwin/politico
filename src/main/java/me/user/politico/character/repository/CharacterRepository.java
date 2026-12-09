package me.user.politico.character.repository;

import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import me.user.politico.character.model.Character;
import me.user.politico.database.DatabaseExecutor;
import org.jetbrains.annotations.NotNull;

/** SQLite persistence for character identity and lifecycle. */
public final class CharacterRepository implements CharacterRepositoryInterface {
    @Override public void initialize() {
        String sql_init = """
                CREATE TABLE IF NOT EXISTS characters (
                    uuid TEXT PRIMARY KEY,
                    player_uuid TEXT NOT NULL,
                    health INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    backstory TEXT NOT NULL,
                    created_at INTEGER NOT NULL,
                    lifespan_days INTEGER NOT NULL,
                    died_at INTEGER NULL,
                    death_cause TEXT NULL
            )""";

        String sql_index_death = """
                CREATE INDEX IF NOT EXISTS idx_characters_player_alive
                ON characters(player_uuid, died_at)
                """;

        String sql_index_unique_character = """
                CREATE UNIQUE INDEX IF NOT EXISTS idx_one_alive_character_per_player
                ON characters(player_uuid)
                WHERE died_at IS NULL;
                """;

        CompletableFuture<Integer> f1 = DatabaseExecutor.write(sql_init);
        CompletableFuture<Integer> f2 = DatabaseExecutor.write(sql_index_death);
        CompletableFuture<Integer> f3 = DatabaseExecutor.write(sql_index_unique_character);

        CompletableFuture.allOf(f1, f2, f3).join();
    }

    @Override public CompletableFuture<Integer> save(Character ch) {
        String sql = """
                INSERT INTO characters(
                    uuid,
                    player_uuid,
                    health,
                    name,
                    backstory,
                    created_at,
                    lifespan_days,
                    died_at,
                    death_cause
                ) VALUES(?,?,?,?,?,?,?,?,?)
            """;

        try {
            return DatabaseExecutor.write(
                    sql,
                    ch.uuid(),
                    ch.playerUuid(),
                    ch.health(),
                    ch.name(),
                    ch.backstory(),
                    ch.createdAt(),
                    ch.lifespanDays(),
                    ch.diedAt(),
                    ch.deathCause()
            );
        } catch (RuntimeException e) {
            throw new IllegalStateException("Could not save character", e);
        }
    }

    @Override public CompletableFuture<Optional<Character>> findAliveByPlayer(UUID id) {
        return queryOne("""
                SELECT * FROM characters
                WHERE player_uuid=? AND died_at IS NULL
                ORDER BY created_at DESC LIMIT 1""",
                id.toString()
        );
    }
    @Override public CompletableFuture<Optional<Character>> findById(UUID id) {
        return queryOne("SELECT * FROM characters WHERE uuid=?", id.toString());
    }

    private CompletableFuture<Optional<Character>> queryOne(String sql, String value) {

        try {
            return DatabaseExecutor.read(c -> {
                try (PreparedStatement statement = c.prepareStatement(sql)) {
                    statement.setString(1, value);

                    try (ResultSet rs = statement.executeQuery()) {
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

    private CompletableFuture<Optional<String>> queryOneString(String sql, String value) {

        try {
            return DatabaseExecutor.read(c -> {
                try (PreparedStatement statement = c.prepareStatement(sql)) {
                    statement.setString(1, value);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            return Optional.empty();
                        }

                        return Optional.of(rs.getString("name"));
                    }
                }
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("Something went wrong during query", e);
        }
    }

    @Override public CompletableFuture<List<Character>> findAlive() {
        return queryList("SELECT * FROM characters WHERE died_at IS NULL", null);
    }

    @Override public CompletableFuture<List<Character>> findExpired(long now) {
        return queryList("SELECT * FROM characters WHERE died_at IS NULL AND created_at + lifespan_days * 86400000 <= ?", now);
    }

    private CompletableFuture<List<Character>> queryList(String sql, Long value) {
        try {
            return DatabaseExecutor.read(c -> {
                try (PreparedStatement statement = c.prepareStatement(sql)) {
                    if (value != null) {
                        statement.setLong(1, value);
                    }

                    try (ResultSet rs = statement.executeQuery()) {
                        List<Character> characters = new ArrayList<>();

                        while (rs.next()) {
                            characters.add(map(rs));
                        }
                        return characters;
                    }
                } catch (SQLException e)
                {
                    throw new IllegalStateException("Could not list characters",e);
                }
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("Something went wrong during query", e);
        }
    }

    private Character map(ResultSet r)throws SQLException {
        long died=r.getLong("died_at");
        Long diedAt=r.wasNull()?null:died;
        return new Character(
                UUID.fromString(r.getString("uuid")),
                UUID.fromString(r.getString("player_uuid")),
                r.getInt("health"),
                r.getString("name"),
                r.getString("backstory"),
                r.getLong("created_at"),
                r.getInt("lifespan_days"),
                diedAt,
                r.getString("death_cause")
        );
    }

    @Override public CompletableFuture<Integer> markDead(UUID id, long time, String cause) {
        String sql = """
                UPDATE characters
                SET died_at=?,death_cause=?
                WHERE uuid=? AND died_at IS NULL
                """;
        return DatabaseExecutor.write(sql,time,cause,id.toString());
    }

    @Override
    public CompletableFuture<Optional<String>> getCharacterName(@NotNull UUID playerUUID) {
        String sql = """
                SELECT name FROM characters
                WHERE player_uuid=? AND died_at IS NULL
                """;
        return queryOneString(sql, playerUUID.toString());
    }
}
