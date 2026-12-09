package me.user.politico.player.dto;

import org.jspecify.annotations.NonNull;

import java.util.UUID;

public record PlayerDto (
    @NonNull UUID uuid,
    @NonNull String username
) {}
