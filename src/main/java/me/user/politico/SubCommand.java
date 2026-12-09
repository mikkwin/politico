package me.user.politico;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public interface SubCommand {
    String name();
    String permission();
    void execute(@NonNull CommandSourceStack stack, @NonNull String[] args);
}
