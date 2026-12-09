package me.user.politico.workshop.service;

import me.user.politico.recipe.model.RecipeConfig;
import me.user.politico.workshop.model.WorkshopConfig;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.structure.Structure;
import org.bukkit.structure.StructureManager;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class WorkshopService {
    private final WorkshopConfig workshopConfig;
    private final List<Structure> loadedStructures;
    private static String FOLDER_PATH = "structures";

    public WorkshopService(FileConfiguration workshopConfig, RecipeConfig recipeConfig, JavaPlugin plugin) {
        this.workshopConfig = loadWorkshopConfig(workshopConfig, recipeConfig);
        loadedStructures = loadStructures(plugin.getDataFolder());
    }

    private List<Structure> loadStructures(File defaultPath) {
        Path structurePath = defaultPath.toPath().resolve(FOLDER_PATH);

        try {
            if (!structurePath.toFile().exists()) {
                Files.createDirectory(structurePath);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    private WorkshopConfig loadWorkshopConfig(FileConfiguration config, RecipeConfig recipeConfig) {
        return WorkshopConfig.loadFromConfigs(config, recipeConfig);
    }


    public void handleInteraction(@NotNull Player player, Block block) {
        if (block.getType() != workshopConfig.workshopBlock()) {
            return;
        }


    }
}
