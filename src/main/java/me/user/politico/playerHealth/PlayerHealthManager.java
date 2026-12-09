package me.user.politico.playerHealth;

import me.user.politico.actionbar.ActionBarManager;
import me.user.politico.event.EventDispatcher;
import me.user.politico.playerHealth.actionbar.HealthHudComponent;
import me.user.politico.playerHealth.business.DamageCalculator;
import me.user.politico.playerHealth.business.HealthService;
import me.user.politico.playerHealth.listener.CharacterListener;
import me.user.politico.playerHealth.listener.HitListener;
import me.user.politico.playerHealth.listener.PlayerListener;
import me.user.politico.playerHealth.repository.HealthRepository;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerHealthManager {
    private final HealthService healthService;

    private final CharacterListener characterListener;

    public PlayerHealthManager(JavaPlugin plugin, FileConfiguration damageConfig, ActionBarManager actionBarManager, EventDispatcher eventDispatcher) {
        DamageCalculator damageCalculator = new DamageCalculator(damageConfig);
        HealthRepository healthRepository = new HealthRepository();
        this.healthService = new HealthService(damageCalculator, healthRepository, actionBarManager, eventDispatcher);
        Bukkit.getPluginManager().registerEvents(new HitListener(healthService), plugin);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(healthService), plugin);

        this.characterListener = new CharacterListener(eventDispatcher, healthService);

        actionBarManager.register(new HealthHudComponent(healthService).build());
    }

    public HealthService service() {
        return healthService;
    }
}
